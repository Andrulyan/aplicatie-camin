package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "housing_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HousingRequest {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "dorm_pref1", length = 10)
    private String dormPref1;

    @Column(name = "dorm_pref2", length = 10)
    private String dormPref2;

    @Column(name = "dorm_pref3", length = 10)
    private String dormPref3;

    @Column(name = "room_size_pref")
    private Integer roomSizePref;

    @Column(name = "medical_note", length = 255)
    private String medicalNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private HousingRequestStatus status = HousingRequestStatus.DRAFT;

    @Column(name = "snapshot_preferences_json", columnDefinition = "JSON")
    private String snapshotPreferencesJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "backlogs", nullable = false)
    private Integer backlogs = 0;

    @Column(name = "continuity", nullable = false)
    private Boolean continuity = false;

    @Column(name = "medical_priority", nullable = false)
    private Boolean medicalPriority = false;
    
    @Column(name = "choose_own_roommate", nullable = false)
    private Boolean chooseOwnRoommate = false;
}
