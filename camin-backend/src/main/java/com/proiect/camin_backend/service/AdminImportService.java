package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminImportService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public ImportSummary importCsv(InputStream in) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build()
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8));

        Set<String> seen = new HashSet<>();
        int created = 0, skipped = 0;
        List<String> errors = new ArrayList<>();

        for (CSVRecord r : parser) {
            try {
                String email = get(r,"email", true);
                String fullName = get(r,"fullName", true);
                String faculty = getOrDefault(r,"faculty","ACS");
                String field = getOrDefault(r,"field","IS");
                String level = getOrDefault(r,"studyLevel","L");
                int year = parseInt(getOrDefault(r,"year","1"), 1);
                String funding = getOrDefault(r,"fundingType","buget");
                String roleS = getOrDefault(r,"role","STUDENT");
                String pwd = getOrDefault(r,"password","Start123!");

                if (!email.toLowerCase().endsWith("@stud.acs.upb.ro"))
                    throw new IllegalArgumentException("invalid email domain: " + email);

                // dedupe în fișier + DB
                String local = email.substring(0, email.indexOf('@'));
                String domain = "@stud.acs.upb.ro";
                String candidate = email;
                int n = 2;
                while (seen.contains(candidate) || repo.existsByEmail(candidate)) {
                    candidate = local + n + domain;
                    n++;
                }
                seen.add(candidate);

                Role role = "ADMIN".equalsIgnoreCase(roleS) ? Role.ADMIN : Role.STUDENT;

                User u = User.builder()
                        .email(candidate)
                        .passwordHash(encoder.encode(pwd))
                        .fullName(fullName)
                        .faculty(faculty)
                        .field(field)
                        .studyLevel(level)
                        .year(year)
                        .fundingType(funding)
                        .role(role)
                        .mustChangePassword(true)
                        .createdAt(Instant.now())
                        .build();

                repo.save(u);
                created++;
            } catch (Exception ex) {
                errors.add("row " + r.getRecordNumber() + ": " + ex.getMessage());
                skipped++;
            }
        }
        return ImportSummary.builder().created(created).skipped(skipped).errors(errors).build();
    }

    private static String get(CSVRecord r, String k, boolean required) {
        String v = r.isMapped(k) ? r.get(k) : null;
        if (v != null) v = v.trim();
        if (required && (v == null || v.isEmpty()))
            throw new IllegalArgumentException("missing required column: " + k);
        return v;
    }
    private static String getOrDefault(CSVRecord r, String k, String d) {
        String v = r.isMapped(k) ? r.get(k) : null;
        if (v != null) v = v.trim();
        return (v == null || v.isEmpty()) ? d : v;
    }
    private static int parseInt(String s, int d) {
        try { return Integer.parseInt(s); } catch(Exception e) { return d; }
    }
}
