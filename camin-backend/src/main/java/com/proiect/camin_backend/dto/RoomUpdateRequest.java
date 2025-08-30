package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.model.RoomType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomUpdateRequest {
    
    private Long dormId;
    
    private DormCode dormCode;
    
    @Size(max = 50, message = "Room number must be at most 50 characters")
    private String number;
    
    private Integer floor;
    
    private RoomType type;
    
    @Min(value = 0, message = "Capacity must be at least 0")
    private Integer capacity;
    
    private GenderPolicy genderPolicy;
    
    private Boolean active;
    
    @DecimalMin(value = "0.00", message = "Monthly rent must be at least 0.00")
    private BigDecimal monthlyRent;
    
    private Boolean hasBathroom;
    
    private Boolean hasKitchen;
}


