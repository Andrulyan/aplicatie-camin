package com.proiect.camin.model.dto;

public class RoommateChoiceRequest {
    private Long peerId;
    private String message;
    
    public RoommateChoiceRequest() {}
    
    public RoommateChoiceRequest(Long peerId) {
        this.peerId = peerId;
    }
    
    public RoommateChoiceRequest(Long peerId, String message) {
        this.peerId = peerId;
        this.message = message;
    }
    
    public Long getPeerId() {
        return peerId;
    }
    
    public void setPeerId(Long peerId) {
        this.peerId = peerId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
