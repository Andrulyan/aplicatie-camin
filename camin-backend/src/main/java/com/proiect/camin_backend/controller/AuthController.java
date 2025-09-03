package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register") // protect this with ADMIN-only later
    public ResponseEntity<Void> register(@RequestBody @Valid RegisterRequest req) {
        auth.register(req, true);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest req, HttpServletRequest request) {
        String clientIp = getClientIpAddress(request);
        return ResponseEntity.ok(auth.login(req, clientIp));
    }
    
    /**
     * Extract client IP address from request, handling proxy headers
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody @Valid RefreshRequest req) {
        return ResponseEntity.ok(auth.refresh(req));
    }

    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal UserDetails ud,
                                               @RequestBody @Valid ChangePasswordRequest req) {
        auth.changePassword(ud.getUsername(), req);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(@RequestBody @Valid ForgotPasswordRequest req) {
        return ResponseEntity.ok(auth.forgotPassword(req));
    }

    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(auth.me(ud.getUsername()));
    }

//    @GetMapping("/me")
//    @PreAuthorize("isAuthenticated()")  // TEMP — dupa ce verifici, revii la roluri
//    public ResponseEntity<UserProfileDto> me(@AuthenticationPrincipal UserDetails ud) {
//        if (ud == null) { return ResponseEntity.status(401).build(); } // protectie anti-NPE => evita 500
//        return ResponseEntity.ok(auth.me(ud.getUsername()));
//    }

}
