package com.proiect.camin.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class TokenStore {
    private static final String TAG = "TokenStore";
    private static final String PREF_NAME = "camin_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    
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
    
    public void saveAccessToken(String token) {
        Log.d(TAG, "Saving access token: " + (token != null ? "present" : "null"));
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }
    
    public String getAccessToken() {
        String token = prefs.getString(KEY_ACCESS_TOKEN, null);
        Log.d(TAG, "Retrieved access token: " + (token != null ? "present" : "null"));
        return token;
    }
    
    public void saveUserInfo(Long userId, String role) {
        Log.d(TAG, "Saving user info - ID: " + userId + ", Role: " + role);
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_ROLE, role)
            .apply();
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
    
    public boolean hasToken() {
        boolean hasToken = getAccessToken() != null;
        Log.d(TAG, "Checking if has token: " + hasToken);
        return hasToken;
    }
    
    public void clearAll() {
        Log.d(TAG, "Clearing all stored data");
        prefs.edit().clear().apply();
    }
}
