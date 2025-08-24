package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.GenderPolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DormCreateRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must be at most 150 characters")
    private String name;
    
    @Size(max = 255, message = "Address must be at most 255 characters")
    private String address;
    
    private GenderPolicy genderPolicy;
    
    private Boolean hasSharedKitchen;
    
    private Boolean active;
}

