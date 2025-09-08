package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.CreateMessageDto;
import com.proiect.camin_backend.dto.MessageDto;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ChatService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final RoomAssignmentRepository roomAssignmentRepository;
    private final RoomRepository roomRepository;

    /**
     * Send a message between roommates
     */
    @Transactional
    public MessageDto sendMessage(Long senderId, CreateMessageDto createMessageDto, Authentication authentication) {
        // Security: Validate sender is authenticated user
        validateUserAccess(senderId, authentication);
        
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        User receiver = userRepository.findById(createMessageDto.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        // Validate both users are roommates (same active room)
        Room sharedRoom = getSharedRoom(senderId, createMessageDto.getReceiverId());
        if (sharedRoom == null) {
            // For now, only allow messages between roommates to maintain original functionality
            // TODO: Implement direct messaging between any students in future versions
            throw new AccessDeniedException("You can only send messages to your roommates");
        }

        // Create and save message
        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .room(sharedRoom)
                .content(createMessageDto.getContent())
                .type(createMessageDto.getType())
                .build();

        message = messageRepository.save(message);
        log.info("Message sent from user {} to user {} in room {}", senderId, createMessageDto.getReceiverId(), sharedRoom.getId());

        return MessageDto.from(message, senderId);
    }

    /**
     * Get conversation between current user and another roommate
     */
    public List<MessageDto> getConversation(Long userId1, Long userId2, Authentication authentication) {
        // Security: Validate one of the users is authenticated user
        validateUserAccess(userId1, authentication);
        
        // Validate users are roommates
        Room sharedRoom = getSharedRoom(userId1, userId2);
        if (sharedRoom == null) {
            throw new AccessDeniedException("You can only view conversations with your roommates");
        }

        List<Message> messages = messageRepository.findConversationBetweenUsers(userId1, userId2, sharedRoom.getId());
        
        return messages.stream()
                .map(message -> MessageDto.from(message, userId1))
                .collect(Collectors.toList());
    }

    /**
     * Get paginated conversation
     */
    public Page<MessageDto> getConversation(Long userId1, Long userId2, int page, int size, Authentication authentication) {
        validateUserAccess(userId1, authentication);
        
        Room sharedRoom = getSharedRoom(userId1, userId2);
        if (sharedRoom == null) {
            throw new AccessDeniedException("You can only view conversations with your roommates");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findConversationBetweenUsers(userId1, userId2, sharedRoom.getId(), pageable);
        
        return messages.map(message -> MessageDto.from(message, userId1));
    }

    /**
     * Mark messages as read
     */
    @Transactional
    public void markMessagesAsRead(Long userId, Long roomId, Authentication authentication) {
        validateUserAccess(userId, authentication);
        
        // Validate user is in the room
        if (!isUserInRoom(userId, roomId)) {
            throw new AccessDeniedException("You are not in this room");
        }

        messageRepository.markMessagesAsRead(userId, roomId);
        log.info("Marked messages as read for user {} in room {}", userId, roomId);
    }

    /**
     * Get unread message count for user
     */
    public Long getUnreadCount(Long userId, Long roomId, Authentication authentication) {
        validateUserAccess(userId, authentication);
        
        if (!isUserInRoom(userId, roomId)) {
            return 0L;
        }

        return messageRepository.countUnreadMessagesForUser(userId, roomId);
    }

    /**
     * Get recent messages for user in their rooms
     */
    public List<MessageDto> getRecentMessages(Long userId, Authentication authentication) {
        validateUserAccess(userId, authentication);
        
        LocalDateTime since = LocalDateTime.now().minusDays(7); // Last 7 days
        List<Message> messages = messageRepository.findRecentMessagesForUser(userId, since);
        
        return messages.stream()
                .map(message -> MessageDto.from(message, userId))
                .collect(Collectors.toList());
    }

    /**
     * Validate if users share a room (are roommates)
     */
    private Room getSharedRoom(Long userId1, Long userId2) {
        // Get current room for user1
        List<RoomAssignment> user1Rooms = roomAssignmentRepository.findActiveByStudentId(userId1, LocalDate.now());
        if (user1Rooms.isEmpty()) {
            return null;
        }

        // Get current room for user2
        List<RoomAssignment> user2Rooms = roomAssignmentRepository.findActiveByStudentId(userId2, LocalDate.now());
        if (user2Rooms.isEmpty()) {
            return null;
        }

        // Check if they share any room
        for (RoomAssignment room1 : user1Rooms) {
            for (RoomAssignment room2 : user2Rooms) {
                if (room1.getRoom().getId().equals(room2.getRoom().getId())) {
                    return room1.getRoom();
                }
            }
        }

        return null; // No shared room
    }

    /**
     * Check if user is in specific room
     */
    private boolean isUserInRoom(Long userId, Long roomId) {
        List<RoomAssignment> assignments = roomAssignmentRepository.findActiveByStudentId(userId, LocalDate.now());
        return assignments.stream()
                .anyMatch(assignment -> assignment.getRoom().getId().equals(roomId));
    }

    /**
     * Security validation - ensure user can access their own data
     */
    private void validateUserAccess(Long userId, Authentication authentication) {
        String authenticatedEmail = authentication.getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getEmail().equals(authenticatedEmail)) {
            throw new AccessDeniedException("You can only access your own messages");
        }
    }
}
