package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.StudentDirectoryDto;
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
        // Get current dorm assignment if any
        String dormName = getCurrentDormName(student.getId());
        
        return StudentDirectoryDto.builder()
                .id(student.getId())
                .fullName(student.getFullName())
                .field(student.getField())
                .studyLevel(student.getStudyLevel())
                .year(student.getYear())
                .gender(student.getGender() != null ? student.getGender().name() : null)
                .dormName(dormName)
                .build();
    }
    
    private String getCurrentDormName(Long studentId) {
        try {
            Optional<RoomAssignment> activeAssignment = roomAssignmentRepository
                    .findActiveByStudentId(studentId, LocalDate.now())
                    .stream()
                    .findFirst();
            
            return activeAssignment
                    .map(assignment -> assignment.getRoom().getDorm().getName())
                    .orElse(null);
        } catch (Exception e) {
            // Log but don't fail - dormName is optional
            log.debug("Could not get dorm name for student {}: {}", studentId, e.getMessage());
            return null;
        }
    }
}
