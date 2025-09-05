package com.proiect.camin.model.dto;

import java.util.List;

public class EventCreateDto {
    private String title;
    private String description;
    private String startAt;  // Changed from startDate to match backend
    private String endAt;    // Changed from endDate to match backend
    private String location;
    private Integer capacity; // Changed from maxAttendees to match backend
    private List<String> tags; // Changed from String to List<String> to match backend
    
    public EventCreateDto() {}
    
    public EventCreateDto(String title, String description, String startAt, String endAt, 
                         String location, Integer capacity, List<String> tags) {
        this.title = title;
        this.description = description;
        this.startAt = startAt;
        this.endAt = endAt;
        this.location = location;
        this.capacity = capacity;
        this.tags = tags;
    }
    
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
}
