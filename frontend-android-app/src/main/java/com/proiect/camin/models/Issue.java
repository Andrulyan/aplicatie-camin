package com.proiect.camin.models;

public class Issue {
    private Long id;
    private User reporter;
    private Room room;
    private String title;
    private String description;
    private String category; // MAINTENANCE, CLEANING, NOISE, SECURITY, OTHER
    private String priority; // LOW, MEDIUM, HIGH, URGENT
    private String status; // OPEN, IN_PROGRESS, RESOLVED, CLOSED
    private String createdAt; // Changed from LocalDateTime to String
    private String updatedAt; // Changed from LocalDateTime to String
    private String resolvedAt; // Changed from LocalDateTime to String
    private Long assignedTo;
    private String resolutionNotes;
    private String estimatedResolutionTime;

    // Constructors
    public Issue() {
        this.status = "OPEN";
        this.priority = "MEDIUM";
    }

    public Issue(User reporter, String title, String description, String category) {
        this();
        this.reporter = reporter;
        this.title = title;
        this.description = description;
        this.category = category;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getReporter() {
        return reporter;
    }

    public void setReporter(User reporter) {
        this.reporter = reporter;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(String resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getEstimatedResolutionTime() {
        return estimatedResolutionTime;
    }

    public void setEstimatedResolutionTime(String estimatedResolutionTime) {
        this.estimatedResolutionTime = estimatedResolutionTime;
    }

    // Business methods
    public Boolean isOpen() {
        return "OPEN".equals(status);
    }

    public Boolean isResolved() {
        return "RESOLVED".equals(status);
    }

    public Boolean isUrgent() {
        return "URGENT".equals(priority);
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
        // Note: updatedAt would be set by backend
    }

    public void assignTo(Long staffId) {
        this.assignedTo = staffId;
        // Note: updatedAt would be set by backend
    }
}

