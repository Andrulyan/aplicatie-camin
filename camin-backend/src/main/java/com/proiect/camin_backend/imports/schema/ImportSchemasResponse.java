package com.proiect.camin_backend.imports.schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response wrapper for the import schemas endpoint.
 * Contains all available import schemas and metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportSchemasResponse {
    
    /**
     * List of all available import schemas
     */
    private List<ImportSchemaSpec> schemas;
    
    /**
     * Total number of schemas
     */
    private int totalSchemas;
    
    /**
     * API version
     */
    private String apiVersion;
    
    /**
     * Timestamp when the response was generated
     */
    private String generatedAt;
    
    /**
     * Additional information about the schemas
     */
    private String notes;
}
