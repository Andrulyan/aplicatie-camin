package com.proiect.camin.model.dto;

public class CreatePostReq {
    private Long threadId;
    private String content;

    // Constructors
    public CreatePostReq() {}

    public CreatePostReq(String content) {
        this.content = content;
    }
    
    public CreatePostReq(Long threadId, String content) {
        this.threadId = threadId;
        this.content = content;
    }

    // Getters and Setters
    public Long getThreadId() { return threadId; }
    public void setThreadId(Long threadId) { this.threadId = threadId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
