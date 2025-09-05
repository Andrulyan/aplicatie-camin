package com.proiect.camin.model.dto;

public class AiBatchCreateDto {
    private String dormId;
    private String gender;
    private String algorithm;
    
    public AiBatchCreateDto() {}
    
    public AiBatchCreateDto(String dormId, String gender, String algorithm) {
        this.dormId = dormId;
        this.gender = gender;
        this.algorithm = algorithm;
    }
    
    public String getDormId() { return dormId; }
    public void setDormId(String dormId) { this.dormId = dormId; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
}
