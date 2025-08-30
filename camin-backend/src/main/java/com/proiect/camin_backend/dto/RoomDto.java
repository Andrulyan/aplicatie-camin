package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.model.RoomType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomDto {
    private Long id;
    private Long dormId;
    private String dormName; // Read-only field for UI
    private String number;
    private Integer floor;
    private RoomType type;
    private Integer capacity;
    private Integer bedsOccupied;
    private Integer availableBeds;
    private GenderPolicy genderPolicy;
    private Boolean active;
    private BigDecimal monthlyRent;
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



