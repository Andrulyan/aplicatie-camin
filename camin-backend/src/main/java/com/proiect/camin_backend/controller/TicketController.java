package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.service.TicketService;
import com.proiect.camin_backend.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Tickets", description = "Student ticket management endpoints")
public class TicketController {

    private final TicketService ticketService;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Create new ticket", description = "Students can create support tickets")
    @ApiResponse(responseCode = "201", description = "Ticket created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    public ResponseEntity<TicketDto> createTicket(
            @Valid @RequestBody TicketCreateDto createDto,
            Authentication authentication) {
        
        Long studentId = getUserIdFromAuth(authentication);
        TicketDto ticket = ticketService.createTicket(createDto, studentId);
        
        return ResponseEntity.status(201).body(ticket);
    }

    @GetMapping("/mine")
    @Operation(summary = "Get my tickets", description = "Retrieve student's own tickets with pagination")
    @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully")
    public ResponseEntity<Page<TicketDto>> getMyTickets(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 50)") @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        Long studentId = getUserIdFromAuth(authentication);
        Page<TicketDto> tickets = ticketService.getMyTickets(studentId, page, size);
        
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Retrieve specific ticket (owner or admin only)")
    @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully")
    @ApiResponse(responseCode = "403", description = "Access denied")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketDto> getTicketById(
            @PathVariable Long id,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuth(authentication);
        TicketDto ticket = ticketService.getTicketById(id, userId);
        
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Add comment to ticket", description = "Add comment to ticket (owner or admin only)")
    @ApiResponse(responseCode = "201", description = "Comment added successfully")
    @ApiResponse(responseCode = "403", description = "Access denied")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketCommentDto> addComment(
            @PathVariable Long id,
            @Valid @RequestBody TicketCommentCreateDto commentDto,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuth(authentication);
        TicketCommentDto comment = ticketService.addComment(id, commentDto, userId);
        
        return ResponseEntity.status(201).body(comment);
    }

    @PostMapping("/{id}/attachments")
    @Operation(summary = "Upload attachment", description = "Upload file attachment to ticket (owner or admin only)")
    @ApiResponse(responseCode = "201", description = "Attachment uploaded successfully")
    @ApiResponse(responseCode = "400", description = "Invalid file type or size")
    @ApiResponse(responseCode = "403", description = "Access denied")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketAttachmentDto> uploadAttachment(
            @PathVariable Long id,
            @Parameter(description = "File to upload (max 10MB, images and documents only)")
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuth(authentication);
        TicketAttachmentDto attachment = ticketService.uploadAttachment(id, file, userId);
        
        return ResponseEntity.status(201).body(attachment);
    }

    @GetMapping("/{ticketId}/attachments/{attachmentId}")
    @Operation(summary = "Download attachment", description = "Download ticket attachment (owner or admin only)")
    @ApiResponse(responseCode = "200", description = "File downloaded successfully")
    @ApiResponse(responseCode = "403", description = "Access denied")
    @ApiResponse(responseCode = "404", description = "Attachment not found")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuth(authentication);
        
        // Verify access to ticket first
        ticketService.getTicketById(ticketId, userId);
        
        // Find attachment and serve file
        // This is a simplified version - you'd want to implement proper attachment service
        try {
            // For now, return 501 Not Implemented - this would need full implementation
            return ResponseEntity.status(501).build();
        } catch (Exception e) {
            log.error("Error downloading attachment {}", attachmentId, e);
            return ResponseEntity.notFound().build();
        }
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
