package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingRequestDto;
import com.proiect.camin_backend.dto.PageResponse;
import com.proiect.camin_backend.model.HousingRequestStatus;
import com.proiect.camin_backend.service.HousingRequestService;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints for housing request management
 */
@RestController
@RequestMapping("/api/v1/admin/housing-requests")
@RequiredArgsConstructor
@Tag(name = "Admin - Housing Requests", description = "Admin housing request management endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminHousingRequestController {

    private final HousingRequestService housingRequestService;
    private final UserRepository userRepository;
    private final HousingRequestRepository housingRequestRepository;

    @GetMapping("/pending")
    @Operation(summary = "Get pending housing requests", 
               description = "Get housing requests with SUBMITTED status for admin review")
    @ApiResponse(responseCode = "200", description = "Pending requests retrieved successfully")
    public ResponseEntity<PageResponse<HousingRequestDto>> getPendingRequests(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Filter by chooseOwnRoommate (true=has roommate choice, false=needs AI assignment)")
            @RequestParam(required = false) String chooseOwnRoommateParam,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        // Convert chooseOwnRoommateParam to Boolean, handle "null" string from Android
        final Boolean chooseOwnRoommate;
        if (chooseOwnRoommateParam != null && 
            !chooseOwnRoommateParam.equals("null") && 
            !chooseOwnRoommateParam.trim().isEmpty()) {
            chooseOwnRoommate = Boolean.parseBoolean(chooseOwnRoommateParam);
        } else {
            chooseOwnRoommate = null;
        }
        
        log.info("Admin {} requested pending housing requests (page={}, size={}, chooseOwnRoommateParam='{}', parsed={})", 
                adminId, page, size, chooseOwnRoommateParam, chooseOwnRoommate);
        
        // Create pageable without size limit - load all requests for admin search
        Pageable pageable = PageRequest.of(page, size);
        
        // Get ALL housing requests (not just SUBMITTED) for admin review
        Page<HousingRequestDto> requests = housingRequestService.findAll(
            null, null, null, null, pageable);
        
        // Convert Spring Page to PageResponse - show everything
        PageResponse<HousingRequestDto> response = PageResponse.from(requests);
        log.info("Found {} housing requests for admin review", response.getTotalElements());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update housing request status", 
               description = "Admin can approve (ASSIGNED) or reject (REJECTED) housing requests")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Housing request not found"),
        @ApiResponse(responseCode = "400", description = "Invalid status transition")
    })
    public ResponseEntity<HousingRequestDto> updateRequestStatus(
            @Parameter(description = "Housing request ID") @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        String newStatus = statusUpdate.get("status");
        String reason = statusUpdate.get("reason"); // Optional reason for rejection
        
        if (newStatus == null || (!newStatus.equals("ASSIGNED") && !newStatus.equals("REJECTED"))) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            HousingRequestStatus status = HousingRequestStatus.valueOf(newStatus);
            
            // Simple status update - find, update, save
            com.proiect.camin_backend.model.HousingRequest request = housingRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Housing request not found"));
            
            request.setStatus(status);
            com.proiect.camin_backend.model.HousingRequest savedRequest = housingRequestRepository.save(request);
            
            HousingRequestDto updatedRequest = housingRequestService.toDto(savedRequest);
            
            log.info("Admin {} updated housing request {} status to {} (reason: {})", 
                    adminId, id, newStatus, reason);
            
            return ResponseEntity.ok(updatedRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "Get housing request statistics", 
               description = "Get statistics for housing requests by status")
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<Map<String, Object>> getRequestStats(Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        long draft = housingRequestRepository.countByStatus(HousingRequestStatus.DRAFT);
        long submitted = housingRequestRepository.countByStatus(HousingRequestStatus.SUBMITTED);
        long proposed = housingRequestRepository.countByStatus(HousingRequestStatus.PROPOSED);
        long assigned = housingRequestRepository.countByStatus(HousingRequestStatus.ASSIGNED);
        long rejected = housingRequestRepository.countByStatus(HousingRequestStatus.REJECTED);
        
        // Count submitted requests by roommate choice
        Page<HousingRequestDto> submittedRequests = housingRequestService.findAll(
            HousingRequestStatus.SUBMITTED, null, null, null, PageRequest.of(0, 1000));
        
        long withRoommateChoice = submittedRequests.getContent().stream()
            .mapToLong(req -> Boolean.TRUE.equals(req.getChooseOwnRoommate()) ? 1 : 0)
            .sum();
        
        long needsAiAssignment = submitted - withRoommateChoice;
        
        Map<String, Object> stats = Map.of(
            "draft", draft,
            "submitted", submitted,
            "proposed", proposed, 
            "assigned", assigned,
            "rejected", rejected,
            "total", draft + submitted + proposed + assigned + rejected,
            "submittedWithRoommateChoice", withRoommateChoice,
            "submittedNeedsAiAssignment", needsAiAssignment
        );
        
        log.info("Admin {} requested housing request statistics", adminId);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/for-ai")
    @Operation(summary = "Get housing requests for AI assignment", 
               description = "Get SUBMITTED requests that need AI assignment (chooseOwnRoommate=false)")
    @ApiResponse(responseCode = "200", description = "AI-eligible requests retrieved successfully")
    public ResponseEntity<List<HousingRequestDto>> getRequestsForAI(Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        log.info("Admin {} requested housing requests for AI assignment", adminId);
        
        // Get SUBMITTED requests that don't have roommate choice
        Page<HousingRequestDto> requests = housingRequestService.findAll(
            HousingRequestStatus.SUBMITTED, null, null, null, PageRequest.of(0, 1000));
        
        List<HousingRequestDto> aiEligible = requests.getContent().stream()
            .filter(req -> Boolean.FALSE.equals(req.getChooseOwnRoommate()))
            .toList();
        
        log.info("Found {} housing requests eligible for AI assignment", aiEligible.size());
        return ResponseEntity.ok(aiEligible);
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}