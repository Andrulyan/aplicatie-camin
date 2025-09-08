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
                .orElse(null);
        
        // If profile doesn't exist, return DTO with defaults WITHOUT creating in DB
        // The profile will be created when user first saves preferences
        if (profile == null) {
            return toDtoWithDefaults(studentId);
        }
        
        return toDto(profile);
    }
    
    @Transactional
    public PreferenceProfileDto updateByStudentId(Long studentId, PreferenceProfileDto dto) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        PreferenceProfile profile = preferenceProfileRepository.findByStudentId(studentId)
                .orElse(createDefaultProfileInMemory(student));
        
        // Apply smart weight defaults if needed (handles incomplete UI data)
        dto.applySmartWeightDefaults();
        
        // Update preference fields with null checks
        if (dto.getCleanliness() != null) profile.setCleanliness(dto.getCleanliness());
        if (dto.getQuietHours() != null) profile.setQuietHours(dto.getQuietHours());
        if (dto.getSmoker() != null) profile.setSmoker(dto.getSmoker());
        if (dto.getAcUsage() != null) profile.setAcUsage(dto.getAcUsage());
        if (dto.getSociability() != null) profile.setSociability(dto.getSociability());
        if (dto.getBedtime() != null) profile.setBedtime(dto.getBedtime());
        
        // Update weight fields with smart validation
        if (dto.getWCleanliness() != null) {
            profile.setWCleanliness(validateAndAdjustWeight(dto.getWCleanliness(), dto.getCleanliness()));
        }
        if (dto.getWQuietHours() != null) {
            profile.setWQuietHours(validateAndAdjustWeight(dto.getWQuietHours(), dto.getQuietHours()));
        }
        if (dto.getWSmoker() != null) {
            // For smoker, weight logic is different (boolean preference)
            profile.setWSmoker(Math.max(1, Math.min(10, dto.getWSmoker())));
        }
        if (dto.getWAcUsage() != null) {
            profile.setWAcUsage(validateAndAdjustWeight(dto.getWAcUsage(), dto.getAcUsage()));
        }
        if (dto.getWSociability() != null) {
            profile.setWSociability(validateAndAdjustWeight(dto.getWSociability(), dto.getSociability()));
        }
        if (dto.getWBedtime() != null) {
            profile.setWBedtime(validateAndAdjustWeight(dto.getWBedtime(), dto.getBedtime()));
        }
        
        PreferenceProfile saved = preferenceProfileRepository.save(profile);
        return toDto(saved);
    }
    
    /**
     * Validates and adjusts weight values to ensure they follow smart logic patterns
     */
    private Integer validateAndAdjustWeight(Integer weight, Integer preferenceValue) {
        if (weight == null) return 5; // Default neutral weight
        
        // Clamp to valid range
        weight = Math.max(1, Math.min(10, weight));
        
        // If weight is exactly 9, it's likely from UI checkbox (high importance)
        if (weight == 9) return 9;
        
        // If weight matches preference value (+/- 1), it's natural pattern (checkbox unchecked)
        if (preferenceValue != null && Math.abs(weight - preferenceValue) <= 1) {
            return weight;
        }
        
        // For other cases, allow the weight but log for monitoring
        // In production, you might want to add logging here
        return weight;
    }
    
    @Transactional
    public PreferenceProfile createDefaultProfileTransactional(User student) {
        PreferenceProfile profile = createDefaultProfileInMemory(student);
        // Save in separate write transaction
        return preferenceProfileRepository.save(profile);
    }
    
    private PreferenceProfile createDefaultProfileInMemory(User student) {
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
    
    /**
     * Returns a DTO with default values WITHOUT saving to database.
     * This prevents Hibernate session conflicts in read-only transactions.
     */
    private PreferenceProfileDto toDtoWithDefaults(Long studentId) {
        return PreferenceProfileDto.builder()
                .studentId(studentId)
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
}
