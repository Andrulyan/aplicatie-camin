package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    @Query("SELECT e FROM Event e WHERE e.startAt >= :from AND e.endAt <= :to ORDER BY e.startAt")
    Page<Event> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.tags LIKE CONCAT('%', :tag, '%') ORDER BY e.startAt")
    Page<Event> findByTag(@Param("tag") String tag, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.startAt")
    Page<Event> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.startAt >= :now ORDER BY e.startAt")
    Page<Event> findUpcomingEvents(@Param("now") LocalDateTime now, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.startAt >= :from AND e.startAt <= :to ORDER BY e.startAt")
    List<Event> findUpcomingEventsInRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    
    @Query("SELECT e FROM Event e WHERE e.startAt >= :now ORDER BY e.startAt")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now);
}
