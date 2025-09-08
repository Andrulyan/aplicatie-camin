package com.proiect.camin.ui.contracts;

import android.app.Application;

import androidx.annotation.NonNull;

import com.proiect.camin.R;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.ContractDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.utils.Constants;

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
        this.studentApi = RetrofitProvider.getStudentApi(getApplication()); // Use authenticated API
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
            error.setValue(getApplication().getString(R.string.error_not_authenticated));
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
                    error.setValue(getApplication().getString(R.string.error_loading_contracts, response.code()));
                }
            }
            
            @Override
            public void onFailure(Call<List<ContractDto>> call, Throwable t) {
                loading.setValue(false);
                error.setValue(getApplication().getString(R.string.error_network, t.getMessage()));
            }
        });
    }
    
    public void exportContracts(String format) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue(getApplication().getString(R.string.error_not_authenticated));
            return;
        }
        
        loading.setValue(true);
        studentApi.exportContracts(studentId, format).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    // Generate download URL from the response
                    String baseUrl = Constants.getBaseUrl();
                    String exportUrl = baseUrl + "/api/v1/students/" + studentId + "/contracts/export?format=" + format;
                    downloadUrl.setValue(exportUrl);
                    exportSuccess.setValue(true);
                } else {
                    error.setValue(getApplication().getString(R.string.error_export_contracts, response.code()));
                }
            }
            
            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                loading.setValue(false);
                error.setValue(getApplication().getString(R.string.error_network_export, t.getMessage()));
            }
        });
    }
}
