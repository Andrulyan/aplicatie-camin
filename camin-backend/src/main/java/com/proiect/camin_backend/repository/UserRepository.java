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
    
    // Pentru AI recomandări colegi de cameră - strict same gender filtering
    @Query("SELECT u FROM User u WHERE u.id != :excludeStudentId AND u.role = 'STUDENT' " +
           "AND u.gender = :gender " +
           "AND (:dormId IS NULL OR EXISTS (SELECT hr FROM HousingRequest hr WHERE hr.student = u AND (hr.dormPref1 = :dormId OR hr.dormPref2 = :dormId OR hr.dormPref3 = :dormId))) " +
           "ORDER BY u.id")
    List<User> findPotentialRoommates(@Param("excludeStudentId") Long excludeStudentId, 
                                     @Param("gender") Gender gender, 
                                     @Param("dormId") Long dormId);
    
    // Directory search with GDPR-safe filtering
    @Query("SELECT u FROM User u WHERE u.role = 'STUDENT' " +
           "AND (:query IS NULL OR :query = '' OR " +
           "    LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND (:year IS NULL OR u.year = :year) " +
           "AND (:dorm IS NULL OR :dorm = '' OR " +
           "    EXISTS (SELECT ra FROM RoomAssignment ra " +
           "            WHERE ra.student = u " +
           "            AND (ra.toDate IS NULL OR ra.toDate > CURRENT_DATE) " +
           "            AND LOWER(ra.room.dorm.name) LIKE LOWER(CONCAT('%', :dorm, '%')))) " +
           "ORDER BY u.fullName, u.id")
    Page<User> findStudentsForDirectory(@Param("query") String query,
                                       @Param("dorm") String dorm,
                                       @Param("year") Integer year,
                                       Pageable pageable);
    
    // Dashboard stats
    long countByRole(Role role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.id IN " +
           "(SELECT DISTINCT ra.student.id FROM RoomAssignment ra WHERE ra.toDate IS NULL)")
    long countByRoleAndActive(@Param("role") Role role, @Param("active") Boolean active);
}
