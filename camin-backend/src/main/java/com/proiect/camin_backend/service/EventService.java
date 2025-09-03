package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Event;
import com.proiect.camin_backend.model.EventSignup;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.EventRepository;
import com.proiect.camin_backend.repository.EventSignupRepository;
import com.proiect.camin_backend.repository.UserRepository;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EventService {
    
    private final EventRepository eventRepository;
    private final EventSignupRepository eventSignupRepository;
    private final UserRepository userRepository;
    private final Optional<NotificationService> notificationService;

    @Transactional(readOnly = true)
    public Page<EventDto> getUpcomingEvents(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return eventRepository.findUpcomingEvents(now, pageable)
                .map(event -> mapToDto(event, null));
    }

    @Transactional(readOnly = true)
    public Page<EventDto> getEventsInDateRange(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return eventRepository.findByDateRange(from, to, pageable)
                .map(event -> mapToDto(event, null));
    }

    @Transactional(readOnly = true)
    public Page<EventDto> getEventsByTag(String tag, Pageable pageable) {
        return eventRepository.findByTag(tag, pageable)
                .map(event -> mapToDto(event, null));
    }

    @Transactional(readOnly = true)
    public Page<EventDto> searchEvents(String keyword, Pageable pageable) {
        return eventRepository.searchByKeyword(keyword, pageable)
                .map(event -> mapToDto(event, null));
    }

    @Transactional(readOnly = true)
    public Page<EventDto> getEventsForUser(Long userId, LocalDateTime from, LocalDateTime to, String tag, String keyword, Pageable pageable) {
        Page<Event> events;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            events = eventRepository.searchByKeyword(keyword, pageable);
        } else if (tag != null && !tag.trim().isEmpty()) {
            events = eventRepository.findByTag(tag, pageable);
        } else if (from != null && to != null) {
            events = eventRepository.findByDateRange(from, to, pageable);
        } else {
            events = eventRepository.findUpcomingEvents(LocalDateTime.now(), pageable);
        }
        
        return events.map(event -> mapToDto(event, userId));
    }

    @Transactional(readOnly = true)
    public EventDto getEventById(Long id, Long userId) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        return mapToDto(event, userId);
    }

    public EventDto createEvent(Long createdBy, EventCreateRequest request) {
        User creator = userRepository.findById(createdBy)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdBy));

        String tagsString = request.getTags() != null ? 
                String.join(",", request.getTags()) : null;

        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .location(request.getLocation())
                .capacity(request.getCapacity())
                .tags(tagsString)
                .createdBy(creator)
                .build();

        event = eventRepository.save(event);
        log.info("Created event: {} by user: {}", event.getTitle(), creator.getEmail());
        
        // Send push notification about new event (if Firebase is enabled)
        if (notificationService.isPresent()) {
            String deepLink = "camin://events/" + event.getId();
            notificationService.get().sendNotificationToTopic("events", 
                    "Eveniment nou!", event.getTitle(), deepLink);
        } else {
            log.debug("Notification service not available - skipping push notification for event: {}", 
                    event.getTitle());
        }
        
        return mapToDto(event, null);
    }

    public EventDto updateEvent(Long id, EventCreateRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));

        String tagsString = request.getTags() != null ? 
                String.join(",", request.getTags()) : null;

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartAt(request.getStartAt());
        event.setEndAt(request.getEndAt());
        event.setLocation(request.getLocation());
        event.setCapacity(request.getCapacity());
        event.setTags(tagsString);

        event = eventRepository.save(event);
        log.info("Updated event: {}", event.getTitle());
        
        return mapToDto(event, null);
    }

    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        
        eventRepository.delete(event);
        log.info("Deleted event: {}", event.getTitle());
    }

    // Event Signups
    public EventSignupDto signupForEvent(Long eventId, Long studentId, EventSignupRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", studentId));

        Optional<EventSignup> existingSignup = eventSignupRepository.findByEventAndStudent(event, student);
        
        EventSignup signup;
        if (existingSignup.isPresent()) {
            signup = existingSignup.get();
            signup.setStatus(request.getStatus());
            log.info("Updated event signup for event: {} by user: {} to status: {}", 
                    event.getTitle(), student.getEmail(), request.getStatus());
        } else {
            signup = EventSignup.builder()
                    .event(event)
                    .student(student)
                    .status(request.getStatus())
                    .build();
            log.info("Created event signup for event: {} by user: {} with status: {}", 
                    event.getTitle(), student.getEmail(), request.getStatus());
        }

        // Check capacity if signing up as GOING
        if ("GOING".equals(request.getStatus()) && event.getCapacity() != null) {
            Long goingCount = eventSignupRepository.countByEventIdAndStatus(eventId, "GOING");
            if (goingCount >= event.getCapacity()) {
                throw new IllegalStateException("Event is at full capacity");
            }
        }

        signup = eventSignupRepository.save(signup);
        return mapSignupToDto(signup);
    }

    @Transactional(readOnly = true)
    public Page<EventSignupDto> getEventSignups(Long eventId, Pageable pageable) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
        
        return eventSignupRepository.findByEventOrderByCreatedAt(event, pageable)
                .map(this::mapSignupToDto);
    }

    @Transactional(readOnly = true)
    public Page<EventSignupDto> getUserSignups(Long userId, Pageable pageable) {
        List<String> activeStatuses = Arrays.asList("GOING", "INTERESTED");
        return eventSignupRepository.findByStudentIdAndStatusIn(userId, activeStatuses, pageable)
                .map(this::mapSignupToDto);
    }

    // Mapping methods
    private EventDto mapToDto(Event event, Long userId) {
        List<String> tags = event.getTags() != null ? 
                Arrays.asList(event.getTags().split(",")) : List.of();
        
        Long signupCount = eventSignupRepository.countByEventIdAndStatus(event.getId(), "GOING");
        
        String userSignupStatus = null;
        if (userId != null) {
            Optional<EventSignup> userSignup = eventSignupRepository.findByEventAndStudent(
                    event, userRepository.findById(userId).orElse(null));
            if (userSignup.isPresent()) {
                userSignupStatus = userSignup.get().getStatus();
            }
        }

        return EventDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .startAt(event.getStartAt())
                .endAt(event.getEndAt())
                .location(event.getLocation())
                .capacity(event.getCapacity())
                .tags(tags)
                .createdBy(event.getCreatedBy().getId())
                .createdByName(event.getCreatedBy().getFullName())
                .createdAt(event.getCreatedAt())
                .signupCount(signupCount)
                .userSignupStatus(userSignupStatus)
                .build();
    }

    private EventSignupDto mapSignupToDto(EventSignup signup) {
        return EventSignupDto.builder()
                .id(signup.getId())
                .eventId(signup.getEvent().getId())
                .eventTitle(signup.getEvent().getTitle())
                .studentId(signup.getStudent().getId())
                .studentName(signup.getStudent().getFullName())
                .status(signup.getStatus())
                .createdAt(signup.getCreatedAt())
                .build();
    }
}
