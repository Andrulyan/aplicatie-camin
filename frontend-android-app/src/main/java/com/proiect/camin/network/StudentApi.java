package com.proiect.camin.network;

import com.proiect.camin.model.dto.ContractDto;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface StudentApi {
    
    @GET("api/v1/students/{id}/contracts")
    Call<List<ContractDto>> getContracts(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/payments")
    Call<List<PaymentDto>> getPayments(@Path("id") Long studentId);
    
    @GET("api/v1/students/{id}/current-room")
    Call<RoomAssignmentDetailsDto> getCurrentRoom(@Path("id") Long studentId);
}
