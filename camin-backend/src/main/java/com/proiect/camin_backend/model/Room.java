package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rooms", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_rooms_dorm_number", columnNames = {"dorm_id", "number"})
    },
    indexes = {
        @Index(name = "idx_rooms_dorm_id", columnList = "dorm_id"),
        @Index(name = "idx_rooms_floor", columnList = "floor"),
        @Index(name = "idx_rooms_type", columnList = "type"),
        @Index(name = "idx_rooms_active", columnList = "active"),
        @Index(name = "idx_rooms_monthly_rent", columnList = "monthly_rent")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Room {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dorm_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rooms_dorm"))
    private Dorm dorm;

    @Column(name = "number", nullable = false, length = 50)
    private String number;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "floor")
    private Integer floor;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private RoomType type;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Builder.Default
    @Column(name = "beds_occupied", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer bedsOccupied = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender_policy", nullable = false, length = 10)
    private GenderPolicy genderPolicy;

    @Builder.Default
    @Column(name = "active", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean active = true;

    @Builder.Default
    @Column(name = "monthly_rent", nullable = false, precision = 10, scale = 2, columnDefinition = "DECIMAL(10,2) DEFAULT 0.00")
    private BigDecimal monthlyRent = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "has_bathroom", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean hasBathroom = false;

    @Builder.Default
    @Column(name = "has_kitchen", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean hasKitchen = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    // Computed property - not stored in DB
    public Integer getAvailableBeds() {
        return capacity - bedsOccupied;
    }

    // Business methods
    public Boolean hasAvailableSlots() {
        return bedsOccupied < capacity;
    }
}
