package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Contract;
import com.proiect.camin_backend.model.ContractStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    
    List<Contract> findByStudentId(Long studentId);
    
    List<Contract> findByRoomId(Long roomId);
    
    List<Contract> findByStatus(ContractStatus status);
    
    Page<Contract> findByStatus(ContractStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Contract c WHERE c.status = :status AND c.startDate >= :startDate")
    List<Contract> findByStatusAndStartDateAfter(@Param("status") ContractStatus status, @Param("startDate") LocalDate startDate);
    
    boolean existsByStudentIdAndStatus(Long studentId, ContractStatus status);
}
