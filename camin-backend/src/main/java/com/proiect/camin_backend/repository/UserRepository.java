package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.model.FundingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    java.util.Optional<User> findByEmail(String email);

    Page<User> findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
            String email, String fullName, Pageable pageable);

    List<User> findAll(Sort sort);

    List<User> findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
            String email, String fullName, Sort sort);
            
    Page<User> findByRole(Role role, Pageable pageable);
    
    Page<User> findByRoleAndEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
            Role role, String email, String fullName, Pageable pageable);
    
    // Noi metode pentru câmpurile adăugate
    List<User> findByGender(Gender gender);
    
    List<User> findByFundingType(FundingType fundingType);
    
    List<User> findByExemption(String exemption);
    
    @Query("SELECT u FROM User u WHERE u.exemptionPct > :minExemptionPct")
    List<User> findByExemptionPctGreaterThan(@Param("minExemptionPct") Integer minExemptionPct);
    
    Page<User> findByGenderAndRole(Gender gender, Role role, Pageable pageable);
    
    Page<User> findByFundingTypeAndRole(FundingType fundingType, Role role, Pageable pageable);
    
    // Pentru AI recomandări colegi de cameră
    @Query("SELECT u FROM User u WHERE u.id != :excludeStudentId AND u.role = 'STUDENT' " +
           "AND (:gender IS NULL OR u.gender = :gender) " +
           "AND (:dormId IS NULL OR EXISTS (SELECT hr FROM HousingRequest hr WHERE hr.student = u AND (hr.dormPref1 = :dormId OR hr.dormPref2 = :dormId OR hr.dormPref3 = :dormId))) " +
           "ORDER BY u.id")
    List<User> findPotentialRoommates(@Param("excludeStudentId") Long excludeStudentId, 
                                     @Param("gender") String gender, 
                                     @Param("dormId") Long dormId);
    
    // Dashboard stats
    long countByRole(Role role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.id IN " +
           "(SELECT DISTINCT ra.student.id FROM RoomAssignment ra WHERE ra.endDate IS NULL)")
    long countByRoleAndActive(@Param("role") Role role, @Param("active") Boolean active);
}
