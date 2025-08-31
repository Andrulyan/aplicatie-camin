package com.proiect.camin.network;

import com.proiect.camin.model.dto.ChangePasswordReq;
import com.proiect.camin.model.dto.LoginReq;
import com.proiect.camin.model.dto.LoginRes;
import com.proiect.camin.model.dto.RegisterReq;
import com.proiect.camin.model.dto.TokenRes;
import com.proiect.camin.model.dto.UserDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface AuthApi {
    @POST("/api/v1/auth/login")
    Call<LoginRes> login(@Body LoginReq body);
    
    @POST("/api/v1/auth/register")
    Call<UserDto> register(@Body RegisterReq body);
    
    @GET("/api/v1/auth/me")
    Call<UserDto> me();
    
    @POST("/api/v1/auth/refresh")
    Call<TokenRes> refresh();
    
    @PUT("/api/v1/auth/change-password")
    Call<Void> changePassword(@Body ChangePasswordReq body);
}
