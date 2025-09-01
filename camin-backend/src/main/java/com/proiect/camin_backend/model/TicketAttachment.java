package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_attachments", indexes = {
    @Index(name = "idx_ticket_attachments_ticket_id", columnList = "ticket_id"),
    @Index(name = "idx_ticket_attachments_uploaded_at", columnList = "uploaded_at")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TicketAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @NotBlank
    @Column(name = "filename", nullable = false, length = 255)
    private String filename;

    @NotBlank
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Positive
    @Column(name = "size", nullable = false)
    private Long size;

    @NotBlank
    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey; // Path or key where the file is stored

    @CreationTimestamp
    @Column(name = "uploaded_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime uploadedAt;
}
