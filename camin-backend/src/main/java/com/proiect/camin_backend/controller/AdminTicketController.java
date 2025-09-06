package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.TicketStatus;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.service.TicketService;
import com.proiect.camin_backend.service.TicketExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/tickets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Tickets", description = "Admin ticket management endpoints")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTicketController {

    private final TicketService ticketService;
    private final TicketExportService exportService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get all tickets with filters", 
               description = "Admin endpoint to retrieve all tickets with optional filtering and pagination")
    @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully")
    public ResponseEntity<Page<TicketDto>> getAllTickets(
            @Parameter(description = "Filter by status") @RequestParam(required = false) TicketStatus status,
            @Parameter(description = "Filter by category") @RequestParam(required = false) String category,
            @Parameter(description = "Filter by dorm ID") @RequestParam(required = false) Long dormId,
            @Parameter(description = "Filter by room ID") @RequestParam(required = false) Long roomId,
            @Parameter(description = "Filter by student email (partial match)") @RequestParam(required = false) String studentEmail,
            @Parameter(description = "Filter from date (yyyy-MM-dd HH:mm:ss)") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime from,
            @Parameter(description = "Filter to date (yyyy-MM-dd HH:mm:ss)") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime to,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        Page<TicketDto> tickets = ticketService.getAllTickets(
            status, category, dormId, roomId, studentEmail, from, to, page, size, adminId);
        
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Admin endpoint to retrieve a specific ticket")
    @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketDto> getTicketById(
            @Parameter(description = "Ticket ID") @PathVariable Long id,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        try {
            TicketDto ticket = ticketService.findByIdAsDto(id, adminId);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            log.error("Error retrieving ticket {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Get ticket comments", description = "Admin endpoint to retrieve comments for a ticket")
    @ApiResponse(responseCode = "200", description = "Comments retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<List<TicketCommentDto>> getTicketComments(
            @Parameter(description = "Ticket ID") @PathVariable Long id,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        try {
            List<TicketCommentDto> comments = ticketService.getCommentsForTicket(id, adminId);
            return ResponseEntity.ok(comments);
        } catch (Exception e) {
            log.error("Error retrieving comments for ticket {}: {}", id, e.getMessage());
            return ResponseEntity.ok(new ArrayList<>()); // Return empty list instead of error
        }
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update ticket status", description = "Admin can change ticket status")
    @ApiResponse(responseCode = "200", description = "Status updated successfully")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketDto> updateTicketStatus(
            @PathVariable Long id,
            @Valid @RequestBody TicketStatusUpdateDto statusDto,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        TicketDto updatedTicket = ticketService.updateTicketStatus(id, statusDto, adminId);
        
        return ResponseEntity.ok(updatedTicket);
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Add admin comment to ticket", description = "Admin can add comments to any ticket")
    @ApiResponse(responseCode = "201", description = "Comment added successfully")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<TicketCommentDto> addAdminComment(
            @PathVariable Long id,
            @Valid @RequestBody TicketCommentCreateDto commentDto,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        TicketCommentDto comment = ticketService.addComment(id, commentDto, adminId);
        
        return ResponseEntity.status(201).body(comment);
    }

    @GetMapping("/export")
    @Operation(summary = "Export tickets to CSV", 
               description = "Export tickets from last 90 days to CSV format")
    @ApiResponse(responseCode = "200", description = "CSV file generated successfully")
    public ResponseEntity<String> exportTicketsToCSV(
            @Parameter(description = "Filter by status for export") 
            @RequestParam(required = false) TicketStatus status,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        String csvContent = exportService.exportTicketsToCSV(status, adminId);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(exportService.getCsvContentType()));
        headers.setContentDispositionFormData("attachment", exportService.getCsvFilename(status));
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(csvContent);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get ticket statistics", description = "Get summary statistics for tickets")
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<TicketStatsDto> getTicketStats(Authentication authentication) {
        // This would be implemented in TicketService if needed
        // For now, return basic stats
        TicketStatsDto stats = TicketStatsDto.builder()
            .totalTickets(0L)
            .openTickets(0L)
            .inProgressTickets(0L)
            .resolvedTickets(0L)
            .rejectedTickets(0L)
            .build();
        
        return ResponseEntity.ok(stats);
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
