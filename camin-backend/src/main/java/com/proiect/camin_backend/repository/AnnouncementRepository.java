package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    @Query("SELECT a FROM Announcement a WHERE a.publishedAt <= :now AND (a.expiresAt IS NULL OR a.expiresAt > :now) ORDER BY a.publishedAt DESC")
    Page<Announcement> findActiveAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);
    
    @Query("SELECT a FROM Announcement a WHERE a.audience IN (:audiences) AND a.publishedAt <= :now AND (a.expiresAt IS NULL OR a.expiresAt > :now) ORDER BY a.publishedAt DESC")
    Page<Announcement> findActiveAnnouncementsByAudience(@Param("audiences") List<String> audiences, @Param("now") LocalDateTime now, Pageable pageable);
    
    Page<Announcement> findByOrderByPublishedAtDesc(Pageable pageable);
    
    @Query("SELECT a FROM Announcement a WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.body) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY a.publishedAt DESC")
    Page<Announcement> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
