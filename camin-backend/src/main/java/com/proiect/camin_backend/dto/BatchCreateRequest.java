package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.Gender;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchCreateRequest {
    
    @NotNull(message = "Dorm ID is required")
    private Long dormId;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    private String algorithm = "BASELINE";
}
