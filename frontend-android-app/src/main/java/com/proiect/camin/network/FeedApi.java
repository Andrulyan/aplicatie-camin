package com.proiect.camin.network;

import com.proiect.camin.model.dto.AnnouncementDto;
import com.proiect.camin.model.dto.CreateCommentReq;
import com.proiect.camin.model.dto.CreatePostReq;
import com.proiect.camin.model.dto.CreateThreadReq;
import com.proiect.camin.model.dto.CreateTicketReq;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventSignupReq;
import com.proiect.camin.model.dto.EventSuggestionRequest;
import com.proiect.camin.model.dto.ForumCategoryDto;
import com.proiect.camin.model.dto.ForumPostDto;
import com.proiect.camin.model.dto.ForumThreadDto;
import com.proiect.camin.model.dto.PageResponse;

import java.util.List;
import com.proiect.camin.model.dto.RecommendationDto;
import com.proiect.camin.model.dto.RoommateChoiceRequest;
import com.proiect.camin.model.dto.RoommateGroupChoiceRequest;
import com.proiect.camin.model.dto.TicketAttachmentDto;
import com.proiect.camin.model.dto.TicketCommentDto;
import com.proiect.camin.model.dto.TicketDto;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FeedApi {
    // Announcements
    @GET("/api/v1/announcements")
    Call<PageResponse<AnnouncementDto>> getAnnouncements(@Query("page") int page, @Query("size") int size);

    // Events
    @GET("/api/v1/events")
    Call<PageResponse<EventDto>> getEvents(@Query("page") int page, @Query("size") int size);

    @GET("/api/v1/events/{id}")
    Call<EventDto> getEvent(@Path("id") Long eventId);

    @POST("/api/v1/events/{id}/signup")
    Call<Void> signupForEvent(@Path("id") Long eventId, @Body EventSignupReq request);
    
    @POST("/api/v1/events/{id}/signup")
    Call<Void> signupForEvent(@Path("id") Long eventId, @Body Map<String, String> statusMap);

    // Event suggestions
    @POST("/api/v1/events/suggestions")
    Call<Map<String, Object>> suggestEvent(@Body EventSuggestionRequest request);

    // Forum
    @GET("/api/v1/forum/categories")
    Call<List<ForumCategoryDto>> getForumCategories();

    @GET("/api/v1/forum/categories/{id}/threads")
    Call<PageResponse<ForumThreadDto>> getThreadsInCategory(@Path("id") Long categoryId, @Query("page") int page, @Query("size") int size);

    @POST("/api/v1/forum/categories/{id}/threads")
    Call<ForumThreadDto> createThread(@Path("id") Long categoryId, @Body CreateThreadReq request);

    @GET("/api/v1/forum/threads/{id}/posts")
    Call<PageResponse<ForumPostDto>> getPostsInThread(@Path("id") Long threadId, @Query("page") int page, @Query("size") int size);

    @POST("/api/v1/forum/threads/{id}/posts")
    Call<ForumPostDto> createPost(@Path("id") Long threadId, @Body CreatePostReq request);

    // AI Recommendations
    @GET("/api/v1/ai/recommendations/events")
    Call<List<RecommendationDto>> getEventRecommendations(@Query("studentId") Long studentId, @Query("limit") int limit);

    @GET("/api/v1/ai/recommendations/threads")
    Call<List<RecommendationDto>> getThreadRecommendations(@Query("studentId") Long studentId, @Query("limit") int limit);

    @GET("/api/v1/ai/recommendations/roommates")
    Call<List<RecommendationDto>> getRoommateRecommendations(@Query("studentId") Long studentId, @Query("limit") int limit, @Query("groupSize") int groupSize);
    
    // Roommate Choice Confirmation
    @POST("/api/v1/students/{studentId}/roommate-choice")
    Call<Map<String, Object>> confirmRoommateChoice(@Path("studentId") Long studentId, @Body RoommateChoiceRequest request);
    
    // Roommate Group Choice Confirmation (4 students)
    @POST("/api/v1/students/{studentId}/roommate-choice-group")
    Call<Map<String, Object>> confirmRoommateGroupChoice(@Path("studentId") Long studentId, @Body RoommateGroupChoiceRequest request);

    // Tickets
    @POST("/api/v1/tickets")
    Call<TicketDto> createTicket(@Body CreateTicketReq request);
    
    @GET("/api/v1/tickets/mine")
    Call<PageResponse<TicketDto>> getMyTickets(@Query("page") int page, @Query("size") int size);
    
    @GET("/api/v1/admin/tickets")
    Call<PageResponse<TicketDto>> getAllTickets();

    @GET("/api/v1/tickets/{id}")
    Call<TicketDto> getTicketById(@Path("id") Long ticketId);

    @POST("/api/v1/tickets/{id}/comments")
    Call<TicketCommentDto> addComment(@Path("id") Long ticketId, @Body CreateCommentReq request);

    // Upload attachment to ticket
    @Multipart
    @POST("/api/v1/tickets/{id}/attachments")
    Call<TicketAttachmentDto> uploadAttachment(@Path("id") Long ticketId, @Part MultipartBody.Part file);

    // Download attachment from ticket
    @GET("/api/v1/tickets/{ticketId}/attachments/{attachmentId}")
    Call<ResponseBody> downloadAttachment(@Path("ticketId") Long ticketId, @Path("attachmentId") Long attachmentId);
}
