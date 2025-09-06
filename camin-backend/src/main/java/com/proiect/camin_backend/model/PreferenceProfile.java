package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "preference_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PreferenceProfile {
    
    @Id
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    private User student;

    @Column(name = "cleanliness", nullable = false)
    private Integer cleanliness = 5; // 1-10 scale

    @Column(name = "quiet_hours", nullable = false)
    private Integer quietHours = 5; // 1-10 scale

    @Column(name = "smoker", nullable = false)
    private Boolean smoker = false;

    @Column(name = "ac_usage", nullable = false)
    private Integer acUsage = 5; // 1-10 scale

    @Column(name = "sociability", nullable = false)
    private Integer sociability = 5; // 1-10 scale

    @Column(name = "bedtime", nullable = false)
    private Integer bedtime = 5; // 1-10 scale

    @Column(name = "w_cleanliness", nullable = false)
    private Integer wCleanliness = 5; // weight 1-10

    @Column(name = "w_quiet_hours", nullable = false)
    private Integer wQuietHours = 5; // weight 1-10

    @Column(name = "w_smoker", nullable = false)
    private Integer wSmoker = 5; // weight 1-10

    @Column(name = "w_ac_usage", nullable = false)
    private Integer wAcUsage = 5; // weight 1-10

    @Column(name = "w_sociability", nullable = false)
    private Integer wSociability = 5; // weight 1-10

    @Column(name = "w_bedtime", nullable = false)
    private Integer wBedtime = 5; // weight 1-10

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
