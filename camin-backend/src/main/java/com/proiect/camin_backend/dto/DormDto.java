package com.proiect.camin_backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DormDto {
    private Long id;
    private String name;
    private String dormCode;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer roomsCount;
    private String planLink;
    private Boolean hasSharedKitchen;
    private Boolean active;
    private Integer totalRooms;
    private Integer totalBeds;
    private Integer bedsOccupied;
    private Integer availableBeds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


