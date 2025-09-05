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
        setBedtimeRadioFromValue(preferences.getBedtime() != null ? preferences.getBedtime() : 5);
        
        // Set importance checkboxes based on weights (>7 = important)
        int cleanlinessWeight = preferences.getWCleanliness() != null ? preferences.getWCleanliness() : 5;
        binding.cbCleanlinessImportant.setChecked(cleanlinessWeight > 7);
        
        int quietHoursWeight = preferences.getWQuietHours() != null ? preferences.getWQuietHours() : 5;
        binding.cbQuietHoursImportant.setChecked(quietHoursWeight > 7);
        
        int smokerWeight = preferences.getWSmoker() != null ? preferences.getWSmoker() : 5;
        binding.cbSmokerImportant.setChecked(smokerWeight > 7);
        
        int acUsageWeight = preferences.getWAcUsage() != null ? preferences.getWAcUsage() : 5;
        binding.cbAcUsageImportant.setChecked(acUsageWeight > 7);
        
        int sociabilityWeight = preferences.getWSociability() != null ? preferences.getWSociability() : 5;
        binding.cbSociabilityImportant.setChecked(sociabilityWeight > 7);
        
        int bedtimeWeight = preferences.getWBedtime() != null ? preferences.getWBedtime() : 5;
        binding.cbBedtimeImportant.setChecked(bedtimeWeight > 7);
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
        preferences.setBedtime(getBedtimeValueFromRadio());
        
        // Smart weight logic based on checkboxes for all preferences
        // If checkbox is checked → high importance (9), else use preference value
        preferences.setWCleanliness(binding.cbCleanlinessImportant.isChecked() ? 9 : preferences.getCleanliness());
        preferences.setWQuietHours(binding.cbQuietHoursImportant.isChecked() ? 9 : preferences.getQuietHours());
        preferences.setWSmoker(binding.cbSmokerImportant.isChecked() ? 9 : 5); // For smoker, use 5 as neutral weight
        preferences.setWAcUsage(binding.cbAcUsageImportant.isChecked() ? 9 : preferences.getAcUsage());
        preferences.setWSociability(binding.cbSociabilityImportant.isChecked() ? 9 : preferences.getSociability());
        preferences.setWBedtime(binding.cbBedtimeImportant.isChecked() ? 9 : preferences.getBedtime());
        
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
    
    /**
     * Maps radio button selection to bedtime value (1-10 scale)
     */
    private int getBedtimeValueFromRadio() {
        int checkedRadioButtonId = binding.rgBedtime.getCheckedRadioButtonId();
        
        if (checkedRadioButtonId == R.id.rbBedtimeEarly) {
            return 2; // Devreme (21-22)
        } else if (checkedRadioButtonId == R.id.rbBedtimeNormal) {
            return 5; // Normal (22:30-23:30)
        } else if (checkedRadioButtonId == R.id.rbBedtimeLate) {
            return 8; // Târziu (00-01)
        } else if (checkedRadioButtonId == R.id.rbBedtimeVeryLate) {
            return 10; // Foarte târziu (01+)
        } else {
            return 5; // Default to normal
        }
    }
    
    /**
     * Maps bedtime value (1-10 scale) to radio button selection
     */
    private void setBedtimeRadioFromValue(int bedtimeValue) {
        int radioId;
        if (bedtimeValue <= 3) {
            radioId = R.id.rbBedtimeEarly; // 1-3 → Early
        } else if (bedtimeValue <= 6) {
            radioId = R.id.rbBedtimeNormal; // 4-6 → Normal
        } else if (bedtimeValue <= 9) {
            radioId = R.id.rbBedtimeLate; // 7-9 → Late
        } else {
            radioId = R.id.rbBedtimeVeryLate; // 10 → Very Late
        }
        binding.rgBedtime.check(radioId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
