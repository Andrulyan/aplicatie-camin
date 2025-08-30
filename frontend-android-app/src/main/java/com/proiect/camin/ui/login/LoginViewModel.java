package com.proiect.camin.ui.login;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.data.AuthRepository;
import com.proiect.camin.model.dto.LoginRes;
import com.proiect.camin.model.dto.UserDto;
import com.proiect.camin.services.ConnectivityService;

public class LoginViewModel extends AndroidViewModel {
    private static final String TAG = "LoginViewModel";
    private final AuthRepository repo;
    private final ConnectivityService connectivityService;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<UserDto> user = new MutableLiveData<>(null);
    
    public LoginViewModel(Application application) {
        super(application);
        this.repo = new AuthRepository(application);
        this.connectivityService = new ConnectivityService(application);
    }
    
    public LiveData<Boolean> loading() { 
        return loading; 
    }
    
    public LiveData<String> error() { 
        return error; 
    }
    
    public LiveData<UserDto> user() { 
        return user; 
    }
    
    public void login(String email, String password) {
        Log.d(TAG, "Login requested for email: " + email);
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            error.setValue("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            error.setValue("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        loading.setValue(true);
        error.setValue(null);
        
        // Use observeForever since we're in a ViewModel and don't have a LifecycleOwner
        repo.login(email, password).observeForever(result -> {
            Log.d(TAG, "Login result received. Success: " + result.isSuccess());
            loading.setValue(false);
            
            if (result.isSuccess()) {
                LoginRes loginRes = result.getOrNull();
                Log.d(TAG, "LoginRes: " + (loginRes != null ? "present" : "null"));
                
                if (loginRes != null) {
                    // Login successful - we need to fetch user data separately
                    // For now, we'll just indicate success
                    Log.d(TAG, "Login successful - access token received");
                    // TODO: Fetch user data using /api/v1/auth/me endpoint
                    // For now, create a minimal user object
                    UserDto userDto = new UserDto();
                    userDto.setEmail(email); // We have the email from login
                    user.setValue(userDto);
                } else {
                    Log.e(TAG, "Invalid response from server - missing login data");
                    error.setValue("Răspuns invalid de la server");
                }
            } else {
                String errorMsg = result.exceptionOrNull() != null ? 
                    result.exceptionOrNull() : "Eroare de autentificare";
                Log.e(TAG, "Login failed: " + errorMsg);
                error.setValue(errorMsg);
            }
        });
    }
    
    public void clearError() {
        error.setValue(null);
    }
    
    public boolean isConnected() {
        return connectivityService.isConnected();
    }
    
    public boolean isBackendAvailable() {
        return connectivityService.isBackendAvailable();
    }
}
