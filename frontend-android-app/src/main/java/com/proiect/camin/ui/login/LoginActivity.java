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
            binding.tilEmail.setError("📧 Email invalid sau lipsă");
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
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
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
        Toast.makeText(this, "Functionalitatea va fi implementata in curand", Toast.LENGTH_SHORT).show();
        // TODO: Implement forgot password functionality
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
