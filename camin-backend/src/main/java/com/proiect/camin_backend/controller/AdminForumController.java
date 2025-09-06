package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.ForumService;
import com.proiect.camin_backend.service.AdminUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/forum")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "admin-forum-controller", description = "Admin forum operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminForumController {
    
    private final ForumService forumService;
    private final AdminUserService adminUserService;

    @PutMapping("/threads/{id}/lock")
    @Operation(summary = "Lock or unlock a forum thread")
    public ResponseEntity<ForumThreadDto> lockThread(
            @PathVariable Long id,
            @RequestBody @Valid ForumThreadLockRequest request) {
        
        ForumThreadDto thread = forumService.lockThread(id, request.getLocked());
        return ResponseEntity.ok(thread);
    }

    @PutMapping("/threads/{id}/pin")
    @Operation(summary = "Pin or unpin a forum thread")
    public ResponseEntity<ForumThreadDto> pinThread(
            @PathVariable Long id,
            @RequestBody @Valid ForumThreadPinRequest request) {
        
        ForumThreadDto thread = forumService.pinThread(id, request.getPinned());
        return ResponseEntity.ok(thread);
    }

    @GetMapping("/threads")
    @Operation(summary = "Get all forum threads for admin management")
    public ResponseEntity<Page<ForumThreadDto>> getAllThreads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String authorEmail) {
        
        Pageable pageable = PageRequest.of(page, Math.min(size, 100)); // Max 100 per page
        Page<ForumThreadDto> threads = forumService.getAllThreadsForAdmin(categoryId, authorEmail, pageable);
        return ResponseEntity.ok(threads);
    }

    @GetMapping("/posts")
    @Operation(summary = "Get all forum posts for admin management")
    public ResponseEntity<Page<ForumPostDto>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long threadId,
            @RequestParam(required = false) String authorEmail) {
        
        Pageable pageable = PageRequest.of(page, Math.min(size, 100)); // Max 100 per page
        Page<ForumPostDto> posts = forumService.getAllPostsForAdmin(threadId, authorEmail, pageable);
        return ResponseEntity.ok(posts);
    }

    @DeleteMapping("/threads/{id}")
    @Operation(summary = "Delete a forum thread and all its posts")
    public ResponseEntity<Void> deleteThread(@PathVariable Long id) {
        forumService.deleteThread(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/posts/{id}")
    @Operation(summary = "Delete a specific forum post")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        forumService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/ban")
    @Operation(summary = "Ban a user from forum")
    public ResponseEntity<Map<String, String>> banUser(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> banRequest,
            Authentication authentication) {
        
        String reason = (String) banRequest.get("reason");
        String durationStr = (String) banRequest.get("duration"); // "permanent", "1h", "1d", "7d", "30d"
        
        LocalDateTime bannedUntil = null;
        if (!"permanent".equals(durationStr)) {
            bannedUntil = calculateBanEndTime(durationStr);
        }
        
        String adminEmail = authentication.getName();
        adminUserService.banUser(userId, reason, bannedUntil, adminEmail);
        
        String message = "permanent".equals(durationStr) ? 
            "User banned permanently" : 
            "User banned until " + bannedUntil;
            
        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/users/{userId}/unban")
    @Operation(summary = "Unban a user")
    public ResponseEntity<Map<String, String>> unbanUser(
            @PathVariable Long userId,
            Authentication authentication) {
        
        String adminEmail = authentication.getName();
        adminUserService.unbanUser(userId, adminEmail);
        
        return ResponseEntity.ok(Map.of("message", "User unbanned successfully"));
    }

    private LocalDateTime calculateBanEndTime(String duration) {
        LocalDateTime now = LocalDateTime.now();
        
        switch (duration) {
            case "1h": return now.plusHours(1);
            case "1d": return now.plusDays(1);
            case "7d": return now.plusDays(7);
            case "30d": return now.plusDays(30);
            default: return now.plusDays(1); // Default to 1 day
        }
    }
}
