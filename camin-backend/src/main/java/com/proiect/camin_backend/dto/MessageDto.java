package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.Message.MessageType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private Long receiverId;  
    private String receiverName;
    private String receiverEmail;
    private Long roomId;
    private String content;
    private MessageType type;
    private Boolean isRead;
    private Boolean isEdited;
    private LocalDateTime sentAt;
    private LocalDateTime editedAt;
    
    // Helper flags for UI
    private Boolean isSentByCurrentUser;
    private String timeAgo; // "2 min ago", "Yesterday", etc.
    
    /**
     * Create DTO from Message entity
     */
    public static MessageDto from(com.proiect.camin_backend.model.Message message, Long currentUserId) {
        return MessageDto.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFullName())
                .senderEmail(message.getSender().getEmail())
                .receiverId(message.getReceiver().getId())
                .receiverName(message.getReceiver().getFullName())
                .receiverEmail(message.getReceiver().getEmail())
                .roomId(message.getRoom().getId())
                .content(message.getContent())
                .type(message.getType())
                .isRead(message.getIsRead())
                .isEdited(message.getIsEdited())
                .sentAt(message.getSentAt())
                .editedAt(message.getEditedAt())
                .isSentByCurrentUser(message.getSender().getId().equals(currentUserId))
                .timeAgo(calculateTimeAgo(message.getSentAt()))
                .build();
    }
    
    private static String calculateTimeAgo(LocalDateTime sentAt) {
        if (sentAt == null) return "";
        
        LocalDateTime now = LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(sentAt, now);
        
        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();
        
        if (minutes < 1) {
            return "Acum";
        } else if (minutes < 60) {
            return minutes + " min";
        } else if (hours < 24) {
            return hours + " ore";
        } else if (days == 1) {
            return "Ieri";
        } else if (days < 7) {
            return days + " zile";
        } else {
            return sentAt.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
    }
}
