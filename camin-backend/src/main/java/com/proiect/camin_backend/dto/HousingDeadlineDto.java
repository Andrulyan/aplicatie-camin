package com.proiect.camin_backend.dto;

import lombok.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HousingDeadlineDto {
    
    @NotNull(message = "Deadline cannot be null")
    private LocalDateTime deadline;
    
    private String formattedDeadline;
    
    private boolean isActive;
}