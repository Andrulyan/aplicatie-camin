package com.proiect.camin.model.dto;

public class EventSignupReq {
    private String status; // GOING, INTERESTED, CANCELLED

    // Constructors
    public EventSignupReq() {}

    public EventSignupReq(String status) {
        this.status = status;
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
