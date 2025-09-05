package com.proiect.camin.ui.admin;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.services.AdminService;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardViewModel extends AndroidViewModel {
    private static final String TAG = "AdminDashboardViewModel";
    
    private final AdminService adminService;
    private final MutableLiveData<AdminDashboardDto> dashboardData;
    private final MutableLiveData<Boolean> isLoading;
    private final MutableLiveData<String> errorMessage;
    
    // Individual fragment data
    private final MutableLiveData<List<AdminDashboardDto.LatestRequestItem>> latestRequests;
    private final MutableLiveData<List<AdminDashboardDto.LatestTicketItem>> latestTickets;
    private final MutableLiveData<List<AdminDashboardDto.LatestPaymentItem>> latestPayments;
    private final MutableLiveData<List<AdminDashboardDto.LatestEventItem>> latestEvents;
    
    public AdminDashboardViewModel(@NonNull Application application) {
        super(application);
        adminService = new AdminService(application);
        dashboardData = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
        errorMessage = new MutableLiveData<>();
        
        latestRequests = new MutableLiveData<>(new ArrayList<>());
        latestTickets = new MutableLiveData<>(new ArrayList<>());
        latestPayments = new MutableLiveData<>(new ArrayList<>());
        latestEvents = new MutableLiveData<>(new ArrayList<>());
    }
    
    // Public getters for LiveData
    public LiveData<AdminDashboardDto> getDashboardData() { return dashboardData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    
    public LiveData<List<AdminDashboardDto.LatestRequestItem>> getLatestRequests() { return latestRequests; }
    public LiveData<List<AdminDashboardDto.LatestTicketItem>> getLatestTickets() { return latestTickets; }
    public LiveData<List<AdminDashboardDto.LatestPaymentItem>> getLatestPayments() { return latestPayments; }
    public LiveData<List<AdminDashboardDto.LatestEventItem>> getLatestEvents() { return latestEvents; }
    
    public void loadDashboardData() {
        if (Boolean.TRUE.equals(isLoading.getValue())) {
            return; // Already loading
        }
        
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        adminService.getDashboard(new AdminService.AdminCallback<AdminDashboardDto>() {
            @Override
            public void onSuccess(AdminDashboardDto dashboard) {
                dashboardData.postValue(dashboard);
                isLoading.postValue(false);
                
                // Update individual fragment data
                if (dashboard != null && dashboard.getLatest() != null) {
                    AdminDashboardDto.LatestItems latest = dashboard.getLatest();
                    
                    latestRequests.postValue(latest.getRequests() != null ? 
                        latest.getRequests() : new ArrayList<>());
                    latestTickets.postValue(latest.getTickets() != null ? 
                        latest.getTickets() : new ArrayList<>());
                    latestPayments.postValue(latest.getOverduePayments() != null ? 
                        latest.getOverduePayments() : new ArrayList<>());
                    latestEvents.postValue(latest.getUpcomingEvents() != null ? 
                        latest.getUpcomingEvents() : new ArrayList<>());
                } else {
                    // Set empty lists if data is null
                    latestRequests.postValue(new ArrayList<>());
                    latestTickets.postValue(new ArrayList<>());
                    latestPayments.postValue(new ArrayList<>());
                    latestEvents.postValue(new ArrayList<>());
                }
            }
            
            @Override
            public void onError(String error) {
                errorMessage.postValue(error);
                isLoading.postValue(false);
                
                // Set empty lists on error
                latestRequests.postValue(new ArrayList<>());
                latestTickets.postValue(new ArrayList<>());
                latestPayments.postValue(new ArrayList<>());
                latestEvents.postValue(new ArrayList<>());
            }
        });
    }
    
    public void refresh() {
        loadDashboardData();
    }
    
    public void clearError() {
        errorMessage.setValue(null);
    }
}
