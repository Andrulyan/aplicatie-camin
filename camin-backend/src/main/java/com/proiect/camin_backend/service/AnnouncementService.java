package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Announcement;
import com.proiect.camin_backend.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AnnouncementService {
    
    private final AnnouncementRepository announcementRepository;
    private final Optional<NotificationService> notificationService;

    @Transactional(readOnly = true)
    public Page<AnnouncementDto> getActiveAnnouncements(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return announcementRepository.findActiveAnnouncements(now, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementDto> getActiveAnnouncementsForUser(String userContext, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        List<String> audiences = Arrays.asList("ALL", userContext); // userContext could be "DORM" or "YEAR"
        
        return announcementRepository.findActiveAnnouncementsByAudience(audiences, now, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementDto> getAllAnnouncements(Pageable pageable) {
        return announcementRepository.findByOrderByPublishedAtDesc(pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public AnnouncementDto getAnnouncementById(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", id));
        return mapToDto(announcement);
    }

    public AnnouncementDto createAnnouncement(AnnouncementCreateRequest request) {
        Announcement announcement = Announcement.builder()
                .title(request.getTitle())
                .body(request.getBody())
                .publishedAt(request.getPublishedAt())
                .expiresAt(request.getExpiresAt())
                .audience(request.getAudience())
                .build();

        announcement = announcementRepository.save(announcement);
        log.info("Created announcement: {}", announcement.getTitle());
        
        // Send push notification about new announcement (if Firebase is enabled)
        if (notificationService.isPresent()) {
            String deepLink = "camin://announcements/" + announcement.getId();
            notificationService.get().sendNotificationToTopic("announcements", 
                    "Nou anunt!", announcement.getTitle(), deepLink);
        } else {
            log.debug("Notification service not available - skipping push notification for announcement: {}", 
                    announcement.getTitle());
        }
        
        return mapToDto(announcement);
    }

    public AnnouncementDto updateAnnouncement(Long id, AnnouncementCreateRequest request) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", id));

        announcement.setTitle(request.getTitle());
        announcement.setBody(request.getBody());
        announcement.setPublishedAt(request.getPublishedAt());
        announcement.setExpiresAt(request.getExpiresAt());
        announcement.setAudience(request.getAudience());

        announcement = announcementRepository.save(announcement);
        log.info("Updated announcement: {}", announcement.getTitle());
        
        return mapToDto(announcement);
    }

    public void deleteAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", id));
        
        announcementRepository.delete(announcement);
        log.info("Deleted announcement: {}", announcement.getTitle());
    }

    private AnnouncementDto mapToDto(Announcement announcement) {
        return AnnouncementDto.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .body(announcement.getBody())
                .publishedAt(announcement.getPublishedAt())
                .expiresAt(announcement.getExpiresAt())
                .audience(announcement.getAudience())
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}
