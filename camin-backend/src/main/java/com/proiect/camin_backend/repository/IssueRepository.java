package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Issue;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {
    
    Page<Issue> findByReporterOrderByCreatedAtDesc(User reporter, Pageable pageable);
    
    Page<Issue> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    
    Page<Issue> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    
    Page<Issue> findByPriorityOrderByCreatedAtDesc(String priority, Pageable pageable);
    
    Page<Issue> findByAssignedToOrderByCreatedAtDesc(Long assignedTo, Pageable pageable);
    
    @Query("SELECT i FROM Issue i WHERE i.room.id = :roomId ORDER BY i.createdAt DESC")
    Page<Issue> findByRoomId(@Param("roomId") Long roomId, Pageable pageable);
    
    @Query("SELECT i FROM Issue i WHERE i.priority = 'URGENT' AND i.status IN ('OPEN', 'IN_PROGRESS') ORDER BY i.createdAt DESC")
    List<Issue> findUrgentOpenIssues();
    
    @Query("SELECT i FROM Issue i WHERE i.status = 'OPEN' ORDER BY " +
           "CASE WHEN i.priority = 'URGENT' THEN 1 " +
           "     WHEN i.priority = 'HIGH' THEN 2 " +
           "     WHEN i.priority = 'MEDIUM' THEN 3 " +
           "     ELSE 4 END, i.createdAt ASC")
    Page<Issue> findOpenIssuesByPriority(Pageable pageable);
    
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.status = :status")
    Long countByStatus(@Param("status") String status);
    
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.reporter.id = :userId AND i.status = 'OPEN'")
    Long countOpenIssuesByUser(@Param("userId") Long userId);
    
    List<Issue> findByStatusAndCategory(String status, String category);
}
