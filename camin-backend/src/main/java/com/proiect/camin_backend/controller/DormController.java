package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.DormDto;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.service.DormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dorms")
@RequiredArgsConstructor
@Tag(name = "dorm-controller", description = "Public dorm operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class DormController {
    
    private final DormService dormService;
    
    @GetMapping
    @Operation(summary = "Get all dorms with optional filters")
    public ResponseEntity<List<DormDto>> getAllDorms(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) GenderPolicy genderPolicy) {
        
        List<DormDto> dorms = dormService.findByFilters(active, genderPolicy);
        return ResponseEntity.ok(dorms);
    }
    
    @GetMapping("/paged")
    @Operation(summary = "Get all dorms with pagination and optional filters")
    public ResponseEntity<Page<DormDto>> getAllDormsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) GenderPolicy genderPolicy) {
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<DormDto> dorms = dormService.findByFilters(active, genderPolicy, pageable);
        return ResponseEntity.ok(dorms);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get dorm by ID")
    public ResponseEntity<DormDto> getDormById(@PathVariable Long id) {
        DormDto dorm = dormService.findById(id);
        return ResponseEntity.ok(dorm);
    }
}

