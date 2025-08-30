package com.proiect.camin.model.dto;

public class UserProfileDto {
    private Long id;
    private String email;
    private String fullName;
    private String faculty;
    private String field;
    private String studyLevel;
    private Integer year;
    private String fundingType;
    private String role;
    private String createdAt;
    
    // Default constructor for Gson
    public UserProfileDto() {}
    
    // Full constructor
    public UserProfileDto(Long id, String email, String fullName, String faculty, String field, 
                         String studyLevel, Integer year, String fundingType, String role, String createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.faculty = faculty;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.fundingType = fundingType;
        this.role = role;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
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
    
    public String getFundingType() {
        return fundingType;
    }
    
    public void setFundingType(String fundingType) {
        this.fundingType = fundingType;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
