package com.proiect.camin.data;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.BuildConfig;
import com.proiect.camin.model.dto.LoginReq;
import com.proiect.camin.model.dto.LoginRes;
import com.proiect.camin.model.dto.RegisterReq;
import com.proiect.camin.model.dto.UserDto;
import com.proiect.camin.model.dto.FcmTokenRequest;
import com.proiect.camin.network.AuthApi;
import com.proiect.camin.network.NotificationApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.services.ConnectivityService;
import com.google.firebase.messaging.FirebaseMessaging;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private final AuthApi authApi;
    private final NotificationApi notificationApi;
    private final TokenStore tokenStore;
    private final ConnectivityService connectivityService;
    
    public AuthRepository(Context context) {
        this.tokenStore = TokenStore.getInstance(context);
        this.connectivityService = new ConnectivityService(context);
        
        // Always use real API for now
        this.authApi = RetrofitProvider.get(context).create(AuthApi.class);
        this.notificationApi = RetrofitProvider.get(context).create(NotificationApi.class);
    }
    
    public LiveData<Result<LoginRes>> login(String email, String password) {
        MutableLiveData<Result<LoginRes>> result = new MutableLiveData<>();
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            result.setValue(Result.error("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou."));
            return result;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            result.setValue(Result.error("Backend-ul nu este disponibil momentan. Încearcă mai târziu."));
            return result;
        }
        
        LoginReq loginReq = new LoginReq(email, password);
        Log.d(TAG, "Attempting login for email: " + email);
        
        authApi.login(loginReq).enqueue(new Callback<LoginRes>() {
            @Override
            public void onResponse(Call<LoginRes> call, Response<LoginRes> response) {
                Log.d(TAG, "Login response received. Success: " + response.isSuccessful() + ", Code: " + response.code());
                
                if (response.isSuccessful() && response.body() != null) {
                    LoginRes loginRes = response.body();
                    Log.d(TAG, "Login successful. Token: " + (loginRes.getAccessToken() != null ? "present" : "null"));
                    
                    // Save tokens first
                    if (loginRes.getAccessToken() != null) {
                        tokenStore.saveTokens(loginRes.getAccessToken(), loginRes.getRefreshToken());
                        tokenStore.saveMustChangePassword(loginRes.isMustChangePassword());
                        Log.d(TAG, "Tokens saved, mustChangePassword: " + loginRes.isMustChangePassword());
                        
                        // Now fetch user data using the /me endpoint
                        fetchUserData(result, loginRes);
                    } else {
                        Log.e(TAG, "No access token received");
                        result.setValue(Result.error("Nu s-a primit token de acces"));
                    }
                } else {
                    String errorMsg = "Login failed: " + response.message() + " (Code: " + response.code() + ")";
                    Log.e(TAG, errorMsg);
                    result.setValue(Result.error(errorMsg));
                }
            }
            
            @Override
            public void onFailure(Call<LoginRes> call, Throwable t) {
                Log.e(TAG, "Login failed", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    result.setValue(Result.error("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou."));
                } else if (!connectivityService.isBackendAvailable()) {
                    result.setValue(Result.error("Backend-ul nu este disponibil momentan. Încearcă mai târziu."));
                } else {
                    result.setValue(Result.error("Eroare de rețea: " + t.getMessage()));
                }
            }
        });
        
        return result;
    }
    
    private void fetchUserData(MutableLiveData<Result<LoginRes>> result, LoginRes loginRes) {
        Log.d(TAG, "Fetching user data from /me endpoint");
        
        authApi.me().enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserDto user = response.body();
                    Log.d(TAG, "User data fetched successfully: ID=" + user.getId() + ", Role=" + user.getRole());
                    
                    // Save user info including new fields
                    tokenStore.saveUserInfo(user.getId(), user.getRole());
                    tokenStore.saveMustChangePassword(user.isMustChangePassword());
                    
                    // Create a complete LoginRes with user data
                    LoginRes completeLoginRes = new LoginRes(
                        loginRes.getAccessToken(),
                        loginRes.getRefreshToken(),
                        loginRes.isMustChangePassword()
                    );
                    
                    // Register FCM token after successful login
                    registerFcmToken();
                    
                    result.setValue(Result.success(completeLoginRes));
                } else {
                    Log.e(TAG, "Failed to fetch user data: " + response.message());
                    result.setValue(Result.error("Nu s-au putut prelua datele utilizatorului"));
                }
            }
            
            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Log.e(TAG, "Failed to fetch user data", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    result.setValue(Result.error("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou."));
                } else if (!connectivityService.isBackendAvailable()) {
                    result.setValue(Result.error("Backend-ul nu este disponibil momentan. Încearcă mai târziu."));
                } else {
                    result.setValue(Result.error("Eroare la preluarea datelor utilizatorului: " + t.getMessage()));
                }
            }
        });
    }
    
    public LiveData<Result<UserDto>> register(String firstName, String lastName, String email, String password, String gender) {
        MutableLiveData<Result<UserDto>> result = new MutableLiveData<>();
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            result.setValue(Result.error("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou."));
            return result;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            result.setValue(Result.error("Backend-ul nu este disponibil momentan. Încearcă mai târziu."));
            return result;
        }
        
        RegisterReq registerReq = new RegisterReq(firstName, lastName, email, password, password, gender);
        authApi.register(registerReq).enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Result.success(response.body()));
                } else {
                    result.setValue(Result.error("Registration failed: " + response.message()));
                }
            }
            
            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Log.e(TAG, "Registration failed", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    result.setValue(Result.error("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou."));
                } else if (!connectivityService.isBackendAvailable()) {
                    result.setValue(Result.error("Backend-ul nu este disponibil momentan. Încearcă mai târziu."));
                } else {
                    result.setValue(Result.error("Eroare de rețea: " + t.getMessage()));
                }
            }
        });
        
        return result;
    }
    
    public void logout() {
        tokenStore.clearAll();
    }
    
    public boolean isLoggedIn() {
        return tokenStore.hasToken();
    }
    
    public String getUserRole() {
        return tokenStore.getUserRole();
    }
    
    public boolean isConnected() {
        return connectivityService.isConnected();
    }
    
    public boolean isBackendAvailable() {
        return connectivityService.isBackendAvailable();
    }
    
    private void registerFcmToken() {
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                    return;
                }

                // Get new FCM registration token
                String token = task.getResult();
                Log.d(TAG, "FCM Token: " + token);
                
                // Save locally first
                tokenStore.saveFcmToken(token);
                
                // Send token to backend
                FcmTokenRequest request = new FcmTokenRequest(token);
                notificationApi.registerFcmToken(request).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Log.d(TAG, "FCM token registered successfully");
                        } else {
                            Log.e(TAG, "Failed to register FCM token: " + response.message());
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e(TAG, "Error registering FCM token", t);
                    }
                });
            });
    }
    
    /**
     * Simple Result wrapper for API responses
     */
    public static class Result<T> {
        private final T data;
        private final String error;
        private final boolean isSuccess;
        
        private Result(T data, String error, boolean isSuccess) {
            this.data = data;
            this.error = error;
            this.isSuccess = isSuccess;
        }
        
        public static <T> Result<T> success(T data) {
            return new Result<>(data, null, true);
        }
        
        public static <T> Result<T> error(String error) {
            return new Result<>(null, error, false);
        }
        
        public T getData() { return data; }
        public String getError() { return error; }
        public boolean isSuccess() { return isSuccess; }
        public T getOrNull() { return data; }
        public String exceptionOrNull() { return error; }
    }
}
