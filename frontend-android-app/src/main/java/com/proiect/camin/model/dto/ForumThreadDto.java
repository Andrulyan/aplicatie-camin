package com.proiect.camin.model.dto;

import java.util.List;

public class ForumThreadDto {
    private Long id;
    private Long categoryId;
    private Long authorId;
    private String authorName;
    private String title;
    private String createdAt;
    private String updatedAt;
    private Boolean isLocked;
    private Boolean pin;
    private List<String> tags;
    private Integer postCount;

    // Constructors
    public ForumThreadDto() {}

    public ForumThreadDto(Long id, Long categoryId, Long authorId, String authorName, String title, String createdAt, String updatedAt, Boolean isLocked, Boolean pin, List<String> tags, Integer postCount) {
        this.id = id;
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.title = title;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isLocked = isLocked;
        this.pin = pin;
        this.tags = tags;
        this.postCount = postCount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public Boolean getIsLocked() { return isLocked; }
    public void setIsLocked(Boolean isLocked) { this.isLocked = isLocked; }

    public Boolean getPin() { return pin; }
    public void setPin(Boolean pin) { this.pin = pin; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Integer getPostCount() { return postCount; }
    public void setPostCount(Integer postCount) { this.postCount = postCount; }
}
