package com.proiect.camin.model.dto;

import java.time.LocalDateTime;

public class HousingDeadlineDto {
    private LocalDateTime deadline;
    private boolean isPassed;
    
    public HousingDeadlineDto() {}
    
    public HousingDeadlineDto(LocalDateTime deadline, boolean isPassed) {
        this.deadline = deadline;
        this.isPassed = isPassed;
    }
    
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    
    public boolean isPassed() { return isPassed; }
    public void setPassed(boolean isPassed) { this.isPassed = isPassed; }
}
