package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Ticket;
import com.proiect.camin_backend.model.TicketStatus;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Student - find their own tickets
    Page<Ticket> findByStudentOrderByCreatedAtDesc(User student, Pageable pageable);

    // Admin - find all tickets with various filters
    Page<Ticket> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Filter by status
    Page<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatus status, Pageable pageable);

    // Filter by category
    Page<Ticket> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);

    // Filter by status and category
    Page<Ticket> findByStatusAndCategoryOrderByCreatedAtDesc(TicketStatus status, String category, Pageable pageable);

    // Filter by dorm
    @Query("SELECT t FROM Ticket t WHERE t.dorm.id = :dormId ORDER BY t.createdAt DESC")
    Page<Ticket> findByDormId(@Param("dormId") Long dormId, Pageable pageable);

    // Filter by room
    @Query("SELECT t FROM Ticket t WHERE t.room.id = :roomId ORDER BY t.createdAt DESC")
    Page<Ticket> findByRoomId(@Param("roomId") Long roomId, Pageable pageable);

    // Complex query for admin with multiple filters
    @Query("SELECT t FROM Ticket t " +
           "WHERE (:status IS NULL OR t.status = :status) " +
           "AND (:category IS NULL OR t.category = :category) " +
           "AND (:dormId IS NULL OR t.dorm.id = :dormId) " +
           "AND (:roomId IS NULL OR t.room.id = :roomId) " +
           "AND (:studentEmail IS NULL OR LOWER(t.student.email) LIKE LOWER(CONCAT('%', :studentEmail, '%'))) " +
           "AND (:from IS NULL OR t.createdAt >= :from) " +
           "AND (:to IS NULL OR t.createdAt <= :to) " +
           "ORDER BY t.createdAt DESC")
    Page<Ticket> findTicketsWithFilters(
        @Param("status") TicketStatus status,
        @Param("category") String category,
        @Param("dormId") Long dormId,
        @Param("roomId") Long roomId,
        @Param("studentEmail") String studentEmail,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to,
        Pageable pageable
    );

    // Count by status (for dashboard)
    long countByStatus(TicketStatus status);

    // Count open tickets by student (for rate limiting)
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.student.id = :studentId AND t.status = 'OPEN'")
    long countOpenTicketsByStudent(@Param("studentId") Long studentId);

    // Count tickets created by student in last N hours (for rate limiting)
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.student.id = :studentId AND t.createdAt >= :since")
    long countTicketsByStudentSince(@Param("studentId") Long studentId, @Param("since") LocalDateTime since);

    // Find tickets for CSV export (admin only) - last 90 days
    @Query("SELECT t FROM Ticket t WHERE t.createdAt >= :since " +
           "AND (:status IS NULL OR t.status = :status) " +
           "ORDER BY t.createdAt DESC")
    Page<Ticket> findTicketsForExport(@Param("since") LocalDateTime since, 
                                      @Param("status") TicketStatus status, 
                                      Pageable pageable);
    
    // Dashboard latest items
    @Query("SELECT t FROM Ticket t ORDER BY t.createdAt DESC LIMIT 5")
    List<Ticket> findTop5ByOrderByCreatedAtDesc();
}
