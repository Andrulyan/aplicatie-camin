package com.proiect.camin_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginRateLimitService {

    // Rate limiting constants
    private static final int MAX_LOGIN_ATTEMPTS_PER_IP = 5;
    private static final int RATE_LIMIT_WINDOW_MINUTES = 15;
    
    // In-memory cache for login attempts per IP
    // In production, consider using Redis for distributed deployments
    private final Map<String, LoginAttemptInfo> loginAttempts = new ConcurrentHashMap<>();
    
    /**
     * Check if the IP address is allowed to make a login attempt
     * @param ipAddress Client IP address
     * @throws IllegalStateException if rate limit exceeded
     */
    @Transactional
    public void checkLoginRateLimit(String ipAddress) {
        cleanupExpiredEntries();
        
        LoginAttemptInfo attemptInfo = loginAttempts.get(ipAddress);
        LocalDateTime now = LocalDateTime.now();
        
        if (attemptInfo == null) {
            // First attempt from this IP
            loginAttempts.put(ipAddress, new LoginAttemptInfo(now, 1));
            return;
        }
        
        LocalDateTime windowStart = now.minusMinutes(RATE_LIMIT_WINDOW_MINUTES);
        
        if (attemptInfo.getFirstAttempt().isBefore(windowStart)) {
            // Window expired, reset counter
            loginAttempts.put(ipAddress, new LoginAttemptInfo(now, 1));
            return;
        }
        
        if (attemptInfo.getAttemptCount() >= MAX_LOGIN_ATTEMPTS_PER_IP) {
            long minutesLeft = java.time.Duration.between(now, 
                attemptInfo.getFirstAttempt().plusMinutes(RATE_LIMIT_WINDOW_MINUTES)).toMinutes();
            
            log.warn("Login rate limit exceeded for IP: {}. Attempts: {}, Window: {} minutes", 
                ipAddress, attemptInfo.getAttemptCount(), RATE_LIMIT_WINDOW_MINUTES);
                
            throw new IllegalStateException(
                String.format("Rate limit exceeded. Maximum %d login attempts per %d minutes. Try again in %d minutes.",
                    MAX_LOGIN_ATTEMPTS_PER_IP, RATE_LIMIT_WINDOW_MINUTES, Math.max(1, minutesLeft)));
        }
        
        // Increment attempt count
        attemptInfo.incrementAttempts();
    }
    
    /**
     * Reset login attempts for successful login
     * @param ipAddress Client IP address
     */
    public void resetLoginAttempts(String ipAddress) {
        loginAttempts.remove(ipAddress);
    }
    
    /**
     * Clean up expired entries to prevent memory leak
     */
    private void cleanupExpiredEntries() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(RATE_LIMIT_WINDOW_MINUTES);
        loginAttempts.entrySet().removeIf(entry -> 
            entry.getValue().getFirstAttempt().isBefore(cutoff));
    }
    
    /**
     * Get current attempt count for an IP (for monitoring)
     */
    public int getCurrentAttempts(String ipAddress) {
        LoginAttemptInfo info = loginAttempts.get(ipAddress);
        return info != null ? info.getAttemptCount() : 0;
    }
    
    /**
     * Internal class to track login attempt information
     */
    private static class LoginAttemptInfo {
        private final LocalDateTime firstAttempt;
        private int attemptCount;
        
        public LoginAttemptInfo(LocalDateTime firstAttempt, int attemptCount) {
            this.firstAttempt = firstAttempt;
            this.attemptCount = attemptCount;
        }
        
        public LocalDateTime getFirstAttempt() {
            return firstAttempt;
        }
        
        public int getAttemptCount() {
            return attemptCount;
        }
        
        public void incrementAttempts() {
            this.attemptCount++;
        }
    }
}
