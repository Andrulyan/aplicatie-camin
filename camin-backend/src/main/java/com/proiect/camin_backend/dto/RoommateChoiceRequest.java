package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoommateChoiceRequest {
    
    @NotNull(message = "Peer ID is required")
    private Long peerId;
    
    // Optional message or notes about the choice
    private String message;
}
