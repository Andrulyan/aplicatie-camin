package com.proiect.camin.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.proiect.camin.databinding.ActivityProfileBinding;
import com.proiect.camin.model.dto.UserProfileDto;
import com.proiect.camin.services.ConnectivityService;

public class ProfileActivity extends AppCompatActivity {
    private static final String TAG = "ProfileActivity";
    private ActivityProfileBinding binding;
    private ProfileViewModel viewModel;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        setupViews();
        observeViewModel();
        loadProfile();
    }
    
    private void setupViews() {
        binding.btnEditProfile.setOnClickListener(v -> showFeatureNotImplemented("Editare profil"));
        binding.btnChangePassword.setOnClickListener(v -> showFeatureNotImplemented("Schimbare parola"));
    }
    
    private void observeViewModel() {
        viewModel.loading().observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
        
        viewModel.error().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
        
        viewModel.userProfile().observe(this, userProfile -> {
            if (userProfile != null) {
                displayUserProfile(userProfile);
            }
        });
    }
    
    private void loadProfile() {
        // Check network connectivity before loading
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Se încarcă profilul din cache local.", Toast.LENGTH_LONG).show();
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            Toast.makeText(this, "Backend-ul nu este disponibil momentan. Se încarcă profilul din cache local.", Toast.LENGTH_LONG).show();
        }
        
        viewModel.loadUserProfile();
    }
    
    private void displayUserProfile(UserProfileDto userProfile) {
        binding.tvFullName.setText(userProfile.getFullName());
        binding.tvEmail.setText(userProfile.getEmail());
        binding.tvRole.setText(userProfile.getRole());
        binding.tvFaculty.setText(userProfile.getFaculty());
        binding.tvField.setText(userProfile.getField());
        binding.tvStudyLevel.setText(userProfile.getStudyLevel());
        binding.tvYear.setText(String.valueOf(userProfile.getYear()));
        binding.tvFundingType.setText(userProfile.getFundingType());
        binding.tvCreatedAt.setText(userProfile.getCreatedAt());
        
        // Show the profile content
        binding.llProfileContent.setVisibility(View.VISIBLE);
        binding.progressBar.setVisibility(View.GONE);
        
        // Show connectivity status
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Profilul este afișat din cache local", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showFeatureNotImplemented(String featureName) {
        Toast.makeText(this, featureName + " va fi implementata in curand", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
