package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.service.ForumService;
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
import java.util.List;

@RestController
@RequestMapping("/api/v1/forum")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "forum-controller", description = "Forum operations for students")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class ForumController {
    
    private final ForumService forumService;
    private final UserRepository userRepository;

    @GetMapping("/categories")
    @Operation(summary = "Get all forum categories")
    public ResponseEntity<List<ForumCategoryDto>> getCategories() {
        return ResponseEntity.ok(forumService.getAllCategories());
    }

    @GetMapping("/categories/{id}/threads")
    @Operation(summary = "Get threads by category")
    public ResponseEntity<Page<ForumThreadDto>> getThreadsByCategory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(forumService.getThreadsByCategory(id, pageable));
    }

    @PostMapping("/categories/{id}/threads")
    @Operation(summary = "Create a new thread in category")
    public ResponseEntity<ForumThreadDto> createThread(
            @PathVariable Long id,
            @RequestBody @Valid ForumThreadCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // Get user ID from email - would need UserService to get full user
        // For now, using a simplified approach
        ForumThreadDto thread = forumService.createThread(id, getCurrentUserId(userDetails), request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{threadId}")
                .buildAndExpand(thread.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(thread);
    }

    @GetMapping("/threads/{id}/posts")
    @Operation(summary = "Get posts by thread")
    public ResponseEntity<Page<ForumPostDto>> getPostsByThread(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(forumService.getPostsByThread(id, pageable));
    }

    @PostMapping("/threads/{id}/posts")
    @Operation(summary = "Create a new post in thread")
    public ResponseEntity<ForumPostDto> createPost(
            @PathVariable Long id,
            @RequestBody @Valid ForumPostCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        ForumPostDto post = forumService.createPost(id, getCurrentUserId(userDetails), request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{postId}")
                .buildAndExpand(post.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(post);
    }

    // Helper method to get current user ID
    private Long getCurrentUserId(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
        return user.getId();
    }
}
