package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnnouncementDto {
    private Long id;
    private String title;
    private String body;
    private LocalDateTime publishedAt;
    private LocalDateTime expiresAt;
    private String audience;
    private LocalDateTime createdAt;
}
