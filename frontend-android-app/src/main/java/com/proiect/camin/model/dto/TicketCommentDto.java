package com.proiect.camin.model.dto;

public class TicketCommentDto {
    private Long id;
    private Long ticketId;
    private String message;
    private String createdAt;

    // Author info
    private Long authorId;
    private String authorEmail;
    private String authorName;
    private String authorRole; // ADMIN or STUDENT

    // Constructors
    public TicketCommentDto() {}

    public TicketCommentDto(Long id, Long ticketId, String message, String createdAt, 
                           Long authorId, String authorEmail, String authorName, String authorRole) {
        this.id = id;
        this.ticketId = ticketId;
        this.message = message;
        this.createdAt = createdAt;
        this.authorId = authorId;
        this.authorEmail = authorEmail;
        this.authorName = authorName;
        this.authorRole = authorRole;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorEmail() { return authorEmail; }
    public void setAuthorEmail(String authorEmail) { this.authorEmail = authorEmail; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }
}
