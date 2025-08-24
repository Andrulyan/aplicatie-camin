package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Dorm;
import com.proiect.camin_backend.model.GenderPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DormRepository extends JpaRepository<Dorm, Long> {
    
    boolean existsByNameIgnoreCase(String name);
    
    Optional<Dorm> findByNameIgnoreCase(String name);
    
    List<Dorm> findByActiveAndGenderPolicy(Boolean active, GenderPolicy genderPolicy);
    
    List<Dorm> findByActive(Boolean active);
    
    List<Dorm> findByGenderPolicy(GenderPolicy genderPolicy);
    
    // Paginated versions
    Page<Dorm> findByActiveAndGenderPolicy(Boolean active, GenderPolicy genderPolicy, Pageable pageable);
    
    Page<Dorm> findByActive(Boolean active, Pageable pageable);
    
    Page<Dorm> findByGenderPolicy(GenderPolicy genderPolicy, Pageable pageable);
    
    // Aggregate queries for rooms
    @Query("SELECT COUNT(r) FROM Room r WHERE r.dorm.id = :dormId AND r.active = true")
    Long countActiveRooms(@Param("dormId") Long dormId);
    
    @Query("SELECT COALESCE(SUM(r.capacity), 0) FROM Room r WHERE r.dorm.id = :dormId AND r.active = true")
    Long sumActiveBeds(@Param("dormId") Long dormId);
    
    @Query("SELECT COALESCE(SUM(r.bedsOccupied), 0) FROM Room r WHERE r.dorm.id = :dormId AND r.active = true")
    Long sumActiveBedsOccupied(@Param("dormId") Long dormId);
}

