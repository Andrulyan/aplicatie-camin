package com.proiect.camin.model.dto;

import com.google.gson.annotations.SerializedName;

/**
 * GDPR-safe DTO for student directory listing.
 * Only contains public information suitable for student networking.
 */
public class StudentDirectoryDto {
    
    @SerializedName("id")
    private Long id;
    
    @SerializedName("fullName")
    private String fullName;
    
    @SerializedName("faculty")
    private String faculty;
    
    @SerializedName("field")
    private String field;
    
    @SerializedName("studyLevel")
    private String studyLevel; // L/M/D
    
    @SerializedName("year")
    private Integer year;
    
    @SerializedName("gender")
    private String gender; // M/F
    
    @SerializedName("dormName")
    private String dormName; // Can be null if no active assignment
    
    @SerializedName("roomNumber")
    private String roomNumber; // Can be null if no active assignment
    
    // Constructors
    public StudentDirectoryDto() {}
    
    public StudentDirectoryDto(Long id, String fullName, String faculty, String field, String studyLevel, 
                              Integer year, String gender, String dormName, String roomNumber) {
        this.id = id;
        this.fullName = fullName;
        this.faculty = faculty;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.gender = gender;
        this.dormName = dormName;
        this.roomNumber = roomNumber;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getFaculty() {
        return faculty;
    }
    
    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }
    
    public String getField() {
        return field;
    }
    
    public void setField(String field) {
        this.field = field;
    }
    
    public String getStudyLevel() {
        return studyLevel;
    }
    
    public void setStudyLevel(String studyLevel) {
        this.studyLevel = studyLevel;
    }
    
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getDormName() {
        return dormName;
    }
    
    public void setDormName(String dormName) {
        this.dormName = dormName;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    // Display methods
    public String getDisplayInfo() {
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
    
    public String getDormDisplayName() {
        if (dormName != null) {
            if (roomNumber != null) {
                return dormName + " - Camera " + roomNumber;
            } else {
                return dormName;
            }
        }
        return "Nu locuiește în cămin";
    }
    
    @Override
    public String toString() {
        return "StudentDirectoryDto{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", faculty='" + faculty + '\'' +
                ", field='" + field + '\'' +
                ", studyLevel='" + studyLevel + '\'' +
                ", year=" + year +
                ", gender='" + gender + '\'' +
                ", dormName='" + dormName + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                '}';
    }
}
