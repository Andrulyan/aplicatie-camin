package com.proiect.camin_backend.repository;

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
}
