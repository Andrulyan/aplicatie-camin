package com.proiect.camin_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.proiect.camin_backend.dto.HousingRequestCreateDto;
import com.proiect.camin_backend.dto.HousingRequestDto;
import com.proiect.camin_backend.dto.PreferenceProfileDto;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.HousingRequestStatus;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HousingRequestService {
    
    private final HousingRequestRepository housingRequestRepository;
    private final UserRepository userRepository;
    private final PreferenceProfileService preferenceProfileService;
    private final ObjectMapper objectMapper;
    
    @Transactional(readOnly = true)
    public List<HousingRequestDto> getByStudentId(Long studentId) {
        if (!userRepository.existsById(studentId)) {
            throw new RuntimeException("Student not found");
        }
        
        List<HousingRequest> requests = housingRequestRepository.findByStudentId(studentId);
        return requests.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Gets the room size preference from the student's active housing request.
     * Returns null if no active request or no preference set.
     */
    public Integer getRoomSizePreferenceForStudent(Long studentId) {
        List<HousingRequestStatus> activeStatuses = Arrays.asList(
                HousingRequestStatus.SUBMITTED,
                HousingRequestStatus.PROPOSED, 
                HousingRequestStatus.ASSIGNED
        );
        
        return housingRequestRepository.findByStudentId(studentId).stream()
                .filter(request -> activeStatuses.contains(request.getStatus()))
                .findFirst()
                .map(HousingRequest::getRoomSizePref)
                .orElse(2); // Default to 2-person room if no active request or no preference
    }
    
    @Transactional
    public HousingRequestDto createForStudent(Long studentId, HousingRequestCreateDto dto) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Check if student already has a non-draft request
        List<HousingRequestStatus> activeStatuses = Arrays.asList(
                HousingRequestStatus.SUBMITTED, 
                HousingRequestStatus.PROPOSED, 
                HousingRequestStatus.ASSIGNED
        );
        
        if (housingRequestRepository.existsByStudentIdAndStatusIn(studentId, activeStatuses)) {
            throw new RuntimeException("Student already has an active housing request");
        }
        
        // Get preferences snapshot
        PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(studentId);
        String preferencesJson = null;
        try {
            preferencesJson = objectMapper.writeValueAsString(preferences);
        } catch (Exception e) {
            log.warn("Failed to serialize preferences for student {}: {}", studentId, e.getMessage());
        }
        
        HousingRequest request = HousingRequest.builder()
                .student(student)
                .dormPref1(dto.getDormPref1())
                .dormPref2(dto.getDormPref2())
                .dormPref3(dto.getDormPref3())
                .roomSizePref(dto.getRoomSizePref())
                .medicalNote(dto.getMedicalNote())
                .chooseOwnRoommate(dto.getChooseOwnRoommate() != null ? dto.getChooseOwnRoommate() : false)
                .status(HousingRequestStatus.SUBMITTED)
                .snapshotPreferencesJson(preferencesJson)
                .backlogs(0)
                .continuity(false)
                .medicalPriority(false)
                .build();
        
        HousingRequest saved = housingRequestRepository.save(request);
        return toDto(saved);
    }
    
    @Transactional(readOnly = true)
    public Page<HousingRequestDto> findAll(HousingRequestStatus status, String dorm, Gender gender, 
                                         Boolean medical, Pageable pageable) {
        Page<HousingRequest> page = housingRequestRepository.findWithFilters(
                status, dorm, gender, medical, pageable);
        
        return page.map(this::toDto);
    }
    
    @Transactional
    public HousingRequestDto updateForStudent(Long studentId, Long requestId, HousingRequestCreateDto dto) {
        // Verify student exists
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Find the housing request and verify it belongs to the student
        HousingRequest request = housingRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Housing request not found"));
        
        if (!request.getStudent().getId().equals(studentId)) {
            throw new RuntimeException("Housing request does not belong to this student");
        }
        
        // Only allow updates if status is DRAFT or SUBMITTED (not yet processed)
        if (request.getStatus() == HousingRequestStatus.ASSIGNED || 
            request.getStatus() == HousingRequestStatus.REJECTED) {
            throw new RuntimeException("Cannot update housing request with status: " + request.getStatus());
        }
        
        // Update preferences snapshot
        String preferencesJson;
        try {
            PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(studentId);
            preferencesJson = objectMapper.writeValueAsString(preferences);
        } catch (Exception e) {
            log.warn("Could not serialize preferences for student {}: {}", studentId, e.getMessage());
            preferencesJson = "{}";
        }
        
        // Update the fields
        request.setDormPref1(dto.getDormPref1());
        request.setDormPref2(dto.getDormPref2());
        request.setDormPref3(dto.getDormPref3());
        request.setRoomSizePref(dto.getRoomSizePref());
        request.setMedicalNote(dto.getMedicalNote());
        request.setChooseOwnRoommate(dto.getChooseOwnRoommate() != null ? dto.getChooseOwnRoommate() : false);
        request.setSnapshotPreferencesJson(preferencesJson);
        // Note: Admin-only fields (backlogs, continuity, medicalPriority) are not updated
        
        HousingRequest updated = housingRequestRepository.save(request);
        log.info("Updated housing request {} for student {}", requestId, studentId);
        return toDto(updated);
    }
    
    public HousingRequestDto toDto(HousingRequest request) {
        return HousingRequestDto.builder()
                .id(request.getId())
                .studentId(request.getStudent().getId())
                .studentEmail(request.getStudent().getEmail())
                .studentFullName(request.getStudent().getFullName())
                .studentGender(request.getStudent().getGender().toString())
                .dormPref1(request.getDormPref1())
                .dormPref2(request.getDormPref2())
                .dormPref3(request.getDormPref3())
                .roomSizePref(request.getRoomSizePref())
                .medicalNote(request.getMedicalNote())
                .status(request.getStatus())
                .backlogs(request.getBacklogs())
                .continuity(request.getContinuity())
                .medicalPriority(request.getMedicalPriority())
                .chooseOwnRoommate(request.getChooseOwnRoommate())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
