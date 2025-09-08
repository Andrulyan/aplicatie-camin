package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "assignment_batches", indexes = {
    @Index(name = "idx_assignment_batches_status", columnList = "status"),
    @Index(name = "idx_assignment_batches_created_at", columnList = "created_at")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssignmentBatch {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "dorm_id", nullable = true)
    private Dorm dorm; // Can be null for "all dorms" batch

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = true)
    private Gender gender; // Can be null for "all genders" batch

    @Column(name = "algorithm", nullable = false, length = 50)
    private String algorithm; // "BASELINE"

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssignmentBatchStatus status = AssignmentBatchStatus.PENDING;

    @Builder.Default
    @Column(name = "total_requests", nullable = false)
    private Integer totalRequests = 0;

    @Builder.Default
    @Column(name = "total_proposals", nullable = false)
    private Integer totalProposals = 0;

    @Builder.Default
    @Column(name = "committed_proposals", nullable = false)
    private Integer committedProposals = 0;

    @Column(name = "processing_logs", columnDefinition = "TEXT")
    private String processingLogs;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "committed_at")
    private LocalDateTime committedAt;
}