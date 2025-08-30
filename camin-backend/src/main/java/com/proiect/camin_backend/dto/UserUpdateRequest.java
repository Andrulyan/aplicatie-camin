package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.model.Gender;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String fullName;
    private String email;
    private String faculty;
    private String field;
    private String studyLevel;
    private Integer year;
    private FundingType fundingType;
    private Gender gender;
    private String exemption;
    private Integer exemptionPct;
}
