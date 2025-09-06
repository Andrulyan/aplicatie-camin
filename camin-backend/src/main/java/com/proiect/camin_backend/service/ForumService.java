package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ForumService {
    
    private final ForumCategoryRepository categoryRepository;
    private final ForumThreadRepository threadRepository;
    private final ForumPostRepository postRepository;
    private final UserRepository userRepository;

    // Forum Categories
    @Transactional(readOnly = true)
    public List<ForumCategoryDto> getAllCategories() {
        return categoryRepository.findAllOrderByName().stream()
                .map(this::mapCategoryToDto)
                .collect(Collectors.toList());
    }

    // Forum Threads
    @Transactional(readOnly = true)
    public Page<ForumThreadDto> getThreadsByCategory(Long categoryId, Pageable pageable) {
        ForumCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum category", categoryId));
        
        return threadRepository.findByCategoryOrderByIsPinnedDescUpdatedAtDesc(category, pageable)
                .map(this::mapThreadToDto);
    }

    public ForumThreadDto createThread(Long categoryId, Long authorId, ForumThreadCreateRequest request) {
        ForumCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum category", categoryId));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        ForumThread thread = ForumThread.builder()
                .category(category)
                .author(author)
                .title(request.getTitle())
                .build();

        thread = threadRepository.save(thread);
        log.info("Created forum thread: {} by user: {}", thread.getTitle(), author.getEmail());
        
        return mapThreadToDto(thread);
    }

    // Forum Posts
    @Transactional(readOnly = true)
    public Page<ForumPostDto> getPostsByThread(Long threadId, Pageable pageable) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum thread", threadId));
        
        return postRepository.findByThreadOrderByCreatedAt(thread, pageable)
                .map(this::mapPostToDto);
    }

    public ForumPostDto createPost(Long threadId, Long authorId, ForumPostCreateRequest request) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum thread", threadId));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        if (thread.getIsLocked()) {
            throw new IllegalStateException("Cannot post to locked thread");
        }

        ForumPost post = ForumPost.builder()
                .thread(thread)
                .author(author)
                .content(request.getContent())
                .build();

        post = postRepository.save(post);
        
        // Update thread's updatedAt timestamp
        thread.setUpdatedAt(post.getCreatedAt());
        threadRepository.save(thread);
        
        log.info("Created forum post in thread: {} by user: {}", thread.getTitle(), author.getEmail());
        
        return mapPostToDto(post);
    }

    // Admin operations
    public ForumThreadDto lockThread(Long threadId, Boolean locked) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum thread", threadId));
        
        thread.setIsLocked(locked);
        thread = threadRepository.save(thread);
        
        log.info("Thread {} locked status changed to: {}", thread.getTitle(), locked);
        return mapThreadToDto(thread);
    }

    public ForumThreadDto pinThread(Long threadId, Boolean pinned) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum thread", threadId));
        
        thread.setIsPinned(pinned);
        thread = threadRepository.save(thread);
        
        log.info("Thread {} pinned status changed to: {}", thread.getTitle(), pinned);
        return mapThreadToDto(thread);
    }

    /**
     * Admin: Get all threads with optional filtering
     */
    @Transactional(readOnly = true)
    public Page<ForumThreadDto> getAllThreadsForAdmin(Long categoryId, String authorEmail, Pageable pageable) {
        Page<ForumThread> threads;
        
        if (categoryId != null && authorEmail != null) {
            // Filter by both category and author
            threads = threadRepository.findByCategoryIdAndAuthorEmailContainingIgnoreCaseOrderByUpdatedAtDesc(
                categoryId, authorEmail, pageable);
        } else if (categoryId != null) {
            // Filter by category only
            threads = threadRepository.findByCategoryIdOrderByUpdatedAtDesc(categoryId, pageable);
        } else if (authorEmail != null) {
            // Filter by author only  
            threads = threadRepository.findByAuthorEmailContainingIgnoreCaseOrderByUpdatedAtDesc(
                authorEmail, pageable);
        } else {
            // No filters - get all
            threads = threadRepository.findAllByOrderByUpdatedAtDesc(pageable);
        }
        
        return threads.map(this::mapThreadToDto);
    }

    /**
     * Admin: Get all posts with optional filtering
     */
    @Transactional(readOnly = true)
    public Page<ForumPostDto> getAllPostsForAdmin(Long threadId, String authorEmail, Pageable pageable) {
        Page<ForumPost> posts;
        
        if (threadId != null && authorEmail != null) {
            // Filter by both thread and author
            posts = postRepository.findByThreadIdAndAuthorEmailContainingIgnoreCaseOrderByCreatedAtDesc(
                threadId, authorEmail, pageable);
        } else if (threadId != null) {
            // Filter by thread only
            posts = postRepository.findByThreadIdOrderByCreatedAtDesc(threadId, pageable);
        } else if (authorEmail != null) {
            // Filter by author only
            posts = postRepository.findByAuthorEmailContainingIgnoreCaseOrderByCreatedAtDesc(
                authorEmail, pageable);
        } else {
            // No filters - get all recent posts
            posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        
        return posts.map(this::mapPostToDto);
    }

    /**
     * Admin: Delete a thread and all its posts
     */
    @Transactional
    public void deleteThread(Long threadId) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum thread", threadId));
        
        // Posts are deleted automatically due to CASCADE
        threadRepository.delete(thread);
        
        log.warn("Admin deleted forum thread: {} (ID: {})", thread.getTitle(), threadId);
    }

    /**
     * Admin: Delete a specific post
     */
    @Transactional
    public void deletePost(Long postId) {
        ForumPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Forum post", postId));
        
        ForumThread thread = post.getThread();
        postRepository.delete(post);
        
        // Update thread's updatedAt timestamp to reflect the change
        thread.setUpdatedAt(java.time.LocalDateTime.now());
        threadRepository.save(thread);
        
        log.warn("Admin deleted forum post: ID {} from thread: {}", postId, thread.getTitle());
    }

    // Mapping methods
    private ForumCategoryDto mapCategoryToDto(ForumCategory category) {
        return ForumCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .isLocked(category.getIsLocked())
                .createdAt(category.getCreatedAt())
                .build();
    }

    private ForumThreadDto mapThreadToDto(ForumThread thread) {
        Long postCount = postRepository.countByThreadId(thread.getId());
        
        return ForumThreadDto.builder()
                .id(thread.getId())
                .categoryId(thread.getCategory().getId())
                .categoryName(thread.getCategory().getName())
                .authorId(thread.getAuthor().getId())
                .authorName(thread.getAuthor().getFullName())
                .title(thread.getTitle())
                .createdAt(thread.getCreatedAt())
                .updatedAt(thread.getUpdatedAt())
                .isLocked(thread.getIsLocked())
                .isPinned(thread.getIsPinned())
                .postCount(postCount)
                .build();
    }

    private ForumPostDto mapPostToDto(ForumPost post) {
        return ForumPostDto.builder()
                .id(post.getId())
                .threadId(post.getThread().getId())
                .threadTitle(post.getThread().getTitle())
                .authorId(post.getAuthor().getId())
                .authorName(post.getAuthor().getFullName())
                .content(post.getContent())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
