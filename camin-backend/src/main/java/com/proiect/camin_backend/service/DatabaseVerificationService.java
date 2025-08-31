package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for verifying database integrity and identifying potential import issues.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseVerificationService {

    private final UserRepository userRepository;
    private final HousingRequestRepository housingRequestRepository;
    private final PreferenceProfileRepository preferenceProfileRepository;

    /**
     * Comprehensive database verification for import issues.
     * 
     * @return Map containing all verification results
     */
    public Map<String, Object> verifyDatabaseForImport() {
        Map<String, Object> results = new HashMap<>();
        
        try {
            // 1. Check for duplicate emails
            results.put("duplicateEmails", checkDuplicateEmails());
            
            // 2. Check for missing required fields
            results.put("missingRequiredFields", checkMissingRequiredFields());
            
            // 3. Check for invalid enum values
            results.put("invalidEnumValues", checkInvalidEnumValues());
            
            // 4. Check for orphaned records
            results.put("orphanedRecords", checkOrphanedRecords());
            
            // 5. Check table counts
            results.put("tableCounts", getTableCounts());
            
            // 6. Check for data inconsistencies
            results.put("dataInconsistencies", checkDataInconsistencies());
            
            results.put("verificationStatus", "COMPLETED");
            results.put("timestamp", java.time.LocalDateTime.now().toString());
            
        } catch (Exception e) {
            log.error("Error during database verification", e);
            results.put("verificationStatus", "ERROR");
            results.put("error", e.getMessage());
        }
        
        return results;
    }

    private List<Map<String, Object>> checkDuplicateEmails() {
        List<Map<String, Object>> issues = new ArrayList<>();
        
        // Get all users and group by email
        List<User> allUsers = userRepository.findAll();
        Map<String, List<User>> usersByEmail = allUsers.stream()
                .collect(Collectors.groupingBy(User::getEmail));
        
        usersByEmail.forEach((email, users) -> {
            if (users.size() > 1) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("email", email);
                issue.put("count", users.size());
                issue.put("userIds", users.stream().map(User::getId).collect(Collectors.toList()));
                issues.add(issue);
            }
        });
        
        return issues;
    }

    private List<Map<String, Object>> checkMissingRequiredFields() {
        List<Map<String, Object>> issues = new ArrayList<>();
        
        List<User> allUsers = userRepository.findAll();
        
        allUsers.forEach(user -> {
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("fullName", user.getFullName());
                issue.put("issue", "Missing email");
                issues.add(issue);
            }
            
            if (user.getRole() == null) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Missing role");
                issues.add(issue);
            }
            
            if (user.getFundingType() == null) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Missing funding type");
                issues.add(issue);
            }
        });
        
        return issues;
    }

    private List<Map<String, Object>> checkInvalidEnumValues() {
        List<Map<String, Object>> issues = new ArrayList<>();
        
        List<User> allUsers = userRepository.findAll();
        
        allUsers.forEach(user -> {
            if (user.getGender() != null && 
                !user.getGender().equals("M") && !user.getGender().equals("F")) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Invalid gender: " + user.getGender());
                issues.add(issue);
            }
            
            if (user.getFundingType() != null && 
                !user.getFundingType().equals("BUDGET") && !user.getFundingType().equals("TAXA")) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Invalid funding type: " + user.getFundingType());
                issues.add(issue);
            }
            
            if (user.getRole() != null && 
                !user.getRole().equals("STUDENT") && !user.getRole().equals("ADMIN")) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Invalid role: " + user.getRole());
                issues.add(issue);
            }
        });
        
        return issues;
    }

    private List<Map<String, Object>> checkOrphanedRecords() {
        List<Map<String, Object>> issues = new ArrayList<>();
        
        // Check for orphaned housing requests
        List<HousingRequest> allRequests = housingRequestRepository.findAll();
        List<Long> existingUserIds = userRepository.findAll().stream()
                .map(User::getId)
                .collect(Collectors.toList());
        
        allRequests.forEach(request -> {
            if (request.getStudent() != null && request.getStudent().getId() != null && 
                !existingUserIds.contains(request.getStudent().getId())) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("requestId", request.getId());
                issue.put("studentId", request.getStudent().getId());
                issue.put("issue", "Orphaned housing request - student does not exist");
                issues.add(issue);
            }
        });
        
        // Check for orphaned preference profiles
        List<PreferenceProfile> allPreferences = preferenceProfileRepository.findAll();
        allPreferences.forEach(pref -> {
            if (pref.getStudentId() != null && !existingUserIds.contains(pref.getStudentId())) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("preferenceId", pref.getStudentId());
                issue.put("userId", pref.getStudentId());
                issue.put("issue", "Orphaned preference profile - user does not exist");
                issues.add(issue);
            }
        });
        
        return issues;
    }

    private Map<String, Long> getTableCounts() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("users", userRepository.count());
        counts.put("housingRequests", housingRequestRepository.count());
        counts.put("preferenceProfiles", preferenceProfileRepository.count());
        return counts;
    }

    private List<Map<String, Object>> checkDataInconsistencies() {
        List<Map<String, Object>> issues = new ArrayList<>();
        
        // Check for users with invalid email format
        List<User> allUsers = userRepository.findAll();
        allUsers.forEach(user -> {
            if (user.getEmail() != null && !user.getEmail().endsWith("@stud.acs.upb.ro")) {
                Map<String, Object> issue = new HashMap<>();
                issue.put("userId", user.getId());
                issue.put("email", user.getEmail());
                issue.put("issue", "Email does not end with @stud.acs.upb.ro");
                issues.add(issue);
            }
        });
        
        return issues;
    }
}
