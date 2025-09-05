package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.HousingDeadlineDto;
import com.proiect.camin_backend.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Housing", description = "Admin housing management")
@SecurityRequirement(name = "bearerAuth")
public class AdminHousingController {
    
    private final SettingsService settingsService;
    
    @GetMapping("/housing-deadline")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get housing request deadline", description = "Get current housing request editing deadline")
    public ResponseEntity<HousingDeadlineDto> getHousingDeadline() {
        LocalDateTime deadline = settingsService.getHousingDeadline().orElse(null);
        boolean isPassed = settingsService.isHousingDeadlinePassed();
        
        HousingDeadlineDto dto = HousingDeadlineDto.builder()
                .deadline(deadline)
                .isPassed(isPassed)
                .build();
        
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("/housing-deadline")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set housing request deadline", description = "Set deadline for housing request editing")
    public ResponseEntity<HousingDeadlineDto> setHousingDeadline(@Valid @RequestBody HousingDeadlineDto dto) {
        LocalDateTime updatedDeadline = settingsService.setHousingDeadline(dto.getDeadline());
        boolean isPassed = settingsService.isHousingDeadlinePassed();
        
        HousingDeadlineDto response = HousingDeadlineDto.builder()
                .deadline(updatedDeadline)
                .isPassed(isPassed)
                .build();
        
        log.info("Admin {} updated housing deadline to: {}", 
                 org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName(),
                 updatedDeadline);
        
        return ResponseEntity.ok(response);
    }
}
