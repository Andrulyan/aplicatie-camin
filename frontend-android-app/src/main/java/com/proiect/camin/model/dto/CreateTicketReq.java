package com.proiect.camin.model.dto;

public class CreateTicketReq {
    private String category;
    private String title;
    private String description;
    private Long dormId;
    private Long roomId;

    // Constructors
    public CreateTicketReq() {}

    public CreateTicketReq(String category, String title, String description, Long dormId, Long roomId) {
        this.category = category;
        this.title = title;
        this.description = description;
        this.dormId = dormId;
        this.roomId = roomId;
    }

    // Getters and Setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getDormId() { return dormId; }
    public void setDormId(Long dormId) { this.dormId = dormId; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
}
