package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSuggestionDto {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime suggestedStartAt;
    private LocalDateTime suggestedEndAt;
    private String location;
    private Integer capacity;
    private List<String> tags;
    private String status; // PENDING, APPROVED, REJECTED
    private String adminNotes;
    private Long suggestedBy;
    private String suggestedByName;
    private Long reviewedBy;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    private Long createdEventId;
    private LocalDateTime createdAt;
}
