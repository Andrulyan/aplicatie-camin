package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.service.DemoResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 🎬 Admin Demo Controller
 * 
 * Provides demo and presentation controls for administrators.
 * Allows controlled database resets for live demonstrations
 * without affecting core system configuration.
 * 
 * Security: ADMIN role required for all operations
 */
@RestController
@RequestMapping("/api/v1/admin/demo")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Demo Controls", description = "Demo and presentation management for administrators")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDemoController {

    private final DemoResetService demoResetService;

    /**
     * 📊 Get current system statistics
     */
    @GetMapping("/stats")
    @Operation(
        summary = "Get system statistics",
        description = "Retrieve current counts of assignments, contracts, payments, etc. for demo overview"
    )
    @ApiResponse(responseCode = "200", description = "System statistics retrieved successfully")
    public ResponseEntity<Map<String, Object>> getSystemStatistics() {
        log.info("📊 Admin requesting system statistics for demo");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("timestamp", System.currentTimeMillis());
        response.put("stats", demoResetService.getSystemStatistics());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 🎭 Get available reset types
     */
    @GetMapping("/reset-types")
    @Operation(
        summary = "Get available reset types",
        description = "List all available demo reset options with descriptions"
    )
    @ApiResponse(responseCode = "200", description = "Reset types retrieved successfully")
    public ResponseEntity<Map<String, Object>> getResetTypes() {
        log.info("🎭 Admin requesting available reset types");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("resetTypes", Arrays.stream(DemoResetService.ResetType.values())
            .collect(Collectors.toMap(
                type -> type.name(),
                type -> Map.of(
                    "name", type.name(),
                    "description", type.getDescription(),
                    "severity", getResetSeverity(type)
                )
            )));
        
        return ResponseEntity.ok(response);
    }

    /**
     * ⚠️ Validate reset safety
     */
    @PostMapping("/validate/{resetType}")
    @Operation(
        summary = "Validate reset operation safety",
        description = "Check what data will be affected and get warnings before executing reset"
    )
    @Parameter(name = "resetType", description = "Type of reset to validate", example = "QUICK")
    @ApiResponse(responseCode = "200", description = "Validation completed successfully")
    public ResponseEntity<Map<String, Object>> validateReset(
            @PathVariable String resetType) {
        
        log.info("⚠️ Admin validating reset safety: {}", resetType);
        
        try {
            DemoResetService.ResetType type = DemoResetService.ResetType.valueOf(resetType.toUpperCase());
            Map<String, Object> validation = demoResetService.validateResetSafety(type);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("validation", validation);
            response.put("currentStats", demoResetService.getSystemStatistics());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("❌ Invalid reset type requested: {}", resetType);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Invalid reset type: " + resetType);
            error.put("availableTypes", Arrays.stream(DemoResetService.ResetType.values())
                .map(Enum::name).collect(Collectors.toList()));
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 🔥 Execute demo reset
     */
    @PostMapping("/reset/{resetType}")
    @Operation(
        summary = "Execute demo reset",
        description = "⚠️ DESTRUCTIVE OPERATION - Execute the specified reset type. Use with caution!"
    )
    @Parameter(name = "resetType", description = "Type of reset to execute", example = "QUICK")
    @ApiResponse(responseCode = "200", description = "Reset executed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid reset type")
    @ApiResponse(responseCode = "500", description = "Reset operation failed")
    public ResponseEntity<Map<String, Object>> executeReset(
            @PathVariable String resetType,
            @RequestParam(defaultValue = "false") boolean confirmed) {
        
        log.warn("🔥 Admin executing demo reset: {} (confirmed: {})", resetType, confirmed);
        
        if (!confirmed) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Reset operation must be confirmed with confirmed=true parameter");
            error.put("warning", "This is a destructive operation that will delete data!");
            
            return ResponseEntity.badRequest().body(error);
        }
        
        try {
            DemoResetService.ResetType type = DemoResetService.ResetType.valueOf(resetType.toUpperCase());
            
            // Get stats before reset
            Map<String, Object> statsBefore = demoResetService.getSystemStatistics();
            
            // Execute reset
            Map<String, Object> resetResult = demoResetService.executeReset(type);
            
            // Get stats after reset
            Map<String, Object> statsAfter = demoResetService.getSystemStatistics();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("resetResult", resetResult);
            response.put("statsBefore", statsBefore);
            response.put("statsAfter", statsAfter);
            response.put("executedAt", System.currentTimeMillis());
            
            log.info("✅ Demo reset completed successfully: {}", resetType);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("❌ Invalid reset type: {}", resetType);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Invalid reset type: " + resetType);
            
            return ResponseEntity.badRequest().body(error);
            
        } catch (Exception e) {
            log.error("💥 Reset operation failed: {}", resetType, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Reset operation failed: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * 🔄 Quick reset shortcut
     */
    @PostMapping("/quick-reset")
    @Operation(
        summary = "Quick reset shortcut",
        description = "Shortcut for most common reset (assignments + status) with single confirmation"
    )
    @ApiResponse(responseCode = "200", description = "Quick reset executed successfully")
    public ResponseEntity<Map<String, Object>> executeQuickReset(
            @RequestParam(defaultValue = "false") boolean confirmed) {
        
        return executeReset("QUICK", confirmed);
    }

    /**
     * 📈 Get reset severity level
     */
    private String getResetSeverity(DemoResetService.ResetType resetType) {
        return switch (resetType) {
            case ROOMS_ONLY -> "LOW";
            case AI_ONLY -> "MEDIUM";
            case QUICK -> "HIGH";
            case FULL -> "CRITICAL";
        };
    }

    /**
     * 🎯 Demo scenario endpoints
     */
    @PostMapping("/scenarios/{scenario}")
    @Operation(
        summary = "Execute predefined demo scenario",
        description = "Execute common demo scenarios with appropriate resets"
    )
    public ResponseEntity<Map<String, Object>> executeDemoScenario(
            @PathVariable String scenario,
            @RequestParam(defaultValue = "false") boolean confirmed) {
        
        log.info("🎯 Admin executing demo scenario: {}", scenario);
        
        if (!confirmed) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Demo scenario must be confirmed");
            return ResponseEntity.badRequest().body(error);
        }
        
        DemoResetService.ResetType resetType = switch (scenario.toLowerCase()) {
            case "recommendations" -> DemoResetService.ResetType.QUICK;
            case "ai-assignment" -> DemoResetService.ResetType.AI_ONLY; 
            case "fresh-start" -> DemoResetService.ResetType.FULL;
            case "room-management" -> DemoResetService.ResetType.ROOMS_ONLY;
            default -> throw new IllegalArgumentException("Unknown scenario: " + scenario);
        };
        
        return executeReset(resetType.name(), true);
    }
}
