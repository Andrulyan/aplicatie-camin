package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomOccupantDto {
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String field;
    private String studyLevel;
    private Integer year;
    private String fundingType;
    private LocalDate assignedFrom;
    private LocalDate assignedTo;
    private boolean isActive;
}
