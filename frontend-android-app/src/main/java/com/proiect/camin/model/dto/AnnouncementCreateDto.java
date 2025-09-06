package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;

public class AnnouncementCreateDto {
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("body")
    private String body;
    
    @SerializedName("publishedAt")
    private String publishedAt;
    
    @SerializedName("expiresAt")
    private String expiresAt;
    
    @SerializedName("audience")
    private String audience;
    
    // Constructors
    public AnnouncementCreateDto() {}
    
    public AnnouncementCreateDto(String title, String body, String publishedAt, String expiresAt, String audience) {
        this.title = title;
        this.body = body;
        this.publishedAt = publishedAt;
        this.expiresAt = expiresAt;
        this.audience = audience;
    }
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    
    public String getPublishedAt() { return publishedAt; }
    public void setPublishedAt(String publishedAt) { this.publishedAt = publishedAt; }
    
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
    
    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }
    
    // Validation helper
    public boolean isValid() {
        return title != null && !title.trim().isEmpty() && 
               body != null && !body.trim().isEmpty() && 
               publishedAt != null && !publishedAt.trim().isEmpty();
    }
}
