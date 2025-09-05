package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;

/**
 * GDPR-safe DTO for student profile view
 */
public class StudentProfileDto {
    
    @SerializedName("id")
    private Long id;
    
    @SerializedName("fullName")
    private String fullName;
    
    @SerializedName("faculty")
    private String faculty;
    
    @SerializedName("field")
    private String field;
    
    @SerializedName("studyLevel")
    private String studyLevel;
    
    @SerializedName("year")
    private Integer year;
    
    @SerializedName("gender")
    private String gender;
    
    @SerializedName("dormName")
    private String dormName;
    
    @SerializedName("roomNumber")
    private String roomNumber;
    
    @SerializedName("hasActiveAssignment")
    private boolean hasActiveAssignment;
    
    @SerializedName("memberSince")
    private String memberSince; // ISO format string
    
    // Constructors
    public StudentProfileDto() {}
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getStudyLevel() { return studyLevel; }
    public void setStudyLevel(String studyLevel) { this.studyLevel = studyLevel; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDormName() { return dormName; }
    public void setDormName(String dormName) { this.dormName = dormName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public boolean isHasActiveAssignment() { return hasActiveAssignment; }
    public void setHasActiveAssignment(boolean hasActiveAssignment) { this.hasActiveAssignment = hasActiveAssignment; }

    public String getMemberSince() { return memberSince; }
    public void setMemberSince(String memberSince) { this.memberSince = memberSince; }
    
    // Display helper methods
    public String getAcademicInfo() {
        StringBuilder sb = new StringBuilder();
        if (faculty != null && !faculty.isEmpty()) {
            sb.append(faculty).append(" • ");
        }
        if (field != null && !field.isEmpty()) {
            sb.append(field).append(" ");
        }
        if (studyLevel != null && year != null) {
            sb.append(studyLevel).append(year);
        }
        return sb.toString().trim();
    }
    
    public String getDormRoomInfo() {
        if (hasActiveAssignment && dormName != null) {
            if (roomNumber != null) {
                return dormName + " - Camera " + roomNumber;
            } else {
                return dormName;
            }
        }
        return "Nu locuiește în cămin";
    }
}
