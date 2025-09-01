package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Decision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DecisionRepository extends JpaRepository<Decision, Long> {
    
    Optional<Decision> findByProposalId(Long proposalId);
    
    boolean existsByProposalId(Long proposalId);
}
