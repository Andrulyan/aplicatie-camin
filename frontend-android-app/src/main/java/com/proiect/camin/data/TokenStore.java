package com.proiect.camin.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class TokenStore {
    private static final String TAG = "TokenStore";
    private static final String PREF_NAME = "camin_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_FULLNAME = "user_fullname";
    private static final String KEY_MUST_CHANGE_PASSWORD = "must_change_password";
    private static final String KEY_FCM_TOKEN = "fcm_token";
    
    private static TokenStore instance;
    private final SharedPreferences prefs;
    
    private TokenStore(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public static synchronized TokenStore getInstance(Context context) {
        if (instance == null) {
            instance = new TokenStore(context.getApplicationContext());
        }
        return instance;
    }
    
    public void saveTokens(String accessToken, String refreshToken) {
        Log.d(TAG, "Saving tokens: access=" + (accessToken != null ? "present" : "null") + ", refresh=" + (refreshToken != null ? "present" : "null"));
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply();
    }
    
    public void saveAccessToken(String token) {
        Log.d(TAG, "Saving access token: " + (token != null ? "present" : "null"));
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }
    
    public String getAccessToken() {
        String token = prefs.getString(KEY_ACCESS_TOKEN, null);
        Log.d(TAG, "Retrieved access token: " + (token != null ? "present" : "null"));
        return token;
    }
    
    public void saveRefreshToken(String token) {
        Log.d(TAG, "Saving refresh token: " + (token != null ? "present" : "null"));
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply();
    }
    
    public String getRefreshToken() {
        String token = prefs.getString(KEY_REFRESH_TOKEN, null);
        Log.d(TAG, "Retrieved refresh token: " + (token != null ? "present" : "null"));
        return token;
    }
    
    public void saveUserInfo(Long userId, String role) {
        Log.d(TAG, "Saving user info - ID: " + userId + ", Role: " + role);
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_ROLE, role)
            .apply();
    }
    
    public void saveUserInfo(Long userId, String role, String fullName) {
        Log.d(TAG, "Saving user info - ID: " + userId + ", Role: " + role + ", FullName: " + (fullName != null ? "present" : "null"));
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_FULLNAME, fullName)
            .apply();
    }
    
    public void saveMustChangePassword(boolean mustChangePassword) {
        Log.d(TAG, "Saving mustChangePassword: " + mustChangePassword);
        prefs.edit().putBoolean(KEY_MUST_CHANGE_PASSWORD, mustChangePassword).apply();
    }
    
    public boolean getMustChangePassword() {
        boolean mustChange = prefs.getBoolean(KEY_MUST_CHANGE_PASSWORD, false);
        Log.d(TAG, "Retrieved mustChangePassword: " + mustChange);
        return mustChange;
    }
    
    public Long getUserId() {
        Long userId = prefs.getLong(KEY_USER_ID, -1);
        Log.d(TAG, "Retrieved user ID: " + userId);
        return userId;
    }
    
    public String getUserRole() {
        String role = prefs.getString(KEY_USER_ROLE, null);
        Log.d(TAG, "Retrieved user role: " + role);
        return role;
    }
    
    public String getUserFullName() {
        String fullName = prefs.getString(KEY_USER_FULLNAME, null);
        Log.d(TAG, "Retrieved user full name: " + (fullName != null ? "present" : "null"));
        return fullName;
    }
    
    public boolean hasToken() {
        boolean hasToken = getAccessToken() != null;
        Log.d(TAG, "Checking if has token: " + hasToken);
        return hasToken;
    }
    
    public void saveFcmToken(String fcmToken) {
        Log.d(TAG, "Saving FCM token: " + (fcmToken != null ? "present" : "null"));
        prefs.edit().putString(KEY_FCM_TOKEN, fcmToken).apply();
    }
    
    public String getFcmToken() {
        String token = prefs.getString(KEY_FCM_TOKEN, null);
        Log.d(TAG, "Retrieved FCM token: " + (token != null ? "present" : "null"));
        return token;
    }
    
    public void clearAll() {
        Log.d(TAG, "Clearing all stored data");
        prefs.edit().clear().apply();
    }
}
