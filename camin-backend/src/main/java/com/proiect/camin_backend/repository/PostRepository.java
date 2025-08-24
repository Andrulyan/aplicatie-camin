package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Post;
import com.proiect.camin_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    
    Page<Post> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    
    Page<Post> findByIsAnnouncementTrueOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Post> findByIsPinnedTrueOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Post> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword% OR p.tags LIKE %:keyword%")
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.category = :category AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> searchByCategoryAndKeyword(@Param("category") String category, @Param("keyword") String keyword, Pageable pageable);
    
    List<Post> findByTagsContaining(String tag);
    
    @Query("SELECT p FROM Post p ORDER BY p.likesCount DESC, p.createdAt DESC")
    Page<Post> findMostPopularPosts(Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.createdAt >= FUNCTION('DATE_SUB', CURRENT_DATE, 7) ORDER BY p.createdAt DESC")
    Page<Post> findRecentPosts(Pageable pageable);
    
    @Query("SELECT DISTINCT p.category FROM Post p")
    List<String> findAllCategories();
}
