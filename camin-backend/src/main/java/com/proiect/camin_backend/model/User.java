package com.proiect.camin_backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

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

    @Column(name="funding_type")
    private String fundingType; // "buget" / "taxa"

    @Builder.Default
    @Column(name="must_change_password")
    private Boolean mustChangePassword = true;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name="role")
    private Role role = Role.STUDENT;

    @Builder.Default
    @Column(name="created_at")
    private Instant createdAt = Instant.now();
}
