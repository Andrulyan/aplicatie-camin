package com.proiect.camin.services;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventCreateDto;
import com.proiect.camin.network.AdminApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.services.ConnectivityService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventService {
    private static final String TAG = "EventService";
    private final AdminApi adminApi;
    private final ConnectivityService connectivityService;
    
    public EventService(Context context) {
        this.adminApi = RetrofitProvider.getAdminApi(context);
        this.connectivityService = new ConnectivityService(context);
    }
    
    public void createEvent(EventCreateDto eventCreate, EventCallback<EventDto> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.createEvent(eventCreate).enqueue(new Callback<EventDto>() {
            @Override
            public void onResponse(Call<EventDto> call, Response<EventDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create event: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<EventDto> call, Throwable t) {
                Log.e(TAG, "Error creating event", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public interface EventCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
