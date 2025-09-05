package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.RecommendationDto;
import com.proiect.camin_backend.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai/recommendations")
@Tag(name = "AI Recommendations", description = "Endpoints pentru recomandări AI")
public class AiRecommendationController {

    private final RecommendationService recommendationService;

    public AiRecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Operation(summary = "Recomandări evenimente pentru student", 
               description = "Returnează evenimente recomandate pe baza preferințelor și istoricului studentului")
    @GetMapping("/events")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public ResponseEntity<List<RecommendationDto>> recommendEvents(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<RecommendationDto> recommendations = recommendationService.recommendEvents(studentId, limit);
        return ResponseEntity.ok(recommendations);
    }

    @Operation(summary = "Recomandări thread-uri forum pentru student", 
               description = "Returnează thread-uri forum recomandate pe baza intereselor studentului")
    @GetMapping("/threads")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public ResponseEntity<List<RecommendationDto>> recommendThreads(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<RecommendationDto> recommendations = recommendationService.recommendThreads(studentId, limit);
        return ResponseEntity.ok(recommendations);
    }

    @Operation(summary = "Recomandări colegi de cameră pentru student", 
               description = "Returnează studenți compatibili ca potențiali colegi de cameră cu intersecție dorm preferences și filtru strict same-gender (max 5 rezultate). groupSize=2 pentru perechi, groupSize=3 pentru triouri (cameră de 4)")
    @GetMapping("/roommates")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public ResponseEntity<List<RecommendationDto>> recommendRoommates(
            @RequestParam Long studentId,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Long dormId,
            @RequestParam(defaultValue = "5") int limit,
            @RequestParam(defaultValue = "2") int groupSize) {
        
        // Note: gender and dormId are auto-detected from student's housing request - parameters deprecated
        if (groupSize == 3) {
            List<RecommendationDto> recommendations = recommendationService.recommendRoommateTrios(studentId, limit);
            return ResponseEntity.ok(recommendations);
        } else {
            List<RecommendationDto> recommendations = recommendationService.recommendRoommates(studentId, gender, dormId, limit);
            return ResponseEntity.ok(recommendations);
        }
    }
}
