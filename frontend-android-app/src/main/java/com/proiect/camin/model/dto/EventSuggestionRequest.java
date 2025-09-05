package com.proiect.camin.model.dto;

import java.util.List;

public class EventSuggestionRequest {
    private String title;
    private String description;
    private String suggestedStartAt; // ISO format: "2024-01-15T14:30:00"
    private String suggestedEndAt;   // ISO format: "2024-01-15T16:30:00"
    private String location;
    private Integer capacity;
    private List<String> tags;

    public EventSuggestionRequest() {}

    public EventSuggestionRequest(String title, String description, String suggestedStartAt, 
                                String suggestedEndAt, String location, Integer capacity, List<String> tags) {
        this.title = title;
        this.description = description;
        this.suggestedStartAt = suggestedStartAt;
        this.suggestedEndAt = suggestedEndAt;
        this.location = location;
        this.capacity = capacity;
        this.tags = tags;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSuggestedStartAt() { return suggestedStartAt; }
    public void setSuggestedStartAt(String suggestedStartAt) { this.suggestedStartAt = suggestedStartAt; }

    public String getSuggestedEndAt() { return suggestedEndAt; }
    public void setSuggestedEndAt(String suggestedEndAt) { this.suggestedEndAt = suggestedEndAt; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
