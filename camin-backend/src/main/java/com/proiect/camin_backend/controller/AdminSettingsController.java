package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingDeadlineDto;
import com.proiect.camin_backend.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/admin/settings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Settings", description = "Endpoint-uri pentru gestionarea setărilor aplicației de către admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminSettingsController {
    
    private final SettingsService settingsService;
    
    @Operation(summary = "Obține termenul limită pentru cereri de cazare", 
               description = "Returnează termenul limită actual pentru depunerea cererilor de cazare")
    @GetMapping("/housing-deadline")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HousingDeadlineDto> getHousingDeadline() {
        LocalDateTime deadline = settingsService.getHousingDeadline();
        
        HousingDeadlineDto dto = HousingDeadlineDto.builder()
                .deadline(deadline)
                .formattedDeadline(deadline != null ? 
                    deadline.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : null)
                .isActive(settingsService.isHousingRequestAllowed())
                .build();
        
        return ResponseEntity.ok(dto);
    }
    
    @Operation(summary = "Actualizează termenul limită pentru cereri de cazare", 
               description = "Setează un nou termen limită pentru depunerea cererilor de cazare")
    @PutMapping("/housing-deadline")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HousingDeadlineDto> updateHousingDeadline(
            @Valid @RequestBody HousingDeadlineDto request) {
        
        log.info("Updating housing deadline to: {}", request.getDeadline());
        
        settingsService.updateHousingDeadline(request.getDeadline());
        
        HousingDeadlineDto response = HousingDeadlineDto.builder()
                .deadline(request.getDeadline())
                .formattedDeadline(request.getDeadline().format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")))
                .isActive(settingsService.isHousingRequestAllowed())
                .build();
        
        return ResponseEntity.ok(response);
    }
}
