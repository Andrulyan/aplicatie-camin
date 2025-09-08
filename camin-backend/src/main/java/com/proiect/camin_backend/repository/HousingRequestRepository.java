package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.HousingRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingRequestRepository extends JpaRepository<HousingRequest, Long> {
    
    List<HousingRequest> findByStudentId(Long studentId);
    
    List<HousingRequest> findByStatus(HousingRequestStatus status);
    
    Page<HousingRequest> findByStatus(HousingRequestStatus status, Pageable pageable);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = :status AND hr.dormPref1 = :dormPref")
    List<HousingRequest> findByStatusAndDormPref1(@Param("status") HousingRequestStatus status, @Param("dormPref") String dormPref);
    
    boolean existsByStudentIdAndStatusIn(Long studentId, List<HousingRequestStatus> statuses);
    
    // Enhanced filtering queries
    @Query("SELECT hr FROM HousingRequest hr JOIN hr.student s WHERE " +
           "(:status IS NULL OR hr.status = :status) AND " +
           "(:dorm IS NULL OR hr.dormPref1 = :dorm OR hr.dormPref2 = :dorm OR hr.dormPref3 = :dorm) AND " +
           "(:gender IS NULL OR s.gender = :gender) AND " +
           "(:medical IS NULL OR (:medical = true AND hr.medicalPriority = true) OR (:medical = false AND hr.medicalPriority = false))")
    Page<HousingRequest> findWithFilters(@Param("status") HousingRequestStatus status,
                                       @Param("dorm") String dorm,
                                       @Param("gender") Gender gender,
                                       @Param("medical") Boolean medical,
                                       Pageable pageable);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = 'SUBMITTED' AND " +
           "(hr.dormPref1 = :dorm OR hr.dormPref2 = :dorm OR hr.dormPref3 = :dorm) AND " +
           "hr.student.gender = :gender " +
           "ORDER BY hr.medicalPriority DESC, hr.continuity DESC, hr.backlogs ASC, hr.createdAt ASC, hr.id ASC")
    List<HousingRequest> findSubmittedByDormAndGenderSorted(@Param("dorm") String dorm, @Param("gender") Gender gender);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = 'SUBMITTED' AND " +
           "(hr.dormPref1 = :dorm OR hr.dormPref2 = :dorm OR hr.dormPref3 = :dorm) AND " +
           "hr.student.gender = :gender AND " +
           "hr.chooseOwnRoommate = false " +
           "ORDER BY hr.medicalPriority DESC, hr.continuity DESC, hr.backlogs ASC, hr.createdAt ASC, hr.id ASC")
    List<HousingRequest> findEligibleForAssignment(@Param("dorm") String dorm, @Param("gender") Gender gender);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = 'SUBMITTED' AND " +
           "hr.student.gender = :gender AND " +
           "hr.chooseOwnRoommate = false " +
           "ORDER BY hr.medicalPriority DESC, hr.continuity DESC, hr.backlogs ASC, hr.createdAt ASC, hr.id ASC")
    List<HousingRequest> findEligibleForAllDorms(@Param("gender") Gender gender);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = 'SUBMITTED' AND " +
           "(hr.dormPref1 = :dorm OR hr.dormPref2 = :dorm OR hr.dormPref3 = :dorm) AND " +
           "hr.chooseOwnRoommate = false " +
           "ORDER BY hr.medicalPriority DESC, hr.continuity DESC, hr.backlogs ASC, hr.createdAt ASC, hr.id ASC")
    List<HousingRequest> findEligibleForDormAllGenders(@Param("dorm") String dorm);
    
    @Query("SELECT hr FROM HousingRequest hr WHERE hr.status = 'SUBMITTED' AND " +
           "hr.chooseOwnRoommate = false " +
           "ORDER BY hr.medicalPriority DESC, hr.continuity DESC, hr.backlogs ASC, hr.createdAt ASC, hr.id ASC")
    List<HousingRequest> findAllEligible();
    
    // Dashboard stats
    long countByStatus(HousingRequestStatus status);
    
    @Query("SELECT hr FROM HousingRequest hr ORDER BY hr.createdAt DESC LIMIT 5")
    List<HousingRequest> findTop5ByOrderByCreatedAtDesc();
}
