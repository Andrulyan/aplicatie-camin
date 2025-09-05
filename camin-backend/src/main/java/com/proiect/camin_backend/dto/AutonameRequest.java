package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutonameRequest {
    @Min(value = 1, message = "Limit must be at least 1")
    private Integer limit;
    
    private Boolean dryRun = true; // Default to preview mode for safety
}
