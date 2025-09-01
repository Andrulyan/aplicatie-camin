package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.ForumCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ForumCategoryRepository extends JpaRepository<ForumCategory, Long> {
    
    Optional<ForumCategory> findByName(String name);
    
    List<ForumCategory> findByIsLockedFalseOrderByName();
    
    @Query("SELECT c FROM ForumCategory c ORDER BY c.name")
    List<ForumCategory> findAllOrderByName();
}
