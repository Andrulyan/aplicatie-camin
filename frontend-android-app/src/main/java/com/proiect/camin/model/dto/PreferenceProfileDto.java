package com.proiect.camin.model.dto;

public class PreferenceProfileDto {
    private Long studentId;
    private Integer cleanliness;
    private Integer quietHours;
    private Boolean smoker;
    private Integer acUsage;
    private Integer sociability;
    private Integer bedtime;
    private Integer wCleanliness;
    private Integer wQuietHours;
    private Integer wSmoker;
    private Integer wAcUsage;
    private Integer wSociability;
    private Integer wBedtime;

    // Default constructor
    public PreferenceProfileDto() {}

    // Constructor with all fields
    public PreferenceProfileDto(Long studentId, Integer cleanliness, Integer quietHours, Boolean smoker,
                               Integer acUsage, Integer sociability, Integer bedtime, Integer wCleanliness,
                               Integer wQuietHours, Integer wSmoker, Integer wAcUsage, Integer wSociability,
                               Integer wBedtime) {
        this.studentId = studentId;
        this.cleanliness = cleanliness;
        this.quietHours = quietHours;
        this.smoker = smoker;
        this.acUsage = acUsage;
        this.sociability = sociability;
        this.bedtime = bedtime;
        this.wCleanliness = wCleanliness;
        this.wQuietHours = wQuietHours;
        this.wSmoker = wSmoker;
        this.wAcUsage = wAcUsage;
        this.wSociability = wSociability;
        this.wBedtime = wBedtime;
    }

    // Getters and Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public Integer getCleanliness() { return cleanliness; }
    public void setCleanliness(Integer cleanliness) { this.cleanliness = cleanliness; }
    
    public Integer getQuietHours() { return quietHours; }
    public void setQuietHours(Integer quietHours) { this.quietHours = quietHours; }
    
    public Boolean getSmoker() { return smoker; }
    public void setSmoker(Boolean smoker) { this.smoker = smoker; }
    
    public Integer getAcUsage() { return acUsage; }
    public void setAcUsage(Integer acUsage) { this.acUsage = acUsage; }
    
    public Integer getSociability() { return sociability; }
    public void setSociability(Integer sociability) { this.sociability = sociability; }
    
    public Integer getBedtime() { return bedtime; }
    public void setBedtime(Integer bedtime) { this.bedtime = bedtime; }
    
    public Integer getWCleanliness() { return wCleanliness; }
    public void setWCleanliness(Integer wCleanliness) { this.wCleanliness = wCleanliness; }
    
    public Integer getWQuietHours() { return wQuietHours; }
    public void setWQuietHours(Integer wQuietHours) { this.wQuietHours = wQuietHours; }
    
    public Integer getWSmoker() { return wSmoker; }
    public void setWSmoker(Integer wSmoker) { this.wSmoker = wSmoker; }
    
    public Integer getWAcUsage() { return wAcUsage; }
    public void setWAcUsage(Integer wAcUsage) { this.wAcUsage = wAcUsage; }
    
    public Integer getWSociability() { return wSociability; }
    public void setWSociability(Integer wSociability) { this.wSociability = wSociability; }
    
    public Integer getWBedtime() { return wBedtime; }
    public void setWBedtime(Integer wBedtime) { this.wBedtime = wBedtime; }

    // Validation helper method
    public boolean isValid() {
        return isValidRange(cleanliness) && isValidRange(quietHours) &&
               isValidRange(acUsage) && isValidRange(sociability) && isValidRange(bedtime) &&
               isValidRange(wCleanliness) && isValidRange(wQuietHours) && isValidRange(wSmoker) &&
               isValidRange(wAcUsage) && isValidRange(wSociability) && isValidRange(wBedtime) &&
               smoker != null;
    }
    
    private boolean isValidRange(Integer value) {
        return value != null && value >= 1 && value <= 10;
    }
}
