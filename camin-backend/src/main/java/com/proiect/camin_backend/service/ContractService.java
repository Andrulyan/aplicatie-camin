package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ContractDto;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ContractService {
    
    private final ContractRepository contractRepository;
    private final PricingPolicyRepository pricingPolicyRepository;
    private final PaymentService paymentService;
    
    @Transactional(readOnly = true)
    public List<Contract> findByStudentId(Long studentId) {
        return contractRepository.findByStudentId(studentId);
    }
    
    @Transactional(readOnly = true)
    public Contract findById(Long id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract", id));
    }
    
    /**
     * Calculates the effective monthly rate for a student based on their funding type and exemption.
     */
    public BigDecimal calculateMonthlyRate(User student) {
        // Get base price from pricing policy
        PricingPolicy policy = pricingPolicyRepository.findByFundingType(student.getFundingType())
                .orElseThrow(() -> new ResourceNotFoundException("PricingPolicy for funding type: " + student.getFundingType()));
        
        BigDecimal basePrice = policy.getBasePrice();
        
        // Apply exemption percentage reduction
        if (student.getExemptionPct() != null && student.getExemptionPct() > 0) {
            BigDecimal exemptionMultiplier = BigDecimal.valueOf(100 - student.getExemptionPct())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            basePrice = basePrice.multiply(exemptionMultiplier);
        }
        
        return basePrice.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Creates a contract for a student and room assignment.
     * Generates 9 monthly payments automatically.
     */
    public Contract createContract(User student, Room room, LocalDate startDate, LocalDate endDate) {
        // Calculate monthly rate
        BigDecimal monthlyRate = calculateMonthlyRate(student);
        
        // Calculate total for 9 months
        BigDecimal totalDue = monthlyRate.multiply(BigDecimal.valueOf(9));
        
        // Calculate reduction amount (exemption applied)
        PricingPolicy policy = pricingPolicyRepository.findByFundingType(student.getFundingType())
                .orElseThrow(() -> new ResourceNotFoundException("PricingPolicy for funding type: " + student.getFundingType()));
        
        BigDecimal fullPrice = policy.getBasePrice().multiply(BigDecimal.valueOf(9));
        BigDecimal reduction = fullPrice.subtract(totalDue);
        
        // Create contract
        Contract contract = Contract.builder()
                .student(student)
                .room(room)
                .startDate(startDate)
                .endDate(endDate)
                .basePrice(policy.getBasePrice())
                .reduction(reduction)
                .totalDue(totalDue)
                .status(ContractStatus.ACTIVE)
                .build();
        
        contract = contractRepository.save(contract);
        
        // Generate 9 monthly payments
        paymentService.generateMonthlyPayments(contract, monthlyRate);
        
        log.info("Created contract {} for student {} with monthly rate {}", 
                contract.getId(), student.getId(), monthlyRate);
        
        return contract;
    }
    
    /**
     * Closes a contract and marks it as CLOSED.
     */
    public Contract closeContract(Long contractId) {
        Contract contract = findById(contractId);
        contract.setStatus(ContractStatus.CLOSED);
        
        log.info("Closed contract {}", contractId);
        return contractRepository.save(contract);
    }
    
    @Transactional(readOnly = true)
    public List<Contract> findActiveContractsByStudent(Long studentId) {
        return contractRepository.findByStudentId(studentId).stream()
                .filter(c -> c.getStatus() == ContractStatus.ACTIVE)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public boolean hasActiveContract(Long studentId) {
        return contractRepository.existsByStudentIdAndStatus(studentId, ContractStatus.ACTIVE);
    }
    
    // DTO mapping methods
    
    @Transactional(readOnly = true)
    public List<ContractDto> findByStudentIdAsDto(Long studentId) {
        return findByStudentId(studentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    private ContractDto mapToDto(Contract contract) {
        return ContractDto.builder()
                .id(contract.getId())
                .studentId(contract.getStudent().getId())
                .studentName(contract.getStudent().getFullName())
                .studentEmail(contract.getStudent().getEmail())
                .roomId(contract.getRoom().getId())
                .roomNumber(contract.getRoom().getNumber())
                .dormName(contract.getRoom().getDorm().getName())
                .startDate(contract.getStartDate())
                .endDate(contract.getEndDate())
                .basePrice(contract.getBasePrice())
                .reduction(contract.getReduction())
                .totalDue(contract.getTotalDue())
                .status(contract.getStatus())
                .createdAt(contract.getCreatedAt())
                .updatedAt(contract.getUpdatedAt())
                .build();
    }
}
