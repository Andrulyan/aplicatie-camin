package com.proiect.camin.model.dto;

public class RegisterReq {
    private String email;
    private String password;
    private String fullName;
    private String faculty;
    private String field;
    private String studyLevel; // L/M/D
    private Integer year;
    private String fundingType; // buget/taxa
    private String role; // STUDENT/ADMIN (admin-only)
    
    // Default constructor for Gson
    public RegisterReq() {}
    
    // Constructor for student registration
    public RegisterReq(String email, String password, String fullName, String faculty, String field, String studyLevel, Integer year, String fundingType) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.faculty = faculty;
        this.field = field;
        this.studyLevel = studyLevel;
        this.year = year;
        this.fundingType = fundingType;
        this.role = "STUDENT";
    }
    
    // Constructor for admin registration
    public RegisterReq(String email, String password, String fullName, String faculty, String field, String studyLevel, Integer year, String fundingType, String role) {
        this(email, password, fullName, faculty, field, studyLevel, year, fundingType);
        this.role = role;
    }
    
    // Legacy constructor for backward compatibility
    public RegisterReq(String firstName, String lastName, String email, String password, String confirmPassword, String gender) {
        this.email = email;
        this.password = password;
        this.fullName = firstName + " " + lastName;
        this.faculty = "IS"; // Default faculty
        this.field = "IS"; // Default field
        this.studyLevel = "L"; // Default study level
        this.year = 1; // Default year
        this.fundingType = "buget"; // Default funding type
        this.role = "STUDENT";
    }
    
    // Getters and Setters
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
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
    
    public String getConfirmPassword() {
        return password; // For backward compatibility
    }
    
    public String getGender() {
        return "N/A"; // Not used in backend
    }
}
