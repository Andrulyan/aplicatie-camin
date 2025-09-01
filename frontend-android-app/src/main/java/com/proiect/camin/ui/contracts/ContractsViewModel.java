package com.proiect.camin.ui.contracts;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.ContractDto;
import com.proiect.camin.network.ApiClient;
import com.proiect.camin.network.StudentApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContractsViewModel extends AndroidViewModel {
    
    private final StudentApi studentApi;
    private final TokenStore tokenStore;
    
    private final MutableLiveData<List<ContractDto>> contracts = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> downloadUrl = new MutableLiveData<>();
    private final MutableLiveData<Boolean> exportSuccess = new MutableLiveData<>();
    
    public ContractsViewModel(@NonNull Application application) {
        super(application);
        this.studentApi = ApiClient.getStudentApi();
        this.tokenStore = TokenStore.getInstance(application);
    }
    
    public LiveData<List<ContractDto>> getContracts() {
        return contracts;
    }
    
    public LiveData<Boolean> getLoading() {
        return loading;
    }
    
    public LiveData<String> getError() {
        return error;
    }
    
    public LiveData<String> getDownloadUrl() {
        return downloadUrl;
    }
    
    public LiveData<Boolean> getExportSuccess() {
        return exportSuccess;
    }
    
    public void loadContracts() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue("Nu ești autentificat");
            return;
        }
        
        loading.setValue(true);
        studentApi.getContracts(studentId).enqueue(new Callback<List<ContractDto>>() {
            @Override
            public void onResponse(Call<List<ContractDto>> call, Response<List<ContractDto>> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    contracts.setValue(response.body());
                } else {
                    error.setValue("Eroare la încărcarea contractelor: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<ContractDto>> call, Throwable t) {
                loading.setValue(false);
                error.setValue("Eroare de rețea: " + t.getMessage());
            }
        });
    }
    
    public void exportContracts(String format) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue("Nu ești autentificat");
            return;
        }
        
        loading.setValue(true);
        
        // In a real implementation, you would handle file downloads differently
        // For now, we'll simulate the export by generating a download URL
        String baseUrl = ApiClient.getBaseUrl();
        String exportUrl = baseUrl + "/api/v1/students/" + studentId + "/contracts/export?format=" + format;
        
        // Simulate successful export
        loading.setValue(false);
        downloadUrl.setValue(exportUrl);
        exportSuccess.setValue(true);
    }
}
