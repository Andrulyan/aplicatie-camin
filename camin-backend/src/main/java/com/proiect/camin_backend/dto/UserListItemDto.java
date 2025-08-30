package com.proiect.camin_backend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserListItemDto {
    private Long id;
    private String email;
    private String fullName;
    private String field;
    private String studyLevel; // L/M/D
    private Integer year;
    private String fundingType; // BUDGET/TAXA
    private String gender; // M/F
    private String exemption; // none, orfan1, orfan2, cadru_didactic, social
    private Integer exemptionPct; // 0..100
    private String role;
    private String createdAt;
}

