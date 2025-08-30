package com.proiect.camin_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HousingRequestPriorityUpdateDto {
    private Integer backlogs;
    private Boolean continuity;
    private Boolean medicalPriority;
}
