package com.proiect.camin_backend.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PreferenceProfileDto {
    
    private Long studentId;
    
    @Min(value = 1, message = "Cleanliness must be between 1 and 10")
    @Max(value = 10, message = "Cleanliness must be between 1 and 10")
    private Integer cleanliness;
    
    @Min(value = 1, message = "Quiet hours must be between 1 and 10")
    @Max(value = 10, message = "Quiet hours must be between 1 and 10")
    private Integer quietHours;
    
    private Boolean smoker;
    
    @Min(value = 1, message = "AC usage must be between 1 and 10")
    @Max(value = 10, message = "AC usage must be between 1 and 10")
    private Integer acUsage;
    
    @Min(value = 1, message = "Sociability must be between 1 and 10")
    @Max(value = 10, message = "Sociability must be between 1 and 10")
    private Integer sociability;
    
    @Min(value = 1, message = "Bedtime must be between 1 and 10")
    @Max(value = 10, message = "Bedtime must be between 1 and 10")
    private Integer bedtime;
    
    @Min(value = 1, message = "Cleanliness weight must be between 1 and 10")
    @Max(value = 10, message = "Cleanliness weight must be between 1 and 10")
    private Integer wCleanliness;
    
    @Min(value = 1, message = "Quiet hours weight must be between 1 and 10")
    @Max(value = 10, message = "Quiet hours weight must be between 1 and 10")
    private Integer wQuietHours;
    
    @Min(value = 1, message = "Smoker weight must be between 1 and 10")
    @Max(value = 10, message = "Smoker weight must be between 1 and 10")
    private Integer wSmoker;
    
    @Min(value = 1, message = "AC usage weight must be between 1 and 10")
    @Max(value = 10, message = "AC usage weight must be between 1 and 10")
    private Integer wAcUsage;
    
    @Min(value = 1, message = "Sociability weight must be between 1 and 10")
    @Max(value = 10, message = "Sociability weight must be between 1 and 10")
    private Integer wSociability;
    
    @Min(value = 1, message = "Bedtime weight must be between 1 and 10")
    @Max(value = 10, message = "Bedtime weight must be between 1 and 10")
    private Integer wBedtime;
}
