package com.proiect.camin.network;

import com.proiect.camin.model.dto.UserProfileDto;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ProfileApi {
    @GET("/api/v1/auth/me")
    Call<UserProfileDto> getUserProfile();
}
