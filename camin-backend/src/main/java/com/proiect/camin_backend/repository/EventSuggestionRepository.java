package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.EventSuggestion;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventSuggestionRepository extends JpaRepository<EventSuggestion, Long> {
    
    @Query("SELECT es FROM EventSuggestion es ORDER BY es.createdAt DESC")
    Page<EventSuggestion> findAllOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT es FROM EventSuggestion es WHERE es.status = :status ORDER BY es.createdAt DESC")
    Page<EventSuggestion> findByStatusOrderByCreatedAtDesc(@Param("status") String status, Pageable pageable);
    
    @Query("SELECT es FROM EventSuggestion es WHERE es.suggestedBy = :user ORDER BY es.createdAt DESC")
    Page<EventSuggestion> findBySuggestedByOrderByCreatedAtDesc(@Param("user") User user, Pageable pageable);
    
    @Query("SELECT COUNT(es) FROM EventSuggestion es WHERE es.status = 'PENDING'")
    Long countPendingSuggestions();
    
    List<EventSuggestion> findByStatus(String status);
}
