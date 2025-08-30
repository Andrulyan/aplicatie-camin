package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.HousingRequest;
import com.proiect.camin_backend.model.HousingRequestStatus;
import com.proiect.camin_backend.model.PreferenceProfile;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.repository.HousingRequestRepository;
import com.proiect.camin_backend.repository.PreferenceProfileRepository;
import com.proiect.camin_backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminImportRequestsService {
    private final HousingRequestRepository requestRepo;
    private final UserRepository userRepo;
    private final PreferenceProfileRepository preferenceRepo;
    private final ObjectMapper objectMapper;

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
                String dormPref1 = getOrDefault(r, "dormPref1", null);
                String dormPref2 = getOrDefault(r, "dormPref2", null);
                String dormPref3 = getOrDefault(r, "dormPref3", null);
                Integer roomSizePref = parseIntOrNull(getOrDefault(r, "roomSizePref", null));
                String medicalNote = getOrDefault(r, "medicalNote", null);

                User user = userRepo.findByEmail(email)
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));

                // Check if user already has a housing request
                List<HousingRequest> existingRequests = requestRepo.findByStudentId(user.getId());
                if (!existingRequests.isEmpty()) {
                    // Update existing request
                    HousingRequest existing = existingRequests.get(0);
                    existing.setDormPref1(dormPref1);
                    existing.setDormPref2(dormPref2);
                    existing.setDormPref3(dormPref3);
                    existing.setRoomSizePref(roomSizePref);
                    existing.setMedicalNote(medicalNote);
                    existing.setStatus(HousingRequestStatus.SUBMITTED);
                    existing.setUpdatedAt(LocalDateTime.now());
                    
                    // Create snapshot of current preferences
                    PreferenceProfile profile = preferenceRepo.findByStudentId(user.getId()).orElse(null);
                    if (profile != null) {
                        try {
                            Map<String, Object> snapshot = new HashMap<>();
                            snapshot.put("cleanliness", profile.getCleanliness());
                            snapshot.put("quietHours", profile.getQuietHours());
                            snapshot.put("smoker", profile.getSmoker());
                            snapshot.put("acUsage", profile.getAcUsage());
                            snapshot.put("sociability", profile.getSociability());
                            snapshot.put("bedtime", profile.getBedtime());
                            snapshot.put("wCleanliness", profile.getWCleanliness());
                            snapshot.put("wQuietHours", profile.getWQuietHours());
                            snapshot.put("wSmoker", profile.getWSmoker());
                            snapshot.put("wAcUsage", profile.getWAcUsage());
                            snapshot.put("wSociability", profile.getWSociability());
                            snapshot.put("wBedtime", profile.getWBedtime());
                            snapshot.put("snapshotDate", LocalDateTime.now().toString());
                            
                            existing.setSnapshotPreferencesJson(objectMapper.writeValueAsString(snapshot));
                        } catch (Exception e) {
                            // If JSON serialization fails, continue without snapshot
                        }
                    }
                    
                    requestRepo.save(existing);
                    updated++;
                } else {
                    // Create new request
                    HousingRequest request = HousingRequest.builder()
                            .student(user)
                            .dormPref1(dormPref1)
                            .dormPref2(dormPref2)
                            .dormPref3(dormPref3)
                            .roomSizePref(roomSizePref)
                            .medicalNote(medicalNote)
                            .status(HousingRequestStatus.SUBMITTED)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    // Create snapshot of current preferences
                    PreferenceProfile profile = preferenceRepo.findByStudentId(user.getId()).orElse(null);
                    if (profile != null) {
                        try {
                            Map<String, Object> snapshot = new HashMap<>();
                            snapshot.put("cleanliness", profile.getCleanliness());
                            snapshot.put("quietHours", profile.getQuietHours());
                            snapshot.put("smoker", profile.getSmoker());
                            snapshot.put("acUsage", profile.getAcUsage());
                            snapshot.put("sociability", profile.getSociability());
                            snapshot.put("bedtime", profile.getBedtime());
                            snapshot.put("wCleanliness", profile.getWCleanliness());
                            snapshot.put("wQuietHours", profile.getWQuietHours());
                            snapshot.put("wSmoker", profile.getWSmoker());
                            snapshot.put("wAcUsage", profile.getWAcUsage());
                            snapshot.put("wSociability", profile.getWSociability());
                            snapshot.put("wBedtime", profile.getWBedtime());
                            snapshot.put("snapshotDate", LocalDateTime.now().toString());
                            
                            request.setSnapshotPreferencesJson(objectMapper.writeValueAsString(snapshot));
                        } catch (Exception e) {
                            // If JSON serialization fails, continue without snapshot
                        }
                    }

                    requestRepo.save(request);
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

    private static Integer parseIntOrNull(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
