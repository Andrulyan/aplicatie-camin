package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ForumCategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isLocked;
    private LocalDateTime createdAt;
}
