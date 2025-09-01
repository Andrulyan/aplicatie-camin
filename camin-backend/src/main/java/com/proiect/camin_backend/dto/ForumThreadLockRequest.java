package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ForumThreadLockRequest {
    
    @NotNull(message = "Locked status is required")
    private Boolean locked;
}
