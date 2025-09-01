package com.proiect.camin.ui.myroom;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.network.ApiClient;
import com.proiect.camin.network.StudentApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRoomViewModel extends AndroidViewModel {
    
    private final StudentApi studentApi;
    private final TokenStore tokenStore;
    
    private final MutableLiveData<RoomAssignmentDetailsDto> roomDetails = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    
    public MyRoomViewModel(@NonNull Application application) {
        super(application);
        this.studentApi = ApiClient.getStudentApi();
        this.tokenStore = TokenStore.getInstance(application);
    }
    
    public LiveData<RoomAssignmentDetailsDto> getRoomDetails() {
        return roomDetails;
    }
    
    public LiveData<Boolean> getLoading() {
        return loading;
    }
    
    public LiveData<String> getError() {
        return error;
    }
    
    public void loadCurrentRoom() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            error.setValue("Nu ești autentificat");
            return;
        }
        
        loading.setValue(true);
        studentApi.getCurrentRoom(studentId).enqueue(new Callback<RoomAssignmentDetailsDto>() {
            @Override
            public void onResponse(Call<RoomAssignmentDetailsDto> call, Response<RoomAssignmentDetailsDto> response) {
                loading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    roomDetails.setValue(response.body());
                } else if (response.code() == 404) {
                    error.setValue("No active room assignment found for student");
                } else {
                    error.setValue("Eroare la încărcarea informațiilor camerei: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<RoomAssignmentDetailsDto> call, Throwable t) {
                loading.setValue(false);
                error.setValue("Eroare de rețea: " + t.getMessage());
            }
        });
    }
}
