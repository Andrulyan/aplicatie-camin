package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.CreateMessageDto;
import com.proiect.camin_backend.dto.MessageDto;
import com.proiect.camin_backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat", description = "Chat operations between roommates")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/users/{userId}/messages")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Send a message to a roommate")
    public ResponseEntity<MessageDto> sendMessage(
            @Parameter(description = "Sender user ID") @PathVariable Long userId,
            @Valid @RequestBody CreateMessageDto createMessageDto,
            Authentication authentication) {

        log.info("User {} sending message to user {}", userId, createMessageDto.getReceiverId());
        
        MessageDto sentMessage = chatService.sendMessage(userId, createMessageDto, authentication);
        return ResponseEntity.ok(sentMessage);
    }

    @GetMapping("/users/{userId}/conversations/{roommateId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get conversation between current user and a roommate")
    public ResponseEntity<List<MessageDto>> getConversation(
            @Parameter(description = "Current user ID") @PathVariable Long userId,
            @Parameter(description = "Roommate user ID") @PathVariable Long roommateId,
            Authentication authentication) {

        log.info("Getting conversation between users {} and {}", userId, roommateId);
        
        List<MessageDto> messages = chatService.getConversation(userId, roommateId, authentication);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/users/{userId}/conversations/{roommateId}/paginated")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get paginated conversation between current user and a roommate")
    public ResponseEntity<Page<MessageDto>> getConversationPaginated(
            @Parameter(description = "Current user ID") @PathVariable Long userId,
            @Parameter(description = "Roommate user ID") @PathVariable Long roommateId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.info("Getting paginated conversation between users {} and {} (page: {}, size: {})", 
                userId, roommateId, page, size);
        
        Page<MessageDto> messages = chatService.getConversation(userId, roommateId, page, size, authentication);
        return ResponseEntity.ok(messages);
    }

    @PutMapping("/users/{userId}/rooms/{roomId}/messages/read")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Mark messages as read in a room")
    public ResponseEntity<Map<String, String>> markMessagesAsRead(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Room ID") @PathVariable Long roomId,
            Authentication authentication) {

        log.info("Marking messages as read for user {} in room {}", userId, roomId);
        
        chatService.markMessagesAsRead(userId, roomId, authentication);
        return ResponseEntity.ok(Map.of("message", "Messages marked as read"));
    }

    @GetMapping("/users/{userId}/rooms/{roomId}/unread-count")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get unread message count for user in a room")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Room ID") @PathVariable Long roomId,
            Authentication authentication) {

        Long unreadCount = chatService.getUnreadCount(userId, roomId, authentication);
        return ResponseEntity.ok(Map.of("unreadCount", unreadCount));
    }

    @GetMapping("/users/{userId}/recent-messages")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get recent messages for user in all their rooms")
    public ResponseEntity<List<MessageDto>> getRecentMessages(
            @Parameter(description = "User ID") @PathVariable Long userId,
            Authentication authentication) {

        log.info("Getting recent messages for user {}", userId);
        
        List<MessageDto> messages = chatService.getRecentMessages(userId, authentication);
        return ResponseEntity.ok(messages);
    }
}
