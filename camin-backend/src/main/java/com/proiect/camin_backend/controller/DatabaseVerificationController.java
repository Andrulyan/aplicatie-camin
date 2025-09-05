package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.DatabaseExportDto;
import com.proiect.camin_backend.dto.DatabaseStructureDto;
import com.proiect.camin_backend.service.DatabaseExportService;
import com.proiect.camin_backend.service.DatabaseVerificationService;
import com.proiect.camin_backend.service.SimpleDatabaseExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller for database verification, export and integrity checks.
 * Admin-only access for security reasons.
 */
@RestController
@RequestMapping("/api/v1/admin/database")
@RequiredArgsConstructor
@Tag(name = "admin-database", description = "Database verification, export and integrity checks")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class DatabaseVerificationController {

    private final DatabaseVerificationService databaseVerificationService;
    private final DatabaseExportService databaseExportService;
    private final SimpleDatabaseExportService simpleDatabaseExportService;

    @GetMapping("/verify")
    @Operation(summary = "Verify database integrity for import operations", 
               description = "Comprehensive check for potential import issues including duplicate emails, missing fields, and orphaned records")
    public ResponseEntity<Map<String, Object>> verifyDatabase() {
        Map<String, Object> results = databaseVerificationService.verifyDatabaseForImport();
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/structure")
    @Operation(
        summary = "Get complete database structure",
        description = "Returns detailed database schema including tables, columns, indexes, foreign keys and row counts. No actual data is included."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Database structure retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - valid JWT token required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DatabaseStructureDto> getDatabaseStructure() {
        DatabaseStructureDto structure = databaseExportService.getDatabaseStructure();
        return ResponseEntity.ok(structure);
    }
    
    @GetMapping("/export")
    @Operation(
        summary = "Export complete database with structure and data",
        description = "Returns complete database export including structure and up to 1000 rows per table. Use with caution on large databases."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Database exported successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - valid JWT token required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DatabaseExportDto> exportDatabase() {
        DatabaseExportDto export = databaseExportService.getDatabaseExport();
        return ResponseEntity.ok(export);
    }
    
    @GetMapping("/tables/{tableName}")
    @Operation(
        summary = "Export specific table with structure and data",
        description = "Returns structure and data for a specific table. Limited to 1000 rows."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Table exported successfully"),
        @ApiResponse(responseCode = "400", description = "Table not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - valid JWT token required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DatabaseExportDto.TableExportDto> exportTable(
            @Parameter(description = "Name of the table to export", required = true)
            @PathVariable String tableName) {
        DatabaseExportDto.TableExportDto tableExport = databaseExportService.getTableExport(tableName);
        return ResponseEntity.ok(tableExport);
    }
    
    @GetMapping("/simple-structure")
    @Operation(
        summary = "Get simple database structure for testing",
        description = "Returns basic database structure with table names and counts. Used for testing and debugging."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Simple structure retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - valid JWT token required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> getSimpleDatabaseStructure() {
        Map<String, Object> structure = simpleDatabaseExportService.getSimpleDatabaseStructure();
        return ResponseEntity.ok(structure);
    }
}
