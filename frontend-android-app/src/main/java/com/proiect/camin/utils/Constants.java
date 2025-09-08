package com.proiect.camin.utils;

import android.os.Build;
import android.util.Log;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Constants {
    
    private static final String TAG = "Constants";
    
    // API Configuration - DETECTARE AUTOMATA COMPLETA
    private static final String EMULATOR_URL = "http://10.0.2.2:8080/";
    private static String detectedPhysicalUrl = null;
    private static boolean urlDetectionAttempted = false;
    
    // Detectare automata si returnare URL corespunzator
    public static String getBaseUrl() {
        if (isEmulator()) {
            Log.d(TAG, "Detected EMULATOR, using: " + EMULATOR_URL);
            return EMULATOR_URL;
        } else {
            String url = getPhysicalDeviceUrl();
            Log.d(TAG, "Detected PHYSICAL DEVICE, using: " + url);
            return url;
        }
    }
    
    // Detectare automata IP pentru dispozitiv fizic
    private static String getPhysicalDeviceUrl() {
        if (detectedPhysicalUrl != null) {
            return detectedPhysicalUrl;
        }
        
        if (!urlDetectionAttempted) {
            urlDetectionAttempted = true;
            // Porneste detectarea pe background thread
            new Thread(() -> {
                detectedPhysicalUrl = findBackendUrl();
                if (detectedPhysicalUrl != null) {
                    Log.i(TAG, "Auto-detected physical device URL: " + detectedPhysicalUrl);
                }
            }).start();
        }
        
        // Returneaza imediat IP-ul curent cunoscut (fallback rapid)
        // SCHIMBĂ CU IP-UL TĂU REAL sau folosește 10.0.2.2 pentru emulator
        return "http://10.0.2.2:8080/";  // Pentru emulator
    }
    
    // Cauta backend-ul pe IP-uri comune din retea (versiune rapida)
    private static String findBackendUrl() {
        Log.d(TAG, "Quick search for backend on local network...");
        
        // IP-uri cele mai comune de testat (doar gateway-uri tipice)
        String[] commonIps = {
            "192.168.104.211",  // IP-ul curent cunoscut
            "192.168.1.1", "192.168.1.100", "192.168.1.101", 
            "192.168.0.1", "192.168.0.100",
            "192.168.100.1", "192.168.101.1",
            "10.0.0.1", "10.0.1.1", "172.16.1.1"
        };
        
        // Testare rapida si sincrona (pentru ca sunt putine IP-uri)
        for (String ip : commonIps) {
            String testUrl = "http://" + ip + ":8080/";
            if (testBackendConnection(testUrl)) {
                Log.i(TAG, "Backend found at: " + testUrl);
                return testUrl;
            }
        }
        
        Log.w(TAG, "Backend not found on common IPs, using fallback");
        return null;
    }
    
    // Testeaza conectivitatea la un URL (timeout foarte mic pentru rapiditate)
    private static boolean testBackendConnection(String baseUrl) {
        try {
            URL url = new URL(baseUrl + "api/test");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(1000);  // 1 secunda timeout
            connection.setReadTimeout(1000);
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            connection.disconnect();
            
            return responseCode == 200;
        } catch (Exception e) {
            Log.d(TAG, "Connection test failed for " + baseUrl + ": " + e.getMessage());
            return false;
        }
    }
    
    // Metoda pentru detectarea emulatorului
    private static boolean isEmulator() {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MODEL.contains("sdk_gphone")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_google")
                || Build.PRODUCT.contains("google_sdk")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("sdk_x86")
                || Build.PRODUCT.contains("vbox86p")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator");
    }
    
    // Backward compatibility - dar foloseste getBaseUrl() in loc
    @Deprecated
    public static final String BASE_URL = EMULATOR_URL;  // Deprecated - use getBaseUrl() instead
    
    public static final String API_VERSION = "api/v1/";
    
    // Debug: Afișează URL-ul complet pentru debugging
    public static final String DEBUG_FULL_URL = BASE_URL + API_VERSION;
    // Shared Preferences
    public static final String PREF_NAME = "CaminAppPrefs";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_TOKEN = "user_token";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    
    // Room Types
    public static final String ROOM_TYPE_SINGLE = "SINGLE";
    public static final String ROOM_TYPE_DOUBLE = "DOUBLE";
    public static final String ROOM_TYPE_TRIPLE = "TRIPLE";
    public static final String ROOM_TYPE_QUAD = "QUAD";
    
    // User Roles
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STAFF = "STAFF";
    
    // Request Codes
    public static final int REQUEST_CODE_LOGIN = 1001;
    public static final int REQUEST_CODE_REGISTER = 1002;
    public static final int REQUEST_CODE_ROOM_DETAILS = 1003;
    
    // Bundle Keys
    public static final String BUNDLE_ROOM_ID = "room_id";
    public static final String BUNDLE_ROOM_DATA = "room_data";
    public static final String BUNDLE_USER_DATA = "user_data";
    
    // Error Messages
    public static final String ERROR_NETWORK = "Eroare de conexiune. Verifică internetul.";
    public static final String ERROR_SERVER = "Eroare de server. Încearcă din nou.";
    public static final String ERROR_UNKNOWN = "Eroare necunoscută. Încearcă din nou.";
    
    // Success Messages
    public static final String SUCCESS_LOGIN = "Autentificare reușită!";
    public static final String SUCCESS_REGISTER = "Înregistrare reușită!";
    public static final String SUCCESS_ROOM_CREATED = "Cameră creată cu succes!";
}
