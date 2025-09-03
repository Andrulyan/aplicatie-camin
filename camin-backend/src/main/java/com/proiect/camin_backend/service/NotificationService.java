package com.proiect.camin_backend.service;

import com.google.firebase.messaging.*;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.firebase.enabled", havingValue = "true", matchIfMissing = false)
public class NotificationService {
    
    private final FirebaseMessaging firebaseMessaging;
    private final UserRepository userRepository;

    @Transactional
    public void registerFcmToken(Long userId, String fcmToken) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setFcmToken(fcmToken);
        userRepository.save(user);
        
        // Auto-subscribe to relevant topics
        subscribeToTopics(fcmToken, user);
        log.info("FCM token registered for user {}", userId);
    }

    public void subscribeToTopic(String fcmToken, String topic) {
        try {
            TopicManagementResponse response = firebaseMessaging.subscribeToTopic(List.of(fcmToken), topic);
            log.info("Subscribed token to topic {}: {} successful, {} failed", 
                    topic, response.getSuccessCount(), response.getFailureCount());
        } catch (Exception e) {
            log.error("Failed to subscribe to topic {}: {}", topic, e.getMessage());
            throw new RuntimeException("Failed to subscribe to topic: " + e.getMessage());
        }
    }

    public void unsubscribeFromTopic(String fcmToken, String topic) {
        try {
            TopicManagementResponse response = firebaseMessaging.unsubscribeFromTopic(List.of(fcmToken), topic);
            log.info("Unsubscribed token from topic {}: {} successful, {} failed", 
                    topic, response.getSuccessCount(), response.getFailureCount());
        } catch (Exception e) {
            log.error("Failed to unsubscribe from topic {}: {}", topic, e.getMessage());
            throw new RuntimeException("Failed to unsubscribe from topic: " + e.getMessage());
        }
    }

    private void subscribeToTopics(String fcmToken, User user) {
        // Subscribe to general topics
        subscribeToTopic(fcmToken, "announcements");
        subscribeToTopic(fcmToken, "events");
        
        // Subscribe to role-specific topics
        if (user.getRole() != null) {
            subscribeToTopic(fcmToken, "role_" + user.getRole().name().toLowerCase());
        }
        
        // Subscribe to gender-specific topics if needed
        if (user.getGender() != null) {
            subscribeToTopic(fcmToken, "gender_" + user.getGender().name().toLowerCase());
        }
    }

    public CompletableFuture<Void> sendNotificationToUser(Long userId, String title, String body, String deepLink) {
        return CompletableFuture.runAsync(() -> {
            try {
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || user.getFcmToken() == null) {
                    log.warn("Cannot send notification to user {}: no FCM token", userId);
                    return;
                }

                Message message = Message.builder()
                        .setToken(user.getFcmToken())
                        .setNotification(Notification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .putData("deepLink", deepLink != null ? deepLink : "")
                        .setAndroidConfig(AndroidConfig.builder()
                                .setNotification(AndroidNotification.builder()
                                        .setClickAction("FLUTTER_NOTIFICATION_CLICK")
                                        .setPriority(AndroidNotification.Priority.HIGH)
                                        .build())
                                .build())
                        .build();

                firebaseMessaging.send(message);
                log.info("Notification sent to user {}", userId);
            } catch (Exception e) {
                log.error("Failed to send notification to user {}: {}", userId, e.getMessage());
            }
        });
    }

    public CompletableFuture<Void> sendNotificationToTopic(String topic, String title, String body, String deepLink) {
        return CompletableFuture.runAsync(() -> {
            try {
                Message message = Message.builder()
                        .setTopic(topic)
                        .setNotification(Notification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .putData("deepLink", deepLink != null ? deepLink : "")
                        .setAndroidConfig(AndroidConfig.builder()
                                .setNotification(AndroidNotification.builder()
                                        .setClickAction("FLUTTER_NOTIFICATION_CLICK")
                                        .setPriority(AndroidNotification.Priority.HIGH)
                                        .build())
                                .build())
                        .build();

                firebaseMessaging.send(message);
                log.info("Notification sent to topic {}", topic);
            } catch (Exception e) {
                log.error("Failed to send notification to topic {}: {}", topic, e.getMessage());
            }
        });
    }

    public CompletableFuture<Void> sendNotificationToUsers(List<Long> userIds, String title, String body, String deepLink) {
        return CompletableFuture.runAsync(() -> {
            List<User> users = userRepository.findAllById(userIds);
            List<String> tokens = users.stream()
                    .map(User::getFcmToken)
                    .filter(token -> token != null && !token.isEmpty())
                    .toList();

            if (tokens.isEmpty()) {
                log.warn("No valid FCM tokens found for users: {}", userIds);
                return;
            }

            try {
                MulticastMessage message = MulticastMessage.builder()
                        .addAllTokens(tokens)
                        .setNotification(Notification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .putData("deepLink", deepLink != null ? deepLink : "")
                        .setAndroidConfig(AndroidConfig.builder()
                                .setNotification(AndroidNotification.builder()
                                        .setClickAction("FLUTTER_NOTIFICATION_CLICK")
                                        .setPriority(AndroidNotification.Priority.HIGH)
                                        .build())
                                .build())
                        .build();

                BatchResponse response = firebaseMessaging.sendMulticast(message);
                log.info("Multicast notification sent: {} successful, {} failed", 
                        response.getSuccessCount(), response.getFailureCount());
            } catch (Exception e) {
                log.error("Failed to send multicast notification: {}", e.getMessage());
            }
        });
    }
}
