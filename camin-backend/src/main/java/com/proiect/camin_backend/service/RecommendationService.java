package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.RecommendationDto;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final EventRepository eventRepository;
    private final ForumThreadRepository forumThreadRepository;
    private final EventSignupRepository eventSignupRepository;
    private final UserRepository userRepository;
    private final PreferenceProfileRepository preferenceProfileRepository;

    public RecommendationService(EventRepository eventRepository,
                                ForumThreadRepository forumThreadRepository,
                                EventSignupRepository eventSignupRepository,
                                UserRepository userRepository,
                                PreferenceProfileRepository preferenceProfileRepository) {
        this.eventRepository = eventRepository;
        this.forumThreadRepository = forumThreadRepository;
        this.eventSignupRepository = eventSignupRepository;
        this.userRepository = userRepository;
        this.preferenceProfileRepository = preferenceProfileRepository;
    }

    /**
     * Recomandari evenimente pe baza content-based filtering cu vectori de tag-uri
     */
    public List<RecommendationDto> recommendEvents(Long studentId, int limit) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Generez vectorul utilizatorului pe baza preferintelor si istoricului
        Map<String, Double> userVector = generateUserVector(student);

        // Iau toate evenimentele viitoare
        List<Event> upcomingEvents = eventRepository.findUpcomingEvents(LocalDateTime.now());

        List<RecommendationDto> recommendations = new ArrayList<>();

        for (Event event : upcomingEvents) {
            // Calculez scorul pentru acest eveniment
            double score = calculateEventScore(event, userVector, studentId);
            
            Map<String, Object> reasons = new HashMap<>();
            reasons.put("overlapTags", getOverlapTags(event.getTags(), userVector));
            reasons.put("fromPreferences", getPreferenceReasons(student));
            reasons.put("popularity", getEventPopularity(event));
            reasons.put("recency", getEventRecency(event));

            recommendations.add(RecommendationDto.builder()
                    .itemId(event.getId())
                    .title(event.getTitle())
                    .score(score)
                    .reasons(reasons)
                    .build());
        }

        return recommendations.stream()
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Recomandari thread-uri forum pe baza tag-urilor
     */
    public List<RecommendationDto> recommendThreads(Long studentId, int limit) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Map<String, Double> userVector = generateUserVector(student);

        List<ForumThread> recentThreads = forumThreadRepository.findRecentThreads();

        List<RecommendationDto> recommendations = new ArrayList<>();

        for (ForumThread thread : recentThreads) {
            double score = calculateThreadScore(thread, userVector);
            
            Map<String, Object> reasons = new HashMap<>();
            reasons.put("overlapTags", getOverlapTags(thread.getTags(), userVector));
            reasons.put("fromPreferences", getPreferenceReasons(student));
            reasons.put("popularity", 0.0); // Pentru thread-uri nu avem likes momentan
            reasons.put("recency", getThreadRecency(thread));

            recommendations.add(RecommendationDto.builder()
                    .itemId(thread.getId())
                    .title(thread.getTitle())
                    .score(score)
                    .reasons(reasons)
                    .build());
        }

        return recommendations.stream()
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Recomandari colegi de camera pe baza compatibilitatii preference_profiles
     */
    public List<RecommendationDto> recommendRoommates(Long studentId, String gender, Long dormId, int limit) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        PreferenceProfile studentProfile = preferenceProfileRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student preference profile not found"));

        // Gasesc potentiali colegi de camera
        List<User> candidates = userRepository.findPotentialRoommates(studentId, gender, dormId);

        List<RecommendationDto> recommendations = new ArrayList<>();

        for (User candidate : candidates) {
            PreferenceProfile candidateProfile = preferenceProfileRepository.findById(candidate.getId())
                    .orElse(null);
            
            if (candidateProfile == null) continue;

            double compatibility = calculateRoommateCompatibility(studentProfile, candidateProfile);
            
            Map<String, Object> reasons = new HashMap<>();
            reasons.put("compatibilityScore", compatibility);
            reasons.put("cleanlinessDiff", Math.abs(studentProfile.getCleanliness() - candidateProfile.getCleanliness()));
            reasons.put("quietHoursDiff", Math.abs(studentProfile.getQuietHours() - candidateProfile.getQuietHours()));
            reasons.put("sociabilityDiff", Math.abs(studentProfile.getSociability() - candidateProfile.getSociability()));
            reasons.put("smokerMatch", studentProfile.getSmoker().equals(candidateProfile.getSmoker()));

            recommendations.add(RecommendationDto.builder()
                    .itemId(candidate.getId())
                    .title(candidate.getFullName())
                    .score(compatibility)
                    .reasons(reasons)
                    .build());
        }

        return recommendations.stream()
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Genereaza vectorul utilizatorului pe baza preferintelor
     */
    private Map<String, Double> generateUserVector(User student) {
        Map<String, Double> vector = new HashMap<>();
        
        // Mapez preferintele la tag-uri
        PreferenceProfile profile = preferenceProfileRepository.findById(student.getId()).orElse(null);
        
        if (profile != null) {
            // Sociability înaltă → tags sociale
            if (profile.getSociability() > 6) {
                vector.put("social", 1.0);
                vector.put("voluntariat", 0.8);
                vector.put("gaming", 0.6);
            }
            
            // Quiet hours înalte → tags de studiu/citit
            if (profile.getQuietHours() > 6) {
                vector.put("study", 1.0);
                vector.put("citit", 0.9);
                vector.put("hackathon", 0.7);
            }
            
            // Non-smoker → sport
            if (!profile.getSmoker()) {
                vector.put("sport", 0.8);
                vector.put("fitness", 0.7);
            }
            
            // Defaults pentru diversitate
            vector.put("general", 0.3);
            vector.put("muzica", 0.4);
        }
        
        // Adaug și din istoric participări la evenimente
        List<EventSignup> signups = eventSignupRepository.findByStudentId(student.getId());
        for (EventSignup signup : signups) {
            String eventTags = signup.getEvent().getTags();
            if (eventTags != null) {
                String[] tags = eventTags.split(",");
                for (String tag : tags) {
                    vector.merge(tag.trim(), 0.5, Double::sum);
                }
            }
        }
        
        return vector;
    }

    /**
     * Calculeaza scorul pentru un eveniment folosind cosine similarity + popularitate + recenta
     */
    private double calculateEventScore(Event event, Map<String, Double> userVector, Long studentId) {
        String eventTags = event.getTags();
        if (eventTags == null || eventTags.isEmpty()) {
            return 0.1; // Scor minim pentru evenimente fără tag-uri
        }

        Map<String, Double> eventVector = new HashMap<>();
        String[] tags = eventTags.split(",");
        for (String tag : tags) {
            eventVector.put(tag.trim(), 1.0);
        }

        double cosineSimilarity = calculateCosineSimilarity(userVector, eventVector);
        double popularity = getEventPopularity(event);
        double recency = getEventRecency(event);

        // Combinăm factorii: 60% compatibilitate, 25% popularitate, 15% recent
        return 0.6 * cosineSimilarity + 0.25 * popularity + 0.15 * recency;
    }

    /**
     * Calculeaza scorul pentru un thread forum
     */
    private double calculateThreadScore(ForumThread thread, Map<String, Double> userVector) {
        String threadTags = thread.getTags();
        if (threadTags == null || threadTags.isEmpty()) {
            // Încerc să deduc tag-uri din titlu
            threadTags = deduceTagsFromTitle(thread.getTitle());
        }

        Map<String, Double> threadVector = new HashMap<>();
        if (threadTags != null) {
            String[] tags = threadTags.split(",");
            for (String tag : tags) {
                threadVector.put(tag.trim(), 1.0);
            }
        }

        double cosineSimilarity = calculateCosineSimilarity(userVector, threadVector);
        double recency = getThreadRecency(thread);

        // Pentru thread-uri: 80% compatibilitate, 20% recent
        return 0.8 * cosineSimilarity + 0.2 * recency;
    }

    /**
     * Calculeaza compatibilitatea între două profile de preferințe (L2 distance)
     */
    private double calculateRoommateCompatibility(PreferenceProfile p1, PreferenceProfile p2) {
        // Calculez distanța L2 ponderată
        double weightedDistance = 0.0;
        double totalWeight = 0.0;

        // Cleanliness
        double cleanDiff = Math.abs(p1.getCleanliness() - p2.getCleanliness());
        double cleanWeight = (p1.getWCleanliness() + p2.getWCleanliness()) / 2.0;
        weightedDistance += cleanWeight * cleanDiff * cleanDiff;
        totalWeight += cleanWeight;

        // Quiet hours
        double quietDiff = Math.abs(p1.getQuietHours() - p2.getQuietHours());
        double quietWeight = (p1.getWQuietHours() + p2.getWQuietHours()) / 2.0;
        weightedDistance += quietWeight * quietDiff * quietDiff;
        totalWeight += quietWeight;

        // AC usage
        double acDiff = Math.abs(p1.getAcUsage() - p2.getAcUsage());
        double acWeight = (p1.getWAcUsage() + p2.getWAcUsage()) / 2.0;
        weightedDistance += acWeight * acDiff * acDiff;
        totalWeight += acWeight;

        // Sociability
        double socialDiff = Math.abs(p1.getSociability() - p2.getSociability());
        double socialWeight = (p1.getWSociability() + p2.getWSociability()) / 2.0;
        weightedDistance += socialWeight * socialDiff * socialDiff;
        totalWeight += socialWeight;

        // Bedtime
        double bedDiff = Math.abs(p1.getBedtime() - p2.getBedtime());
        double bedWeight = (p1.getWBedtime() + p2.getWBedtime()) / 2.0;
        weightedDistance += bedWeight * bedDiff * bedDiff;
        totalWeight += bedWeight;

        // Smoker (penalizare mare pentru nepotrivire)
        if (!p1.getSmoker().equals(p2.getSmoker())) {
            double smokerWeight = (p1.getWSmoker() + p2.getWSmoker()) / 2.0;
            weightedDistance += smokerWeight * 25.0; // Penalizare mare
            totalWeight += smokerWeight;
        }

        // Normalizez și convertesc în scor de compatibilitate (0-1)
        double normalizedDistance = Math.sqrt(weightedDistance / totalWeight);
        return Math.max(0.0, 1.0 - normalizedDistance / 10.0); // Normalizez la 10 (max diferenta)
    }

    // Helper methods
    private double calculateCosineSimilarity(Map<String, Double> vec1, Map<String, Double> vec2) {
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(vec1.keySet());
        allKeys.addAll(vec2.keySet());

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (String key : allKeys) {
            double v1 = vec1.getOrDefault(key, 0.0);
            double v2 = vec2.getOrDefault(key, 0.0);
            
            dotProduct += v1 * v2;
            norm1 += v1 * v1;
            norm2 += v2 * v2;
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private List<String> getOverlapTags(String itemTags, Map<String, Double> userVector) {
        if (itemTags == null) return new ArrayList<>();
        
        List<String> overlap = new ArrayList<>();
        String[] tags = itemTags.split(",");
        for (String tag : tags) {
            if (userVector.containsKey(tag.trim())) {
                overlap.add(tag.trim());
            }
        }
        return overlap;
    }

    private Map<String, Object> getPreferenceReasons(User student) {
        Map<String, Object> reasons = new HashMap<>();
        PreferenceProfile profile = preferenceProfileRepository.findById(student.getId()).orElse(null);
        
        if (profile != null) {
            reasons.put("sociability", profile.getSociability());
            reasons.put("quietHours", profile.getQuietHours());
            reasons.put("smoker", profile.getSmoker());
        }
        
        return reasons;
    }

    private double getEventPopularity(Event event) {
        long signupCount = eventSignupRepository.countByEventId(event.getId());
        // Normalizez la 0-1 (presupun max 50 de înscrieri)
        return Math.min(1.0, signupCount / 50.0);
    }

    private double getEventRecency(Event event) {
        LocalDateTime now = LocalDateTime.now();
        long daysUntilEvent = java.time.Duration.between(now, event.getStartAt()).toDays();
        
        // Evenimentele în următoarele 7 zile au scor maxim, apoi scade
        if (daysUntilEvent <= 7) {
            return 1.0;
        } else if (daysUntilEvent <= 30) {
            return 1.0 - (daysUntilEvent - 7.0) / 23.0;
        } else {
            return 0.1;
        }
    }

    private double getThreadRecency(ForumThread thread) {
        LocalDateTime now = LocalDateTime.now();
        long daysOld = java.time.Duration.between(thread.getUpdatedAt(), now).toDays();
        
        // Thread-urile din ultima zi au scor maxim
        if (daysOld <= 1) {
            return 1.0;
        } else if (daysOld <= 7) {
            return 1.0 - (daysOld - 1.0) / 6.0;
        } else {
            return 0.1;
        }
    }

    private String deduceTagsFromTitle(String title) {
        String lowerTitle = title.toLowerCase();
        List<String> tags = new ArrayList<>();
        
        if (lowerTitle.contains("gaming") || lowerTitle.contains("joc") || lowerTitle.contains("game")) {
            tags.add("gaming");
        }
        if (lowerTitle.contains("sport") || lowerTitle.contains("fitness") || lowerTitle.contains("fotbal")) {
            tags.add("sport");
        }
        if (lowerTitle.contains("voluntariat") || lowerTitle.contains("volunteer")) {
            tags.add("voluntariat");
        }
        if (lowerTitle.contains("muzica") || lowerTitle.contains("music") || lowerTitle.contains("concert")) {
            tags.add("muzica");
        }
        if (lowerTitle.contains("hackathon") || lowerTitle.contains("coding") || lowerTitle.contains("tech")) {
            tags.add("hackathon");
        }
        if (lowerTitle.contains("citit") || lowerTitle.contains("reading") || lowerTitle.contains("book")) {
            tags.add("citit");
        }
        if (lowerTitle.contains("studiu") || lowerTitle.contains("study") || lowerTitle.contains("exam")) {
            tags.add("study");
        }
        
        return tags.isEmpty() ? "general" : String.join(",", tags);
    }
}
