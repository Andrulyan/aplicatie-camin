package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.imports.schema.ImportSchemasCatalog;
import com.proiect.camin_backend.imports.schema.ImportSchemasResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/admin/import/schema")
@RequiredArgsConstructor
@Tag(name = "admin-import-schema", description = "Admin import schema information")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminImportSchemaController {

    private final ImportSchemasCatalog schemasCatalog;

    @GetMapping
    @Operation(summary = "Get all available import schemas", 
               description = "Returns complete schema information for all import types including required/optional columns and aliases")
    public ResponseEntity<ImportSchemasResponse> getImportSchemas() {
        var schemas = schemasCatalog.getAllSchemas();
        
        ImportSchemasResponse response = ImportSchemasResponse.builder()
                .schemas(schemas)
                .totalSchemas(schemas.size())
                .apiVersion("1.0")
                .generatedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .notes("Schema information based on code analysis. All importers maintain backwards compatibility.")
                .build();
        
        return ResponseEntity.ok(response);
    }
}
