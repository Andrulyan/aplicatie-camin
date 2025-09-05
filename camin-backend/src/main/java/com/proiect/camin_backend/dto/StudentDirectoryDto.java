package com.proiect.camin_backend.dto;

import lombok.*;

/**
 * GDPR-safe DTO for student directory listing.
 * Only contains public information suitable for student networking.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentDirectoryDto {
    private Long id;
    private String fullName;
    private String faculty;  // ACS, etc.
    private String field;    // CTI, IS, etc.
    private String studyLevel; // L/M/D
    private Integer year;
    private String gender; // M/F
    private String dormName; // Can be null if no active assignment
    private String roomNumber; // Can be null if no active assignment
}
