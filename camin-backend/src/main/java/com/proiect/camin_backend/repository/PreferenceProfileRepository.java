package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.PreferenceProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PreferenceProfileRepository extends JpaRepository<PreferenceProfile, Long> {
    
    Optional<PreferenceProfile> findByStudentId(Long studentId);
    
    boolean existsByStudentId(Long studentId);
    
    void deleteByStudentId(Long studentId);
}
