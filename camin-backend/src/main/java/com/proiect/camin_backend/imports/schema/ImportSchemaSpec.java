package com.proiect.camin_backend.imports.schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Defines the schema specification for a specific import type.
 * Contains information about required columns, optional columns, and aliases.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportSchemaSpec {
    
    /**
     * The name/type of the import (e.g., "students", "rooms", "preferences")
     */
    private String importType;
    
    /**
     * List of required column names
     */
    private List<String> requiredColumns;
    
    /**
     * List of optional column names with their default values
     */
    private List<OptionalColumn> optionalColumns;
    
    /**
     * List of column aliases (alternative names for the same column)
     */
    private List<ColumnAlias> aliases;
    
    /**
     * Description of the import type
     */
    private String description;
    
    /**
     * Example CSV header row
     */
    private String exampleHeader;
    
    /**
     * Represents an optional column with its default value
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionalColumn {
        private String columnName;
        private String defaultValue;
        private String description;
        private String dataType;
    }
    
    /**
     * Represents a column alias (alternative names for the same column)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnAlias {
        private String primaryName;
        private List<String> alternativeNames;
        private String description;
    }
}
