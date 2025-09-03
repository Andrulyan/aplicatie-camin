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
    
    // Constructors
    public StudentDirectoryDto() {}
    
    public StudentDirectoryDto(Long id, String fullName, String field, String studyLevel, 
                              Integer year, String gender, String dormName) {
        this.id = id;
        this.fullName = fullName;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.gender = gender;
        this.dormName = dormName;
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
    
    // Display methods
    public String getDisplayInfo() {
        StringBuilder sb = new StringBuilder();
        if (field != null && !field.isEmpty()) {
            sb.append(field).append(" ");
        }
        if (studyLevel != null && year != null) {
            sb.append(studyLevel).append(year);
        }
        return sb.toString().trim();
    }
    
    public String getDormDisplayName() {
        return dormName != null ? dormName : "Nu locuiește în cămin";
    }
    
    @Override
    public String toString() {
        return "StudentDirectoryDto{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", field='" + field + '\'' +
                ", studyLevel='" + studyLevel + '\'' +
                ", year=" + year +
                ", gender='" + gender + '\'' +
                ", dormName='" + dormName + '\'' +
                '}';
    }
}
