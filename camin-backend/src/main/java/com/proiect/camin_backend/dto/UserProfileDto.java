package com.proiect.camin_backend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfileDto {
    private Long id;
    private String email;
    private String fullName;
    private String faculty;
    private String field;
    private String studyLevel;
    private Integer year;
    private String fundingType;
    private String gender;
    private String exemption;
    private Integer exemptionPct;
    private String role;
    private String createdAt;
    private Boolean mustChangePassword;
}
