package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;

public class HousingRequestDto {
    private Long id;
    private Long studentId;
    private String studentEmail;
    private String studentFullName;
    private String studentGender;
    private String dormPref1;
    private String dormPref2;
    private String dormPref3;
    private Integer roomSizePref;
    private String medicalNote;
    
    @SerializedName("status")
    private String status; // Using String instead of enum for simplicity
    
    private Integer backlogs;
    private Boolean continuity;
    private Boolean medicalPriority;
    
    @SerializedName("chooseOwnRoommate")
    private Boolean chooseOwnRoommate;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("updatedAt") 
    private String updatedAt;

    // Default constructor
    public HousingRequestDto() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    
    public String getStudentFullName() { return studentFullName; }
    public void setStudentFullName(String studentFullName) { this.studentFullName = studentFullName; }
    
    public String getStudentGender() { return studentGender; }
    public void setStudentGender(String studentGender) { this.studentGender = studentGender; }
    
    public String getDormPref1() { return dormPref1; }
    public void setDormPref1(String dormPref1) { this.dormPref1 = dormPref1; }
    
    public String getDormPref2() { return dormPref2; }
    public void setDormPref2(String dormPref2) { this.dormPref2 = dormPref2; }
    
    public String getDormPref3() { return dormPref3; }
    public void setDormPref3(String dormPref3) { this.dormPref3 = dormPref3; }
    
    public Integer getRoomSizePref() { return roomSizePref; }
    public void setRoomSizePref(Integer roomSizePref) { this.roomSizePref = roomSizePref; }
    
    public String getMedicalNote() { return medicalNote; }
    public void setMedicalNote(String medicalNote) { this.medicalNote = medicalNote; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getBacklogs() { return backlogs; }
    public void setBacklogs(Integer backlogs) { this.backlogs = backlogs; }
    
    public Boolean getContinuity() { return continuity; }
    public void setContinuity(Boolean continuity) { this.continuity = continuity; }
    
    public Boolean getMedicalPriority() { return medicalPriority; }
    public void setMedicalPriority(Boolean medicalPriority) { this.medicalPriority = medicalPriority; }
    
    public Boolean getChooseOwnRoommate() { return chooseOwnRoommate; }
    public void setChooseOwnRoommate(Boolean chooseOwnRoommate) { this.chooseOwnRoommate = chooseOwnRoommate; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    // Helper method for status display
    public String getStatusDisplay() {
        if (status == null) return "Necunoscut";
        switch (status.toUpperCase()) {
            case "DRAFT": return "Draft";
            case "SUBMITTED": return "Trimis";
            case "PROPOSED": return "Propus";
            case "ASSIGNED": return "Alocat";
            case "REJECTED": return "Respins";
            default: return status;
        }
    }
}
