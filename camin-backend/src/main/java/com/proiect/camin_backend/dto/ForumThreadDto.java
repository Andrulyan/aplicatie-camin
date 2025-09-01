package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ForumThreadDto {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private Long authorId;
    private String authorName;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isLocked;
    private Boolean isPinned;
    private Long postCount;
}
