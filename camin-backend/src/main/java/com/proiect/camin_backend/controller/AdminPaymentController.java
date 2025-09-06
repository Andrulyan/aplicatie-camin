package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.PaymentDto;
import com.proiect.camin_backend.model.PaymentStatus;
import com.proiect.camin_backend.service.PaymentService;
import com.proiect.camin_backend.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints for payment management
 */
@RestController
@RequestMapping("/api/v1/admin/payments")
@RequiredArgsConstructor
@Tag(name = "Admin - Payments", description = "Admin payment management endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminPaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue payments", description = "Admin endpoint to retrieve all overdue payments for management")
    @ApiResponse(responseCode = "200", description = "Overdue payments retrieved successfully")
    public ResponseEntity<List<PaymentDto>> getOverduePayments(Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        log.info("Admin {} requested overdue payments", adminId);
        
        // Update overdue status first
        paymentService.updateOverduePayments();
        
        List<PaymentDto> overduePayments = paymentService.findOverduePaymentsAsDto();
        
        log.info("Found {} overdue payments", overduePayments.size());
        return ResponseEntity.ok(overduePayments);
    }

    @PostMapping("/{id}/reminder")
    @Operation(summary = "Send payment reminder", description = "Send reminder notification to student about overdue payment")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reminder sent successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<Map<String, String>> sendPaymentReminder(
            @Parameter(description = "Payment ID") @PathVariable Long id,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        // Find payment and send reminder (mock for now - would integrate with notification service)
        PaymentDto payment = paymentService.findByIdAsDto(id);
        
        log.info("Admin {} sent payment reminder for payment {} to student {}", 
                adminId, id, payment.getStudentName());
        
        // TODO: Integrate with actual notification service
        // notificationService.sendPaymentReminder(payment.getStudentId(), payment);
        
        return ResponseEntity.ok(Map.of("message", "Reminder trimis cu succes către " + payment.getStudentName()));
    }

    @PutMapping("/{id}/mark-paid")
    @Operation(summary = "Mark payment as paid", description = "Admin can manually mark a payment as paid")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payment marked as paid"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<PaymentDto> markPaymentAsPaid(
            @Parameter(description = "Payment ID") @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> paymentDetails,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        String method = paymentDetails != null ? paymentDetails.get("method") : "ADMIN_MANUAL";
        
        PaymentDto updatedPayment = paymentService.markAsPaidAsDto(id, method);
        
        log.info("Admin {} marked payment {} as paid via {}", adminId, id, method);
        
        return ResponseEntity.ok(updatedPayment);
    }

    @PutMapping("/{id}/extend-deadline")
    @Operation(summary = "Extend payment deadline", description = "Admin can extend the due date for a payment")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Deadline extended successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<PaymentDto> extendPaymentDeadline(
            @Parameter(description = "Payment ID") @PathVariable Long id,
            @RequestBody Map<String, String> deadlineRequest,
            Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        String newDeadline = deadlineRequest.get("newDeadline"); // Expected format: "2024-12-31"
        
        PaymentDto updatedPayment = paymentService.extendDeadlineAsDto(id, newDeadline);
        
        log.info("Admin {} extended deadline for payment {} to {}", adminId, id, newDeadline);
        
        return ResponseEntity.ok(updatedPayment);
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending payments", description = "Get all pending payments for monitoring")
    @ApiResponse(responseCode = "200", description = "Pending payments retrieved successfully")
    public ResponseEntity<List<PaymentDto>> getPendingPayments(Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        log.info("Admin {} requested pending payments", adminId);
        
        List<PaymentDto> pendingPayments = paymentService.findPendingPaymentsAsDto();
        
        return ResponseEntity.ok(pendingPayments);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get payment statistics", description = "Get payment statistics for admin dashboard")
    @ApiResponse(responseCode = "200", description = "Payment statistics retrieved successfully")
    public ResponseEntity<Map<String, Object>> getPaymentStats(Authentication authentication) {
        
        Long adminId = getUserIdFromAuth(authentication);
        
        List<PaymentDto> overdue = paymentService.findOverduePaymentsAsDto();
        List<PaymentDto> pending = paymentService.findPendingPaymentsAsDto();
        List<PaymentDto> paid = paymentService.findPaidPaymentsAsDto();
        
        Map<String, Object> stats = Map.of(
            "overdueCount", overdue.size(),
            "pendingCount", pending.size(),
            "paidCount", paid.size(),
            "totalCount", overdue.size() + pending.size() + paid.size(),
            "overdueAmount", overdue.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum(),
            "pendingAmount", pending.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum()
        );
        
        log.info("Admin {} requested payment statistics", adminId);
        
        return ResponseEntity.ok(stats);
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
