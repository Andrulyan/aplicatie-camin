package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.ContractStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDto {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long roomId;
    private String roomNumber;
    private String dormName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal basePrice;
    private BigDecimal reduction;
    private BigDecimal totalDue;
    private ContractStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
