package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DormCreateRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must be at most 150 characters")
    private String name;
    
    @NotBlank(message = "Dorm code is required")
    @Size(max = 10, message = "Dorm code must be at most 10 characters")
    private String dormCode;
    
    @Size(max = 255, message = "Address must be at most 255 characters")
    private String address;
    
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double latitude;
    
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double longitude;
    
    private Integer roomsCount;
    
    @Size(max = 500, message = "Plan link must be at most 500 characters")
    private String planLink;
    
    private Boolean hasSharedKitchen;
    
    private Boolean active;
}


