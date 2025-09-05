package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.model.RoomType;
import com.proiect.camin_backend.model.BathroomType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomAssignmentDetailsDto {
    
    // Assignment details
    private Long assignmentId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private boolean isActive;
    
    // Room details
    private Long roomId;
    private String roomNumber;
    private Integer floor;
    private RoomType roomType;
    private Integer capacity;
    private Integer bedsOccupied;
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private BathroomType bathroomType;
    private BigDecimal monthlyRent;
    private GenderPolicy genderPolicy;
    
    // Dorm details
    private Long dormId;
    private DormCode dormCode;
    private String dormName;
    private String dormAddress;
    
    // Roommates (current active assignments in the same room)
    private List<RoommateDto> roommates;
    
    // Timestamps
    private LocalDateTime assignedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoommateDto {
        private Long studentId;
        private String studentName; // fullName
        private String studentEmail;
        private String faculty;
        private String studyLevel;  // L/M/D 
        private Integer year;       // year of study
        private LocalDate assignedFrom;
        private boolean isCurrentUser;
    }
}
