package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="issues")
public class Issue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="reporter_id", nullable=false)
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="room_id")
    private Room room;

    @Column(name="title", nullable=false)
    private String title;

    @Column(name="description", columnDefinition="TEXT", nullable=false)
    private String description;

    @Column(name="category", nullable=false)
    private String category; // MAINTENANCE, CLEANING, NOISE, SECURITY, OTHER

    @Column(name="priority", nullable=false)
    private String priority; // LOW, MEDIUM, HIGH, URGENT

    @Column(name="status", nullable=false)
    private String status; // OPEN, IN_PROGRESS, RESOLVED, CLOSED

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;

    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    @Column(name="resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name="assigned_to")
    private Long assignedTo;

    @Column(name="resolution_notes")
    private String resolutionNotes;

    @Column(name="estimated_resolution_time")
    private String estimatedResolutionTime;

    // Constructors
    public Issue() {
        this.createdAt = LocalDateTime.now();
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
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
        this.updatedAt = LocalDateTime.now();
        
        if ("RESOLVED".equals(newStatus)) {
            this.resolvedAt = LocalDateTime.now();
        }
    }

    public void assignTo(Long staffId) {
        this.assignedTo = staffId;
        this.updatedAt = LocalDateTime.now();
    }
}
