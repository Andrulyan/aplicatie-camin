package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.PaymentDto;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    
    // Configurable due date for payments (default 15th of each month)
    @Value("${camin.payment.due-day:15}")
    private int paymentDueDay;
    
    @Transactional(readOnly = true)
    public List<Payment> findByContractId(Long contractId) {
        return paymentRepository.findByContractId(contractId);
    }
    
    @Transactional(readOnly = true)
    public Payment findById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));
    }
    
    @Transactional(readOnly = true)
    public List<Payment> findByStudentId(Long studentId) {
        // Find all payments for all contracts of a student
        return paymentRepository.findAll().stream()
                .filter(p -> p.getContract().getStudent().getId().equals(studentId))
                .toList();
    }
    
    /**
     * Generates 9 monthly payments for a contract starting from October.
     * Payments are due on the configured day of each month (default 15th).
     */
    public List<Payment> generateMonthlyPayments(Contract contract, BigDecimal monthlyAmount) {
        List<Payment> payments = new ArrayList<>();
        
        // Academic year payments: October (month 10) through June (month 6 next year)
        int[] months = {10, 11, 12, 1, 2, 3, 4, 5, 6};
        LocalDate startDate = contract.getStartDate();
        int startYear = startDate.getYear();
        
        for (int i = 0; i < 9; i++) {
            int month = months[i];
            int year = (month >= 10) ? startYear : startYear + 1; // October-December same year, January-June next year
            
            // Check if payment already exists for this month
            if (paymentRepository.existsByContractIdAndMonth(contract.getId(), month)) {
                log.warn("Payment for contract {} month {} already exists, skipping", contract.getId(), month);
                continue;
            }
            
            LocalDate dueDate = LocalDate.of(year, month, Math.min(paymentDueDay, 
                    LocalDate.of(year, month, 1).lengthOfMonth()));
            
            Payment payment = Payment.builder()
                    .contract(contract)
                    .month(month)
                    .amount(monthlyAmount)
                    .dueDate(dueDate)
                    .status(PaymentStatus.PENDING)
                    .build();
            
            payments.add(paymentRepository.save(payment));
        }
        
        log.info("Generated {} monthly payments for contract {}", payments.size(), contract.getId());
        return payments;
    }
    
    /**
     * Marks a payment as paid.
     */
    public Payment markAsPaid(Long paymentId, String method) {
        Payment payment = findById(paymentId);
        payment.setStatus(PaymentStatus.PAID);
        payment.setMethod(method);
        payment.setPaidAt(java.time.LocalDateTime.now());
        
        log.info("Marked payment {} as paid via {}", paymentId, method);
        return paymentRepository.save(payment);
    }
    
    /**
     * Updates overdue payments based on current date.
     */
    @Transactional
    public void updateOverduePayments() {
        LocalDate today = LocalDate.now();
        List<Payment> overduePayments = paymentRepository.findByStatusAndDueDateBefore(PaymentStatus.PENDING, today);
        
        for (Payment payment : overduePayments) {
            payment.setStatus(PaymentStatus.OVERDUE);
            paymentRepository.save(payment);
        }
        
        if (!overduePayments.isEmpty()) {
            log.info("Updated {} payments to OVERDUE status", overduePayments.size());
        }
    }
    
    @Transactional(readOnly = true)
    public List<Payment> findPendingPayments() {
        return paymentRepository.findByStatus(PaymentStatus.PENDING);
    }
    
    @Transactional(readOnly = true)
    public List<Payment> findOverduePayments() {
        return paymentRepository.findByStatus(PaymentStatus.OVERDUE);
    }
    
    @Transactional(readOnly = true)
    public List<Payment> findPaidPayments() {
        return paymentRepository.findByStatus(PaymentStatus.PAID);
    }
    
    // DTO mapping methods
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findByStudentIdAsDto(Long studentId) {
        return findByStudentId(studentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findOverduePaymentsAsDto() {
        return findOverduePayments().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findPendingPaymentsAsDto() {
        return findPendingPayments().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findPaidPaymentsAsDto() {
        return findPaidPayments().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public PaymentDto findByIdAsDto(Long paymentId) {
        return mapToDto(findById(paymentId));
    }
    
    @Transactional
    public PaymentDto markAsPaidAsDto(Long paymentId, String method) {
        Payment payment = markAsPaid(paymentId, method);
        return mapToDto(payment);
    }
    
    @Transactional  
    public PaymentDto extendDeadlineAsDto(Long paymentId, String newDeadlineStr) {
        Payment payment = findById(paymentId);
        LocalDate newDeadline = LocalDate.parse(newDeadlineStr);
        payment.setDueDate(newDeadline);
        
        // If extending deadline, set status back to PENDING if it was OVERDUE
        if (payment.getStatus() == PaymentStatus.OVERDUE) {
            payment.setStatus(PaymentStatus.PENDING);
        }
        
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Extended deadline for payment {} to {}", paymentId, newDeadline);
        
        return mapToDto(savedPayment);
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findByStudentIdAsDto(Long studentId, String status) {
        List<Payment> payments = findByStudentId(studentId);
        
        if (status != null && !status.trim().isEmpty()) {
            try {
                PaymentStatus statusEnum = PaymentStatus.valueOf(status.toUpperCase());
                payments = payments.stream()
                        .filter(payment -> payment.getStatus() == statusEnum)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid payment status filter: {}", status);
                // Return empty list for invalid status
                payments = new ArrayList<>();
            }
        }
        
        return payments.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> findByContractIdAsDto(Long contractId) {
        return findByContractId(contractId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    private PaymentDto mapToDto(Payment payment) {
        Contract contract = payment.getContract();
        User student = contract.getStudent();
        Room room = contract.getRoom();
        
        return PaymentDto.builder()
                .id(payment.getId())
                .contractId(contract.getId())
                .month(payment.getMonth())
                .monthName(Month.of(payment.getMonth()).name())
                .amount(payment.getAmount())
                .dueDate(payment.getDueDate())
                .status(payment.getStatus())
                .paidAt(payment.getPaidAt())
                .method(payment.getMethod())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .studentId(student.getId())
                .studentName(student.getFullName())
                .studentEmail(student.getEmail())
                .roomNumber(room.getNumber())
                .dormName(room.getDorm().getName())
                .build();
    }
}
