package com.proiect.camin.model.dto;

public class AnnouncementDto {
    private Long id;
    private String title;
    private String body;
    private String publishedAt;
    private String expiresAt;
    private String audience;

    // Constructors
    public AnnouncementDto() {}

    public AnnouncementDto(Long id, String title, String body, String publishedAt, String expiresAt, String audience) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.publishedAt = publishedAt;
        this.expiresAt = expiresAt;
        this.audience = audience;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
}
