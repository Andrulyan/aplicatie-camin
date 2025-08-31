package com.proiect.camin.model.dto;

public class UserDto {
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
    private String gender;
    private String exemption;
    private Integer exemptionPct;
    private boolean mustChangePassword;
    
    // Default constructor for Gson
    public UserDto() {}
    
    // Constructor for backward compatibility
    public UserDto(Long id, String email, String role, String firstName, String lastName) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.fullName = firstName + " " + lastName;
        this.faculty = "IS"; // Default
        this.field = "IS"; // Default
        this.studyLevel = "L"; // Default
        this.year = 1; // Default
        this.fundingType = "buget"; // Default
        this.createdAt = ""; // Default
    }
    
    // Full constructor
    public UserDto(Long id, String email, String fullName, String faculty, String field, String studyLevel, Integer year, String fundingType, String role, String createdAt) {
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
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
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
    
    public boolean isMustChangePassword() {
        return mustChangePassword;
    }
    
    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
    
    // Legacy getters for backward compatibility
    public String getFirstName() {
        if (fullName != null && fullName.contains(" ")) {
            return fullName.substring(0, fullName.indexOf(" "));
        }
        return fullName;
    }
    
    public String getLastName() {
        if (fullName != null && fullName.contains(" ")) {
            return fullName.substring(fullName.indexOf(" ") + 1);
        }
        return "";
    }
    
    // Business methods
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
    
    public boolean isManager() {
        return "MANAGER".equals(role);
    }
    
    public boolean isStudent() {
        return "STUDENT".equals(role);
    }
}
