package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingRequestPriorityUpdateDto;
import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/housing-requests")
@RequiredArgsConstructor
public class AdminHousingRequestController {
    
    private final HousingRequestRepository housingRequestRepository;
    
    @PutMapping("/{id}/priority")
    public ResponseEntity<HousingRequest> updatePriority(
            @PathVariable Long id,
            @RequestBody HousingRequestPriorityUpdateDto dto) {
        
        HousingRequest request = housingRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Housing request not found: " + id));
        
        // Validate backlogs
        if (dto.getBacklogs() != null && dto.getBacklogs() < 0) {
            throw new IllegalArgumentException("Backlogs must be >= 0");
        }
        
        // Update priority fields
        if (dto.getBacklogs() != null) {
            request.setBacklogs(dto.getBacklogs());
        }
        if (dto.getContinuity() != null) {
            request.setContinuity(dto.getContinuity());
        }
        if (dto.getMedicalPriority() != null) {
            request.setMedicalPriority(dto.getMedicalPriority());
        }
        
        HousingRequest saved = housingRequestRepository.save(request);
        return ResponseEntity.ok(saved);
    }
}
