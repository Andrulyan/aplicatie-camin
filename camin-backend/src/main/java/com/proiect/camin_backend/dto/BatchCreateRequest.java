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
    
    // Nullable - if null or "ALL", batch processes all dorms
    private String dormId;
    
    // Optional - if null, batch processes all genders
    private Gender gender;
    
    private String algorithm = "BASELINE";
}
