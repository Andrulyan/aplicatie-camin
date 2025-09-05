package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.validation.ValidEventDates;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ValidEventDates
public class EventCreateRequest {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;
    
    private String description;
    
    @NotNull(message = "Start date is required")
    private LocalDateTime startAt;
    
    @NotNull(message = "End date is required")
    private LocalDateTime endAt;
    
    @Size(max = 255, message = "Location must be at most 255 characters")
    private String location;
    
    private Integer capacity;
    
    private List<String> tags;
}
