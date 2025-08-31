package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final RefreshTokenService refreshTokenService;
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
        user.setPasswordHash(encoder.encode("password123")); // Default password
        user.setMustChangePassword(true);
        
        User savedUser = users.save(user);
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

    public void deleteUser(Long id) {
        User user = users.findById(id).orElseThrow(() -> 
            new RuntimeException("User not found with id: " + id));
        users.delete(user);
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

}
