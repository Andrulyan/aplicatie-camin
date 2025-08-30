package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.model.RoomType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomViewDto {
    
    // Dorm fields
    private Long dormId;
    private DormCode dormCode;
    private String dormName;
    private String dormAddress;
    
    // Room fields
    private Long roomId;
    private String number;
    private Integer floor;
    private RoomType type;
    private Integer capacity;
    private Integer bedsOccupied;
    private Boolean active;
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private BigDecimal monthlyRent;
    private GenderPolicy genderPolicy;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
