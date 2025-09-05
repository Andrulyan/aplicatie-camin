package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.Settings;
import com.proiect.camin_backend.repository.SettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SettingsService {
    
    private final SettingsRepository settingsRepository;
    private static final String HOUSING_DEADLINE_KEY = "housing.deadline";
    
    @Transactional(readOnly = true)
    public Optional<LocalDateTime> getHousingDeadline() {
        return settingsRepository.findBySettingKey(HOUSING_DEADLINE_KEY)
                .map(settings -> {
                    try {
                        return LocalDateTime.parse(settings.getSettingValue());
                    } catch (Exception e) {
                        log.warn("Failed to parse housing deadline: {}", settings.getSettingValue(), e);
                        return null;
                    }
                });
    }
    
    @Transactional
    public LocalDateTime setHousingDeadline(LocalDateTime deadline) {
        String deadlineStr = deadline.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        Settings settings = settingsRepository.findBySettingKey(HOUSING_DEADLINE_KEY)
                .orElse(Settings.builder()
                        .settingKey(HOUSING_DEADLINE_KEY)
                        .description("Deadline for housing request editing (ISO datetime)")
                        .build());
        
        settings.setSettingValue(deadlineStr);
        settingsRepository.save(settings);
        
        log.info("Housing deadline updated to: {}", deadlineStr);
        return deadline;
    }
    
    @Transactional(readOnly = true)
    public boolean isHousingDeadlinePassed() {
        return getHousingDeadline()
                .map(deadline -> LocalDateTime.now().isAfter(deadline))
                .orElse(false); // If no deadline set, allow editing
    }
}
