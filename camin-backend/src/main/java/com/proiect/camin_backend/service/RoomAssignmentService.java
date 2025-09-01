package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.RoomAssignmentDetailsDto;
import com.proiect.camin_backend.model.RoomAssignment;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.RoomAssignmentRepository;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RoomAssignmentService {
    
    private final RoomAssignmentRepository roomAssignmentRepository;
    
    public RoomAssignmentDetailsDto getCurrentRoomWithRoommates(Long studentId) {
        // Find active room assignment for student
        List<RoomAssignment> activeAssignments = roomAssignmentRepository
                .findActiveByStudentId(studentId, LocalDate.now());
        
        if (activeAssignments.isEmpty()) {
            throw new ResourceNotFoundException("No active room assignment found for student ID: " + studentId);
        }
        
        // For simplicity, take the first active assignment
        // In a real scenario, there should be only one active assignment per student
        RoomAssignment studentAssignment = activeAssignments.get(0);
        
        // Find all roommates in the same room
        List<RoomAssignment> roomAssignments = roomAssignmentRepository
                .findActiveByRoomId(studentAssignment.getRoom().getId(), LocalDate.now());
        
        List<RoomAssignmentDetailsDto.RoommateDto> roommates = roomAssignments.stream()
                .map(assignment -> {
                    User student = assignment.getStudent();
                    return RoomAssignmentDetailsDto.RoommateDto.builder()
                            .studentId(student.getId())
                            .studentName(student.getFullName())
                            .studentEmail(student.getEmail())
                            .assignedFrom(assignment.getFromDate())
                            .isCurrentUser(student.getId().equals(studentId))
                            .build();
                })
                .collect(Collectors.toList());
        
        // Build the response DTO
        var room = studentAssignment.getRoom();
        var dorm = room.getDorm();
        
        return RoomAssignmentDetailsDto.builder()
                .assignmentId(studentAssignment.getId())
                .fromDate(studentAssignment.getFromDate())
                .toDate(studentAssignment.getToDate())
                .isActive(studentAssignment.isActive())
                .roomId(room.getId())
                .roomNumber(room.getNumber())
                .floor(room.getFloor())
                .roomType(room.getType())
                .capacity(room.getCapacity())
                .bedsOccupied(room.getBedsOccupied())
                .hasBathroom(room.getHasBathroom())
                .hasKitchen(room.getHasKitchen())
                .monthlyRent(room.getMonthlyRent())
                .genderPolicy(room.getGenderPolicy())
                .dormId(dorm.getId())
                .dormCode(dorm.getDormCode())
                .dormName(dorm.getName())
                .dormAddress(dorm.getAddress())
                .roommates(roommates)
                .assignedAt(studentAssignment.getCreatedAt())
                .build();
    }
}
