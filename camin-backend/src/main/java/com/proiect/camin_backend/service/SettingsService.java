package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.Settings;
import com.proiect.camin_backend.repository.SettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SettingsService {
    
    private final SettingsRepository settingsRepository;
    
    private static final String HOUSING_DEADLINE_KEY = "housing.deadline";
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    /**
     * Gets the housing request submission deadline.
     * @return LocalDateTime deadline or null if not set
     */
    public LocalDateTime getHousingDeadline() {
        Optional<String> value = settingsRepository.findValueByKey(HOUSING_DEADLINE_KEY);
        if (value.isPresent()) {
            try {
                return LocalDateTime.parse(value.get(), DATETIME_FORMATTER);
            } catch (DateTimeParseException e) {
                log.warn("Invalid housing deadline format in database: {}", value.get());
                return null;
            }
        }
        return null;
    }
    
    /**
     * Updates the housing request submission deadline.
     * @param deadline New deadline
     */
    public void updateHousingDeadline(LocalDateTime deadline) {
        String deadlineStr = deadline.format(DATETIME_FORMATTER);
        
        Optional<Settings> existing = settingsRepository.findBySettingKey(HOUSING_DEADLINE_KEY);
        if (existing.isPresent()) {
            Settings setting = existing.get();
            setting.setSettingValue(deadlineStr);
            settingsRepository.save(setting);
            log.info("Updated housing deadline to: {}", deadlineStr);
        } else {
            Settings setting = Settings.builder()
                    .settingKey(HOUSING_DEADLINE_KEY)
                    .settingValue(deadlineStr)
                    .description("Deadline for housing request editing (ISO datetime)")
                    .build();
            settingsRepository.save(setting);
            log.info("Created housing deadline setting: {}", deadlineStr);
        }
    }
    
    /**
     * Checks if the current time is before the housing deadline.
     * @return true if requests are still allowed, false if deadline passed
     */
    public boolean isHousingRequestAllowed() {
        LocalDateTime deadline = getHousingDeadline();
        if (deadline == null) {
            log.debug("No housing deadline set - requests allowed");
            return true; // No deadline set, allow requests
        }
        
        boolean allowed = LocalDateTime.now().isBefore(deadline);
        log.debug("Housing deadline: {}, current time: {}, allowed: {}", 
                deadline, LocalDateTime.now(), allowed);
        return allowed;
    }
    
    /**
     * Gets a setting value by key.
     * @param key Setting key
     * @return Setting value or null if not found
     */
    public String getSettingValue(String key) {
        return settingsRepository.findValueByKey(key).orElse(null);
    }
    
    /**
     * Sets a setting value by key.
     * @param key Setting key
     * @param value Setting value
     * @param description Setting description (optional)
     */
    public void setSettingValue(String key, String value, String description) {
        Optional<Settings> existing = settingsRepository.findBySettingKey(key);
        if (existing.isPresent()) {
            Settings setting = existing.get();
            setting.setSettingValue(value);
            if (description != null) {
                setting.setDescription(description);
            }
            settingsRepository.save(setting);
        } else {
            Settings setting = Settings.builder()
                    .settingKey(key)
                    .settingValue(value)
                    .description(description)
                    .build();
            settingsRepository.save(setting);
        }
    }
}