package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSignupRequest {
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "GOING|INTERESTED|CANCELLED", message = "Status must be GOING, INTERESTED, or CANCELLED")
    private String status;
}
