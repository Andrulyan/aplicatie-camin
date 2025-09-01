package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnnouncementCreateRequest {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;
    
    @NotBlank(message = "Body is required")
    private String body;
    
    @NotNull(message = "Published date is required")
    private LocalDateTime publishedAt;
    
    private LocalDateTime expiresAt;
    
    @Size(max = 20, message = "Audience must be at most 20 characters")
    private String audience; // ALL, DORM, YEAR
}
