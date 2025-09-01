package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "proposals", indexes = {
    @Index(name = "idx_proposals_batch_id", columnList = "batch_id"),
    @Index(name = "idx_proposals_status", columnList = "status"),
    @Index(name = "idx_proposals_score", columnList = "score")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Proposal {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private AssignmentBatch batch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "housing_request_id", nullable = false)
    private HousingRequest housingRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "score", nullable = false, precision = 10, scale = 6)
    private BigDecimal score;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProposalStatus status = ProposalStatus.PENDING;

    @Column(name = "priority_reasons", columnDefinition = "JSON")
    private String priorityReasons;

    @Column(name = "compatibility_details", columnDefinition = "JSON")
    private String compatibilityDetails;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;
}