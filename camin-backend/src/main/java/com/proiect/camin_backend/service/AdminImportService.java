package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.model.Gender;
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
                String funding = getOrDefault(r,"fundingType","BUDGET");
                String roleS = getOrDefault(r,"role","STUDENT");
                String pwd = getOrDefault(r,"password","Start123!");
                String genderS = getOrDefault(r,"gender","M");
                String exemption = getOrDefault(r,"exemption","none");
                int exemptionPct = parseInt(getOrDefault(r,"exemption_pct","0"), 0);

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
                FundingType fundingType = "TAXA".equalsIgnoreCase(funding) ? FundingType.TAXA : FundingType.BUDGET;
                Gender gender = parseGender(genderS);
                String normalizedExemption = normalizeExemption(exemption);
                int normalizedExemptionPct = Math.max(0, Math.min(100, exemptionPct));

                User u = User.builder()
                        .email(candidate)
                        .passwordHash(encoder.encode(pwd))
                        .fullName(fullName)
                        .faculty(faculty)
                        .field(field)
                        .studyLevel(level)
                        .year(year)
                        .fundingType(fundingType)
                        .gender(gender)
                        .exemption(normalizedExemption)
                        .exemptionPct(normalizedExemptionPct)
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
    
    private static Gender parseGender(String gender) {
        if (gender == null) return Gender.M;
        String g = gender.trim().toUpperCase();
        if ("M".equals(g) || "MALE".equals(g) || "MASCULIN".equals(g)) return Gender.M;
        if ("F".equals(g) || "FEMALE".equals(g) || "FEMININ".equals(g)) return Gender.F;
        return Gender.M; // default fallback
    }
    
    private static String normalizeExemption(String exemption) {
        if (exemption == null) return "none";
        String e = exemption.trim().toLowerCase();
        if ("none".equals(e) || "niciuna".equals(e)) return "none";
        if ("orfan1".equals(e) || "orfan_1".equals(e) || "orfan1".equals(e)) return "orfan1";
        if ("orfan2".equals(e) || "orfan_2".equals(e) || "orfan2".equals(e)) return "orfan2";
        if ("cadru_didactic".equals(e) || "cadru".equals(e) || "profesor".equals(e)) return "cadru_didactic";
        if ("social".equals(e) || "sociala".equals(e)) return "social";
        return "none"; // default fallback
    }
}
