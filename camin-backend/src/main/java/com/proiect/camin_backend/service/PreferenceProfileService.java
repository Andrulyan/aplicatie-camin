package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.PreferenceProfileDto;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PreferenceProfileService {
    
    private final PreferenceProfileRepository preferenceProfileRepository;
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public PreferenceProfileDto getByStudentId(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        PreferenceProfile profile = preferenceProfileRepository.findByStudentId(studentId)
                .orElse(createDefaultProfile(student));
        
        return toDto(profile);
    }
    
    @Transactional
    public PreferenceProfileDto updateByStudentId(Long studentId, PreferenceProfileDto dto) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        PreferenceProfile profile = preferenceProfileRepository.findByStudentId(studentId)
                .orElse(createDefaultProfile(student));
        
        // Update fields with null checks
        if (dto.getCleanliness() != null) profile.setCleanliness(dto.getCleanliness());
        if (dto.getQuietHours() != null) profile.setQuietHours(dto.getQuietHours());
        if (dto.getSmoker() != null) profile.setSmoker(dto.getSmoker());
        if (dto.getAcUsage() != null) profile.setAcUsage(dto.getAcUsage());
        if (dto.getSociability() != null) profile.setSociability(dto.getSociability());
        if (dto.getBedtime() != null) profile.setBedtime(dto.getBedtime());
        if (dto.getWCleanliness() != null) profile.setWCleanliness(dto.getWCleanliness());
        if (dto.getWQuietHours() != null) profile.setWQuietHours(dto.getWQuietHours());
        if (dto.getWSmoker() != null) profile.setWSmoker(dto.getWSmoker());
        if (dto.getWAcUsage() != null) profile.setWAcUsage(dto.getWAcUsage());
        if (dto.getWSociability() != null) profile.setWSociability(dto.getWSociability());
        if (dto.getWBedtime() != null) profile.setWBedtime(dto.getWBedtime());
        
        PreferenceProfile saved = preferenceProfileRepository.save(profile);
        return toDto(saved);
    }
    
    private PreferenceProfile createDefaultProfile(User student) {
        return PreferenceProfile.builder()
                .studentId(student.getId())
                .student(student)
                .cleanliness(5)
                .quietHours(5)
                .smoker(false)
                .acUsage(5)
                .sociability(5)
                .bedtime(5)
                .wCleanliness(5)
                .wQuietHours(5)
                .wSmoker(5)
                .wAcUsage(5)
                .wSociability(5)
                .wBedtime(5)
                .build();
    }
    
    private PreferenceProfileDto toDto(PreferenceProfile profile) {
        return PreferenceProfileDto.builder()
                .studentId(profile.getStudentId())
                .cleanliness(profile.getCleanliness())
                .quietHours(profile.getQuietHours())
                .smoker(profile.getSmoker())
                .acUsage(profile.getAcUsage())
                .sociability(profile.getSociability())
                .bedtime(profile.getBedtime())
                .wCleanliness(profile.getWCleanliness())
                .wQuietHours(profile.getWQuietHours())
                .wSmoker(profile.getWSmoker())
                .wAcUsage(profile.getWAcUsage())
                .wSociability(profile.getWSociability())
                .wBedtime(profile.getWBedtime())
                .build();
    }
}
