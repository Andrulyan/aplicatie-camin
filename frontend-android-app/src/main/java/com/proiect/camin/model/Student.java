package com.proiect.camin.model;

import com.google.gson.annotations.SerializedName;

public class Student {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("fullName")
    private String fullName;
    
    @SerializedName("field")
    private String field;
    
    @SerializedName("studyLevel")
    private String studyLevel;
    
    @SerializedName("year")
    private Integer year;
    
    @SerializedName("fundingType")
    private String fundingType;
    
    @SerializedName("role")
    private String role;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("exemption")
    private String exemption;
    
    @SerializedName("exemptionPct")
    private Integer exemptionPct;
    
    // Default constructor for Gson
    public Student() {}
    
    public Student(Long id, String email, String fullName, String field, String studyLevel, 
                   Integer year, String fundingType, String role, String createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.fundingType = fundingType;
        this.role = role;
        this.createdAt = createdAt;
        this.exemption = "none"; // Default exemption
        this.exemptionPct = 0; // Default exemption percentage
    }
    
    public Student(Long id, String email, String fullName, String field, String studyLevel, 
                   Integer year, String fundingType, String role, String createdAt,
                   String exemption, Integer exemptionPct) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.fundingType = fundingType;
        this.role = role;
        this.createdAt = createdAt;
        this.exemption = exemption;
        this.exemptionPct = exemptionPct;
    }
    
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
    
    public String getExemption() {
        return exemption;
    }
    
    public void setExemption(String exemption) {
        this.exemption = exemption;
    }
    
    public Integer getExemptionPct() {
        return exemptionPct;
    }
    
    public void setExemptionPct(Integer exemptionPct) {
        this.exemptionPct = exemptionPct;
    }
    
    @Override
    public String toString() {
        return getFullName();
    }
}
