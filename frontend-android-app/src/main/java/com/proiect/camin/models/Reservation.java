package com.proiect.camin.models;

public class Reservation {
    private Long id;
    private User user;
    private Room room;
    private String startDate; // Changed from LocalDate to String
    private String endDate; // Changed from LocalDate to String
    private String status; // PENDING, APPROVED, REJECTED, CANCELLED
    private String createdAt; // Changed from LocalDateTime to String
    private String approvedAt; // Changed from LocalDateTime to String
    private Long approvedBy;
    private String notes;
    private Double monthlyRent;

    // Constructors
    public Reservation() {
        this.status = "PENDING";
    }

    public Reservation(User user, Room room, String startDate) {
        this();
        this.user = user;
        this.room = room;
        this.startDate = startDate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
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

    public String getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(String approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(Double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    // Business methods
    public Boolean isActive() {
        return "APPROVED".equals(status);
    }

    public Boolean isPending() {
        return "PENDING".equals(status);
    }

    public Boolean isCancelled() {
        return "CANCELLED".equals(status);
    }
}

