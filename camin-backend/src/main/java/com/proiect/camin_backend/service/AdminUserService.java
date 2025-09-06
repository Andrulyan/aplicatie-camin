package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.repository.UserRepository;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final RefreshTokenService refreshTokenService;
    private final PreferenceProfileRepository preferenceRepo;
    private static final DateTimeFormatter F = DateTimeFormatter.ISO_INSTANT;

    public Page<UserListItemDto> list(String search, int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<User> res = (search == null || search.isBlank())
                ? users.findAll(p)
                : users.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(search, search, p);
        return res.map(this::map);
    }

    public Page<UserListItemDto> listStudents(String search, int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<User> res = (search == null || search.isBlank())
                ? users.findByRole(Role.STUDENT, p)
                : users.findByRoleAndEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(Role.STUDENT, search, search, p);
        return res.map(this::map);
    }

    public UserListItemDto findById(Long id) {
        User user = users.findById(id).orElseThrow(() -> 
            new RuntimeException("User not found with id: " + id));
        return map(user);
    }

    public ResetPasswordResponse resetPassword(Long id) {
        User u = users.findById(id).orElseThrow();
        String pwd = generatePassword(12);
        u.setPasswordHash(encoder.encode(pwd));
        u.setMustChangePassword(true);
        users.save(u);
        
        // Revoke all refresh tokens for security
        refreshTokenService.revokeAllTokensForUser(u.getEmail());
        
        return ResetPasswordResponse.builder().newPassword(pwd).build();
    }

    public void updateRole(Long id, String role) {
        User u = users.findById(id).orElseThrow();
        u.setRole("ADMIN".equalsIgnoreCase(role) ? Role.ADMIN : Role.STUDENT);
        users.save(u);
    }

    @Transactional
    public UserListItemDto createUser(UserUpdateRequest request) {
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setFaculty("ACS"); // Default faculty
        user.setField(request.getField());
        user.setStudyLevel(request.getStudyLevel());
        user.setYear(request.getYear());
        user.setFundingType(request.getFundingType());
        user.setRole(Role.STUDENT);
        user.setPasswordHash(encoder.encode("Start123!")); // Default password
        user.setMustChangePassword(true);
        
        // Set required non-null fields with defaults
        user.setGender(Gender.M); // Default gender
        user.setExemption("none"); // Default exemption
        user.setExemptionPct(0); // Default exemption percentage
        
        User savedUser = users.save(user);
        
        // Auto-insert default preferences (all values = 5, weights = 5)
        PreferenceProfile createdProfile = createDefaultPreferences(savedUser.getId());
        
        return map(savedUser);
    }

    public UserListItemDto updateUser(Long id, UserUpdateRequest request) {
        User user = users.findById(id).orElseThrow(() -> 
            new RuntimeException("User not found with id: " + id));
        
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getFaculty() != null) {
            user.setFaculty(request.getFaculty());
        }
        if (request.getField() != null) {
            user.setField(request.getField());
        }
        if (request.getStudyLevel() != null) {
            user.setStudyLevel(request.getStudyLevel());
        }
        if (request.getYear() != null) {
            user.setYear(request.getYear());
        }
        if (request.getFundingType() != null) {
            user.setFundingType(request.getFundingType());
        }
        
        User savedUser = users.save(user);
        return map(savedUser);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = users.findById(id).orElseThrow(() -> 
            new RuntimeException("User not found with id: " + id));
        
        // Delete preferences first (cascade logic)
        if (preferenceRepo.existsByStudentId(id)) {
            preferenceRepo.deleteByStudentId(id);
        }
        
        users.delete(user);
    }

    private PreferenceProfile createDefaultPreferences(Long studentId) {
        // Get the user entity for the @MapsId relationship
        User student = users.findById(studentId).orElseThrow(() -> 
            new RuntimeException("Student not found with id: " + studentId));
        
        PreferenceProfile profile = PreferenceProfile.builder()
                .studentId(studentId)
                .student(student)  // Set the entity for @MapsId
                .cleanliness(5)
                .quietHours(5)
                .smoker(false)
                .acUsage(5)
                .sociability(5)
                .bedtime(5)
                .wCleanliness(5)
                .wQuietHours(5)
                .wSmoker(5)
                .wAcUsage(5)
                .wSociability(5)
                .wBedtime(5)
                .updatedAt(LocalDateTime.now())
                .build();
        
        return preferenceRepo.save(profile);
    }

    private UserListItemDto map(User u) {
        return UserListItemDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .field(u.getField())
                .studyLevel(u.getStudyLevel())
                .year(u.getYear())
                .fundingType(u.getFundingType().name())
                .gender(u.getGender().name())
                .exemption(u.getExemption())
                .exemptionPct(u.getExemptionPct())
                .role(u.getRole().name())
                .createdAt(u.getCreatedAt() != null ? F.format(u.getCreatedAt()) : null)
                .build();
    }

    /**
     * Ban a user from the forum
     */
    @Transactional
    public void banUser(Long userId, String reason, LocalDateTime bannedUntil, String adminEmail) {
        User user = users.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        User admin = users.findByEmail(adminEmail)
            .orElseThrow(() -> new RuntimeException("Admin not found: " + adminEmail));
        
        user.setIsBanned(true);
        user.setBannedUntil(bannedUntil);
        user.setBanReason(reason);
        user.setBannedByAdmin(admin);
        user.setBannedAt(LocalDateTime.now());
        
        users.save(user);
        
        log.warn("User {} banned by admin {} until {} for reason: {}", 
            user.getEmail(), adminEmail, bannedUntil, reason);
    }

    /**
     * Unban a user
     */
    @Transactional
    public void unbanUser(Long userId, String adminEmail) {
        User user = users.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        user.setIsBanned(false);
        user.setBannedUntil(null);
        user.setBanReason(null);
        user.setBannedByAdmin(null);
        user.setBannedAt(null);
        
        users.save(user);
        
        log.info("User {} unbanned by admin {}", user.getEmail(), adminEmail);
    }

    private static String generatePassword(int len) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i=0; i<len; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }


    public void exportCsv(OutputStream out,
                          String search,
                          String role,         // "ADMIN"/"STUDENT" sau null
                          String studyLevel,   // "L"/"M"/"D" sau null
                          String fundingType   // "BUDGET"/"TAXA" sau null
    ) throws IOException {
        // colecteaza datele
        List<User> data = (search == null || search.isBlank())
                ? users.findAll(Sort.by(Sort.Direction.ASC, "id"))
                : users.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                search, search, Sort.by(Sort.Direction.ASC, "id"));

        Stream<User> stream = data.stream();

        if (role != null && !role.isBlank()) {
            String r = role.trim().toUpperCase(Locale.ROOT);
            stream = stream.filter(u -> u.getRole().name().equals(r));
        }
        if (studyLevel != null && !studyLevel.isBlank()) {
            String l = studyLevel.trim().toUpperCase(Locale.ROOT);
            stream = stream.filter(u -> l.equalsIgnoreCase(nullToEmpty(u.getStudyLevel())));
        }
        if (fundingType != null && !fundingType.isBlank()) {
            String f = fundingType.trim().toUpperCase(Locale.ROOT);
            stream = stream.filter(u -> f.equalsIgnoreCase(nullToEmpty(u.getFundingType().name())));
        }

        CSVPrinter csv = new CSVPrinter(new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder()
                        .setHeader("id","email","fullName","role","studyLevel","year","fundingType","gender","exemption","exemptionPct","faculty","field","createdAt")
                        .build());

        stream.forEach(u -> {
            try {
                csv.printRecord(
                        u.getId(),
                        u.getEmail(),
                        u.getFullName(),
                        u.getRole().name(),
                        safe(u.getStudyLevel()),
                        u.getYear(),
                        safe(u.getFundingType().name()),
                        safe(u.getGender().name()),
                        safe(u.getExemption()),
                        u.getExemptionPct(),
                        safe(u.getFaculty()),
                        safe(u.getField()),
                        u.getCreatedAt() != null ? F.format(u.getCreatedAt()) : ""
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        csv.flush();
    }

    private static String safe(String s) { return s == null ? "" : s; }
    private static String nullToEmpty(String s) { return s == null ? "" : s; }

    @Transactional
    public Map<String, Object> fixUserGenders(boolean dryRun, int limit) {
        // Lists of common Romanian first names for gender detection
        Set<String> femaleNames = Set.of(
            "alexandra", "ana", "andreea", "maria", "elena", "ioana", "carmen", "beatrice", 
            "cristina", "diana", "daniela", "mihaela", "monica", "laura", "raluca", "oana",
            "claudia", "simona", "adriana", "alina", "georgiana", "roxana", "nicoleta",
            "gabriela", "iulia", "catalina", "florina", "ramona", "silvia", "teodora",
            "camelia", "felicia", "liliana", "mariana", "valeria", "violeta", "loredana",
            "corina", "delia", "irina", "madalina", "petra", "sonia", "stefania", "bianca"
        );
        
        Set<String> maleNames = Set.of(
            "alexandru", "ion", "mihai", "dan", "bogdan", "adrian", "catalin", "cristian",
            "andrei", "george", "florin", "stefan", "marius", "daniel", "gabriel", "nicolae",
            "radu", "sergiu", "vasile", "traian", "calin", "octavian", "razvan", "vlad",
            "cosmin", "dragos", "eduard", "emil", "eugen", "felix", "horia", "ilie",
            "laurentiu", "lucian", "marcel", "ovidiu", "petru", "romeo", "sorin", "tudor"
        );

        List<User> usersToFix = users.findAll().stream()
            .filter(u -> u.getRole() == Role.STUDENT) // Only students
            .limit(limit)
            .toList();

        List<Map<String, Object>> changes = new ArrayList<>();
        int maleFixed = 0, femaleFixed = 0, uncertain = 0;

        for (User user : usersToFix) {
            String fullName = user.getFullName();
            if (fullName == null || fullName.trim().isEmpty()) continue;

            String[] nameParts = fullName.trim().split("\\s+");
            if (nameParts.length == 0) continue;

            // Take the first name (prenumele)
            String firstName = nameParts[0].toLowerCase().trim();
            
            Gender currentGender = user.getGender();
            Gender detectedGender = null;
            String reason = "";

            if (femaleNames.contains(firstName)) {
                detectedGender = Gender.F;
                reason = "Female first name: " + firstName;
            } else if (maleNames.contains(firstName)) {
                detectedGender = Gender.M;
                reason = "Male first name: " + firstName;
            } else {
                // Fallback: Romanian name endings heuristics
                if (firstName.endsWith("a") && !firstName.equals("ioana")) { // Ioana is already in femaleNames
                    detectedGender = Gender.F;
                    reason = "Female name ending: -a";
                } else if (firstName.endsWith("ele") || firstName.endsWith("ela")) {
                    detectedGender = Gender.F;
                    reason = "Female name ending: -ele/-ela";
                } else {
                    // Keep as uncertain
                    uncertain++;
                    
                    Map<String, Object> change = new HashMap<>();
                    change.put("userId", user.getId());
                    change.put("fullName", user.getFullName());
                    change.put("email", user.getEmail());
                    change.put("currentGender", currentGender);
                    change.put("detectedGender", "UNCERTAIN");
                    change.put("firstName", firstName);
                    change.put("reason", "Name not in database");
                    changes.add(change);
                    continue;
                }
            }

            // Only fix if detection disagrees with current value
            if (detectedGender != null && detectedGender != currentGender) {
                Map<String, Object> change = new HashMap<>();
                change.put("userId", user.getId());
                change.put("fullName", user.getFullName());
                change.put("email", user.getEmail());
                change.put("currentGender", currentGender);
                change.put("detectedGender", detectedGender);
                change.put("firstName", firstName);
                change.put("reason", reason);
                changes.add(change);

                if (detectedGender == Gender.F) femaleFixed++;
                else if (detectedGender == Gender.M) maleFixed++;

                if (!dryRun) {
                    user.setGender(detectedGender);
                    users.save(user);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dryRun", dryRun);
        result.put("totalProcessed", usersToFix.size());
        result.put("changesCount", changes.size());
        result.put("maleFixed", maleFixed);
        result.put("femaleFixed", femaleFixed);
        result.put("uncertain", uncertain);
        result.put("changes", changes);
        
        if (dryRun) {
            result.put("message", "DRY RUN: No changes applied. Use dryRun=false to apply fixes.");
        } else {
            result.put("message", "Gender fixes applied successfully!");
        }

        return result;
    }

}
