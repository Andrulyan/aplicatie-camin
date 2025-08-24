package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "dorms", indexes = {
    @Index(name = "idx_dorms_active", columnList = "active"),
    @Index(name = "idx_dorms_gender_policy", columnList = "gender_policy")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Dorm {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "address", length = 255)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender_policy", length = 10)
    private GenderPolicy genderPolicy;

    @Builder.Default
    @Column(name = "has_shared_kitchen", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean hasSharedKitchen = false;

    @Builder.Default
    @Column(name = "active", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean active = true;

    @Builder.Default
    @Column(name = "total_rooms", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer totalRooms = 0;

    @Builder.Default
    @Column(name = "total_beds", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer totalBeds = 0;

    @Builder.Default
    @Column(name = "beds_occupied", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer bedsOccupied = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    // Computed property - not stored in DB
    public Integer getAvailableBeds() {
        return totalBeds - bedsOccupied;
    }
}
