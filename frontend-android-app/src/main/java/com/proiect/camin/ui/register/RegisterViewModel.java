package com.proiect.camin.ui.register;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.data.AuthRepository;
import com.proiect.camin.services.ConnectivityService;

public class RegisterViewModel extends AndroidViewModel {
    private final AuthRepository repo;
    private final ConnectivityService connectivityService;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> registrationSuccess = new MutableLiveData<>(false);
    
    public RegisterViewModel(Application application) {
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
    
    public LiveData<Boolean> registrationSuccess() { 
        return registrationSuccess; 
    }
    
    public void register(String firstName, String lastName, String email, String password, String gender) {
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
        
        repo.register(firstName, lastName, email, password, gender).observeForever(result -> {
            loading.setValue(false);
            if (result.isSuccess()) {
                registrationSuccess.setValue(true);
            } else {
                error.setValue(result.exceptionOrNull() != null ? 
                    result.exceptionOrNull() : "Eroare la crearea contului");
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
