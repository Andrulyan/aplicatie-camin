package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.ProposalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DecisionRequest {
    
    @NotNull(message = "Decision is required")
    private ProposalStatus decision; // ACCEPTED or REJECTED
    
    private String reason;
}
