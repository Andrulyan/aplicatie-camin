package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Payment;
import com.proiect.camin_backend.model.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByContractId(Long contractId);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);
    
    @Query("SELECT p FROM Payment p WHERE p.status = :status AND p.dueDate <= :dueDate")
    List<Payment> findByStatusAndDueDateBefore(@Param("status") PaymentStatus status, @Param("dueDate") LocalDate dueDate);
    
    List<Payment> findByMonth(Integer month);
    
    boolean existsByContractIdAndMonth(Long contractId, Integer month);
    
    // Dashboard overdue payments
    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.dueDate < CURRENT_DATE ORDER BY p.dueDate ASC LIMIT 5")
    List<Payment> findTop5OverduePayments();
}
