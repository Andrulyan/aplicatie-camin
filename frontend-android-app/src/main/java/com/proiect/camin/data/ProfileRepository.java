package com.proiect.camin.data;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.model.dto.UserProfileDto;
import com.proiect.camin.network.ProfileApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.services.ConnectivityService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileRepository {
    private static final String TAG = "ProfileRepository";
    private final ProfileApi profileApi;
    private final ConnectivityService connectivityService;
    
    public ProfileRepository(Context context) {
        this.profileApi = RetrofitProvider.get(context).create(ProfileApi.class);
        this.connectivityService = new ConnectivityService(context);
    }
    
    public LiveData<Result<UserProfileDto>> getUserProfile() {
        MutableLiveData<Result<UserProfileDto>> result = new MutableLiveData<>();
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            result.setValue(Result.error("Nu ai conexiune la internet. Se încarcă profilul din cache local."));
            // TODO: Load from local cache
            return result;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            result.setValue(Result.error("Backend-ul nu este disponibil momentan. Se încarcă profilul din cache local."));
            // TODO: Load from local cache
            return result;
        }
        
        Log.d(TAG, "Fetching user profile from /me endpoint");
        
        profileApi.getUserProfile().enqueue(new Callback<UserProfileDto>() {
            @Override
            public void onResponse(Call<UserProfileDto> call, Response<UserProfileDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileDto userProfile = response.body();
                    Log.d(TAG, "Profile fetched successfully: " + userProfile.getFullName());
                    result.setValue(Result.success(userProfile));
                } else {
                    String errorMsg = "Failed to fetch profile: " + response.message() + " (Code: " + response.code() + ")";
                    Log.e(TAG, errorMsg);
                    result.setValue(Result.error(errorMsg));
                }
            }
            
            @Override
            public void onFailure(Call<UserProfileDto> call, Throwable t) {
                Log.e(TAG, "Failed to fetch profile", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    result.setValue(Result.error("Nu ai conexiune la internet. Se încarcă profilul din cache local."));
                } else if (!connectivityService.isBackendAvailable()) {
                    result.setValue(Result.error("Backend-ul nu este disponibil momentan. Se încarcă profilul din cache local."));
                } else {
                    result.setValue(Result.error("Eroare de rețea: " + t.getMessage()));
                }
            }
        });
        
        return result;
    }
    
    public boolean isConnected() {
        return connectivityService.isConnected();
    }
    
    public boolean isBackendAvailable() {
        return connectivityService.isBackendAvailable();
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
