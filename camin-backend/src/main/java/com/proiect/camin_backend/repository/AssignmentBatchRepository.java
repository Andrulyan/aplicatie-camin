package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.AssignmentBatch;
import com.proiect.camin_backend.model.AssignmentBatchStatus;
import com.proiect.camin_backend.model.Gender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentBatchRepository extends JpaRepository<AssignmentBatch, Long> {
    
    List<AssignmentBatch> findByStatus(AssignmentBatchStatus status);
    
    Page<AssignmentBatch> findByStatus(AssignmentBatchStatus status, Pageable pageable);
    
    @Query("SELECT ab FROM AssignmentBatch ab WHERE " +
           "(:dormId IS NULL OR ab.dorm.id = :dormId) AND " +
           "(:gender IS NULL OR ab.gender = :gender) AND " +
           "(:status IS NULL OR ab.status = :status) " +
           "ORDER BY ab.createdAt DESC")
    Page<AssignmentBatch> findByFilters(@Param("dormId") Long dormId,
                                       @Param("gender") Gender gender,
                                       @Param("status") AssignmentBatchStatus status,
                                       Pageable pageable);
    
    @Query("SELECT COUNT(ab) FROM AssignmentBatch ab WHERE ab.status = :status")
    long countByStatus(@Param("status") AssignmentBatchStatus status);
}
