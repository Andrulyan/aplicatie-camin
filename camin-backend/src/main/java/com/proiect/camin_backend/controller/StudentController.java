package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.service.*;
import com.proiect.camin_backend.service.StudentDirectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "student-controller", description = "Student preferences, housing requests, contracts and payments")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class StudentController {
    
    private final PreferenceProfileService preferenceProfileService;
    private final HousingRequestService housingRequestService;
    private final ContractService contractService;
    private final PaymentService paymentService;
    private final ExportService exportService;
    private final RoomAssignmentService roomAssignmentService;
    private final RoommateChoiceService roommateChoiceService;
    private final RoommateGroupChoiceService roommateGroupChoiceService;
    private final StudentDirectoryService studentDirectoryService;
    private final UserRepository userRepository;
    
    @GetMapping("/{id}/preferences")
    @Operation(summary = "Get student preferences")
    public ResponseEntity<PreferenceProfileDto> getPreferences(@PathVariable Long id, 
                                                              Authentication authentication) {
        // Access control: students can only access their own preferences, admins can access any
        validateStudentSelfAccess(id, authentication);
        
        PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(id);
        return ResponseEntity.ok(preferences);
    }
    
    @PutMapping("/{id}/preferences")
    @Operation(summary = "Update student preferences")
    public ResponseEntity<PreferenceProfileDto> updatePreferences(
            @PathVariable Long id, 
            @RequestBody @Valid PreferenceProfileDto dto,
            Authentication authentication) {
        // Access control: students can only update their own preferences, admins can update any
        validateStudentSelfAccess(id, authentication);
        
        PreferenceProfileDto updated = preferenceProfileService.updateByStudentId(id, dto);
        return ResponseEntity.ok(updated);
    }
    
    @GetMapping("/{id}/preferences/validate")
    @Operation(summary = "Validate and analyze student preferences weight logic")
    public ResponseEntity<Map<String, Object>> validatePreferences(@PathVariable Long id) {
        PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(id);
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("studentId", id);
        analysis.put("hasValidWeightLogic", preferences.hasValidWeightLogic());
        
        // Analyze each preference pattern
        String[] preferenceTypes = {"cleanliness", "quietHours", "smoker", "acUsage", "sociability", "bedtime"};
        Map<String, Map<String, Object>> patterns = new HashMap<>();
        
        for (String prefType : preferenceTypes) {
            Map<String, Object> pattern = new HashMap<>();
            pattern.put("isHighImportance", preferences.isHighImportanceWeight(prefType));
            pattern.put("isNaturalPattern", preferences.isNaturalWeightPattern(prefType));
            pattern.put("preferenceValue", getPreferenceValueForAnalysis(preferences, prefType));
            pattern.put("weightValue", getWeightValueForAnalysis(preferences, prefType));
            patterns.put(prefType, pattern);
        }
        
        analysis.put("patterns", patterns);
        
        // UI interpretation hints
        Map<String, String> uiHints = new HashMap<>();
        for (String prefType : preferenceTypes) {
            if (preferences.isHighImportanceWeight(prefType)) {
                uiHints.put(prefType, "Checkbox was CHECKED (high importance)");
            } else if (preferences.isNaturalWeightPattern(prefType)) {
                uiHints.put(prefType, "Checkbox was UNCHECKED (natural weight)");
            } else {
                uiHints.put(prefType, "Manual weight adjustment or legacy data");
            }
        }
        analysis.put("uiInterpretation", uiHints);
        
        return ResponseEntity.ok(analysis);
    }
    
    private Object getPreferenceValueForAnalysis(PreferenceProfileDto dto, String prefType) {
        switch (prefType) {
            case "cleanliness": return dto.getCleanliness();
            case "quietHours": return dto.getQuietHours();
            case "smoker": return dto.getSmoker();
            case "acUsage": return dto.getAcUsage();
            case "sociability": return dto.getSociability();
            case "bedtime": return dto.getBedtime();
            default: return null;
        }
    }
    
    private Object getWeightValueForAnalysis(PreferenceProfileDto dto, String prefType) {
        switch (prefType) {
            case "cleanliness": return dto.getWCleanliness();
            case "quietHours": return dto.getWQuietHours();
            case "smoker": return dto.getWSmoker();
            case "acUsage": return dto.getWAcUsage();
            case "sociability": return dto.getWSociability();
            case "bedtime": return dto.getWBedtime();
            default: return null;
        }
    }
    
    @PostMapping("/{id}/housing-requests")
    @Operation(summary = "Create housing request for student")
    public ResponseEntity<HousingRequestDto> createHousingRequest(
            @PathVariable Long id,
            @RequestBody @Valid HousingRequestCreateDto dto) {
        HousingRequestDto created = housingRequestService.createForStudent(id, dto);
        return ResponseEntity.ok(created);
    }
    
    @GetMapping("/{id}/housing-requests")
    @Operation(summary = "Get student housing requests")
    public ResponseEntity<List<HousingRequestDto>> getHousingRequests(@PathVariable Long id) {
        List<HousingRequestDto> requests = housingRequestService.getByStudentId(id);
        return ResponseEntity.ok(requests);
    }
    
    @GetMapping("/{id}/room-size-preference")
    @Operation(summary = "Get student room size preference from housing request")
    public ResponseEntity<Map<String, Object>> getRoomSizePreference(@PathVariable Long id, 
                                                                    Authentication authentication) {
        // Access control: students can only access their own preferences, admins can access any
        validateStudentSelfAccess(id, authentication);
        
        Integer roomSizePref = housingRequestService.getRoomSizePreferenceForStudent(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("studentId", id);
        response.put("roomSizePref", roomSizePref);
        response.put("recommendationMode", roomSizePref != null && roomSizePref == 4 ? "group" : "pair");
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/housing-requests/{requestId}")
    @Operation(summary = "Update existing housing request for student")
    public ResponseEntity<HousingRequestDto> updateHousingRequest(
            @PathVariable Long id,
            @PathVariable Long requestId,
            @RequestBody @Valid HousingRequestCreateDto dto) {
        HousingRequestDto updated = housingRequestService.updateForStudent(id, requestId, dto);
        return ResponseEntity.ok(updated);
    }
    
    @GetMapping("/{id}/current-room")
    @Operation(summary = "Get student current room assignment with roommates")
    public ResponseEntity<RoomAssignmentDetailsDto> getCurrentRoom(@PathVariable Long id, 
                                                                 Authentication authentication) {
        // Access control: students can only access their own room info, admins can access any
        validateStudentSelfAccess(id, authentication);
        
        RoomAssignmentDetailsDto roomDetails = roomAssignmentService.getCurrentRoomWithRoommates(id);
        return ResponseEntity.ok(roomDetails);
    }
    
    @GetMapping("/{id}/profile")
    @Operation(summary = "Get student public profile", 
               description = "GDPR-safe public profile for student networking")
    public ResponseEntity<StudentProfileDto> getStudentProfile(@PathVariable Long id) {
        StudentProfileDto profile = studentDirectoryService.getStudentProfile(id);
        return ResponseEntity.ok(profile);
    }
    
    // PROMPT 5 - Contracts & Payments endpoints
    
    @GetMapping("/{id}/contracts")
    @Operation(summary = "Get student contracts")
    public ResponseEntity<List<ContractDto>> getContracts(@PathVariable Long id,
                                                         Authentication authentication) {
        // Access control: students can only access their own contracts, admins can access any
        validateStudentSelfAccess(id, authentication);
        
        List<ContractDto> contracts = contractService.findByStudentIdAsDto(id);
        return ResponseEntity.ok(contracts);
    }
    
    @GetMapping("/{id}/payments")
    @Operation(summary = "Get student payments with optional status filter")
    public ResponseEntity<List<PaymentDto>> getPayments(@PathVariable Long id,
                                                       @RequestParam(required = false) String status,
                                                       Authentication authentication) {
        // Access control: students can only access their own payments, admins can access any
        validateStudentSelfAccess(id, authentication);
        
        List<PaymentDto> payments = paymentService.findByStudentIdAsDto(id, status);
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/{id}/contracts/export")
    @Operation(summary = "Export student contracts as CSV or PDF")
    public void exportContracts(@PathVariable Long id,
                               @RequestParam(defaultValue = "csv") String format,
                               HttpServletResponse response,
                               Authentication authentication) throws IOException {
        // Access control: students can only export their own contracts, admins can export any
        validateStudentSelfAccess(id, authentication);
        List<ContractDto> contracts = contractService.findByStudentIdAsDto(id);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = String.format("contracts_student_%d_%s", id, timestamp);
        
        if ("pdf".equalsIgnoreCase(format)) {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", 
                String.format("attachment; filename=\"%s.pdf\"", filename));
            try {
                exportService.exportContractsPDF(contracts, response.getOutputStream());
            } catch (Exception e) {
                log.error("Error exporting contracts to PDF for student {}", id, e);
                throw new IOException("Failed to export contracts to PDF", e);
            }
        } else {
            response.setContentType("text/csv");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", 
                String.format("attachment; filename=\"%s.csv\"", filename));
            exportService.exportContractsCSV(contracts, response.getOutputStream());
        }
        
        log.info("Exported {} contracts for student {} as {}", contracts.size(), id, format.toUpperCase());
    }
    
    @GetMapping("/{id}/payments/export")
    @Operation(summary = "Export student payments as CSV or PDF")
    public void exportPayments(@PathVariable Long id,
                              @RequestParam(defaultValue = "csv") String format,
                              HttpServletResponse response,
                              Authentication authentication) throws IOException {
        // Access control: students can only export their own payments, admins can export any
        validateStudentSelfAccess(id, authentication);
        List<PaymentDto> payments = paymentService.findByStudentIdAsDto(id);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = String.format("payments_student_%d_%s", id, timestamp);
        
        if ("pdf".equalsIgnoreCase(format)) {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", 
                String.format("attachment; filename=\"%s.pdf\"", filename));
            try {
                exportService.exportPaymentsPDF(payments, response.getOutputStream());
            } catch (Exception e) {
                log.error("Error exporting payments to PDF for student {}", id, e);
                throw new IOException("Failed to export payments to PDF", e);
            }
        } else {
            response.setContentType("text/csv");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", 
                String.format("attachment; filename=\"%s.csv\"", filename));
            exportService.exportPaymentsCSV(payments, response.getOutputStream());
        }
        
        log.info("Exported {} payments for student {} as {}", payments.size(), id, format.toUpperCase());
    }
    
    @PostMapping("/{id}/payments/{paymentId}/pay")
    @Operation(summary = "Simulate payment for a student payment")
    public ResponseEntity<PaymentDto> payPayment(
            @PathVariable Long id,
            @PathVariable Long paymentId,
            @RequestBody(required = false) Map<String, String> paymentData,
            Authentication authentication) {
        // Access control: students can only pay their own payments
        validateStudentSelfAccess(id, authentication);
        
        // Extract payment method from request body, default to "Simulare Plata"
        String method = (paymentData != null && paymentData.containsKey("method")) ? 
                       paymentData.get("method") : "Simulare Plata";
        
        // Verify payment belongs to student
        PaymentDto payment = paymentService.findByIdAsDto(paymentId);
        if (!payment.getStudentId().equals(id)) {
            throw new AccessDeniedException("You can only pay your own payments");
        }
        
        // Verify payment is in PENDING status
        if (!"PENDING".equals(payment.getStatus())) {
            throw new IllegalStateException("Payment is already processed or cannot be paid");
        }
        
        PaymentDto paidPayment = paymentService.markAsPaidAsDto(paymentId, method);
        log.info("Student {} paid payment {} using method: {}", id, paymentId, method);
        
        return ResponseEntity.ok(paidPayment);
    }
    
    @PostMapping("/{id}/roommate-choice")
    @Operation(summary = "Confirm roommate choice and attempt room assignment")
    public ResponseEntity<Map<String, Object>> confirmRoommateChoice(
            @PathVariable Long id,
            @RequestBody @Valid RoommateChoiceRequest request) {
        Map<String, Object> result = roommateChoiceService.confirmRoommateChoice(id, request.getPeerId());
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/{id}/roommate-choice-group")
    @Operation(summary = "Confirm roommate group choice (4 students) and attempt QUAD room assignment")
    public ResponseEntity<Map<String, Object>> confirmRoommateGroupChoice(
            @PathVariable Long id,
            @RequestBody @Valid RoommateGroupChoiceRequest request) {
        Map<String, Object> result = roommateGroupChoiceService.confirmRoommateGroupChoice(id, request.getPeerIds());
        return ResponseEntity.ok(result);
    }
    
    /**
     * Validates that a student can only access their own data.
     * Admins can access any student's data.
     */
    private void validateStudentSelfAccess(Long studentId, Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("Authentication required");
        }
        
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("User not found"));
                
        // Admins can access any student's data
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        
        // Students can only access their own data
        if (currentUser.getRole() == Role.STUDENT && !currentUser.getId().equals(studentId)) {
            throw new AccessDeniedException("You can only access your own data");
        }
    }
}
