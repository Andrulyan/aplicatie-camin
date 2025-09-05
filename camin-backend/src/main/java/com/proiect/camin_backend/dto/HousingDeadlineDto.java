package com.proiect.camin_backend.dto;

import lombok.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HousingDeadlineDto {
    
    @NotNull(message = "Deadline is required")
    private LocalDateTime deadline;
    
    private boolean isPassed;
}
