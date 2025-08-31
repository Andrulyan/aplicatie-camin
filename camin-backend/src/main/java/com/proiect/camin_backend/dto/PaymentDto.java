package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long id;
    private Long contractId;
    private Integer month;
    private String monthName; // "October", "November", etc.
    private BigDecimal amount;
    private LocalDate dueDate;
    private PaymentStatus status;
    private LocalDateTime paidAt;
    private String method;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Contract details for context
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String roomNumber;
    private String dormName;
}
