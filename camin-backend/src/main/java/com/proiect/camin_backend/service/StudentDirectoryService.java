package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.StudentDirectoryDto;
import com.proiect.camin_backend.dto.StudentProfileDto;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.RoomAssignment;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.repository.RoomAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StudentDirectoryService {
    
    private final UserRepository userRepository;
    private final RoomAssignmentRepository roomAssignmentRepository;
    
    public Page<StudentDirectoryDto> searchStudents(String query, String dorm, Integer year, 
                                                   int page, int size) {
        // Enforce reasonable limits for public endpoint
        size = Math.min(size, 50); // Max 50 results per page
        
        Pageable pageable = PageRequest.of(page, size, 
                Sort.by(Sort.Direction.ASC, "fullName", "id"));
        
        Page<User> students = userRepository.findStudentsForDirectory(
                query, dorm, year, pageable);
        
        return students.map(this::mapToDirectoryDto);
    }
    
    private StudentDirectoryDto mapToDirectoryDto(User student) {
        // Get current dorm and room assignment if any
        DormRoomInfo dormRoomInfo = getCurrentDormRoomInfo(student.getId());
        
        return StudentDirectoryDto.builder()
                .id(student.getId())
                .fullName(student.getFullName())
                .faculty(student.getFaculty())
                .field(student.getField())
                .studyLevel(student.getStudyLevel())
                .year(student.getYear())
                .gender(student.getGender() != null ? student.getGender().name() : null)
                .dormName(dormRoomInfo.dormName)
                .roomNumber(dormRoomInfo.roomNumber)
                .build();
    }
    
    private DormRoomInfo getCurrentDormRoomInfo(Long studentId) {
        try {
            Optional<RoomAssignment> activeAssignment = roomAssignmentRepository
                    .findActiveByStudentId(studentId, LocalDate.now())
                    .stream()
                    .findFirst();
            
            if (activeAssignment.isPresent()) {
                RoomAssignment assignment = activeAssignment.get();
                String dormName = assignment.getRoom().getDorm().getName();
                String roomNumber = assignment.getRoom().getNumber();
                return new DormRoomInfo(dormName, roomNumber);
            } else {
                return new DormRoomInfo(null, null);
            }
        } catch (Exception e) {
            // Log but don't fail - dormName and roomNumber are optional
            log.debug("Could not get dorm/room info for student {}: {}", studentId, e.getMessage());
            return new DormRoomInfo(null, null);
        }
    }
    
    public StudentProfileDto getStudentProfile(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        
        // Get current dorm and room assignment if any
        DormRoomInfo dormRoomInfo = getCurrentDormRoomInfo(student.getId());
        
        return StudentProfileDto.builder()
                .id(student.getId())
                .fullName(student.getFullName())
                .faculty(student.getFaculty())
                .field(student.getField())
                .studyLevel(student.getStudyLevel())
                .year(student.getYear())
                .gender(student.getGender() != null ? student.getGender().name() : null)
                .dormName(dormRoomInfo.dormName)
                .roomNumber(dormRoomInfo.roomNumber)
                .hasActiveAssignment(dormRoomInfo.dormName != null)
                .memberSince(student.getCreatedAt() != null ? 
                    student.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : 
                    LocalDateTime.now())
                .build();
    }
    
    // Helper class for returning dorm and room info
    private static class DormRoomInfo {
        final String dormName;
        final String roomNumber;
        
        DormRoomInfo(String dormName, String roomNumber) {
            this.dormName = dormName;
            this.roomNumber = roomNumber;
        }
    }
}
