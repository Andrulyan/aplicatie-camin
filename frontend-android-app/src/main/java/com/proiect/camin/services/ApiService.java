package com.proiect.camin.services;

import com.proiect.camin.models.Room;
import com.proiect.camin.models.User;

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
    
    @GET("api/rooms")
    Call<List<Room>> getAllRooms();
    
    @GET("api/rooms/{id}")
    Call<Room> getRoomById(@Path("id") Long id);
    
    @GET("api/rooms/available")
    Call<List<Room>> getAvailableRooms();
    
    @GET("api/rooms/building/{building}")
    Call<List<Room>> getRoomsByBuilding(@Path("building") String building);
    
    @GET("api/rooms/floor/{floor}")
    Call<List<Room>> getRoomsByFloor(@Path("floor") Integer floor);
    
    @GET("api/rooms/capacity/{minCapacity}")
    Call<List<Room>> getRoomsByCapacity(@Path("minCapacity") Integer minCapacity);
    
    @GET("api/rooms/search")
    Call<List<Room>> searchRooms(
        @Query("minPrice") Double minPrice,
        @Query("maxPrice") Double maxPrice,
        @Query("roomType") String roomType
    );
    
    @POST("api/rooms")
    Call<Room> createRoom(@Body Room room);
    
    // ===== AUTH ENDPOINTS =====
    
    @POST("api/auth/register")
    Call<Map<String, Object>> registerUser(@Body User user);
    
    @POST("api/auth/login")
    Call<Map<String, Object>> loginUser(@Body Map<String, String> credentials);
    
    @GET("api/auth/test")
    Call<String> testAuthEndpoint();
    
    // ===== TEST ENDPOINTS =====
    
    @GET("api/test")
    Call<ResponseBody> testBackend();
    
    @GET("api/test/health")
    Call<Map<String, Object>> getHealthStatus();
}
