package com.proiect.camin.model.dto;

public class TicketStatusUpdateDto {
    private String status;

    // Constructors
    public TicketStatusUpdateDto() {}

    public TicketStatusUpdateDto(String status) {
        this.status = status;
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
