package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.StudentDirectoryDto;
import com.proiect.camin_backend.service.StudentDirectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Student Directory", description = "GDPR-safe student directory for networking")
@SecurityRequirement(name = "bearerAuth")
public class StudentDirectoryController {

    private final StudentDirectoryService studentDirectoryService;

    @GetMapping("/directory")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Search student directory", 
               description = "GDPR-safe student directory with filtering and search. Only public information is shown.")
    public Page<StudentDirectoryDto> searchDirectory(
            @Parameter(description = "Search by student name") 
            @RequestParam(required = false) String query,
            
            @Parameter(description = "Filter by dorm name (e.g., 'P14')") 
            @RequestParam(required = false) String dorm,
            
            @Parameter(description = "Filter by study year (1, 2, 3, 4)") 
            @RequestParam(required = false) Integer year,
            
            @Parameter(description = "Page number (0-based)") 
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size (max 50)") 
            @RequestParam(defaultValue = "20") int size) {
        
        return studentDirectoryService.searchStudents(query, dorm, year, page, size);
    }
}
