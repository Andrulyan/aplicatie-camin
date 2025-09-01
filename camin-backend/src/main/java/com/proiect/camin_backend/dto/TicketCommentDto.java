package com.proiect.camin_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketCommentDto {

    private Long id;
    private Long ticketId;
    private String message;
    private LocalDateTime createdAt;

    // Author info
    private Long authorId;
    private String authorEmail;
    private String authorName;
    private String authorRole; // ADMIN or STUDENT
}
