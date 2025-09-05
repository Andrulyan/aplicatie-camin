package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for student profile view - GDPR safe public information
 * Used when viewing another student's profile
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentProfileDto {
    private Long id;
    private String fullName;
    private String faculty;
    private String field;
    private String studyLevel; // L/M/D
    private Integer year;
    private String gender; // M/F (for appropriate dorm matching)
    
    // Current room assignment info (public)
    private String dormName;
    private String roomNumber;
    
    // Basic availability info for networking
    private boolean hasActiveAssignment;
    private LocalDateTime memberSince; // Account creation date
    
    // Privacy note: Email, phone, exemption details, etc. are NOT included
    // for privacy/GDPR compliance in public student directory
}
