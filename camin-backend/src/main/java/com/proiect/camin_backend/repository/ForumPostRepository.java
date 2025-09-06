package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.ForumPost;
import com.proiect.camin_backend.model.ForumThread;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ForumPostRepository extends JpaRepository<ForumPost, Long> {
    
    Page<ForumPost> findByThreadOrderByCreatedAt(ForumThread thread, Pageable pageable);
    
    Page<ForumPost> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);
    
    @Query("SELECT COUNT(p) FROM ForumPost p WHERE p.thread.id = :threadId")
    Long countByThreadId(@Param("threadId") Long threadId);
    
    @Query("SELECT p FROM ForumPost p WHERE LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ForumPost> searchByContent(@Param("keyword") String keyword, Pageable pageable);
    
    // Admin filtering methods
    Page<ForumPost> findByThreadIdOrderByCreatedAtDesc(Long threadId, Pageable pageable);
    
    @Query("SELECT p FROM ForumPost p WHERE LOWER(p.author.email) LIKE LOWER(CONCAT('%', :email, '%')) ORDER BY p.createdAt DESC")
    Page<ForumPost> findByAuthorEmailContainingIgnoreCaseOrderByCreatedAtDesc(@Param("email") String email, Pageable pageable);
    
    @Query("SELECT p FROM ForumPost p WHERE p.thread.id = :threadId AND LOWER(p.author.email) LIKE LOWER(CONCAT('%', :email, '%')) ORDER BY p.createdAt DESC")
    Page<ForumPost> findByThreadIdAndAuthorEmailContainingIgnoreCaseOrderByCreatedAtDesc(
        @Param("threadId") Long threadId, @Param("email") String email, Pageable pageable);
    
    Page<ForumPost> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
