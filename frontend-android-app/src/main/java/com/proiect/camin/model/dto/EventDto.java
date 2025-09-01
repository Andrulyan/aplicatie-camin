package com.proiect.camin.model.dto;

import java.util.List;

public class EventDto {
    private Long id;
    private String title;
    private String description;
    private String startAt;
    private String endAt;
    private String location;
    private Integer capacity;
    private List<String> tags;
    private Long createdBy;
    private String createdAt;
    private String userSignupStatus; // GOING, INTERESTED, CANCELLED, null

    // Constructors
    public EventDto() {}

    public EventDto(Long id, String title, String description, String startAt, String endAt, String location, Integer capacity, List<String> tags, Long createdBy, String createdAt, String userSignupStatus) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.startAt = startAt;
        this.endAt = endAt;
        this.location = location;
        this.capacity = capacity;
        this.tags = tags;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.userSignupStatus = userSignupStatus;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStartAt() { return startAt; }
    public void setStartAt(String startAt) { this.startAt = startAt; }

    public String getEndAt() { return endAt; }
    public void setEndAt(String endAt) { this.endAt = endAt; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUserSignupStatus() { return userSignupStatus; }
    public void setUserSignupStatus(String userSignupStatus) { this.userSignupStatus = userSignupStatus; }
}
