package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Proposal;
import com.proiect.camin_backend.model.ProposalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProposalRepository extends JpaRepository<Proposal, Long> {
    
    List<Proposal> findByBatchIdOrderByScoreDesc(Long batchId);
    
    Page<Proposal> findByBatchIdOrderByScoreDesc(Long batchId, Pageable pageable);
    
    List<Proposal> findByBatchIdAndStatus(Long batchId, ProposalStatus status);
    
    @Query("SELECT COUNT(p) FROM Proposal p WHERE p.batch.id = :batchId AND p.status = :status")
    long countByBatchIdAndStatus(@Param("batchId") Long batchId, @Param("status") ProposalStatus status);
    
    @Query("SELECT p FROM Proposal p WHERE p.batch.id = :batchId AND p.status = :status ORDER BY p.score DESC")
    Page<Proposal> findByBatchIdAndStatus(@Param("batchId") Long batchId, 
                                         @Param("status") ProposalStatus status, 
                                         Pageable pageable);
}
