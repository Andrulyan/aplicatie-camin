package com.proiect.camin.model.dto;

public class TicketDto {
    private Long id;
    private Long studentId;
    private String category;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String createdAt;
    private String updatedAt;
    private String closedAt;
    private Long dormId;
    private Long roomId;

    // Constructors
    public TicketDto() {}

    public TicketDto(Long id, Long studentId, String category, String title, String description, String status, String priority, String createdAt, String updatedAt, String closedAt, Long dormId, Long roomId) {
        this.id = id;
        this.studentId = studentId;
        this.category = category;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closedAt = closedAt;
        this.dormId = dormId;
        this.roomId = roomId;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getClosedAt() { return closedAt; }
    public void setClosedAt(String closedAt) { this.closedAt = closedAt; }

    public Long getDormId() { return dormId; }
    public void setDormId(Long dormId) { this.dormId = dormId; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
}
