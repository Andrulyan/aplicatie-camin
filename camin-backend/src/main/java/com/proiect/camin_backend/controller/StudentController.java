package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingRequestCreateDto;
import com.proiect.camin_backend.dto.HousingRequestDto;
import com.proiect.camin_backend.dto.PreferenceProfileDto;
import com.proiect.camin_backend.service.HousingRequestService;
import com.proiect.camin_backend.service.PreferenceProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "student-controller", description = "Student preferences and housing requests")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class StudentController {
    
    private final PreferenceProfileService preferenceProfileService;
    private final HousingRequestService housingRequestService;
    
    @GetMapping("/{id}/preferences")
    @Operation(summary = "Get student preferences")
    public ResponseEntity<PreferenceProfileDto> getPreferences(@PathVariable Long id) {
        PreferenceProfileDto preferences = preferenceProfileService.getByStudentId(id);
        return ResponseEntity.ok(preferences);
    }
    
    @PutMapping("/{id}/preferences")
    @Operation(summary = "Update student preferences")
    public ResponseEntity<PreferenceProfileDto> updatePreferences(
            @PathVariable Long id, 
            @RequestBody @Valid PreferenceProfileDto dto) {
        PreferenceProfileDto updated = preferenceProfileService.updateByStudentId(id, dto);
        return ResponseEntity.ok(updated);
    }
    
    @PostMapping("/{id}/housing-requests")
    @Operation(summary = "Create housing request for student")
    public ResponseEntity<HousingRequestDto> createHousingRequest(
            @PathVariable Long id,
            @RequestBody @Valid HousingRequestCreateDto dto) {
        HousingRequestDto created = housingRequestService.createForStudent(id, dto);
        return ResponseEntity.ok(created);
    }
    
    @GetMapping("/{id}/housing-requests")
    @Operation(summary = "Get student housing requests")
    public ResponseEntity<List<HousingRequestDto>> getHousingRequests(@PathVariable Long id) {
        List<HousingRequestDto> requests = housingRequestService.getByStudentId(id);
        return ResponseEntity.ok(requests);
    }
}
