package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_suggestions", indexes = {
    @Index(name = "idx_event_suggestions_status", columnList = "status"),
    @Index(name = "idx_event_suggestions_suggested_by", columnList = "suggested_by")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSuggestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "suggested_start_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime suggestedStartAt;

    @Column(name = "suggested_end_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime suggestedEndAt;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "tags", columnDefinition = "TEXT")
    private String tags; // CSV: "sport,gaming,voluntariat"

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PENDING, APPROVED, REJECTED

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes; // Admin feedback/reason for rejection

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggested_by", nullable = false)
    private User suggestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy; // Admin who approved/rejected

    @Column(name = "reviewed_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_event_id") // Link to Event if approved
    private Event createdEvent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;
}
