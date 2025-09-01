package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.EventSignup;
import com.proiect.camin_backend.model.Event;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventSignupRepository extends JpaRepository<EventSignup, Long> {
    
    Optional<EventSignup> findByEventAndStudent(Event event, User student);
    
    List<EventSignup> findByEventOrderByCreatedAt(Event event);
    
    List<EventSignup> findByStudentOrderByCreatedAtDesc(User student);
    
    Page<EventSignup> findByEventOrderByCreatedAt(Event event, Pageable pageable);
    
    @Query("SELECT COUNT(s) FROM EventSignup s WHERE s.event.id = :eventId AND s.status = :status")
    Long countByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") String status);
    
    @Query("SELECT s FROM EventSignup s WHERE s.student.id = :studentId AND s.status IN (:statuses) ORDER BY s.createdAt DESC")
    Page<EventSignup> findByStudentIdAndStatusIn(@Param("studentId") Long studentId, @Param("statuses") List<String> statuses, Pageable pageable);
    
    // Pentru AI recomandări
    List<EventSignup> findByStudentId(Long studentId);
    
    @Query("SELECT COUNT(s) FROM EventSignup s WHERE s.event.id = :eventId")
    Long countByEventId(@Param("eventId") Long eventId);
}
