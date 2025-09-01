package com.proiect.camin.ui.payments;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.network.ApiClient;
import com.proiect.camin.network.StudentApi;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentsViewModel extends AndroidViewModel {
    
    private final StudentApi studentApi;
    private final TokenStore tokenStore;
    
    private final MutableLiveData<List<PaymentDto>> allPayments = new MutableLiveData<>();
    private final MutableLiveData<List<PaymentDto>> payments = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> downloadUrl = new MutableLiveData<>();
    private final MutableLiveData<Boolean> exportSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> selectedStatus = new MutableLiveData<>();
    
    public PaymentsViewModel(@NonNull Application application) {
        super(application);
        this.studentApi = ApiClient.getStudentApi();
        this.tokenStore = TokenStore.getInstance(application);
    }
    
    public LiveData<List<PaymentDto>> getPayments() {
        return payments;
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
    
    public LiveData<String> getSelectedStatus() {
        return selectedStatus;
    }
    
    public void loadPayments() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue("Nu ești autentificat");
            return;
        }
        
        loading.setValue(true);
        studentApi.getPayments(studentId).enqueue(new Callback<List<PaymentDto>>() {
            @Override
            public void onResponse(Call<List<PaymentDto>> call, Response<List<PaymentDto>> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    allPayments.setValue(response.body());
                    applyStatusFilter();
                } else {
                    error.setValue("Eroare la încărcarea plăților: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<PaymentDto>> call, Throwable t) {
                loading.setValue(false);
                error.setValue("Eroare de rețea: " + t.getMessage());
            }
        });
    }
    
    public void filterByStatus(String status) {
        selectedStatus.setValue(status);
        applyStatusFilter();
    }
    
    private void applyStatusFilter() {
        List<PaymentDto> allPaymentsList = allPayments.getValue();
        String statusFilter = selectedStatus.getValue();
        
        if (allPaymentsList == null) {
            return;
        }
        
        List<PaymentDto> filteredPayments;
        if (statusFilter == null) {
            filteredPayments = new ArrayList<>(allPaymentsList);
        } else {
            filteredPayments = allPaymentsList.stream()
                    .filter(payment -> statusFilter.equals(payment.getStatus()))
                    .collect(Collectors.toList());
        }
        
        payments.setValue(filteredPayments);
    }
    
    public void exportPayments(String format) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue("Nu ești autentificat");
            return;
        }
        
        loading.setValue(true);
        
        // In a real implementation, you would handle file downloads differently
        // For now, we'll simulate the export by generating a download URL
        String baseUrl = ApiClient.getBaseUrl();
        String exportUrl = baseUrl + "/api/v1/students/" + studentId + "/payments/export?format=" + format;
        
        // Simulate successful export
        loading.setValue(false);
        downloadUrl.setValue(exportUrl);
        exportSuccess.setValue(true);
    }
}
