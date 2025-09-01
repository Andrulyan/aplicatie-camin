package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_signups", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_signups_event_student", columnNames = {"event_id", "student_id"})
    },
    indexes = {
        @Index(name = "idx_event_signups_event_id", columnList = "event_id"),
        @Index(name = "idx_event_signups_student_id", columnList = "student_id")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventSignup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // GOING, INTERESTED, CANCELLED

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;
}
