package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.GenderPolicy;
import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomSearchResultDto {
    private String type; // STUDENT_WITH_ROOM, STUDENT_NO_ROOM, ROOM_DETAILS
    
    // Student fields
    private Long studentId;
    private String studentName;
    private String studentEmail;
    
    // Room fields
    private Long roomId;
    private String roomNumber;
    private String dormName;
    private Integer capacity;
    private Integer bedsOccupied;
    private GenderPolicy genderPolicy;
    private String status; // VACANT, PARTIAL, OCCUPIED
    
    // Related data
    private List<String> roommates; // For student searches
    private List<String> occupantNames; // For room searches
    
    // Display info
    private String message;
}
