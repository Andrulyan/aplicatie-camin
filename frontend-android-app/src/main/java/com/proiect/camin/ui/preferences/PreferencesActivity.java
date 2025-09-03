package com.proiect.camin.ui.preferences;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import com.proiect.camin.R;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.ActivityPreferencesBinding;
import com.proiect.camin.model.dto.PreferenceProfileDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.StudentApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PreferencesActivity extends AppCompatActivity {
    private static final String TAG = "PreferencesActivity";
    
    private ActivityPreferencesBinding binding;
    private StudentApi studentApi;
    private TokenStore tokenStore;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPreferencesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        tokenStore = TokenStore.getInstance(this);
        studentApi = RetrofitProvider.get(this).create(StudentApi.class);
        
        setupToolbar();
        loadPreferences();
        setupSaveButton();
    }
    
    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
    }
    
    private void setupSaveButton() {
        binding.btnSave.setOnClickListener(v -> savePreferences());
    }
    
    private void loadPreferences() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("ID utilizator invalid");
            return;
        }
        
        showLoading(true);
        studentApi.getPreferences(studentId).enqueue(new Callback<PreferenceProfileDto>() {
            @Override
            public void onResponse(Call<PreferenceProfileDto> call, Response<PreferenceProfileDto> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    populateFields(response.body());
                } else {
                    Log.e(TAG, "Failed to load preferences: " + response.code());
                    showError("Nu s-au putut încărca preferințele");
                }
            }
            
            @Override
            public void onFailure(Call<PreferenceProfileDto> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error loading preferences", t);
                showError("Eroare la încărcarea preferințelor: " + t.getMessage());
            }
        });
    }
    
    private void populateFields(PreferenceProfileDto preferences) {
        // Set preference values (with default 5 if null)
        binding.sliderCleanliness.setValue(preferences.getCleanliness() != null ? preferences.getCleanliness() : 5);
        binding.sliderQuietHours.setValue(preferences.getQuietHours() != null ? preferences.getQuietHours() : 5);
        binding.switchSmoker.setChecked(preferences.getSmoker() != null ? preferences.getSmoker() : false);
        binding.sliderAcUsage.setValue(preferences.getAcUsage() != null ? preferences.getAcUsage() : 5);
        binding.sliderSociability.setValue(preferences.getSociability() != null ? preferences.getSociability() : 5);
        binding.sliderBedtime.setValue(preferences.getBedtime() != null ? preferences.getBedtime() : 5);
        
        // Set weight values (with default 5 if null)
        binding.sliderWCleanliness.setValue(preferences.getWCleanliness() != null ? preferences.getWCleanliness() : 5);
        binding.sliderWQuietHours.setValue(preferences.getWQuietHours() != null ? preferences.getWQuietHours() : 5);
        binding.sliderWSmoker.setValue(preferences.getWSmoker() != null ? preferences.getWSmoker() : 5);
        binding.sliderWAcUsage.setValue(preferences.getWAcUsage() != null ? preferences.getWAcUsage() : 5);
        binding.sliderWSociability.setValue(preferences.getWSociability() != null ? preferences.getWSociability() : 5);
        binding.sliderWBedtime.setValue(preferences.getWBedtime() != null ? preferences.getWBedtime() : 5);
    }
    
    private void savePreferences() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("ID utilizator invalid");
            return;
        }
        
        PreferenceProfileDto preferences = createPreferencesFromForm();
        if (!preferences.isValid()) {
            showError("Valorile trebuie să fie între 1 și 10");
            return;
        }
        
        showLoading(true);
        studentApi.updatePreferences(studentId, preferences).enqueue(new Callback<PreferenceProfileDto>() {
            @Override
            public void onResponse(Call<PreferenceProfileDto> call, Response<PreferenceProfileDto> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    showSuccess("Preferințele au fost salvate cu succes");
                } else {
                    Log.e(TAG, "Failed to save preferences: " + response.code());
                    showError("Nu s-au putut salva preferințele");
                }
            }
            
            @Override
            public void onFailure(Call<PreferenceProfileDto> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error saving preferences", t);
                showError("Eroare la salvarea preferințelor: " + t.getMessage());
            }
        });
    }
    
    private PreferenceProfileDto createPreferencesFromForm() {
        PreferenceProfileDto preferences = new PreferenceProfileDto();
        preferences.setStudentId(tokenStore.getUserId());
        
        // Get preference values
        preferences.setCleanliness((int) binding.sliderCleanliness.getValue());
        preferences.setQuietHours((int) binding.sliderQuietHours.getValue());
        preferences.setSmoker(binding.switchSmoker.isChecked());
        preferences.setAcUsage((int) binding.sliderAcUsage.getValue());
        preferences.setSociability((int) binding.sliderSociability.getValue());
        preferences.setBedtime((int) binding.sliderBedtime.getValue());
        
        // Get weight values
        preferences.setWCleanliness((int) binding.sliderWCleanliness.getValue());
        preferences.setWQuietHours((int) binding.sliderWQuietHours.getValue());
        preferences.setWSmoker((int) binding.sliderWSmoker.getValue());
        preferences.setWAcUsage((int) binding.sliderWAcUsage.getValue());
        preferences.setWSociability((int) binding.sliderWSociability.getValue());
        preferences.setWBedtime((int) binding.sliderWBedtime.getValue());
        
        return preferences;
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!show);
    }
    
    private void showError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
    }
    
    private void showSuccess(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.success_color))
                .show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
