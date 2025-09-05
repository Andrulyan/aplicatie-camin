package com.proiect.camin.model.dto;

public class RoomOccupantDto {
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String field;
    private String studyLevel;
    private Integer year;
    private String fundingType;
    private String assignedFrom;  // LocalDate as String for Android compatibility
    private String assignedTo;    // LocalDate as String for Android compatibility
    private boolean isActive;

    // Default constructor for Gson
    public RoomOccupantDto() {}

    // Getters and setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getStudyLevel() { return studyLevel; }
    public void setStudyLevel(String studyLevel) { this.studyLevel = studyLevel; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getFundingType() { return fundingType; }
    public void setFundingType(String fundingType) { this.fundingType = fundingType; }

    public String getAssignedFrom() { return assignedFrom; }
    public void setAssignedFrom(String assignedFrom) { this.assignedFrom = assignedFrom; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    // Helper method for display
    public String getDisplayInfo() {
        StringBuilder info = new StringBuilder(studentName);
        if (year != null && studyLevel != null) {
            info.append(" (").append(studyLevel).append(year).append(")");
        }
        if (field != null) {
            info.append(" - ").append(field);
        }
        return info.toString();
    }
}
