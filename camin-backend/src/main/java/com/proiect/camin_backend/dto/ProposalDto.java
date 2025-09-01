package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.ProposalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProposalDto {
    
    private Long id;
    private Long batchId;
    private Long housingRequestId;
    private String studentEmail;
    private String studentName;
    private Long roomId;
    private String roomNumber;
    private String dormName;
    private BigDecimal score;
    private ProposalStatus status;
    private String priorityReasons;
    private String compatibilityDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime decidedAt;
}
