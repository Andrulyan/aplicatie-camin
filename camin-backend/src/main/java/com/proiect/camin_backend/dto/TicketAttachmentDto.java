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
public class TicketAttachmentDto {

    private Long id;
    private Long ticketId;
    private String filename;
    private String contentType;
    private Long size;
    private LocalDateTime uploadedAt;
    
    // Download URL or storage key (for authorized access)
    private String downloadUrl;
}
