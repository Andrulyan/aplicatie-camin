package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.model.RoomType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomCreateRequest {
    
    private Long dormId;
    
    private DormCode dormCode;
    
    @NotBlank(message = "Room number is required")
    @Size(max = 50, message = "Room number must be at most 50 characters")
    private String number;
    
    private Integer floor;
    
    @NotNull(message = "Room type is required")
    private RoomType type;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 0, message = "Capacity must be at least 0")
    private Integer capacity;
    
    @NotNull(message = "Gender policy is required")
    private GenderPolicy genderPolicy;
    
    private Boolean active;
    
    @NotNull(message = "Monthly rent is required")
    @DecimalMin(value = "0.00", message = "Monthly rent must be at least 0.00")
    private BigDecimal monthlyRent;
    
    private Boolean hasBathroom;
    
    private Boolean hasKitchen;
    
    // Custom validation method
    public boolean isDormIdentifierProvided() {
        return dormId != null || dormCode != null;
    }
}


