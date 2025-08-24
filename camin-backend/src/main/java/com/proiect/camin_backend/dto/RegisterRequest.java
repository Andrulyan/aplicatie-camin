package com.proiect.camin_backend.dto;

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
    private String fundingType; // buget/taxa
    private String role; // STUDENT/ADMIN (admin-only)
}
