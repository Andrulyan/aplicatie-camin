package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.ForumThread;
import com.proiect.camin_backend.model.ForumCategory;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumThreadRepository extends JpaRepository<ForumThread, Long> {
    
    Page<ForumThread> findByCategoryOrderByIsPinnedDescUpdatedAtDesc(ForumCategory category, Pageable pageable);
    
    Page<ForumThread> findByAuthorOrderByUpdatedAtDesc(User author, Pageable pageable);
    
    List<ForumThread> findByIsPinnedTrueOrderByUpdatedAtDesc();
    
    @Query("SELECT t FROM ForumThread t WHERE t.category.id = :categoryId AND t.isLocked = false ORDER BY t.isPinned DESC, t.updatedAt DESC")
    Page<ForumThread> findActiveByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);
    
    @Query("SELECT t FROM ForumThread t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ForumThread> searchByTitle(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT t FROM ForumThread t WHERE t.isLocked = false ORDER BY t.updatedAt DESC")
    List<ForumThread> findRecentThreads();
    
    // Admin filtering methods
    Page<ForumThread> findByCategoryIdOrderByUpdatedAtDesc(Long categoryId, Pageable pageable);
    
    @Query("SELECT t FROM ForumThread t WHERE LOWER(t.author.email) LIKE LOWER(CONCAT('%', :email, '%')) ORDER BY t.updatedAt DESC")
    Page<ForumThread> findByAuthorEmailContainingIgnoreCaseOrderByUpdatedAtDesc(@Param("email") String email, Pageable pageable);
    
    @Query("SELECT t FROM ForumThread t WHERE t.category.id = :categoryId AND LOWER(t.author.email) LIKE LOWER(CONCAT('%', :email, '%')) ORDER BY t.updatedAt DESC")
    Page<ForumThread> findByCategoryIdAndAuthorEmailContainingIgnoreCaseOrderByUpdatedAtDesc(
        @Param("categoryId") Long categoryId, @Param("email") String email, Pageable pageable);
    
    Page<ForumThread> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
