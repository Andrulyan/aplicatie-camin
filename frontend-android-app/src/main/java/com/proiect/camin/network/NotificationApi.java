package com.proiect.camin.network;

import com.proiect.camin.model.dto.FcmTokenRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface NotificationApi {
    @POST("/api/v1/notifications/register-token")
    Call<Void> registerFcmToken(@Body FcmTokenRequest body);
}
