package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ForumThreadPinRequest {
    
    @NotNull(message = "Pinned status is required")
    private Boolean pinned;
}
