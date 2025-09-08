package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.RoomAssignmentDetailsDto;
import com.proiect.camin_backend.dto.RoomSearchResultDto;
import com.proiect.camin_backend.dto.RoomOccupantDto;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.RoomAssignmentRepository;
import com.proiect.camin_backend.repository.RoomRepository;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.exception.ResourceConflictException;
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
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    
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
        
        // 🔧 FIX: Filter out current user from roommates list (show only actual roommates)
        List<RoomAssignmentDetailsDto.RoommateDto> roommates = roomAssignments.stream()
                .filter(assignment -> !assignment.getStudent().getId().equals(studentId)) // Exclude current user
                .map(assignment -> {
                    User student = assignment.getStudent();
                    return RoomAssignmentDetailsDto.RoommateDto.builder()
                            .studentId(student.getId())
                            .studentName(student.getFullName())
                            .studentEmail(student.getEmail())
                            .faculty(student.getFaculty())
                            .studyLevel(student.getStudyLevel())
                            .year(student.getYear())
                            .assignedFrom(assignment.getFromDate())
                            .isCurrentUser(false) // Always false since we filtered out current user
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
                .bathroomType(determineBathroomType(room))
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
    
    /**
     * Creates a manual room assignment with gender policy validation.
     */
    @Transactional
    public RoomAssignment assignStudentToRoom(Long studentId, Long roomId, LocalDate fromDate, LocalDate toDate) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", roomId));
        
        // Validation: Student not already assigned
        if (roomAssignmentRepository.existsByStudentIdAndToDateIsNull(studentId)) {
            throw new ResourceConflictException("Student is already assigned to a room");
        }
        
        // Validation: Room has available space
        if (room.getAvailableBeds() <= 0) {
            throw new ResourceConflictException("Room has no available beds");
        }
        
        // Validation: Gender policy match
        validateGenderPolicy(student, room);
        
        // Create room assignment
        RoomAssignment assignment = RoomAssignment.builder()
                .student(student)
                .room(room)
                .fromDate(fromDate != null ? fromDate : LocalDate.now())
                .toDate(toDate)
                .build();
        
        assignment = roomAssignmentRepository.save(assignment);
        
        // Update room occupancy
        room.setBedsOccupied(room.getBedsOccupied() + 1);
        roomRepository.save(room);
        
        log.info("Assigned student {} to room {} with gender policy validation", 
                student.getEmail(), room.getNumber());
        
        return assignment;
    }
    
    /**
     * Validates gender policy to prevent M/F mixing in same room.
     */
    private void validateGenderPolicy(User student, Room room) {
        // Get current occupants
        List<RoomAssignment> currentOccupants = roomAssignmentRepository
                .findActiveByRoomId(room.getId(), LocalDate.now());
        
        if (!currentOccupants.isEmpty()) {
            // Check if any current occupant has different gender
            boolean hasConflict = currentOccupants.stream()
                    .anyMatch(assignment -> !assignment.getStudent().getGender().equals(student.getGender()));
            
            if (hasConflict) {
                throw new ResourceConflictException(
                    "Cannot assign student: Gender policy violation. " +
                    "Room already has students of different gender.");
            }
        }
        
        // Also validate against room's gender policy
        GenderPolicy requiredPolicy = (student.getGender() == Gender.M) ? GenderPolicy.MALE : GenderPolicy.FEMALE;
        if (room.getGenderPolicy() != requiredPolicy) {
            throw new ResourceConflictException(
                "Cannot assign student: Room gender policy is " + room.getGenderPolicy() + 
                " but student gender is " + student.getGender());
        }
    }
    
    /**
     * Search rooms by student name/email.
     */
    @Transactional(readOnly = true)
    public List<RoomSearchResultDto> searchByStudent(String nameOrEmail) {
        List<User> students = userRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                nameOrEmail, nameOrEmail, org.springframework.data.domain.Sort.by("fullName"));
        
        return students.stream()
                .filter(user -> user.getRole() == Role.STUDENT)
                .limit(10) // Limit results
                .map(this::buildStudentRoomSearchResult)
                .collect(Collectors.toList());
    }
    
    /**
     * Search rooms by room ID/name.
     */
    @Transactional(readOnly = true) 
    public List<RoomSearchResultDto> searchByRoom(String roomIdOrName) {
        List<Room> rooms = roomRepository.findAll().stream()
                .filter(room -> 
                    room.getId().toString().contains(roomIdOrName) ||
                    room.getNumber().toLowerCase().contains(roomIdOrName.toLowerCase()) ||
                    (room.getDorm().getName() + " " + room.getNumber()).toLowerCase().contains(roomIdOrName.toLowerCase())
                )
                .limit(10)
                .collect(Collectors.toList());
        
        return rooms.stream()
                .map(this::buildRoomSearchResult)
                .collect(Collectors.toList());
    }
    
    private RoomSearchResultDto buildStudentRoomSearchResult(User student) {
        List<RoomAssignment> assignments = roomAssignmentRepository
                .findActiveByStudentId(student.getId(), LocalDate.now());
        
        if (assignments.isEmpty()) {
            return RoomSearchResultDto.builder()
                    .type("STUDENT_NO_ROOM")
                    .studentId(student.getId())
                    .studentName(student.getFullName())
                    .studentEmail(student.getEmail())
                    .message("Student has no active room assignment")
                    .build();
        }
        
        RoomAssignment assignment = assignments.get(0);
        Room room = assignment.getRoom();
        
        // Get roommates
        List<RoomAssignment> roommates = roomAssignmentRepository
                .findActiveByRoomId(room.getId(), LocalDate.now());
        List<String> roommateNames = roommates.stream()
                .filter(ra -> !ra.getStudent().getId().equals(student.getId()))
                .map(ra -> ra.getStudent().getFullName())
                .collect(Collectors.toList());
        
        return RoomSearchResultDto.builder()
                .type("STUDENT_WITH_ROOM")
                .studentId(student.getId())
                .studentName(student.getFullName())
                .studentEmail(student.getEmail())
                .roomId(room.getId())
                .roomNumber(room.getNumber())
                .dormName(room.getDorm().getName())
                .capacity(room.getCapacity())
                .bedsOccupied(room.getBedsOccupied())
                .roommates(roommateNames)
                .message("Student in " + room.getDorm().getName() + " - " + room.getNumber())
                .build();
    }
    
    private RoomSearchResultDto buildRoomSearchResult(Room room) {
        // Get current occupants
        List<RoomAssignment> occupants = roomAssignmentRepository
                .findActiveByRoomId(room.getId(), LocalDate.now());
        
        List<String> occupantNames = occupants.stream()
                .map(ra -> ra.getStudent().getFullName())
                .collect(Collectors.toList());
        
        String status = room.getBedsOccupied() == 0 ? "VACANT" :
                       room.getBedsOccupied() < room.getCapacity() ? "PARTIAL" : "OCCUPIED";
        
        return RoomSearchResultDto.builder()
                .type("ROOM_DETAILS")
                .roomId(room.getId())
                .roomNumber(room.getNumber())
                .dormName(room.getDorm().getName())
                .capacity(room.getCapacity())
                .bedsOccupied(room.getBedsOccupied())
                .occupantNames(occupantNames)
                .genderPolicy(room.getGenderPolicy())
                .status(status)
                .message(room.getDorm().getName() + " - " + room.getNumber() + " (" + status + ")")
                .build();
    }
    
    /**
     * Get current occupants of a room.
     */
    @Transactional(readOnly = true)
    public List<RoomOccupantDto> getRoomOccupants(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", roomId));
        
        List<RoomAssignment> activeAssignments = roomAssignmentRepository
                .findActiveByRoomId(roomId, LocalDate.now());
        
        return activeAssignments.stream()
                .map(assignment -> {
                    User student = assignment.getStudent();
                    return RoomOccupantDto.builder()
                            .studentId(student.getId())
                            .studentName(student.getFullName())
                            .studentEmail(student.getEmail())
                            .field(student.getField())
                            .studyLevel(student.getStudyLevel())
                            .year(student.getYear())
                            .fundingType(student.getFundingType().name())
                            .assignedFrom(assignment.getFromDate())
                            .assignedTo(assignment.getToDate())
                            .isActive(assignment.isActive())
                            .build();
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Determine bathroom type based on room characteristics
     */
    private BathroomType determineBathroomType(Room room) {
        if (Boolean.TRUE.equals(room.getHasBathroom())) {
            return BathroomType.PRIVATE;
        }
        
        // For rooms without private bathroom, determine shared type based on floor/capacity
        if (room.getCapacity() != null && room.getCapacity() <= 2) {
            return BathroomType.SHARED_FLOOR;
        } else if (room.getCapacity() != null && room.getCapacity() <= 4) {
            return BathroomType.SHARED_WING;
        }
        
        // Default fallback
        return BathroomType.SHARED_FLOOR;
    }
}
