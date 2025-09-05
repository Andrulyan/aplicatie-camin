package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.validation.ValidStudyLevelYear;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
@ValidStudyLevelYear
public class UserUpdateRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;
    
    private String faculty;
    private String field;
    
    private String studyLevel; // L/M/D
    
    @Min(value = 1, message = "Year must be at least 1")
    @Max(value = 6, message = "Year must be at most 6")
    private Integer year;
    
    private FundingType fundingType;
    private Gender gender;
    private String exemption;
    
    @Min(value = 0, message = "Exemption percentage must be at least 0")
    @Max(value = 100, message = "Exemption percentage must be at most 100")
    private Integer exemptionPct;
}
