package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.DormCreateRequest;
import com.proiect.camin_backend.dto.DormDto;
import com.proiect.camin_backend.dto.DormUpdateRequest;
import com.proiect.camin_backend.service.DormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/v1/admin/dorms")
@RequiredArgsConstructor
@Tag(name = "admin-dorm-controller", description = "Admin dorm management operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDormController {
    
    private final DormService dormService;
    
    @GetMapping
    @Operation(summary = "Get all dorms for admin")
    public ResponseEntity<Page<DormDto>> getAllDorms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DormDto> dorms = dormService.findAll(pageable);
        return ResponseEntity.ok(dorms);
    }
    
    @PostMapping
    @Operation(summary = "Create a new dorm")
    public ResponseEntity<DormDto> createDorm(@Valid @RequestBody DormCreateRequest request) {
        DormDto createdDorm = dormService.create(request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdDorm.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(createdDorm);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing dorm")
    public ResponseEntity<DormDto> updateDorm(
            @PathVariable Long id,
            @Valid @RequestBody DormUpdateRequest request) {
        
        DormDto updatedDorm = dormService.update(id, request);
        return ResponseEntity.ok(updatedDorm);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a dorm")
    public ResponseEntity<Void> deleteDorm(@PathVariable Long id) {
        dormService.delete(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/recalc-aggregates")
    @Operation(summary = "Manually recalculate dorm aggregates")
    public ResponseEntity<DormDto> recalcAggregates(@PathVariable Long id) {
        dormService.recalcAggregates(id);
        DormDto updatedDorm = dormService.findById(id);
        return ResponseEntity.ok(updatedDorm);
    }
}



