package com.proiect.camin.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
//import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.proiect.camin.databinding.ActivityRegisterBinding;
import com.proiect.camin.ui.login.LoginActivity;
import com.proiect.camin.services.ConnectivityService;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private RegisterViewModel viewModel;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);
        
        setupViews();
        observeViewModel();
    }
    
    private void setupViews() {
        // Disable registration and show admin-only message
        binding.btnRegister.setEnabled(false);
        binding.btnRegister.setText("Doar admins pot crea conturi");
        binding.tvError.setText("ℹ️ Înregistrarea este disponibilă doar pentru administratori. Contactează un admin pentru a-ți crea contul.");
        binding.tvError.setVisibility(View.VISIBLE);
        
        binding.btnRegister.setOnClickListener(v -> showAdminOnlyMessage());
        binding.tvLoginLink.setOnClickListener(v -> startLoginActivity());
    }
    
    private void observeViewModel() {
        viewModel.loading().observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnRegister.setEnabled(!loading);
        });
        
        viewModel.error().observe(this, error -> {
            if (error != null) {
                binding.tvError.setText(error);
                binding.tvError.setVisibility(View.VISIBLE);
            } else {
                binding.tvError.setVisibility(View.GONE);
            }
        });
        
        viewModel.registrationSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Cont creat cu succes! Te poti autentifica acum.", Toast.LENGTH_LONG).show();
                startLoginActivity();
            }
        });
    }
    
    private void attemptRegister() {
        // Check network connectivity first
        if (!connectivityService.isConnected()) {
            binding.tvError.setText("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            binding.tvError.setVisibility(View.VISIBLE);
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            binding.tvError.setText("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            binding.tvError.setVisibility(View.VISIBLE);
            return;
        }
        
        String firstName = binding.etFirstName.getText().toString().trim();
        String lastName = binding.etLastName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
        
        // Clear previous errors
        binding.tvError.setVisibility(View.GONE);
        
        // Validate inputs
        if (!validateFirstName(firstName)) {
            binding.tilFirstName.setError("Prenumele este obligatoriu");
            return;
        }
        
        if (!validateLastName(lastName)) {
            binding.tilLastName.setError("Numele este obligatoriu");
            return;
        }
        
        if (!validateEmail(email)) {
            binding.tilEmail.setError("Email trebuie să se termine cu @stud.acs.upb.ro");
            return;
        }
        
        if (!validatePassword(password)) {
            binding.tilPassword.setError("Parola trebuie sa aiba minim 8 caractere");
            return;
        }
        
        if (!validateConfirmPassword(password, confirmPassword)) {
            binding.tilConfirmPassword.setError("Parolele nu coincid");
            return;
        }
        
        // Get selected gender
        String gender = getSelectedGender();
        
        // Attempt registration
        viewModel.register(firstName, lastName, email, password, gender);
    }
    
    private boolean validateFirstName(String firstName) {
        return !TextUtils.isEmpty(firstName);
    }
    
    private boolean validateLastName(String lastName) {
        return !TextUtils.isEmpty(lastName);
    }
    
    private boolean validateEmail(String email) {
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return false;
        }
        // Validate domain
        return email.toLowerCase().endsWith("@stud.acs.upb.ro");
    }
    
    private boolean validatePassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 8;
    }
    
    private boolean validateConfirmPassword(String password, String confirmPassword) {
        return password.equals(confirmPassword);
    }
    
    private String getSelectedGender() {
        if (binding.rbMale.isChecked()) {
            return "male";
        } else if (binding.rbFemale.isChecked()) {
            return "female";
        }
        return "male"; // default
    }
    
    private void showAdminOnlyMessage() {
        Toast.makeText(this, "Doar administratorii pot crea conturi noi. Te rog să contactezi un administrator.", Toast.LENGTH_LONG).show();
    }
    
    private void startLoginActivity() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
