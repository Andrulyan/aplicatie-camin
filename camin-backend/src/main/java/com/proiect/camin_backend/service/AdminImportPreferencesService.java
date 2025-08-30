package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminImportPreferencesService {
    private final PreferenceProfileRepository preferenceRepo;
    private final UserRepository userRepo;

    public ImportSummary importCsv(InputStream in) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build()
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8));

        int created = 0, updated = 0, skipped = 0;
        List<String> errors = new ArrayList<>();

        for (CSVRecord r : parser) {
            try {
                String email = get(r, "email", true);
                int cleanliness = parseInt(getOrDefault(r, "cleanliness", "5"), 5);
                int quietHours = parseInt(getOrDefault(r, "quiet_hours", "5"), 5);
                boolean smoker = parseBoolean(getOrDefault(r, "smoker", "false"));
                int acUsage = parseInt(getOrDefault(r, "ac_usage", "5"), 5);
                int sociability = parseInt(getOrDefault(r, "sociability", "5"), 5);
                int bedtime = parseInt(getOrDefault(r, "bedtime", "5"), 5);
                int wCleanliness = parseInt(getOrDefault(r, "w_cleanliness", "5"), 5);
                int wQuietHours = parseInt(getOrDefault(r, "w_quiet_hours", "5"), 5);
                int wSmoker = parseInt(getOrDefault(r, "w_smoker", "5"), 5);
                int wAcUsage = parseInt(getOrDefault(r, "w_ac_usage", "5"), 5);
                int wSociability = parseInt(getOrDefault(r, "w_sociability", "5"), 5);
                int wBedtime = parseInt(getOrDefault(r, "w_bedtime", "5"), 5);

                // Validate ranges
                cleanliness = Math.max(1, Math.min(10, cleanliness));
                quietHours = Math.max(1, Math.min(10, quietHours));
                acUsage = Math.max(1, Math.min(10, acUsage));
                sociability = Math.max(1, Math.min(10, sociability));
                bedtime = Math.max(1, Math.min(10, bedtime));
                wCleanliness = Math.max(1, Math.min(10, wCleanliness));
                wQuietHours = Math.max(1, Math.min(10, wQuietHours));
                wSmoker = Math.max(1, Math.min(10, wSmoker));
                wAcUsage = Math.max(1, Math.min(10, wAcUsage));
                wSociability = Math.max(1, Math.min(10, wSociability));
                wBedtime = Math.max(1, Math.min(10, wBedtime));

                User user = userRepo.findByEmail(email)
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));

                PreferenceProfile profile = PreferenceProfile.builder()
                        .studentId(user.getId())
                        .cleanliness(cleanliness)
                        .quietHours(quietHours)
                        .smoker(smoker)
                        .acUsage(acUsage)
                        .sociability(sociability)
                        .bedtime(bedtime)
                        .wCleanliness(wCleanliness)
                        .wQuietHours(wQuietHours)
                        .wSmoker(wSmoker)
                        .wAcUsage(wAcUsage)
                        .wSociability(wSociability)
                        .wBedtime(wBedtime)
                        .updatedAt(LocalDateTime.now())
                        .build();

                if (preferenceRepo.existsByStudentId(user.getId())) {
                    preferenceRepo.save(profile);
                    updated++;
                } else {
                    preferenceRepo.save(profile);
                    created++;
                }
            } catch (Exception ex) {
                errors.add("row " + r.getRecordNumber() + ": " + ex.getMessage());
                skipped++;
            }
        }
        return ImportSummary.builder().created(created).updated(updated).skipped(skipped).errors(errors).build();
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
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return d;
        }
    }

    private static boolean parseBoolean(String s) {
        if (s == null) return false;
        String v = s.trim().toLowerCase();
        return "true".equals(v) || "1".equals(v) || "yes".equals(v) || "da".equals(v);
    }
}
