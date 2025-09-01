package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.ForumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/forum")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "admin-forum-controller", description = "Admin forum operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminForumController {
    
    private final ForumService forumService;

    @PutMapping("/threads/{id}/lock")
    @Operation(summary = "Lock or unlock a forum thread")
    public ResponseEntity<ForumThreadDto> lockThread(
            @PathVariable Long id,
            @RequestBody @Valid ForumThreadLockRequest request) {
        
        ForumThreadDto thread = forumService.lockThread(id, request.getLocked());
        return ResponseEntity.ok(thread);
    }

    @PutMapping("/threads/{id}/pin")
    @Operation(summary = "Pin or unpin a forum thread")
    public ResponseEntity<ForumThreadDto> pinThread(
            @PathVariable Long id,
            @RequestBody @Valid ForumThreadPinRequest request) {
        
        ForumThreadDto thread = forumService.pinThread(id, request.getPinned());
        return ResponseEntity.ok(thread);
    }
}
