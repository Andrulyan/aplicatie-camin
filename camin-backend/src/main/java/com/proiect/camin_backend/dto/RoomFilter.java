package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.RoomType;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomFilter {
    private Long dormId;
    private RoomType type;
    private Integer floor;
    private Boolean availableOnly;
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private BigDecimal maxRent;
}

