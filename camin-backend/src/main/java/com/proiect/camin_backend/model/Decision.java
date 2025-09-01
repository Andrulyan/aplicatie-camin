package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "decisions", indexes = {
    @Index(name = "idx_decisions_proposal_id", columnList = "proposal_id"),
    @Index(name = "idx_decisions_created_at", columnList = "created_at")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Decision {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false, unique = true)
    private Proposal proposal;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false)
    private ProposalStatus decision; // ACCEPTED or REJECTED

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "decided_by", length = 100)
    private String decidedBy; // "ADMIN" or "AI_AUTO"

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
