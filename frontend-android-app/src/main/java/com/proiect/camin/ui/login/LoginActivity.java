package com.proiect.camin.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityLoginBinding;
import com.proiect.camin.ui.dashboard.DashboardActivity;
import com.proiect.camin.ui.register.RegisterActivity;
import com.proiect.camin.services.ConnectivityService;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private ActivityLoginBinding binding;
    private LoginViewModel viewModel;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        
        setupViews();
        observeViewModel();
    }
    
    private void setupViews() {
        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvRegisterLink.setOnClickListener(v -> startRegisterActivity());
        binding.tvForgotPassword.setOnClickListener(v -> showForgotPassword());
    }
    
    private void observeViewModel() {
        viewModel.loading().observe(this, loading -> {
            Log.d(TAG, "Loading state changed: " + loading);
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!loading);
        });
        
        viewModel.error().observe(this, error -> {
            Log.d(TAG, "Error state changed: " + error);
            if (error != null) {
                showClearError(error);
            } else {
                hideError();
            }
        });
        
        viewModel.user().observe(this, user -> {
            Log.d(TAG, "User state changed: " + (user != null ? "present" : "null"));
            if (user != null) {
                Log.d(TAG, "Navigating to dashboard for user: " + user.getEmail() + " with role: " + user.getRole());
                // Navigate to dashboard
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
    
    private void attemptLogin() {
        // Check network connectivity first
        if (!connectivityService.isConnected()) {
            showClearError("❌ Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            showClearError("⚠️ Serverul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPass.getText().toString().trim();
        
        Log.d(TAG, "Login attempt for email: " + email);
        
        // Clear previous errors
        viewModel.clearError();
        
        // Clear previous field errors
        binding.tilEmail.setError(null);
        binding.tilPass.setError(null);
        
        // Validate inputs
        if (!validateEmail(email)) {
            binding.tilEmail.setError("📧 Email trebuie să se termine cu @stud.acs.upb.ro");
            binding.etEmail.requestFocus();
            return;
        }
        
        if (!validatePassword(password)) {
            binding.tilPass.setError("🔐 Parola trebuie să aibă minim 6 caractere");
            binding.etPass.requestFocus();
            return;
        }
        
        // Attempt login
        viewModel.login(email, password);
    }
    
    private boolean validateEmail(String email) {
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return false;
        }
        // Validate domain
        return email.toLowerCase().endsWith("@stud.acs.upb.ro");
    }
    
    private boolean validatePassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }
    
    private void showClearError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }
    
    private void hideError() {
        binding.tvError.setVisibility(View.GONE);
    }
    
    private void startRegisterActivity() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
    
    private void showForgotPassword() {
        // Create a simple dialog for forgot password
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Resetare parolă");
        
        // Create input field
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        input.setHint("Introdu email-ul tău @stud.acs.upb.ro");
        builder.setView(input);
        
        builder.setPositiveButton("Trimite", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (validateEmail(email)) {
                handleForgotPassword(email);
            } else {
                Toast.makeText(this, "Email trebuie să se termine cu @stud.acs.upb.ro", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Anulează", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    
    private void handleForgotPassword(String email) {
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            Toast.makeText(this, "Serverul nu este disponibil", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Call forgot password API
        java.util.Map<String, String> request = new java.util.HashMap<>();
        request.put("email", email);
        
        com.proiect.camin.services.RetrofitClient.getApiService().forgotPassword(request).enqueue(new retrofit2.Callback<java.util.Map<String, Object>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, Object>> call, retrofit2.Response<java.util.Map<String, Object>> response) {
                // Ensure UI updates happen on main thread
                runOnUiThread(() -> {
                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            String newPassword = (String) response.body().get("newPassword");
                            String message = (String) response.body().get("message");
                            
                            if (newPassword != null && !newPassword.isEmpty()) {
                                showNewPasswordDialog(newPassword, message);
                            } else {
                                Toast.makeText(LoginActivity.this, message != null ? message : "Parolă resetată cu succes", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, "Eroare la resetarea parolei", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(LoginActivity.this, "Eroare la procesarea răspunsului", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, Object>> call, Throwable t) {
                // Ensure UI updates happen on main thread
                runOnUiThread(() -> {
                    Toast.makeText(LoginActivity.this, "Eroare de rețea: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showNewPasswordDialog(String newPassword, String message) {
        // Check if activity is not finishing and binding is available
        if (isFinishing() || binding == null) {
            return;
        }
        
        try {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Parolă nouă generată");
            builder.setMessage("Parola ta nouă este:\n\n" + newPassword + "\n\n" + 
                              "Te rog să o notezi într-un loc sigur și să o schimbi la prima autentificare.\n\n" +
                              (message != null ? message : ""));
            builder.setPositiveButton("Am înțeles", (dialog, which) -> {
                // Pre-fill the password field if binding is still available
                if (binding != null && binding.etPass != null) {
                    binding.etPass.setText(newPassword);
                }
                dialog.dismiss();
            });
            
            builder.setNegativeButton("Copiază parola", (dialog, which) -> {
                // Copy password to clipboard
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Parolă nouă", newPassword);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Parola a fost copiată în clipboard", Toast.LENGTH_SHORT).show();
                
                if (binding != null && binding.etPass != null) {
                    binding.etPass.setText(newPassword);
                }
                dialog.dismiss();
            });
            
            builder.setCancelable(false);
            builder.show();
        } catch (Exception e) {
            // Fallback: just show a toast with the new password
            Toast.makeText(this, "Parola nouă: " + newPassword, Toast.LENGTH_LONG).show();
            if (binding != null && binding.etPass != null) {
                binding.etPass.setText(newPassword);
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
