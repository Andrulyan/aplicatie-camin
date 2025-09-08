package com.proiect.camin.ui.payments;

import android.app.Application;

import androidx.annotation.NonNull;

import com.proiect.camin.R;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.utils.Constants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentsViewModel extends AndroidViewModel {
    
    private final StudentApi studentApi;
    private final TokenStore tokenStore;
    
    private final MutableLiveData<List<PaymentDto>> payments = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> downloadUrl = new MutableLiveData<>();
    private final MutableLiveData<Boolean> exportSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> selectedStatus = new MutableLiveData<>();
    
    public PaymentsViewModel(@NonNull Application application) {
        super(application);
        this.studentApi = RetrofitProvider.getStudentApi(getApplication()); // Use authenticated API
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
        loadPayments(selectedStatus.getValue());
    }
    
    private void loadPayments(String status) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue(getApplication().getString(R.string.error_not_authenticated));
            return;
        }
        
        loading.setValue(true);
        Call<List<PaymentDto>> call = studentApi.getPayments(studentId, status);
                
        call.enqueue(new Callback<List<PaymentDto>>() {
            @Override
            public void onResponse(Call<List<PaymentDto>> call, Response<List<PaymentDto>> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    payments.setValue(response.body());
                } else {
                    error.setValue(getApplication().getString(R.string.error_loading_payments, response.code()));
                }
            }
            
            @Override
            public void onFailure(Call<List<PaymentDto>> call, Throwable t) {
                loading.setValue(false);
                error.setValue(getApplication().getString(R.string.error_network, t.getMessage()));
            }
        });
    }
    
    public void filterByStatus(String status) {
        selectedStatus.setValue(status);
        loadPayments(status);
    }
    
    public void exportPayments(String format) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue(getApplication().getString(R.string.error_not_authenticated));
            return;
        }
        
        loading.setValue(true);
        studentApi.exportPayments(studentId, format).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    // Generate download URL from the response
                    String baseUrl = Constants.getBaseUrl();
                    String exportUrl = baseUrl + "/api/v1/students/" + studentId + "/payments/export?format=" + format;
                    downloadUrl.setValue(exportUrl);
                    exportSuccess.setValue(true);
                } else {
                    error.setValue(getApplication().getString(R.string.error_export_payments, response.code()));
                }
            }
            
            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                loading.setValue(false);
                error.setValue(getApplication().getString(R.string.error_network_export, t.getMessage()));
            }
        });
    }
    
    public void payPayment(Long paymentId) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue(getApplication().getString(R.string.error_not_authenticated));
            return;
        }
        
        loading.setValue(true);
        
        // Create payment data with method
        Map<String, String> paymentData = new HashMap<>();
        paymentData.put("method", "Simulare Plata Online");
        
        studentApi.payPayment(studentId, paymentId, paymentData).enqueue(new Callback<PaymentDto>() {
            @Override
            public void onResponse(Call<PaymentDto> call, Response<PaymentDto> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    // Reload payments to refresh the list with updated payment
                    loadPayments();
                    // You could also show a success message here
                } else {
                    error.setValue(getApplication().getString(R.string.error_payment_failed, response.code()));
                }
            }
            
            @Override
            public void onFailure(Call<PaymentDto> call, Throwable t) {
                loading.setValue(false);
                error.setValue(getApplication().getString(R.string.error_network_payment, t.getMessage()));
            }
        });
    }
}
