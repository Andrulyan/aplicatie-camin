package com.proiect.camin.ui.changepassword;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.data.AuthRepository;
import com.proiect.camin.model.dto.ChangePasswordReq;
import com.proiect.camin.network.AuthApi;
import com.proiect.camin.network.RetrofitProvider;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;

public class ChangePasswordViewModel extends AndroidViewModel {
    private static final String TAG = "ChangePasswordViewModel";
    private final AuthApi authApi;
    private final MutableLiveData<AuthRepository.Result<Void>> changePasswordResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public ChangePasswordViewModel(Application application) {
        super(application);
        this.authApi = RetrofitProvider.get(application).create(AuthApi.class);
        isLoading.setValue(false);
    }

    public LiveData<AuthRepository.Result<Void>> getChangePasswordResult() {
        return changePasswordResult;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void changePassword(String oldPassword, String newPassword) {
        isLoading.setValue(true);
        Log.d(TAG, "Attempting to change password");
        
        ChangePasswordReq request = new ChangePasswordReq(oldPassword, newPassword);
        
        authApi.changePassword(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                isLoading.setValue(false);
                
                if (response.isSuccessful()) {
                    Log.d(TAG, "Password changed successfully");
                    changePasswordResult.setValue(AuthRepository.Result.success(null));
                } else {
                    String error = "Eroare la schimbarea parolei: " + response.message();
                    Log.e(TAG, error);
                    changePasswordResult.setValue(AuthRepository.Result.error(error));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                isLoading.setValue(false);
                String error = "Eroare de rețea: " + t.getMessage();
                Log.e(TAG, "Failed to change password", t);
                changePasswordResult.setValue(AuthRepository.Result.error(error));
            }
        });
    }
}
