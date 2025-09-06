package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EventSuggestionDto {
    
    @SerializedName("id")
    private Long id;
    
    @SerializedName("title") 
    private String title;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("suggestedStartAt")
    private String suggestedStartAt; // ISO string for compatibility
    
    @SerializedName("suggestedEndAt")
    private String suggestedEndAt; // ISO string for compatibility
    
    @SerializedName("location")
    private String location;
    
    @SerializedName("capacity")
    private Integer capacity;
    
    @SerializedName("tags")
    private List<String> tags;
    
    @SerializedName("status")
    private String status; // PENDING, APPROVED, REJECTED
    
    @SerializedName("adminNotes")
    private String adminNotes;
    
    @SerializedName("suggestedBy")
    private Long suggestedBy;
    
    @SerializedName("suggestedByName")
    private String suggestedByName;
    
    @SerializedName("reviewedBy")
    private Long reviewedBy;
    
    @SerializedName("reviewedByName")
    private String reviewedByName;
    
    @SerializedName("reviewedAt")
    private String reviewedAt; // ISO string for compatibility
    
    @SerializedName("createdEventId")
    private Long createdEventId;
    
    @SerializedName("createdAt")
    private String createdAt; // ISO string for compatibility
    
    // Default constructor
    public EventSuggestionDto() {}
    
    // Getters
    public Long getId() {
        return id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getSuggestedStartAt() {
        return suggestedStartAt;
    }
    
    public String getSuggestedEndAt() {
        return suggestedEndAt;
    }
    
    public String getLocation() {
        return location;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getAdminNotes() {
        return adminNotes;
    }
    
    public Long getSuggestedBy() {
        return suggestedBy;
    }
    
    public String getSuggestedByName() {
        return suggestedByName;
    }
    
    public Long getReviewedBy() {
        return reviewedBy;
    }
    
    public String getReviewedByName() {
        return reviewedByName;
    }
    
    public String getReviewedAt() {
        return reviewedAt;
    }
    
    public Long getCreatedEventId() {
        return createdEventId;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    // Setters
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setSuggestedStartAt(String suggestedStartAt) {
        this.suggestedStartAt = suggestedStartAt;
    }
    
    public void setSuggestedEndAt(String suggestedEndAt) {
        this.suggestedEndAt = suggestedEndAt;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }
    
    public void setSuggestedBy(Long suggestedBy) {
        this.suggestedBy = suggestedBy;
    }
    
    public void setSuggestedByName(String suggestedByName) {
        this.suggestedByName = suggestedByName;
    }
    
    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
    
    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }
    
    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
    
    public void setCreatedEventId(Long createdEventId) {
        this.createdEventId = createdEventId;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    // Convenience methods for getting email from suggestedByName (usually email)
    public String getStudentEmail() {
        return suggestedByName != null ? suggestedByName : "";
    }
    
    // Convenience method for getting proposed date/time 
    public String getProposedDateTime() {
        return suggestedStartAt;
    }
    
    // Convenience method for getting proposed location
    public String getProposedLocation() {
        return location;
    }
}
