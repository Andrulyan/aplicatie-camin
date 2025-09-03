package com.proiect.camin;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class CaminApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize theme from saved preferences
        SharedPreferences prefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        int themeMode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(themeMode);
    }
}
