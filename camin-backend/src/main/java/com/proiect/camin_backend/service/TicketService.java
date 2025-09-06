package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final UserRepository userRepository;
    private final DormRepository dormRepository;
    private final RoomRepository roomRepository;
    private final FileStorageService fileStorageService;

    // Rate limiting constants
    private static final int MAX_TICKETS_PER_HOUR = 5;
    private static final int MAX_OPEN_TICKETS_PER_STUDENT = 10;

    /**
     * Create a new ticket (Student only)
     */
    public TicketDto createTicket(TicketCreateDto createDto, Long studentId) {
        // Check rate limiting
        checkRateLimit(studentId);
        
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student not found"));

        if (!Role.STUDENT.equals(student.getRole())) {
            throw new AccessDeniedException("Only students can create tickets");
        }

        Ticket ticket = Ticket.builder()
            .student(student)
            .title(createDto.getTitle())
            .description(createDto.getDescription())
            .category(createDto.getCategory())
            .status(TicketStatus.OPEN)
            .priority(TicketPriority.MEDIUM)
            .build();

        // Set optional dorm and room if provided
        if (createDto.getDormId() != null) {
            Dorm dorm = dormRepository.findById(createDto.getDormId())
                .orElseThrow(() -> new EntityNotFoundException("Dorm not found"));
            ticket.setDorm(dorm);
        }

        if (createDto.getRoomId() != null) {
            Room room = roomRepository.findById(createDto.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found"));
            ticket.setRoom(room);
        }

        ticket = ticketRepository.save(ticket);
        log.info("Ticket created: {} by student {}", ticket.getId(), studentId);
        
        return mapToDto(ticket);
    }

    /**
     * Get student's own tickets
     */
    @Transactional(readOnly = true)
    public Page<TicketDto> getMyTickets(Long studentId, int page, int size) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student not found"));

        Pageable pageable = PageRequest.of(page, Math.min(size, 50)); // Max 50 per page
        Page<Ticket> tickets = ticketRepository.findByStudentOrderByCreatedAtDesc(student, pageable);
        
        return tickets.map(this::mapToDto);
    }

    /**
     * Get ticket by ID with access control
     */
    @Transactional(readOnly = true)
    public TicketDto getTicketById(Long ticketId, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Access control: students can only see their own tickets, admins can see all
        if (Role.STUDENT.equals(user.getRole()) && !ticket.getStudent().getId().equals(userId)) {
            throw new AccessDeniedException("You can only view your own tickets");
        }

        return mapToDtoWithDetails(ticket);
    }

    /**
     * Add comment to ticket
     */
    public TicketCommentDto addComment(Long ticketId, TicketCommentCreateDto commentDto, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Access control: students can only comment on their own tickets, admins can comment on all
        if (Role.STUDENT.equals(user.getRole()) && !ticket.getStudent().getId().equals(userId)) {
            throw new AccessDeniedException("You can only comment on your own tickets");
        }

        TicketComment comment = TicketComment.builder()
            .ticket(ticket)
            .author(user)
            .message(commentDto.getMessage())
            .build();

        comment = commentRepository.save(comment);
        log.info("Comment added to ticket {} by user {}", ticketId, userId);

        return mapCommentToDto(comment);
    }

    /**
     * Upload attachment to ticket
     */
    public TicketAttachmentDto uploadAttachment(Long ticketId, MultipartFile file, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Access control: students can only upload to their own tickets, admins can upload to all
        if (Role.STUDENT.equals(user.getRole()) && !ticket.getStudent().getId().equals(userId)) {
            throw new AccessDeniedException("You can only upload to your own tickets");
        }

        // Validate file
        if (!fileStorageService.isValidFileType(file.getContentType(), file.getOriginalFilename())) {
            throw new IllegalArgumentException("Invalid file type. Only images and documents are allowed.");
        }

        if (!fileStorageService.isValidFileSize(file.getSize())) {
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }

        // Store file
        String storageKey = fileStorageService.storeTicketFile(file, ticketId);

        TicketAttachment attachment = TicketAttachment.builder()
            .ticket(ticket)
            .filename(file.getOriginalFilename())
            .contentType(file.getContentType())
            .size(file.getSize())
            .storageKey(storageKey)
            .build();

        attachment = attachmentRepository.save(attachment);
        log.info("Attachment uploaded to ticket {} by user {}: {}", ticketId, userId, attachment.getFilename());

        return mapAttachmentToDto(attachment);
    }

    /**
     * Download attachment from ticket
     */
    public ResponseEntity<Resource> downloadAttachment(Long ticketId, Long attachmentId, Long userId) {
        // Verify access to ticket first
        getTicketById(ticketId, userId);
        
        // Find attachment
        TicketAttachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new EntityNotFoundException("Attachment not found"));
        
        // Verify attachment belongs to this ticket
        if (!attachment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Attachment does not belong to this ticket");
        }
        
        // Load file resource
        Resource resource = fileStorageService.loadFileAsResource(attachment.getStorageKey());
        
        // Determine content type
        String contentType = attachment.getContentType();
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                   "attachment; filename=\"" + attachment.getFilename() + "\"")
            .body(resource);
    }

    /**
     * Admin: Get all tickets with filters
     */
    @Transactional(readOnly = true)
    public Page<TicketDto> getAllTickets(TicketStatus status, String category, Long dormId, 
                                        Long roomId, String studentEmail, LocalDateTime from, 
                                        LocalDateTime to, int page, int size, Long adminId) {
        
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!Role.ADMIN.equals(admin.getRole())) {
            throw new AccessDeniedException("Only admins can view all tickets");
        }

        Pageable pageable = PageRequest.of(page, Math.min(size, 100)); // Max 100 per page for admin
        Page<Ticket> tickets = ticketRepository.findTicketsWithFilters(
            status, category, dormId, roomId, studentEmail, from, to, pageable);
        
        return tickets.map(this::mapToDto);
    }

    /**
     * Admin: Update ticket status
     */
    public TicketDto updateTicketStatus(Long ticketId, TicketStatusUpdateDto statusDto, Long adminId) {
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!Role.ADMIN.equals(admin.getRole())) {
            throw new AccessDeniedException("Only admins can update ticket status");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        ticket.updateStatus(statusDto.getStatus());
        ticket = ticketRepository.save(ticket);
        
        log.info("Ticket {} status updated to {} by admin {}", ticketId, statusDto.getStatus(), adminId);
        
        return mapToDto(ticket);
    }

    /**
     * Get tickets for CSV export (Admin only)
     */
    @Transactional(readOnly = true)
    public List<TicketDto> getTicketsForExport(TicketStatus status, Long adminId) {
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!Role.ADMIN.equals(admin.getRole())) {
            throw new AccessDeniedException("Only admins can export tickets");
        }

        LocalDateTime since = LocalDateTime.now().minusDays(90); // Last 90 days
        Pageable pageable = PageRequest.of(0, 1000); // Limit to 1000 records for export
        
        Page<Ticket> tickets = ticketRepository.findTicketsForExport(since, status, pageable);
        return tickets.getContent().stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    // Rate limiting check
    private void checkRateLimit(Long studentId) {
        // Check max tickets per hour
        LocalDateTime hourAgo = LocalDateTime.now().minusHours(1);
        long ticketsInLastHour = ticketRepository.countTicketsByStudentSince(studentId, hourAgo);
        
        if (ticketsInLastHour >= MAX_TICKETS_PER_HOUR) {
            throw new IllegalStateException("Rate limit exceeded. Maximum " + MAX_TICKETS_PER_HOUR + " tickets per hour.");
        }

        // Check max open tickets
        long openTickets = ticketRepository.countOpenTicketsByStudent(studentId);
        if (openTickets >= MAX_OPEN_TICKETS_PER_STUDENT) {
            throw new IllegalStateException("Too many open tickets. Maximum " + MAX_OPEN_TICKETS_PER_STUDENT + " open tickets allowed.");
        }
    }

    // DTO mapping methods
    private TicketDto mapToDto(Ticket ticket) {
        return TicketDto.builder()
            .id(ticket.getId())
            .title(ticket.getTitle())
            .description(ticket.getDescription())
            .category(ticket.getCategory())
            .status(ticket.getStatus())
            .priority(ticket.getPriority())
            .createdAt(ticket.getCreatedAt())
            .updatedAt(ticket.getUpdatedAt())
            .closedAt(ticket.getClosedAt())
            .studentId(ticket.getStudent().getId())
            .studentEmail(ticket.getStudent().getEmail())
            .studentName(ticket.getStudent().getFullName())
            .dormId(ticket.getDorm() != null ? ticket.getDorm().getId() : null)
            .dormName(ticket.getDorm() != null ? ticket.getDorm().getName() : null)
            .roomId(ticket.getRoom() != null ? ticket.getRoom().getId() : null)
            .roomNumber(ticket.getRoom() != null ? ticket.getRoom().getNumber() : null)
            .commentsCount(ticket.getComments().size())
            .attachmentsCount(ticket.getAttachments().size())
            .build();
    }

    private TicketDto mapToDtoWithDetails(Ticket ticket) {
        TicketDto dto = mapToDto(ticket);
        dto.setComments(ticket.getComments().stream()
            .map(this::mapCommentToDto)
            .collect(Collectors.toList()));
        dto.setAttachments(ticket.getAttachments().stream()
            .map(this::mapAttachmentToDto)
            .collect(Collectors.toList()));
        return dto;
    }

    private TicketCommentDto mapCommentToDto(TicketComment comment) {
        return TicketCommentDto.builder()
            .id(comment.getId())
            .ticketId(comment.getTicket().getId())
            .message(comment.getMessage())
            .createdAt(comment.getCreatedAt())
            .authorId(comment.getAuthor().getId())
            .authorEmail(comment.getAuthor().getEmail())
            .authorName(comment.getAuthor().getFullName())
            .authorRole(comment.getAuthor().getRole().toString())
            .build();
    }

    private TicketAttachmentDto mapAttachmentToDto(TicketAttachment attachment) {
        return TicketAttachmentDto.builder()
            .id(attachment.getId())
            .ticketId(attachment.getTicket().getId())
            .filename(attachment.getFilename())
            .contentType(attachment.getContentType())
            .size(attachment.getSize())
            .uploadedAt(attachment.getUploadedAt())
            .downloadUrl("/api/v1/tickets/" + attachment.getTicket().getId() + "/attachments/" + attachment.getId())
            .build();
    }

    /**
     * Admin: Get ticket by ID (for admin management)
     */
    public TicketDto findByIdAsDto(Long ticketId, Long adminId) {
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new EntityNotFoundException("Admin not found"));

        if (!Role.ADMIN.equals(admin.getRole())) {
            throw new AccessDeniedException("Only admins can access this endpoint");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        return mapToDto(ticket);
    }

    /**
     * Admin: Get comments for a ticket
     */
    public List<TicketCommentDto> getCommentsForTicket(Long ticketId, Long adminId) {
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new EntityNotFoundException("Admin not found"));

        if (!Role.ADMIN.equals(admin.getRole())) {
            throw new AccessDeniedException("Only admins can access this endpoint");
        }

        // Get ticket entity
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

        List<TicketComment> comments = commentRepository.findByTicketOrderByCreatedAtAsc(ticket);
        return comments.stream()
                .map(this::mapCommentToDto)
                .collect(java.util.stream.Collectors.toList());
    }
}
