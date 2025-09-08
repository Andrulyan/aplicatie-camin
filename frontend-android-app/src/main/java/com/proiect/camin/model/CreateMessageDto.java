package com.proiect.camin.model;

public class CreateMessageDto {
    private Long receiverId;
    private String content;
    private MessageDto.MessageType type;

    // Default constructor
    public CreateMessageDto() {
        this.type = MessageDto.MessageType.TEXT;
    }

    // Constructor
    public CreateMessageDto(Long receiverId, String content) {
        this.receiverId = receiverId;
        this.content = content;
        this.type = MessageDto.MessageType.TEXT;
    }

    // Constructor with type
    public CreateMessageDto(Long receiverId, String content, MessageDto.MessageType type) {
        this.receiverId = receiverId;
        this.content = content;
        this.type = type;
    }

    // Getters and Setters
    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public MessageDto.MessageType getType() { return type; }
    public void setType(MessageDto.MessageType type) { this.type = type; }
}
