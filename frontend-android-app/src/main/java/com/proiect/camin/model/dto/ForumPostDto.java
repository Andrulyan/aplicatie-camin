package com.proiect.camin.model.dto;

public class ForumPostDto {
    private Long id;
    private Long threadId;
    private Long authorId;
    private String authorName;
    private String content;
    private String createdAt;
    private String updatedAt;

    // Constructors
    public ForumPostDto() {}

    public ForumPostDto(Long id, Long threadId, Long authorId, String authorName, String content, String createdAt, String updatedAt) {
        this.id = id;
        this.threadId = threadId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getThreadId() { return threadId; }
    public void setThreadId(Long threadId) { this.threadId = threadId; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
