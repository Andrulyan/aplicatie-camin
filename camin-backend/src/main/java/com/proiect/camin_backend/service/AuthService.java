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
import java.security.SecureRandom;
import com.proiect.camin_backend.model.Gender;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimitService loginRateLimitService;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwt,
                       RefreshTokenService refreshTokenService, LoginRateLimitService loginRateLimitService) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
        this.refreshTokenService = refreshTokenService;
        this.loginRateLimitService = loginRateLimitService;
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

    public AuthResponse login(LoginRequest req, String clientIp) {
        // Check rate limiting before attempting authentication
        loginRateLimitService.checkLoginRateLimit(clientIp);
        
        validateEmailDomain(req.getEmail());
        
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
            User u = users.findByEmail(req.getEmail()).orElseThrow();
            
            // Reset rate limiting on successful login
            loginRateLimitService.resetLoginAttempts(clientIp);
            
            String access = jwt.generateAccessToken(u.getEmail(), Map.of(
                    "role", "ROLE_" + u.getRole().name()
            ));
            String refresh = refreshTokenService.createRefreshToken(u.getEmail());
            return AuthResponse.builder()
                    .accessToken(access)
                    .refreshToken(refresh)
                    .mustChangePassword(Boolean.TRUE.equals(u.getMustChangePassword()))
                    .build();
        } catch (BadCredentialsException e) {
            // Don't reset rate limit on failed login - let it count towards the limit
            throw e;
        }
    }
    
    // Legacy method for backward compatibility
    public AuthResponse login(LoginRequest req) {
        return login(req, "unknown");
    }

    public AuthResponse refresh(RefreshRequest req) {
        // Validate refresh token
        if (!refreshTokenService.isValidToken(req.getRefreshToken())) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }
        
        String email = refreshTokenService.getUserEmailFromToken(req.getRefreshToken());
        User u = users.findByEmail(email).orElseThrow();
        
        // Revoke old token and create new ones
        refreshTokenService.revokeToken(req.getRefreshToken());
        String newRefresh = refreshTokenService.createRefreshToken(email);
        String access = jwt.generateAccessToken(email, Map.of("role", "ROLE_" + u.getRole().name()));
        
        return AuthResponse.builder()
                .accessToken(access)
                .refreshToken(newRefresh)
                .mustChangePassword(Boolean.TRUE.equals(u.getMustChangePassword()))
                .build();
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest req) {
        User u = users.findByEmail(email).orElseThrow();
        
        // Dacă mustChangePassword=true, nu cere oldPassword
        if (!Boolean.TRUE.equals(u.getMustChangePassword())) {
            // Altfel, verifică oldPassword
            if (req.getOldPassword() == null || req.getOldPassword().isBlank()) {
                throw new IllegalArgumentException("Old password is required");
            }
            if (!encoder.matches(req.getOldPassword(), u.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid old password");
            }
        }
        
        if (req.getNewPassword() == null || req.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }
        
        u.setPasswordHash(encoder.encode(req.getNewPassword()));
        u.setMustChangePassword(false);
        users.save(u);
        
        // Revoke all refresh tokens for security
        refreshTokenService.revokeAllTokensForUser(email);
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest req) {
        validateEmailDomain(req.getEmail());
        
        User u = users.findByEmail(req.getEmail()).orElse(null);
        if (u == null) {
            // Return success message even if user doesn't exist (security practice)
            return ForgotPasswordResponse.builder()
                    .message("If the email exists, a new password has been generated.")
                    .build();
        }
        
        String newPassword = generatePassword(12);
        u.setPasswordHash(encoder.encode(newPassword));
        u.setMustChangePassword(true);
        users.save(u);
        
        // Revoke all refresh tokens for security
        refreshTokenService.revokeAllTokensForUser(u.getEmail());
        
        return ForgotPasswordResponse.builder()
                .newPassword(newPassword)
                .message("New password generated successfully. You must change it on next login.")
                .build();
    }

    private static String generatePassword(int len) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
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
                .mustChangePassword(Boolean.TRUE.equals(u.getMustChangePassword()))
                .build();
    }
}
