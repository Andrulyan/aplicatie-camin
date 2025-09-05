package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.exception.ValidationException;
import com.proiect.camin_backend.model.Event;
import com.proiect.camin_backend.model.EventSuggestion;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.EventRepository;
import com.proiect.camin_backend.repository.EventSuggestionRepository;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EventSuggestionService {
    
    private final EventSuggestionRepository suggestionRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public EventSuggestionDto createSuggestion(Long userId, EventSuggestionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        // Basic validation
        validateEventTimes(request.getSuggestedStartAt(), request.getSuggestedEndAt());

        String tagsString = request.getTags() != null ? 
                String.join(",", request.getTags()) : null;

        EventSuggestion suggestion = EventSuggestion.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .suggestedStartAt(request.getSuggestedStartAt())
                .suggestedEndAt(request.getSuggestedEndAt())
                .location(request.getLocation())
                .capacity(request.getCapacity())
                .tags(tagsString)
                .status("PENDING")
                .suggestedBy(user)
                .build();

        suggestion = suggestionRepository.save(suggestion);
        log.info("Created event suggestion: {} by user: {}", suggestion.getTitle(), user.getEmail());

        return mapToDto(suggestion);
    }

    @Transactional(readOnly = true)
    public Page<EventSuggestionDto> getAllSuggestions(Pageable pageable) {
        return suggestionRepository.findAllOrderByCreatedAtDesc(pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<EventSuggestionDto> getSuggestionsByStatus(String status, Pageable pageable) {
        return suggestionRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<EventSuggestionDto> getUserSuggestions(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return suggestionRepository.findBySuggestedByOrderByCreatedAtDesc(user, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public EventSuggestionDto getSuggestionById(Long id) {
        EventSuggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EventSuggestion", id));
        return mapToDto(suggestion);
    }

    public EventSuggestionDto processSuggestion(Long suggestionId, Long adminId, EventApprovalRequest request) {
        EventSuggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("EventSuggestion", suggestionId));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("User", adminId));

        if (!"PENDING".equals(suggestion.getStatus())) {
            throw new ValidationException("Event suggestion has already been processed");
        }

        suggestion.setReviewedBy(admin);
        suggestion.setReviewedAt(LocalDateTime.now());
        suggestion.setAdminNotes(request.getAdminNotes());

        if ("APPROVE".equals(request.getAction())) {
            // Validate event times again (timezone correct, start > now)
            validateEventTimesForApproval(suggestion.getSuggestedStartAt(), suggestion.getSuggestedEndAt());
            
            // Create actual event
            Event event = createEventFromSuggestion(suggestion);
            suggestion.setCreatedEvent(event);
            suggestion.setStatus("APPROVED");
            
            log.info("Approved event suggestion: {} and created event with ID: {}", 
                    suggestion.getTitle(), event.getId());
        } else {
            suggestion.setStatus("REJECTED");
            log.info("Rejected event suggestion: {} by admin: {}", 
                    suggestion.getTitle(), admin.getEmail());
        }

        suggestion = suggestionRepository.save(suggestion);
        return mapToDto(suggestion);
    }

    @Transactional(readOnly = true)
    public Long getPendingSuggestionsCount() {
        return suggestionRepository.countPendingSuggestions();
    }

    private Event createEventFromSuggestion(EventSuggestion suggestion) {
        Event event = Event.builder()
                .title(suggestion.getTitle())
                .description(suggestion.getDescription())
                .startAt(suggestion.getSuggestedStartAt())
                .endAt(suggestion.getSuggestedEndAt())
                .location(suggestion.getLocation())
                .capacity(suggestion.getCapacity())
                .tags(suggestion.getTags())
                .createdBy(suggestion.getSuggestedBy())
                .build();

        return eventRepository.save(event);
    }

    private void validateEventTimes(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        
        if (start.isBefore(now)) {
            throw new ValidationException("Event start time must be in the future");
        }
        
        if (end.isBefore(start) || end.isEqual(start)) {
            throw new ValidationException("Event end time must be after start time");
        }
    }

    private void validateEventTimesForApproval(LocalDateTime start, LocalDateTime end) {
        // More strict validation for approval (timezone correct)
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        
        if (start.isBefore(now.plusHours(1))) { // At least 1 hour in advance
            throw new ValidationException("Event start time must be at least 1 hour in the future");
        }
        
        if (end.isBefore(start) || end.isEqual(start)) {
            throw new ValidationException("Event end time must be after start time");
        }
        
        if (start.plusDays(30).isBefore(end)) { // Max 30 days duration
            throw new ValidationException("Event duration cannot exceed 30 days");
        }
    }

    private EventSuggestionDto mapToDto(EventSuggestion suggestion) {
        List<String> tags = suggestion.getTags() != null ? 
                Arrays.asList(suggestion.getTags().split(",")) : List.of();

        return EventSuggestionDto.builder()
                .id(suggestion.getId())
                .title(suggestion.getTitle())
                .description(suggestion.getDescription())
                .suggestedStartAt(suggestion.getSuggestedStartAt())
                .suggestedEndAt(suggestion.getSuggestedEndAt())
                .location(suggestion.getLocation())
                .capacity(suggestion.getCapacity())
                .tags(tags)
                .status(suggestion.getStatus())
                .adminNotes(suggestion.getAdminNotes())
                .suggestedBy(suggestion.getSuggestedBy().getId())
                .suggestedByName(suggestion.getSuggestedBy().getFullName())
                .reviewedBy(suggestion.getReviewedBy() != null ? suggestion.getReviewedBy().getId() : null)
                .reviewedByName(suggestion.getReviewedBy() != null ? suggestion.getReviewedBy().getFullName() : null)
                .reviewedAt(suggestion.getReviewedAt())
                .createdEventId(suggestion.getCreatedEvent() != null ? suggestion.getCreatedEvent().getId() : null)
                .createdAt(suggestion.getCreatedAt())
                .build();
    }
}
