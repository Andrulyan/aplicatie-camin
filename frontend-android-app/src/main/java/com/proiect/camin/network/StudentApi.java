package com.proiect.camin.network;

import com.proiect.camin.model.dto.ContractDto;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.model.dto.PreferenceProfileDto;
import com.proiect.camin.model.dto.HousingRequestDto;
import com.proiect.camin.model.dto.HousingRequestCreateDto;
import com.proiect.camin.model.dto.StudentDirectoryDto;
import com.proiect.camin.model.dto.StudentProfileDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface StudentApi {
    
    @GET("api/v1/students/{id}/contracts")
    Call<List<ContractDto>> getContracts(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/payments")
    Call<List<PaymentDto>> getPayments(@Path("id") Long studentId, @Query("status") String status);
    
    @GET("api/v1/students/{id}/current-room")
    Call<RoomAssignmentDetailsDto> getCurrentRoom(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/profile")
    Call<StudentProfileDto> getStudentProfile(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/contracts/export")
    Call<ResponseBody> exportContracts(@Path("id") Long studentId, @Query("format") String format);
    
    @GET("api/v1/students/{id}/payments/export")
    Call<ResponseBody> exportPayments(@Path("id") Long studentId, @Query("format") String format);
    
    @POST("api/v1/students/{id}/payments/{paymentId}/pay")
    Call<PaymentDto> payPayment(@Path("id") Long studentId, @Path("paymentId") Long paymentId, @Body java.util.Map<String, String> paymentData);

    // Preferences endpoints
    @GET("api/v1/students/{id}/preferences")
    Call<PreferenceProfileDto> getPreferences(@Path("id") Long studentId);
    
    @PUT("api/v1/students/{id}/preferences")
    Call<PreferenceProfileDto> updatePreferences(@Path("id") Long studentId, @Body PreferenceProfileDto preferences);
    
    // Housing requests endpoints
    @POST("api/v1/students/{id}/housing-requests")
    Call<HousingRequestDto> createHousingRequest(@Path("id") Long studentId, @Body HousingRequestCreateDto request);
    
    @GET("api/v1/students/{id}/housing-requests")
    Call<List<HousingRequestDto>> getHousingRequests(@Path("id") Long studentId);
    
    @PUT("api/v1/students/{id}/housing-requests/{requestId}")
    Call<HousingRequestDto> updateHousingRequest(@Path("id") Long studentId, @Path("requestId") Long requestId, @Body HousingRequestCreateDto request);
    
    @GET("api/v1/students/{id}/room-size-preference")
    Call<java.util.Map<String, Object>> getRoomSizePreference(@Path("id") Long studentId);
    
    // Student Directory endpoint
    @GET("api/v1/students/directory")
    Call<PageResponse<StudentDirectoryDto>> searchDirectory(
            @Query("query") String query,
            @Query("dorm") String dorm,
            @Query("year") Integer year,
            @Query("page") int page,
            @Query("size") int size
    );
}
