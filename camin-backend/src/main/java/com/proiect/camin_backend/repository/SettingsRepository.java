package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Settings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettingsRepository extends JpaRepository<Settings, Long> {
    
    Optional<Settings> findBySettingKey(String settingKey);
    
    @Query("SELECT s.settingValue FROM Settings s WHERE s.settingKey = :key")
    Optional<String> findValueByKey(@Param("key") String settingKey);
    
    boolean existsBySettingKey(String settingKey);
}