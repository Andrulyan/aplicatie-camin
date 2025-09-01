package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.AnnouncementService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/admin/announcements")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "admin-announcement-controller", description = "Admin announcement operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnnouncementController {
    
    private final AnnouncementService announcementService;

    @GetMapping
    @Operation(summary = "Get all announcements (admin view)")
    public ResponseEntity<Page<AnnouncementDto>> getAllAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(announcementService.getAllAnnouncements(pageable));
    }

    @PostMapping
    @Operation(summary = "Create a new announcement")
    public ResponseEntity<AnnouncementDto> createAnnouncement(
            @RequestBody @Valid AnnouncementCreateRequest request) {
        
        AnnouncementDto announcement = announcementService.createAnnouncement(request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(announcement.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(announcement);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get announcement by ID (admin view)")
    public ResponseEntity<AnnouncementDto> getAnnouncementById(@PathVariable Long id) {
        return ResponseEntity.ok(announcementService.getAnnouncementById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an announcement")
    public ResponseEntity<AnnouncementDto> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody @Valid AnnouncementCreateRequest request) {
        
        AnnouncementDto announcement = announcementService.updateAnnouncement(id, request);
        return ResponseEntity.ok(announcement);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an announcement")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }
}
