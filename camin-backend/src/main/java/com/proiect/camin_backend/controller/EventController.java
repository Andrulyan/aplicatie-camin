package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.EventService;
import com.proiect.camin_backend.service.EventSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "event-controller", description = "Public event operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class EventController {
    
    private final EventService eventService;
    private final EventSuggestionService eventSuggestionService;

    @GetMapping
    @Operation(summary = "Get events with optional filters")
    public ResponseEntity<Page<EventDto>> getEvents(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Pageable pageable = PageRequest.of(page, size);
        Long userId = getCurrentUserId(userDetails);
        
        return ResponseEntity.ok(eventService.getEventsForUser(userId, from, to, tag, q, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID")
    public ResponseEntity<EventDto> getEventById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(eventService.getEventById(id, userId));
    }

    @PostMapping("/{id}/signup")
    @Operation(summary = "Sign up for an event")
    public ResponseEntity<EventSignupDto> signupForEvent(
            @PathVariable Long id,
            @RequestBody @Valid EventSignupRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getCurrentUserId(userDetails);
        EventSignupDto signup = eventService.signupForEvent(id, userId, request);
        
        return ResponseEntity.ok(signup);
    }

    @GetMapping("/{id}/signups")
    @Operation(summary = "Get event signups")
    public ResponseEntity<Page<EventSignupDto>> getEventSignups(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(eventService.getEventSignups(id, pageable));
    }

    @GetMapping("/my-signups")
    @Operation(summary = "Get user's event signups")
    public ResponseEntity<Page<EventSignupDto>> getMySignups(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Pageable pageable = PageRequest.of(page, size);
        Long userId = getCurrentUserId(userDetails);
        
        return ResponseEntity.ok(eventService.getUserSignups(userId, pageable));
    }

    // EVENT SUGGESTIONS ENDPOINTS

    @PostMapping("/suggestions")
    @Operation(summary = "Suggest a new event")
    public ResponseEntity<EventSuggestionDto> suggestEvent(
            @RequestBody @Valid EventSuggestionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = getCurrentUserId(userDetails);
        EventSuggestionDto suggestion = eventSuggestionService.createSuggestion(userId, request);
        
        return ResponseEntity.ok(suggestion);
    }

    @GetMapping("/suggestions/my")
    @Operation(summary = "Get my event suggestions")
    public ResponseEntity<Page<EventSuggestionDto>> getMySuggestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Pageable pageable = PageRequest.of(page, size);
        Long userId = getCurrentUserId(userDetails);
        
        return ResponseEntity.ok(eventSuggestionService.getUserSuggestions(userId, pageable));
    }

    // Helper method to get current user ID
    private Long getCurrentUserId(UserDetails userDetails) {
        // This is a simplified approach - in practice, you'd inject UserService
        // and get the user by email to retrieve the ID
        return 1L; // Placeholder - should be replaced with actual implementation
    }
}
