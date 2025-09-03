package com.proiect.camin.model.dto;

import java.util.List;

public class TicketDto {
    private Long id;
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private String category;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String createdAt;
    private String updatedAt;
    private String closedAt;
    
    // Location info
    private Long dormId;
    private String dormName;
    private Long roomId;
    private String roomNumber;
    
    // Counts
    private int commentsCount;
    private int attachmentsCount;
    
    // Include comments and attachments for detailed view
    private List<TicketCommentDto> comments;
    private List<TicketAttachmentDto> attachments;

    // Constructors
    public TicketDto() {}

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

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDormName() { return dormName; }
    public void setDormName(String dormName) { this.dormName = dormName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public int getCommentsCount() { return commentsCount; }
    public void setCommentsCount(int commentsCount) { this.commentsCount = commentsCount; }

    public int getAttachmentsCount() { return attachmentsCount; }
    public void setAttachmentsCount(int attachmentsCount) { this.attachmentsCount = attachmentsCount; }

    public List<TicketCommentDto> getComments() { return comments; }
    public void setComments(List<TicketCommentDto> comments) { this.comments = comments; }

    public List<TicketAttachmentDto> getAttachments() { return attachments; }
    public void setAttachments(List<TicketAttachmentDto> attachments) { this.attachments = attachments; }
}
