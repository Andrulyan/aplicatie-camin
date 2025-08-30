package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.HousingRequestStatus;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/housing-requests")
@RequiredArgsConstructor
public class HousingRequestController {
    
    private final HousingRequestRepository housingRequestRepository;
    
    @GetMapping
    public ResponseEntity<Page<HousingRequest>> getHousingRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dorm,
            @RequestParam(required = false) String gender,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<HousingRequest> requests;
        
        if (status != null) {
            try {
                HousingRequestStatus statusEnum = HousingRequestStatus.valueOf(status.toUpperCase());
                requests = housingRequestRepository.findByStatus(statusEnum, pageable);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            requests = housingRequestRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(requests);
    }
}
