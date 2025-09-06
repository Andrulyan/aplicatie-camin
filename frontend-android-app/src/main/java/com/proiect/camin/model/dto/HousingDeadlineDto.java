package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;

public class HousingDeadlineDto {
    
    @SerializedName("deadline")
    private String deadline; // ISO date string from backend
    
    @SerializedName("formattedDeadline")
    private String formattedDeadline;
    
    @SerializedName("active")
    private boolean isActive;
    
    public HousingDeadlineDto() {}
    
    public HousingDeadlineDto(String deadline, String formattedDeadline, boolean isActive) {
        this.deadline = deadline;
        this.formattedDeadline = formattedDeadline;
        this.isActive = isActive;
    }
    
    public String getDeadline() {
        return deadline;
    }
    
    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }
    
    public String getFormattedDeadline() {
        return formattedDeadline;
    }
    
    public void setFormattedDeadline(String formattedDeadline) {
        this.formattedDeadline = formattedDeadline;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
}