package com.proiect.camin.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.proiect.camin.R;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.ui.dashboard.DashboardActivity;
import com.proiect.camin.ui.login.LoginActivity;
import com.proiect.camin.services.ConnectivityService;

public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY = 2000; // 2 seconds
    
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        // Delay to show splash screen
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndNavigate, SPLASH_DELAY);
    }
    
    private void checkAuthAndNavigate() {
        TokenStore tokenStore = TokenStore.getInstance(this);
        
        // Check connectivity status
        checkConnectivityStatus();
        
        Intent intent;
        if (tokenStore.hasToken()) {
            // User is logged in, go to dashboard
            intent = new Intent(this, DashboardActivity.class);
        } else {
            // User is not logged in, go to login
            intent = new Intent(this, LoginActivity.class);
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void checkConnectivityStatus() {
        // Check and display connectivity status
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Aplicația va funcționa în modul offline.", Toast.LENGTH_LONG).show();
        } else if (!connectivityService.isBackendAvailable()) {
            Toast.makeText(this, "Backend-ul nu este disponibil momentan. Se folosesc datele locale.", Toast.LENGTH_LONG).show();
        }
    }
}
