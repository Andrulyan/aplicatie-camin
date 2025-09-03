package com.proiect.camin.network;

import com.proiect.camin.model.dto.ContractDto;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface StudentApi {
    
    @GET("api/v1/students/{id}/contracts")
    Call<List<ContractDto>> getContracts(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/payments")
    Call<List<PaymentDto>> getPayments(@Path("id") Long studentId, @Query("status") String status);
    
    @GET("api/v1/students/{id}/payments")
    Call<List<PaymentDto>> getPayments(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/current-room")
    Call<RoomAssignmentDetailsDto> getCurrentRoom(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/contracts/export")
    Call<ResponseBody> exportContracts(@Path("id") Long studentId, @Query("format") String format);
    
    @GET("api/v1/students/{id}/payments/export")
    Call<ResponseBody> exportPayments(@Path("id") Long studentId, @Query("format") String format);
}
