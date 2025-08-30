package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.model.Gender;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    private String email;
    private String password;
    private String fullName;
    private String faculty;
    private String field;
    private String studyLevel; // L/M/D
    private Integer year;
    private FundingType fundingType; // BUDGET/TAXA
    private Gender gender; // M/F
    private String exemption; // none, orfan1, orfan2, cadru_didactic, social
    private Integer exemptionPct; // 0..100
    private String role; // STUDENT/ADMIN (admin-only)
}
