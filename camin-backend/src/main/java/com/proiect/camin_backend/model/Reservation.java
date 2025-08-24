package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="reservations")
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="room_id", nullable=false)
    private Room room;

    @Column(name="start_date", nullable=false)
    private LocalDate startDate;

    @Column(name="end_date")
    private LocalDate endDate;

    @Column(name="status", nullable=false)
    private String status; // PENDING, APPROVED, REJECTED, CANCELLED

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;

    @Column(name="approved_at")
    private LocalDateTime approvedAt;

    @Column(name="approved_by")
    private Long approvedBy;

    @Column(name="notes")
    private String notes;

    @Column(name="monthly_rent")
    private Double monthlyRent;

    // Constructors
    public Reservation() {
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    public Reservation(User user, Room room, LocalDate startDate) {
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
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
