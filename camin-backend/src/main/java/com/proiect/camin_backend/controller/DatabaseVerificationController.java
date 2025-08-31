package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.service.DatabaseVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller for database verification and integrity checks.
 * Admin-only access for security reasons.
 */
@RestController
@RequestMapping("/api/v1/admin/database")
@RequiredArgsConstructor
@Tag(name = "admin-database-verification", description = "Database verification and integrity checks")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class DatabaseVerificationController {

    private final DatabaseVerificationService databaseVerificationService;

    @GetMapping("/verify")
    @Operation(summary = "Verify database integrity for import operations", 
               description = "Comprehensive check for potential import issues including duplicate emails, missing fields, and orphaned records")
    public ResponseEntity<Map<String, Object>> verifyDatabase() {
        Map<String, Object> results = databaseVerificationService.verifyDatabaseForImport();
        return ResponseEntity.ok(results);
    }
}
