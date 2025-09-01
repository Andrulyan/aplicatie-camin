package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/admin/events")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "admin-event-controller", description = "Admin event operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEventController {
    
    private final EventService eventService;

    @GetMapping
    @Operation(summary = "Get all events (admin view)")
    public ResponseEntity<Page<EventDto>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(eventService.getUpcomingEvents(pageable));
    }

    @PostMapping
    @Operation(summary = "Create a new event")
    public ResponseEntity<EventDto> createEvent(
            @RequestBody @Valid EventCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long createdBy = getCurrentUserId(userDetails);
        EventDto event = eventService.createEvent(createdBy, request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(event.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(event);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID (admin view)")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id, null));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an event")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable Long id,
            @RequestBody @Valid EventCreateRequest request) {
        
        EventDto event = eventService.updateEvent(id, request);
        return ResponseEntity.ok(event);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an event")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    // Helper method to get current user ID
    private Long getCurrentUserId(UserDetails userDetails) {
        // This is a simplified approach - in practice, you'd inject UserService
        // and get the user by email to retrieve the ID
        return 1L; // Placeholder - should be replaced with actual implementation
    }
}
