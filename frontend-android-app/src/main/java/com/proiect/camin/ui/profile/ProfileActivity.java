package com.proiect.camin.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.proiect.camin.databinding.ActivityProfileBinding;
import com.proiect.camin.model.dto.UserDto;
import com.proiect.camin.ui.changepassword.ChangePasswordActivity;

public class ProfileActivity extends AppCompatActivity {
    private static final String TAG = "ProfileActivity";
    private ActivityProfileBinding binding;
    private ProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        setupToolbar();
        setupObservers();
        setupClickListeners();
        
        // Load user data
        viewModel.loadUserProfile();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profil");
        }
    }

    private void setupObservers() {
        viewModel.getUserProfile().observe(this, result -> {
            binding.progressBar.setVisibility(View.GONE);
            
            if (result.isSuccess() && result.getData() != null) {
                displayUserProfile(result.getData());
            } else {
                Toast.makeText(this, "Eroare la încărcarea profilului: " + result.getError(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Failed to load profile: " + result.getError());
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnChangePassword.setEnabled(!isLoading);
        });
    }

    private void setupClickListeners() {
        binding.btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            startActivity(intent);
        });
        
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void displayUserProfile(UserDto user) {
        // Basic info
        binding.tvEmail.setText(user.getEmail());
        binding.tvFullName.setText(user.getFullName());
        binding.tvRole.setText(user.getRole());
        
        // Academic info
        binding.tvFaculty.setText(user.getFaculty());
        binding.tvField.setText(user.getField());
        binding.tvStudyLevel.setText(user.getStudyLevel());
        binding.tvYear.setText(user.getYear() != null ? user.getYear().toString() : "");
        
        // Financial info
        binding.tvFundingType.setText(user.getFundingType());
        binding.tvGender.setText(user.getGender());
        
        // Exemption info
        String exemptionText = user.getExemption();
        if (user.getExemptionPct() != null && user.getExemptionPct() > 0) {
            exemptionText += " (" + user.getExemptionPct() + "%)";
        }
        binding.tvExemption.setText(exemptionText);
        
        // Show change password notification if needed
        if (user.isMustChangePassword()) {
            binding.cardMustChangePassword.setVisibility(View.VISIBLE);
        } else {
            binding.cardMustChangePassword.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}