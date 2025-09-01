package com.proiect.camin.model.dto;

public class CreatePostReq {
    private String content;

    // Constructors
    public CreatePostReq() {}

    public CreatePostReq(String content) {
        this.content = content;
    }

    // Getters and Setters
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
