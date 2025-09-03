package com.proiect.camin.services;

import com.proiect.camin.model.Room;
import com.proiect.camin.model.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import okhttp3.ResponseBody;

public interface ApiService {
    
    // ===== ROOMS ENDPOINTS =====
    
    @GET("api/v1/rooms")
    Call<List<Room>> getAllRooms();
    
    @GET("api/v1/rooms/{id}")
    Call<Room> getRoomById(@Path("id") Long id);
    
    @GET("api/v1/rooms/available")
    Call<List<Room>> getAvailableRooms();
    
    @GET("api/v1/rooms/building/{building}")
    Call<List<Room>> getRoomsByBuilding(@Path("building") String building);
    
    @GET("api/v1/rooms/floor/{floor}")
    Call<List<Room>> getRoomsByFloor(@Path("floor") Integer floor);
    
    @GET("api/v1/rooms/capacity/{minCapacity}")
    Call<List<Room>> getRoomsByCapacity(@Path("minCapacity") Integer minCapacity);
    
    @GET("api/v1/rooms/search")
    Call<List<Room>> searchRooms(
        @Query("minPrice") Double minPrice,
        @Query("maxPrice") Double maxPrice,
        @Query("roomType") String roomType
    );
    
    @POST("api/v1/rooms")
    Call<Room> createRoom(@Body Room room);
    
    // ===== AUTH ENDPOINTS =====
    
    @POST("api/v1/auth/register")
    Call<Map<String, Object>> registerUser(@Body User user);
    
    @POST("api/v1/auth/login")
    Call<Map<String, Object>> loginUser(@Body Map<String, String> credentials);
    
    @POST("api/v1/auth/forgot-password")
    Call<Map<String, Object>> forgotPassword(@Body Map<String, String> request);
    
    @GET("api/v1/auth/test")
    Call<String> testAuthEndpoint();
    
    // ===== TEST ENDPOINTS =====
    
    @GET("api/test")
    Call<ResponseBody> testBackend();
    
    @GET("api/test/health")
    Call<Map<String, Object>> getHealthStatus();
}
