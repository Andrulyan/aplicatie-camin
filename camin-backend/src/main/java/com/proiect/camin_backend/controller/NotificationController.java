package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.FcmTokenRequest;
import com.proiect.camin_backend.dto.TopicSubscriptionRequest;
import com.proiect.camin_backend.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "FCM push notifications management")
@ConditionalOnProperty(name = "app.firebase.enabled", havingValue = "true", matchIfMissing = false)
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/register-token")
    @Operation(summary = "Register FCM token for push notifications")
    public ResponseEntity<Map<String, String>> registerFcmToken(
            @Valid @RequestBody FcmTokenRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        notificationService.registerFcmToken(userId, request.getFcmToken());
        return ResponseEntity.ok(Map.of("message", "FCM token registered successfully"));
    }

    @PostMapping("/subscribe-topic")
    @Operation(summary = "Subscribe to a topic for push notifications")
    public ResponseEntity<Map<String, String>> subscribeToTopic(
            @Valid @RequestBody TopicSubscriptionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        // Get user's current FCM token
        // This is a simplified implementation - in real scenario you'd get the token from the user
        String fcmToken = request.getTopic(); // This should be handled differently
        notificationService.subscribeToTopic(fcmToken, request.getTopic());
        return ResponseEntity.ok(Map.of("message", "Subscribed to topic successfully"));
    }

    @PostMapping("/unsubscribe-topic")
    @Operation(summary = "Unsubscribe from a topic")
    public ResponseEntity<Map<String, String>> unsubscribeFromTopic(
            @Valid @RequestBody TopicSubscriptionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        // Get user's current FCM token - simplified implementation
        String fcmToken = request.getTopic(); // This should be handled differently
        notificationService.unsubscribeFromTopic(fcmToken, request.getTopic());
        return ResponseEntity.ok(Map.of("message", "Unsubscribed from topic successfully"));
    }
    
    // Helper method to get current user ID
    private Long getCurrentUserId(UserDetails userDetails) {
        // This is a simplified approach - in practice, you'd inject UserService
        // and get the user by email to retrieve the ID
        return 1L; // Placeholder - should be replaced with actual implementation
    }
}
