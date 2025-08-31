package com.proiect.camin_backend.imports.schema;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Utility class for resolving CSV column names with fallbacks and aliases.
 * Provides methods to find the first existing column from a list of possible names.
 */
public class ColumnResolver {

    /**
     * Finds the first existing column from a list of possible column names.
     * Useful for supporting multiple column name variations (aliases).
     * 
     * @param record CSV record to search in
     * @param columnNames List of possible column names to try
     * @return Optional containing the first existing column name, or empty if none found
     */
    public static Optional<String> firstExisting(org.apache.commons.csv.CSVRecord record, String... columnNames) {
        if (record == null || columnNames == null || columnNames.length == 0) {
            return Optional.empty();
        }
        
        return Arrays.stream(columnNames)
                .filter(record::isMapped)
                .findFirst();
    }

    /**
     * Normalizes a column name by converting to lowercase and removing common variations.
     * 
     * @param columnName Column name to normalize
     * @return Normalized column name
     */
    public static String normalize(String columnName) {
        if (columnName == null) {
            return null;
        }
        
        return columnName.toLowerCase()
                .replaceAll("[\\s_-]+", "_")
                .trim();
    }

    /**
     * Checks if a column exists in the CSV record.
     * 
     * @param record CSV record to check
     * @param columnName Column name to look for
     * @return true if column exists, false otherwise
     */
    public static boolean exists(org.apache.commons.csv.CSVRecord record, String columnName) {
        return record != null && record.isMapped(columnName);
    }
}
