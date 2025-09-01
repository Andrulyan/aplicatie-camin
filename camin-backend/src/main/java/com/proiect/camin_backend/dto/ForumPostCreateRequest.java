package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ForumPostCreateRequest {
    
    @NotNull(message = "Thread ID is required")
    private Long threadId;
    
    @NotBlank(message = "Content is required")
    private String content;
}
