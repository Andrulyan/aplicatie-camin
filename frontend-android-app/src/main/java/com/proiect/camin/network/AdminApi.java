package com.proiect.camin.network;

import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.model.dto.ImportSummaryDto;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventCreateDto;
import com.proiect.camin.model.dto.EventSuggestionDto;
import com.proiect.camin.model.dto.RoomSearchResultDto;
import com.proiect.camin.model.dto.RoomOccupantDto;
import com.proiect.camin.model.dto.HousingDeadlineDto;
import com.proiect.camin.model.dto.AutonameRequest;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.model.dto.TicketCommentDto;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.model.dto.HousingRequestDto;
import com.proiect.camin.model.dto.ForumThreadDto;
import com.proiect.camin.model.dto.ForumPostDto;
import com.proiect.camin.model.dto.AnnouncementDto;
import com.proiect.camin.model.dto.AnnouncementCreateDto;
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
    @GET("api/v1/admin/settings/housing-deadline")
    Call<HousingDeadlineDto> getHousingDeadline();
    
    @PUT("api/v1/admin/settings/housing-deadline")
    Call<HousingDeadlineDto> setHousingDeadline(@Body HousingDeadlineDto deadline);
    
    // Room Autonaming endpoints
    @GET("api/v1/admin/rooms/autonaming/stats")
    Call<Map<String, Object>> getRoomNamingStats();
    
    @GET("api/v1/admin/rooms/autonaming/preview")
    Call<Map<String, Object>> previewRoomAutoNaming(@Query("limit") Integer limit);
    
    @POST("api/v1/admin/rooms/autonaming/apply")
    Call<Map<String, Object>> applyRoomAutoNaming(@Body AutonameRequest request);
    
    // Ticket Management endpoints
    @GET("api/v1/admin/tickets/{id}")
    Call<TicketDto> getTicketDetails(@Path("id") Long ticketId);
    
    @PUT("api/v1/admin/tickets/{id}/status")
    Call<TicketDto> updateTicketStatus(@Path("id") Long ticketId, @Body com.proiect.camin.model.dto.TicketStatusUpdateDto statusUpdate);
    
    @GET("api/v1/admin/tickets/{id}/comments")
    Call<List<TicketCommentDto>> getTicketComments(@Path("id") Long ticketId);
    
    @POST("api/v1/admin/tickets/{id}/comments")
    Call<TicketCommentDto> addTicketComment(@Path("id") Long ticketId, @Body com.proiect.camin.model.dto.CreateCommentReq commentRequest);
    
    // Event Management endpoints
    @GET("api/v1/admin/events/{id}")
    Call<EventDto> getEventDetails(@Path("id") Long eventId);
    
        @PUT("api/v1/admin/events/{id}")
        Call<EventDto> updateEvent(@Path("id") Long eventId, @Body EventCreateDto eventCreateDto);

        @PUT("api/v1/admin/events/{id}/status")
        Call<EventDto> updateEventStatus(@Path("id") Long eventId, @Body Map<String, String> statusUpdate);

        // Payments Management endpoints
        @GET("api/v1/admin/payments/overdue")
        Call<List<PaymentDto>> getOverduePayments();

        @POST("api/v1/admin/payments/{id}/reminder")
        Call<Map<String, String>> sendPaymentReminder(@Path("id") Long paymentId);

        @PUT("api/v1/admin/payments/{id}/mark-paid")
        Call<PaymentDto> markPaymentAsPaid(@Path("id") Long paymentId, @Body Map<String, String> paymentDetails);

        @PUT("api/v1/admin/payments/{id}/extend-deadline")
        Call<PaymentDto> extendPaymentDeadline(@Path("id") Long paymentId, @Body Map<String, String> deadlineRequest);

        // Housing Requests Management endpoints
        @GET("api/v1/admin/housing-requests/pending")
        Call<PageResponse<HousingRequestDto>> getAllHousingRequests(
                @Query("page") int page,
                @Query("size") int size,
                @Query("chooseOwnRoommate") Boolean chooseOwnRoommate);
        
        @GET("api/v1/admin/housing-requests/pending")
        Call<PageResponse<HousingRequestDto>> getAllHousingRequests(
                @Query("page") int page,
                @Query("size") int size);

        @GET("api/v1/admin/housing-requests/for-ai")
        Call<List<HousingRequestDto>> getHousingRequestsForAI();

        @PUT("api/v1/admin/housing-requests/{id}/status")
        Call<HousingRequestDto> updateHousingRequestStatus(@Path("id") Long requestId, @Body Map<String, String> statusUpdate);

        // Forum Moderation endpoints
        @GET("api/v1/admin/forum/threads")
        Call<PageResponse<ForumThreadDto>> getAllForumThreads(
                @Query("page") int page,
                @Query("size") int size,
                @Query("categoryId") Long categoryId,
                @Query("authorEmail") String authorEmail);

        @GET("api/v1/admin/forum/posts")
        Call<PageResponse<ForumPostDto>> getAllForumPosts(
                @Query("page") int page,
                @Query("size") int size,
                @Query("threadId") Long threadId,
                @Query("authorEmail") String authorEmail);

        @DELETE("api/v1/admin/forum/threads/{id}")
        Call<Void> deleteForumThread(@Path("id") Long threadId);

        @DELETE("api/v1/admin/forum/posts/{id}")
        Call<Void> deleteForumPost(@Path("id") Long postId);

        @POST("api/v1/admin/forum/users/{userId}/ban")
        Call<Map<String, String>> banUser(@Path("userId") Long userId, @Body Map<String, Object> banRequest);

        @POST("api/v1/admin/forum/users/{userId}/unban")
        Call<Map<String, String>> unbanUser(@Path("userId") Long userId);

        // Event Management endpoints
        @GET("api/v1/admin/events")
        Call<PageResponse<EventDto>> getAllEvents(
                @Query("page") int page,
                @Query("size") int size);

        @DELETE("api/v1/admin/events/{id}")
        Call<Void> deleteEvent(@Path("id") Long eventId);

        @GET("api/v1/admin/events/suggestions")
        Call<PageResponse<EventSuggestionDto>> getEventSuggestions(
                @Query("page") int page,
                @Query("size") int size,
                @Query("status") String status);

        @POST("api/v1/admin/events/suggestions/{id}/process")
        Call<EventSuggestionDto> processEventSuggestion(
                @Path("id") Long suggestionId,
                @Body Map<String, String> approvalRequest);

        // Announcements Management endpoints
        @GET("api/v1/admin/announcements")
        Call<PageResponse<AnnouncementDto>> getAllAnnouncements(
                @Query("page") int page,
                @Query("size") int size);

        @POST("api/v1/admin/announcements")
        Call<AnnouncementDto> createAnnouncement(@Body AnnouncementCreateDto announcementCreateDto);

        @GET("api/v1/admin/announcements/{id}")
        Call<AnnouncementDto> getAnnouncementById(@Path("id") Long announcementId);

        @PUT("api/v1/admin/announcements/{id}")
        Call<AnnouncementDto> updateAnnouncement(@Path("id") Long announcementId, @Body AnnouncementCreateDto announcementCreateDto);

        @DELETE("api/v1/admin/announcements/{id}")
        Call<Void> deleteAnnouncement(@Path("id") Long announcementId);
        
        // 🎬 Demo Controls - Live presentation management
        @GET("api/v1/admin/demo/stats")
        Call<Map<String, Object>> getDemoStatistics();
        
        @GET("api/v1/admin/demo/reset-types")
        Call<Map<String, Object>> getDemoResetTypes();
        
        @POST("api/v1/admin/demo/validate/{resetType}")
        Call<Map<String, Object>> validateReset(@Path("resetType") String resetType);
        
        @POST("api/v1/admin/demo/reset/{resetType}")
        Call<Map<String, Object>> executeReset(@Path("resetType") String resetType, @Query("confirmed") boolean confirmed);
        
        @POST("api/v1/admin/demo/quick-reset")
        Call<Map<String, Object>> executeQuickReset(@Query("confirmed") boolean confirmed);
        
        @POST("api/v1/admin/demo/scenarios/{scenario}")
        Call<Map<String, Object>> executeDemoScenario(@Path("scenario") String scenario, @Query("confirmed") boolean confirmed);
}
