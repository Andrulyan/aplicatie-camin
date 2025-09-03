package com.proiect.camin.network;

import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.AdminDashboardDto;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface AdminApi {
    
    // Student Management - using existing endpoint with pagination
    @GET("api/v1/admin/users/students")
    Call<PageResponse<Student>> getStudents(@Query("page") int page, @Query("size") int size);
    
    @POST("api/v1/admin/users")
    Call<Student> createStudent(@Body Student student);
    
    @PUT("api/v1/admin/users/{id}")
    Call<Student> updateStudent(@Path("id") Long id, @Body Student student);
    
    @DELETE("api/v1/admin/users/{id}")
    Call<Void> deleteStudent(@Path("id") Long id);
    
    // Room Management - using existing endpoints with pagination
    @GET("api/v1/admin/rooms")
    Call<PageResponse<Room>> getRooms(@Query("page") int page, @Query("size") int size);
    
    @POST("api/v1/admin/rooms")
    Call<Room> createRoom(@Body Room room);
    
    @PUT("api/v1/admin/rooms/{id}")
    Call<Room> updateRoom(@Path("id") Long id, @Body Room room);
    
    @DELETE("api/v1/admin/rooms/{id}")
    Call<Void> deleteRoom(@Path("id") Long id);
    
    // Dorm Management - using existing endpoints with pagination
    @GET("api/v1/admin/dorms")
    Call<PageResponse<Dorm>> getDorms(@Query("page") int page, @Query("size") int size);
    
    @POST("api/v1/admin/dorms")
    Call<Dorm> createDorm(@Body Dorm dorm);
    
    @PUT("api/v1/admin/dorms/{id}")
    Call<Dorm> updateDorm(@Path("id") Long id, @Body Dorm dorm);
    
    @DELETE("api/v1/admin/dorms/{id}")
    Call<Void> deleteDorm(@Path("id") Long id);
    
    // Admin Dashboard
    @GET("api/v1/admin/dashboard")
    Call<AdminDashboardDto> getDashboard();
}
