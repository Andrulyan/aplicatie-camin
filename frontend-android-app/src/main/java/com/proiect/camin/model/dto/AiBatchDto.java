package com.proiect.camin.model.dto;

import java.time.LocalDateTime;

public class AiBatchDto {
    private Long id;
    private String dormId;
    private String gender;
    private String algorithm;
    private String status;
    private Integer proposalCount;
    private Integer acceptedCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public AiBatchDto() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getDormId() { return dormId; }
    public void setDormId(String dormId) { this.dormId = dormId; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getProposalCount() { return proposalCount; }
    public void setProposalCount(Integer proposalCount) { this.proposalCount = proposalCount; }
    
    public Integer getAcceptedCount() { return acceptedCount; }
    public void setAcceptedCount(Integer acceptedCount) { this.acceptedCount = acceptedCount; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
