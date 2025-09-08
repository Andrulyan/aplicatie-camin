package com.proiect.camin.network;

import com.proiect.camin.model.CreateMessageDto;
import com.proiect.camin.model.MessageDto;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.*;

public interface ChatApi {

    /**
     * Send a message to a roommate
     */
    @POST("api/v1/chat/users/{userId}/messages")
    Call<MessageDto> sendMessage(
            @Path("userId") Long userId,
            @Body CreateMessageDto message
    );

    /**
     * Get conversation between current user and a roommate
     */
    @GET("api/v1/chat/users/{userId}/conversations/{roommateId}")
    Call<List<MessageDto>> getConversation(
            @Path("userId") Long userId,
            @Path("roommateId") Long roommateId
    );

    /**
     * Mark messages as read in a room
     */
    @PUT("api/v1/chat/users/{userId}/rooms/{roomId}/messages/read")
    Call<Map<String, String>> markMessagesAsRead(
            @Path("userId") Long userId,
            @Path("roomId") Long roomId
    );

    /**
     * Get unread message count
     */
    @GET("api/v1/chat/users/{userId}/rooms/{roomId}/unread-count")
    Call<Map<String, Long>> getUnreadCount(
            @Path("userId") Long userId,
            @Path("roomId") Long roomId
    );

    /**
     * Get recent messages for user
     */
    @GET("api/v1/chat/users/{userId}/recent-messages")
    Call<List<MessageDto>> getRecentMessages(
            @Path("userId") Long userId
    );
}
