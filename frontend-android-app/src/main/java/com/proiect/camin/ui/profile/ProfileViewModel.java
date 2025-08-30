package com.proiect.camin.ui.profile;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.data.ProfileRepository;
import com.proiect.camin.model.dto.UserProfileDto;
import com.proiect.camin.services.ConnectivityService;

public class ProfileViewModel extends AndroidViewModel {
    private static final String TAG = "ProfileViewModel";
    private final ProfileRepository repo;
    private final ConnectivityService connectivityService;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<UserProfileDto> userProfile = new MutableLiveData<>(null);
    
    public ProfileViewModel(Application application) {
        super(application);
        this.repo = new ProfileRepository(application);
        this.connectivityService = new ConnectivityService(application);
    }
    
    public LiveData<Boolean> loading() { 
        return loading; 
    }
    
    public LiveData<String> error() { 
        return error; 
    }
    
    public LiveData<UserProfileDto> userProfile() { 
        return userProfile; 
    }
    
    public void loadUserProfile() {
        Log.d(TAG, "Loading user profile");
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            error.setValue("Nu ai conexiune la internet. Se încarcă profilul din cache local.");
            // TODO: Load from local cache
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            error.setValue("Backend-ul nu este disponibil momentan. Se încarcă profilul din cache local.");
            // TODO: Load from local cache
            return;
        }
        
        loading.setValue(true);
        error.setValue(null);
        
        repo.getUserProfile().observeForever(result -> {
            loading.setValue(false);
            
            if (result.isSuccess()) {
                UserProfileDto profile = result.getOrNull();
                if (profile != null) {
                    Log.d(TAG, "Profile loaded successfully: " + profile.getFullName());
                    userProfile.setValue(profile);
                } else {
                    error.setValue("Nu s-au putut prelua datele profilului");
                }
            } else {
                String errorMsg = result.exceptionOrNull() != null ? 
                    result.exceptionOrNull() : "Eroare la încărcarea profilului";
                Log.e(TAG, "Failed to load profile: " + errorMsg);
                error.setValue(errorMsg);
            }
        });
    }
    
    public boolean isConnected() {
        return connectivityService.isConnected();
    }
    
    public boolean isBackendAvailable() {
        return connectivityService.isBackendAvailable();
    }
}
