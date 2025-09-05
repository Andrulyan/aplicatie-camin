package com.proiect.camin.network;

import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.model.dto.ImportSummaryDto;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventCreateDto;
import com.proiect.camin.model.dto.RoomSearchResultDto;
import com.proiect.camin.model.dto.RoomOccupantDto;
import com.proiect.camin.model.dto.HousingDeadlineDto;
import com.proiect.camin.model.dto.AutonameRequest;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;
import java.util.Map;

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
    
    // CSV Import Endpoints
    @Multipart
    @POST("api/v1/admin/import/users")
    Call<ImportSummaryDto> importUsers(@Part MultipartBody.Part file);
    
    @Multipart
    @POST("api/v1/admin/import/preferences")
    Call<ImportSummaryDto> importPreferences(@Part MultipartBody.Part file);
    
    @Multipart
    @POST("api/v1/admin/import/requests")
    Call<ImportSummaryDto> importRequests(@Part MultipartBody.Part file);
    
    @Multipart
    @POST("api/v1/admin/import/pricing")
    Call<ImportSummaryDto> importPricing(@Part MultipartBody.Part file);
    
    @Multipart
    @POST("api/v1/admin/import/rooms")
    Call<ImportSummaryDto> importRooms(@Part MultipartBody.Part file);
    
    // Events Management
    @POST("api/v1/admin/events")
    Call<EventDto> createEvent(@Body EventCreateDto event);
    
    // Room Search Endpoints
    @GET("api/v1/admin/rooms/search/by-student")
    Call<List<RoomSearchResultDto>> searchRoomsByStudent(@Query("nameOrEmail") String nameOrEmail);
    
    @GET("api/v1/admin/rooms/search/by-room")
    Call<List<RoomSearchResultDto>> searchRoomsByRoom(@Query("roomIdOrName") String roomIdOrName);
    
    // Room Filter Endpoints
    @GET("api/v1/admin/rooms/filter/occupied")
    Call<List<Room>> getOccupiedRooms();
    
    @GET("api/v1/admin/rooms/filter/partial")
    Call<List<Room>> getPartialRooms();
    
    @GET("api/v1/admin/rooms/filter/vacant")
    Call<List<Room>> getVacantRooms();
    
    // Room Occupants Endpoint
    @GET("api/v1/admin/rooms/{roomId}/occupants")
    Call<List<RoomOccupantDto>> getRoomOccupants(@Path("roomId") Long roomId);
    
    // Housing deadline endpoints
    @GET("api/v1/admin/housing-deadline")
    Call<HousingDeadlineDto> getHousingDeadline();
    
    @PUT("api/v1/admin/housing-deadline")
    Call<HousingDeadlineDto> setHousingDeadline(@Body HousingDeadlineDto deadline);
    
    // Room Autonaming endpoints
    @GET("api/v1/admin/rooms/autonaming/stats")
    Call<Map<String, Object>> getRoomNamingStats();
    
    @GET("api/v1/admin/rooms/autonaming/preview")
    Call<Map<String, Object>> previewRoomAutoNaming(@Query("limit") Integer limit);
    
    @POST("api/v1/admin/rooms/autonaming/apply")
    Call<Map<String, Object>> applyRoomAutoNaming(@Body AutonameRequest request);
}
