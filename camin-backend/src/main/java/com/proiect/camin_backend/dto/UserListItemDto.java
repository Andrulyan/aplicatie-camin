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
    private String fundingType; // buget/taxa
    private String role;
    private String createdAt;
}

