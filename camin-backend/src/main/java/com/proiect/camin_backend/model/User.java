package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, name="email")
    private String email;

    @Column(nullable=false, name="password_hash")
    private String passwordHash;

    @Column(name="full_name")
    private String fullName;

    @Column(name="faculty")
    private String faculty; // "ACS"

    @Column(name="field")
    private String field;   // "IS" / "CTI"

    @Column(name="study_level")
    private String studyLevel; // "L" / "M" / "D"

    @Column(name="year_of_study")
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(name="funding_type", nullable=false)
    private FundingType fundingType; // BUDGET / TAXA

    @Enumerated(EnumType.STRING)
    @Column(name="gender", nullable=false)
    private Gender gender; // M / F

    @Column(name="exemption", nullable=false)
    private String exemption; // none, orfan1, orfan2, cadru_didactic, social

    @Column(name="exemption_pct", nullable=false)
    private Integer exemptionPct; // 0..100

    @Builder.Default
    @Column(name="must_change_password")
    private Boolean mustChangePassword = true;

    @Column(name="fcm_token", length=500)
    private String fcmToken;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name="role")
    private Role role = Role.STUDENT;

    @Builder.Default
    @Column(name="created_at")
    private Instant createdAt = Instant.now();

    // User blocking/banning system
    @Builder.Default
    @Column(name="is_banned", nullable=false)
    private Boolean isBanned = false;

    @Column(name="banned_until")
    private LocalDateTime bannedUntil;

    @Column(name="ban_reason", columnDefinition = "TEXT")
    private String banReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="banned_by_admin_id")
    private User bannedByAdmin;

    @Column(name="banned_at")
    private LocalDateTime bannedAt;

    /**
     * Check if user is currently banned
     */
    public boolean isCurrentlyBanned() {
        if (!Boolean.TRUE.equals(isBanned)) {
            return false;
        }
        // If bannedUntil is null, it's a permanent ban
        if (bannedUntil == null) {
            return true;
        }
        // Check if ban has expired
        return LocalDateTime.now().isBefore(bannedUntil);
    }
}
