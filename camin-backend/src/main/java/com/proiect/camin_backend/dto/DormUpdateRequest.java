package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DormUpdateRequest {
    
    @Size(max = 150, message = "Name must be at most 150 characters")
    private String name;
    
    @Size(max = 10, message = "Dorm code must be at most 10 characters")
    private String dormCode;
    
    @Size(max = 255, message = "Address must be at most 255 characters")
    private String address;
    
    private Boolean hasSharedKitchen;
    
    private Boolean active;
}


