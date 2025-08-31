package com.proiect.camin.ui.changepassword;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.ActivityChangePasswordBinding;

public class ChangePasswordActivity extends AppCompatActivity {
    private static final String TAG = "ChangePasswordActivity";
    private ActivityChangePasswordBinding binding;
    private ChangePasswordViewModel viewModel;
    private TokenStore tokenStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ChangePasswordViewModel.class);
        tokenStore = TokenStore.getInstance(this);
        
        setupToolbar();
        setupObservers();
        setupClickListeners();
        setupUI();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Schimbare Parolă");
        }
    }

    private void setupUI() {
        // If user must change password, hide old password field
        boolean mustChangePassword = tokenStore.getMustChangePassword();
        if (mustChangePassword) {
            binding.textInputOldPassword.setVisibility(View.GONE);
            binding.tvMustChangePasswordInfo.setVisibility(View.VISIBLE);
            binding.tvMustChangePasswordInfo.setText("Este necesară schimbarea parolei pentru a continua.");
        } else {
            binding.textInputOldPassword.setVisibility(View.VISIBLE);
            binding.tvMustChangePasswordInfo.setVisibility(View.GONE);
        }
    }

    private void setupObservers() {
        viewModel.getChangePasswordResult().observe(this, result -> {
            if (result.isSuccess()) {
                Toast.makeText(this, "Parola a fost schimbată cu succes!", Toast.LENGTH_SHORT).show();
                // Update mustChangePassword to false
                tokenStore.saveMustChangePassword(false);
                finish();
            } else {
                Toast.makeText(this, "Eroare la schimbarea parolei: " + result.getError(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Password change failed: " + result.getError());
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnChangePassword.setEnabled(!isLoading);
            binding.editOldPassword.setEnabled(!isLoading);
            binding.editNewPassword.setEnabled(!isLoading);
            binding.editConfirmPassword.setEnabled(!isLoading);
        });
    }

    private void setupClickListeners() {
        binding.btnChangePassword.setOnClickListener(v -> attemptPasswordChange());
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void attemptPasswordChange() {
        // Clear previous errors
        binding.textInputOldPassword.setError(null);
        binding.textInputNewPassword.setError(null);
        binding.textInputConfirmPassword.setError(null);

        String oldPassword = binding.editOldPassword.getText().toString().trim();
        String newPassword = binding.editNewPassword.getText().toString().trim();
        String confirmPassword = binding.editConfirmPassword.getText().toString().trim();

        boolean mustChangePassword = tokenStore.getMustChangePassword();
        
        // Validation
        boolean hasError = false;

        if (!mustChangePassword && TextUtils.isEmpty(oldPassword)) {
            binding.textInputOldPassword.setError("Parola curentă este obligatorie");
            hasError = true;
        }

        if (TextUtils.isEmpty(newPassword)) {
            binding.textInputNewPassword.setError("Parola nouă este obligatorie");
            hasError = true;
        } else if (newPassword.length() < 6) {
            binding.textInputNewPassword.setError("Parola trebuie să aibă cel puțin 6 caractere");
            hasError = true;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.textInputConfirmPassword.setError("Confirmarea parolei este obligatorie");
            hasError = true;
        } else if (!newPassword.equals(confirmPassword)) {
            binding.textInputConfirmPassword.setError("Parolele nu se potrivesc");
            hasError = true;
        }

        if (hasError) {
            return;
        }

        // Attempt password change
        viewModel.changePassword(mustChangePassword ? null : oldPassword, newPassword);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
