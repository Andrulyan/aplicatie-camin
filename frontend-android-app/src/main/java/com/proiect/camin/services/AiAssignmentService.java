package com.proiect.camin.services;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.model.dto.AiBatchDto;
import com.proiect.camin.model.dto.AiBatchCreateDto;
import com.proiect.camin.model.dto.ProposalDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.AiApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.services.ConnectivityService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

public class AiAssignmentService {
    private static final String TAG = "AiAssignmentService";
    private final AiApi aiApi;
    private final ConnectivityService connectivityService;
    
    public AiAssignmentService(Context context) {
        this.aiApi = RetrofitProvider.get(context).create(AiApi.class);
        this.connectivityService = new ConnectivityService(context);
    }
    
    public void createBatch(AiBatchCreateDto batchCreate, AiCallback<AiBatchDto> callback) {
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
        
        aiApi.createBatch(batchCreate).enqueue(new Callback<AiBatchDto>() {
            @Override
            public void onResponse(Call<AiBatchDto> call, Response<AiBatchDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create AI batch: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<AiBatchDto> call, Throwable t) {
                Log.e(TAG, "Error creating AI batch", t);
                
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
    
    public void getBatches(AiCallback<List<AiBatchDto>> callback) {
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
        
        aiApi.getBatches(0, 20).enqueue(new Callback<PageResponse<AiBatchDto>>() {
            @Override
            public void onResponse(Call<PageResponse<AiBatchDto>> call, Response<PageResponse<AiBatchDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getContent());
                } else {
                    callback.onError("Failed to get AI batches: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<AiBatchDto>> call, Throwable t) {
                Log.e(TAG, "Error getting AI batches", t);
                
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
    
    public void getBatchProposals(Long batchId, AiCallback<List<ProposalDto>> callback) {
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
        
        aiApi.getBatchProposals(batchId).enqueue(new Callback<List<ProposalDto>>() {
            @Override
            public void onResponse(Call<List<ProposalDto>> call, Response<List<ProposalDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get batch proposals: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<List<ProposalDto>> call, Throwable t) {
                Log.e(TAG, "Error getting batch proposals", t);
                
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
    
    public void commitBatch(Long batchId, AiCallback<Void> callback) {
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
        
        aiApi.commitBatch(batchId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Failed to commit batch: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Error committing batch", t);
                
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
    
    public interface AiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
