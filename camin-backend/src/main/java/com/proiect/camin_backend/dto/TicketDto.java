package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.TicketPriority;
import com.proiect.camin_backend.model.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDto {

    private Long id;
    private String title;
    private String description;
    private String category;
    private TicketStatus status;
    private TicketPriority priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;

    // Student info
    private Long studentId;
    private String studentEmail;
    private String studentName;

    // Location info (optional)
    private Long dormId;
    private String dormName;
    private Long roomId;
    private String roomNumber;

    // Counts
    private int commentsCount;
    private int attachmentsCount;

    // Include comments and attachments for detailed view
    private List<TicketCommentDto> comments;
    private List<TicketAttachmentDto> attachments;
}
