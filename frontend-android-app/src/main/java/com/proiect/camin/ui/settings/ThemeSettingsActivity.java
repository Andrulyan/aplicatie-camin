package com.proiect.camin.ui.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.proiect.camin.R;

public class ThemeSettingsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme_settings);

        sharedPreferences = getSharedPreferences("theme_prefs", MODE_PRIVATE);

        setupToolbar();
        setupThemeButtons();
        highlightCurrentTheme();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.theme_settings);
    }

    private void setupThemeButtons() {
        MaterialButton btnFollowSystem = findViewById(R.id.btnFollowSystem);
        MaterialButton btnLightMode = findViewById(R.id.btnLightMode);
        MaterialButton btnDarkMode = findViewById(R.id.btnDarkMode);

        btnFollowSystem.setOnClickListener(v -> applyTheme(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        btnLightMode.setOnClickListener(v -> applyTheme(AppCompatDelegate.MODE_NIGHT_NO));
        btnDarkMode.setOnClickListener(v -> applyTheme(AppCompatDelegate.MODE_NIGHT_YES));
    }

    private void applyTheme(int mode) {
        sharedPreferences.edit().putInt("theme_mode", mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private void highlightCurrentTheme() {
        int currentMode = sharedPreferences.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        
        MaterialButton btnFollowSystem = findViewById(R.id.btnFollowSystem);
        MaterialButton btnLightMode = findViewById(R.id.btnLightMode);
        MaterialButton btnDarkMode = findViewById(R.id.btnDarkMode);

        // Reset all
        btnFollowSystem.setBackgroundTintList(null);
        btnLightMode.setBackgroundTintList(null);
        btnDarkMode.setBackgroundTintList(null);

        // Highlight current
        switch (currentMode) {
            case AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM:
                btnFollowSystem.setBackgroundTintList(getColorStateList(R.color.purple_500));
                break;
            case AppCompatDelegate.MODE_NIGHT_NO:
                btnLightMode.setBackgroundTintList(getColorStateList(R.color.purple_500));
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                btnDarkMode.setBackgroundTintList(getColorStateList(R.color.purple_500));
                break;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
