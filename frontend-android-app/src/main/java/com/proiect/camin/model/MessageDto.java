package com.proiect.camin.model;

import java.time.LocalDateTime;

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
    private Boolean isSentByCurrentUser;
    private String timeAgo;

    public enum MessageType {
        TEXT, NOTIFICATION, ANNOUNCEMENT
    }

    // Default constructor
    public MessageDto() {}

    // Constructor with basic fields
    public MessageDto(String content, Long senderId, Long receiverId, Long roomId) {
        this.content = content;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.roomId = roomId;
        this.type = MessageType.TEXT;
        this.isRead = false;
        this.isEdited = false;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }

    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }

    public Boolean getIsEdited() { return isEdited; }
    public void setIsEdited(Boolean isEdited) { this.isEdited = isEdited; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public LocalDateTime getEditedAt() { return editedAt; }
    public void setEditedAt(LocalDateTime editedAt) { this.editedAt = editedAt; }

    public Boolean getIsSentByCurrentUser() { return isSentByCurrentUser; }
    public void setIsSentByCurrentUser(Boolean isSentByCurrentUser) { this.isSentByCurrentUser = isSentByCurrentUser; }

    public String getTimeAgo() { return timeAgo; }
    public void setTimeAgo(String timeAgo) { this.timeAgo = timeAgo; }

    // Helper methods
    public boolean isRead() {
        return isRead != null && isRead;
    }

    public boolean isEdited() {
        return isEdited != null && isEdited;
    }

    public boolean isSentByCurrentUser() {
        return isSentByCurrentUser != null && isSentByCurrentUser;
    }

    public boolean isSystemMessage() {
        return type == MessageType.NOTIFICATION || type == MessageType.ANNOUNCEMENT;
    }
}
