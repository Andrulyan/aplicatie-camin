package com.proiect.camin_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.proiect.camin_backend.model.AssignmentBatchStatus;
import com.proiect.camin_backend.model.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchDto {
    
    private Long id;
    private Long dormId;
    private String dormName;
    private Gender gender;
    private String algorithm;
    private AssignmentBatchStatus status;
    private Integer totalRequests;
    private Integer totalProposals;
    private Integer committedProposals;
    private String processingLogs;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime processedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime committedAt;
}
