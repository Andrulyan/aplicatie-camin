package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSuggestionRequest {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @NotNull(message = "Start date/time is required")
    private LocalDateTime suggestedStartAt;
    
    @NotNull(message = "End date/time is required")
    private LocalDateTime suggestedEndAt;
    
    @Size(max = 255, message = "Location must not exceed 255 characters")
    private String location;
    
    private Integer capacity;
    
    private List<String> tags; // Will be converted to CSV
}
