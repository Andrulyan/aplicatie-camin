package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ResetPasswordResponse;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AdminUserService adminUserService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@stud.acs.upb.ro");
        testUser.setFullName("Test User");
        testUser.setPasswordHash("oldHashedPassword");
        testUser.setMustChangePassword(false);
        testUser.setRole(Role.STUDENT);
    }

    @Test
    void resetPassword_ShouldSetNewPasswordAndMustChangePasswordFlag() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode(anyString())).thenReturn("newHashedPassword");

        // When
        ResetPasswordResponse response = adminUserService.resetPassword(1L);

        // Then
        assertNotNull(response);
        assertNotNull(response.getNewPassword());
        assertTrue(response.getNewPassword().length() >= 12);
        
        assertTrue(testUser.getMustChangePassword());
        assertEquals("newHashedPassword", testUser.getPasswordHash());
        
        verify(userRepository).save(testUser);
        verify(refreshTokenService).revokeAllTokensForUser(testUser.getEmail());
    }

    @Test
    void resetPassword_ShouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> adminUserService.resetPassword(999L));
        
        verify(refreshTokenService, never()).revokeAllTokensForUser(anyString());
        verify(userRepository, never()).save(any());
    }
}
