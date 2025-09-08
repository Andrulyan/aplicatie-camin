package com.proiect.camin.ui.myroom;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.network.RetrofitProvider;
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
        this.studentApi = RetrofitProvider.getStudentApi(application); // Use authenticated API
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
    
    /**
     * Checks if student has an active room assignment
     * @return true if student is allocated to a room, false otherwise
     */
    public boolean isStudentAllocated() {
        RoomAssignmentDetailsDto currentRoom = roomDetails.getValue();
        return currentRoom != null && currentRoom.getRoomNumber() != null && !currentRoom.getRoomNumber().isEmpty();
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
                    roomDetails.setValue(null); // Explicitly set to null to trigger observer
                } else {
                    error.setValue("Eroare la încărcarea informațiilor camerei: " + response.code());
                    roomDetails.setValue(null); // Explicitly set to null to trigger observer
                }
            }
            
            @Override
            public void onFailure(Call<RoomAssignmentDetailsDto> call, Throwable t) {
                loading.setValue(false);
                error.setValue("Eroare de rețea: " + t.getMessage());
                roomDetails.setValue(null); // Explicitly set to null to trigger observer
            }
        });
    }
}
