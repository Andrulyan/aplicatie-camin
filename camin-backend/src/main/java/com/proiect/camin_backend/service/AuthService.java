package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import com.proiect.camin_backend.model.Gender;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
    }

    public void validateEmailDomain(String email) {
        if (email == null || !email.endsWith("@stud.acs.upb.ro")) {
            throw new IllegalArgumentException("Email domain not allowed");
        }
    }

    @Transactional
    public void register(RegisterRequest req, boolean createdByAdmin) {
        validateEmailDomain(req.getEmail());
        if (users.existsByEmail(req.getEmail())) throw new IllegalArgumentException("Email already used");

        Role role = (req.getRole() != null && req.getRole().equalsIgnoreCase("ADMIN")) ? Role.ADMIN : Role.STUDENT;

        User u = User.builder()
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .faculty(req.getFaculty())
                .field(req.getField())
                .studyLevel(req.getStudyLevel())
                .year(req.getYear())
                .fundingType(req.getFundingType())
                .gender(req.getGender() != null ? req.getGender() : Gender.M)
                .exemption(req.getExemption() != null ? req.getExemption() : "none")
                .exemptionPct(req.getExemptionPct() != null ? req.getExemptionPct() : 0)
                .mustChangePassword(true) // force change on first login
                .role(role)
                .createdAt(Instant.now())
                .build();
        users.save(u);
    }

    public AuthResponse login(LoginRequest req) {
        validateEmailDomain(req.getEmail());
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        User u = users.findByEmail(req.getEmail()).orElseThrow();
        String access = jwt.generateAccessToken(u.getEmail(), Map.of(
                "role", "ROLE_" + u.getRole().name()
        ));
        String refresh = jwt.generateRefreshToken(u.getEmail());
        return AuthResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .mustChangePassword(Boolean.TRUE.equals(u.getMustChangePassword()))
                .build();
    }

    public AuthResponse refresh(RefreshRequest req) {
        String email = jwt.extractSubject(req.getRefreshToken());
        User u = users.findByEmail(email).orElseThrow();
        String access = jwt.generateAccessToken(email, Map.of("role", "ROLE_" + u.getRole().name()));
        return AuthResponse.builder()
                .accessToken(access)
                .refreshToken(req.getRefreshToken())
                .mustChangePassword(Boolean.TRUE.equals(u.getMustChangePassword()))
                .build();
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest req) {
        User u = users.findByEmail(email).orElseThrow();
        // optional: verify oldPassword; pentru demo poți permite set direct
        u.setPasswordHash(encoder.encode(req.getNewPassword()));
        u.setMustChangePassword(false);
        users.save(u);
    }

    public UserProfileDto me(String email) {
        User u = users.findByEmail(email).orElseThrow();
        return UserProfileDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .faculty(u.getFaculty())
                .field(u.getField())
                .studyLevel(u.getStudyLevel())
                .year(u.getYear())
                .fundingType(u.getFundingType().name())
                .gender(u.getGender().name())
                .exemption(u.getExemption())
                .exemptionPct(u.getExemptionPct())
                .role(u.getRole().name())
                .createdAt(u.getCreatedAt().toString())
                .build();
    }
}
