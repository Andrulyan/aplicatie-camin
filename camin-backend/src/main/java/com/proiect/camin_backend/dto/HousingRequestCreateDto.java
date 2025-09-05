package com.proiect.camin_backend.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HousingRequestCreateDto {
    
    @Size(max = 10, message = "Dorm preference 1 must be at most 10 characters")
    private String dormPref1;
    
    @Size(max = 10, message = "Dorm preference 2 must be at most 10 characters")
    private String dormPref2;
    
    @Size(max = 10, message = "Dorm preference 3 must be at most 10 characters")
    private String dormPref3;
    
    @Min(value = 1, message = "Room size preference must be at least 1")
    @Max(value = 4, message = "Room size preference must be at most 4")
    private Integer roomSizePref;
    
    @Size(max = 255, message = "Medical note must be at most 255 characters")
    private String medicalNote;
    
    private Boolean chooseOwnRoommate = false;
}
