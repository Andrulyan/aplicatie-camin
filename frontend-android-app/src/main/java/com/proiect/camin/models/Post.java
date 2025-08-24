package com.proiect.camin.models;

public class Post {
    private Long id;
    private User author;
    private String title;
    private String content;
    private String category; // GENERAL, EVENTS, ANNOUNCEMENTS, QUESTIONS
    private String createdAt; // Changed from LocalDateTime to String
    private String updatedAt; // Changed from LocalDateTime to String
    private Boolean isPinned = false;
    private Boolean isAnnouncement = false;
    private Integer likesCount = 0;
    private Integer commentsCount = 0;
    private String tags; // Comma-separated tags

    // Constructors
    public Post() {
        this.likesCount = 0;
        this.commentsCount = 0;
        this.isPinned = false;
        this.isAnnouncement = false;
    }

    public Post(User author, String title, String content) {
        this();
        this.author = author;
        this.title = title;
        this.content = content;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getIsPinned() {
        return isPinned;
    }

    public void setIsPinned(Boolean isPinned) {
        this.isPinned = isPinned;
    }

    public Boolean getIsAnnouncement() {
        return isAnnouncement;
    }

    public void setIsAnnouncement(Boolean isAnnouncement) {
        this.isAnnouncement = isAnnouncement;
    }

    public Integer getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public Integer getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(Integer commentsCount) {
        this.commentsCount = commentsCount;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    // Business methods
    public void incrementLikes() {
        this.likesCount++;
    }

    public void decrementLikes() {
        if (this.likesCount > 0) {
            this.likesCount--;
        }
    }

    public void incrementComments() {
        this.commentsCount++;
    }

    public void decrementComments() {
        if (this.commentsCount > 0) {
            this.commentsCount--;
        }
    }

    public void updateContent(String newContent) {
        this.content = newContent;
        // Note: updatedAt would be set by backend
    }
}

