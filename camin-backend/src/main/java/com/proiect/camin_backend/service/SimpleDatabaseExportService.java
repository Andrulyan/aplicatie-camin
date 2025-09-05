package com.proiect.camin_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple service for testing database export functionality.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SimpleDatabaseExportService {

    private final JdbcTemplate jdbcTemplate;
    
    /**
     * Get simple database structure for testing
     */
    public Map<String, Object> getSimpleDatabaseStructure() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get all tables
            String tablesQuery = "SHOW TABLES";
            List<Map<String, Object>> tables = jdbcTemplate.queryForList(tablesQuery);
            result.put("tables", tables);
            
            // Get table counts
            Map<String, Long> counts = new HashMap<>();
            for (Map<String, Object> table : tables) {
                String tableName = (String) table.values().iterator().next();
                try {
                    Long count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM `" + tableName + "`", 
                        Long.class
                    );
                    counts.put(tableName, count);
                } catch (Exception e) {
                    log.warn("Could not get count for table {}: {}", tableName, e.getMessage());
                    counts.put(tableName, 0L);
                }
            }
            result.put("tableCounts", counts);
            
            result.put("status", "SUCCESS");
            result.put("timestamp", java.time.LocalDateTime.now().toString());
            
        } catch (Exception e) {
            log.error("Error getting simple database structure", e);
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}
