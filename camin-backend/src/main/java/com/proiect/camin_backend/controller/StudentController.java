package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
    
    @GetMapping("/{id}/preferences")
    @Operation(summary = "Get student preferences")
    public ResponseEntity<PreferenceProfileDto> getPreferences(@PathVariable Long id) {
        PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(id);
        return ResponseEntity.ok(preferences);
    }
    
    @PutMapping("/{id}/preferences")
    @Operation(summary = "Update student preferences")
    public ResponseEntity<PreferenceProfileDto> updatePreferences(
            @PathVariable Long id, 
            @RequestBody @Valid PreferenceProfileDto dto) {
        PreferenceProfileDto updated = preferenceProfileService.updateByStudentId(id, dto);
        return ResponseEntity.ok(updated);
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
    public ResponseEntity<RoomAssignmentDetailsDto> getCurrentRoom(@PathVariable Long id) {
        RoomAssignmentDetailsDto roomDetails = roomAssignmentService.getCurrentRoomWithRoommates(id);
        return ResponseEntity.ok(roomDetails);
    }
    
    // PROMPT 5 - Contracts & Payments endpoints
    
    @GetMapping("/{id}/contracts")
    @Operation(summary = "Get student contracts")
    public ResponseEntity<List<ContractDto>> getContracts(@PathVariable Long id) {
        List<ContractDto> contracts = contractService.findByStudentIdAsDto(id);
        return ResponseEntity.ok(contracts);
    }
    
    @GetMapping("/{id}/payments")
    @Operation(summary = "Get student payments with optional status filter")
    public ResponseEntity<List<PaymentDto>> getPayments(@PathVariable Long id,
                                                       @RequestParam(required = false) String status) {
        List<PaymentDto> payments = paymentService.findByStudentIdAsDto(id, status);
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/{id}/contracts/export")
    @Operation(summary = "Export student contracts as CSV or PDF")
    public void exportContracts(@PathVariable Long id,
                               @RequestParam(defaultValue = "csv") String format,
                               HttpServletResponse response) throws IOException {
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
                              HttpServletResponse response) throws IOException {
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
}
