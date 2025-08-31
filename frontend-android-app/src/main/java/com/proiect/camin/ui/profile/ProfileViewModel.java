package com.proiect.camin.ui.profile;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.proiect.camin.data.AuthRepository;
import com.proiect.camin.model.dto.UserDto;
import com.proiect.camin.network.AuthApi;
import com.proiect.camin.network.RetrofitProvider;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;

public class ProfileViewModel extends AndroidViewModel {
    private static final String TAG = "ProfileViewModel";
    private final AuthApi authApi;
    private final MutableLiveData<AuthRepository.Result<UserDto>> userProfile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public ProfileViewModel(Application application) {
        super(application);
        this.authApi = RetrofitProvider.get(application).create(AuthApi.class);
        isLoading.setValue(false);
    }

    public LiveData<AuthRepository.Result<UserDto>> getUserProfile() {
        return userProfile;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadUserProfile() {
        isLoading.setValue(true);
        Log.d(TAG, "Loading user profile from /me endpoint");
        
        authApi.me().enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                isLoading.setValue(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "User profile loaded successfully");
                    userProfile.setValue(AuthRepository.Result.success(response.body()));
                } else {
                    String error = "Eroare la încărcarea profilului: " + response.message();
                    Log.e(TAG, error);
                    userProfile.setValue(AuthRepository.Result.error(error));
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                isLoading.setValue(false);
                String error = "Eroare de rețea: " + t.getMessage();
                Log.e(TAG, "Failed to load user profile", t);
                userProfile.setValue(AuthRepository.Result.error(error));
            }
        });
    }
}