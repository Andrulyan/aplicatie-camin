package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventDto {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String location;
    private Integer capacity;
    private List<String> tags;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private Long signupCount;
    private String userSignupStatus; // GOING, INTERESTED, CANCELLED, null if not signed up
}
