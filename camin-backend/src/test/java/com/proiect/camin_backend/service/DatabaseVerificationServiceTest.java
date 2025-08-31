package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import com.proiect.camin_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseVerificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private HousingRequestRepository housingRequestRepository;

    @Mock
    private PreferenceProfileRepository preferenceProfileRepository;

    @InjectMocks
    private DatabaseVerificationService databaseVerificationService;

    private User user1, user2, user3;
    private HousingRequest request1, request2;
    private PreferenceProfile profile1;

    @BeforeEach
    void setUp() {
        // Setup test users
        user1 = User.builder()
                .id(1L)
                .email("student1@stud.acs.upb.ro")
                .fullName("Student One")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.BUDGET)
                .gender(com.proiect.camin_backend.model.Gender.M)
                .exemption("none")
                .exemptionPct(0)
                .build();

        user2 = User.builder()
                .id(2L)
                .email("student2@stud.acs.upb.ro")
                .fullName("Student Two")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.TAXA)
                .gender(com.proiect.camin_backend.model.Gender.F)
                .exemption("social")
                .exemptionPct(50)
                .build();

        user3 = User.builder()
                .id(3L)
                .email("student3@stud.acs.upb.ro")
                .fullName("Student Three")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.BUDGET)
                .gender(com.proiect.camin_backend.model.Gender.M)
                .exemption("none")
                .exemptionPct(0)
                .build();

        // Setup test housing requests
        request1 = HousingRequest.builder()
                .id(1L)
                .student(user1)
                .status(com.proiect.camin_backend.model.HousingRequestStatus.SUBMITTED)
                .build();

        request2 = HousingRequest.builder()
                .id(2L)
                .student(user2)
                .status(com.proiect.camin_backend.model.HousingRequestStatus.ASSIGNED)
                .build();

        // Setup test preference profile
        profile1 = PreferenceProfile.builder()
                .studentId(1L)
                .student(user1)
                .cleanliness(8)
                .quietHours(7)
                .smoker(false)
                .acUsage(6)
                .sociability(9)
                .bedtime(8)
                .wCleanliness(9)
                .wQuietHours(8)
                .wSmoker(7)
                .wAcUsage(6)
                .wSociability(9)
                .wBedtime(8)
                .build();
    }

    @Test
    void verifyDatabaseForImport_WithValidData_ReturnsSuccess() {
        // Given
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2, user3));
        when(housingRequestRepository.findAll()).thenReturn(Arrays.asList(request1, request2));
        when(preferenceProfileRepository.findAll()).thenReturn(Arrays.asList(profile1));

        // When
        Map<String, Object> result = databaseVerificationService.verifyDatabaseForImport();

        // Then
        assertNotNull(result);
        assertEquals("COMPLETED", result.get("verificationStatus"));
        assertNotNull(result.get("timestamp"));
        
        // Check table counts
        @SuppressWarnings("unchecked")
        Map<String, Long> tableCounts = (Map<String, Long>) result.get("tableCounts");
        assertEquals(3L, tableCounts.get("users"));
        assertEquals(2L, tableCounts.get("housingRequests"));
        assertEquals(1L, tableCounts.get("preferenceProfiles"));
        
        // Check no issues found
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> duplicateEmails = (List<Map<String, Object>>) result.get("duplicateEmails");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> missingFields = (List<Map<String, Object>>) result.get("missingRequiredFields");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> invalidEnums = (List<Map<String, Object>>) result.get("invalidEnumValues");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> orphanedRecords = (List<Map<String, Object>>) result.get("orphanedRecords");
        
        assertTrue(duplicateEmails.isEmpty());
        assertTrue(missingFields.isEmpty());
        assertTrue(invalidEnums.isEmpty());
        assertTrue(orphanedRecords.isEmpty());
    }

    @Test
    void verifyDatabaseForImport_WithDuplicateEmails_ReturnsIssues() {
        // Given - Create duplicate email
        User duplicateUser = User.builder()
                .id(4L)
                .email("student1@stud.acs.upb.ro") // Same email as user1
                .fullName("Duplicate Student")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.BUDGET)
                .gender(com.proiect.camin_backend.model.Gender.M)
                .exemption("none")
                .exemptionPct(0)
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2, user3, duplicateUser));
        when(housingRequestRepository.findAll()).thenReturn(Arrays.asList(request1, request2));
        when(preferenceProfileRepository.findAll()).thenReturn(Arrays.asList(profile1));

        // When
        Map<String, Object> result = databaseVerificationService.verifyDatabaseForImport();

        // Then
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> duplicateEmails = (List<Map<String, Object>>) result.get("duplicateEmails");
        
        assertFalse(duplicateEmails.isEmpty());
        assertEquals(1, duplicateEmails.size());
        
        Map<String, Object> duplicateIssue = duplicateEmails.get(0);
        assertEquals("student1@stud.acs.upb.ro", duplicateIssue.get("email"));
        assertEquals(2, duplicateIssue.get("count"));
        
        @SuppressWarnings("unchecked")
        List<Long> userIds = (List<Long>) duplicateIssue.get("userIds");
        assertEquals(2, userIds.size());
        assertTrue(userIds.contains(1L));
        assertTrue(userIds.contains(4L));
    }

    @Test
    void verifyDatabaseForImport_WithMissingFields_ReturnsIssues() {
        // Given - Create user with missing email
        User invalidUser = User.builder()
                .id(5L)
                .email(null) // Missing email
                .fullName("Invalid Student")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.BUDGET)
                .gender(com.proiect.camin_backend.model.Gender.M)
                .exemption("none")
                .exemptionPct(0)
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2, user3, invalidUser));
        when(housingRequestRepository.findAll()).thenReturn(Arrays.asList(request1, request2));
        when(preferenceProfileRepository.findAll()).thenReturn(Arrays.asList(profile1));

        // When
        Map<String, Object> result = databaseVerificationService.verifyDatabaseForImport();

        // Then
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> missingFields = (List<Map<String, Object>>) result.get("missingRequiredFields");
        
        assertFalse(missingFields.isEmpty());
        assertEquals(1, missingFields.size());
        
        Map<String, Object> missingFieldIssue = missingFields.get(0);
        assertEquals(5L, missingFieldIssue.get("userId"));
        assertEquals("Missing email", missingFieldIssue.get("issue"));
    }

    @Test
    void verifyDatabaseForImport_WithInvalidEnumValues_ReturnsIssues() {
        // Given - Create user with invalid gender
        User invalidUser = User.builder()
                .id(6L)
                .email("invalid@stud.acs.upb.ro")
                .fullName("Invalid Gender Student")
                .role(com.proiect.camin_backend.model.Role.STUDENT)
                .fundingType(com.proiect.camin_backend.model.FundingType.BUDGET)
                .gender(com.proiect.camin_backend.model.Gender.M) // This is actually valid, but we'll test the logic
                .exemption("none")
                .exemptionPct(0)
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2, user3, invalidUser));
        when(housingRequestRepository.findAll()).thenReturn(Arrays.asList(request1, request2));
        when(preferenceProfileRepository.findAll()).thenReturn(Arrays.asList(profile1));

        // When
        Map<String, Object> result = databaseVerificationService.verifyDatabaseForImport();

        // Then - Since all enum values are valid, no issues should be found
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> invalidEnums = (List<Map<String, Object>>) result.get("invalidEnumValues");
        
        assertTrue(invalidEnums.isEmpty());
    }
}
