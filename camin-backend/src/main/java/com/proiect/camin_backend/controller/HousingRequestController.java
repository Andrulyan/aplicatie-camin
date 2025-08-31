package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingRequestDto;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.model.HousingRequestStatus;
import com.proiect.camin_backend.service.HousingRequestService;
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

@RestController
@RequestMapping("/api/v1/housing-requests")
@RequiredArgsConstructor
@Tag(name = "housing-request-controller", description = "Housing request operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class HousingRequestController {
    
    private final HousingRequestService housingRequestService;
    
    @GetMapping
    @Operation(summary = "Get housing requests with filters")
    public ResponseEntity<Page<HousingRequestDto>> getHousingRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dorm,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Boolean medical,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "50") int maxSize) {
        
        // Limit page size for performance
        if (size > maxSize) {
            size = maxSize;
        }
        
        Pageable pageable = PageRequest.of(page, size, 
                Sort.by(Sort.Direction.DESC, "createdAt"));
        
        HousingRequestStatus statusEnum = null;
        if (status != null) {
            try {
                statusEnum = HousingRequestStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        
        Gender genderEnum = null;
        if (gender != null) {
            try {
                genderEnum = Gender.valueOf(gender.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        
        Page<HousingRequestDto> requests = housingRequestService.findAll(
                statusEnum, dorm, genderEnum, medical, pageable);
        
        return ResponseEntity.ok(requests);
    }
}
