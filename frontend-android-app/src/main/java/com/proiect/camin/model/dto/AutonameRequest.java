package com.proiect.camin.model.dto;

public class AutonameRequest {
    private Integer limit;
    private Boolean dryRun = true; // Default to preview mode for safety
    
    public AutonameRequest() {}
    
    public AutonameRequest(Integer limit, Boolean dryRun) {
        this.limit = limit;
        this.dryRun = dryRun;
    }
    
    // Getters and setters
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
    
    public Boolean getDryRun() { return dryRun; }
    public void setDryRun(Boolean dryRun) { this.dryRun = dryRun; }
}
