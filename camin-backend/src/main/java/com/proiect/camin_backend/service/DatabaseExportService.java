package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.DatabaseExportDto;
import com.proiect.camin_backend.dto.DatabaseStructureDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for exporting database structure and data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseExportService {

    private final JdbcTemplate jdbcTemplate;
    
    /**
     * Get database name - hardcoded for reliability
     */
    private String getDatabaseName() {
        return "camin_db";
    }
    
    /**
     * Get complete database structure without data
     */
    public DatabaseStructureDto getDatabaseStructure() {
        String databaseName = getDatabaseName();
        log.info("Exporting database structure for: {}", databaseName);
        
        try {
            List<DatabaseStructureDto.TableStructureDto> tables = getTablesStructure(databaseName);
            List<DatabaseStructureDto.IndexDto> indexes = getIndexes(databaseName);
            List<DatabaseStructureDto.ForeignKeyDto> foreignKeys = getForeignKeys(databaseName);
            Map<String, Long> tableCounts = getTableCounts(tables);
            
            return DatabaseStructureDto.builder()
                    .databaseName(databaseName)
                    .exportTimestamp(LocalDateTime.now())
                    .tables(tables)
                    .indexes(indexes)
                    .foreignKeys(foreignKeys)
                    .tableCounts(tableCounts)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error exporting database structure", e);
            throw new RuntimeException("Failed to export database structure: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get complete database export with structure and data
     */
    public DatabaseExportDto getDatabaseExport() {
        log.info("Exporting complete database with data");
        
        try {
            DatabaseStructureDto structure = getDatabaseStructure();
            Map<String, List<Map<String, Object>>> tableData = getAllTableData(structure.getTables());
            
            Map<String, String> exportOptions = new HashMap<>();
            exportOptions.put("includeData", "true");
            exportOptions.put("maxRowsPerTable", "1000");
            
            return DatabaseExportDto.builder()
                    .databaseName(structure.getDatabaseName())
                    .exportTimestamp(LocalDateTime.now())
                    .structure(structure)
                    .tableData(tableData)
                    .exportOptions(exportOptions)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error exporting complete database", e);
            throw new RuntimeException("Failed to export complete database: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get data for a single table
     */
    public DatabaseExportDto.TableExportDto getTableExport(String tableName) {
        log.info("Exporting table: {}", tableName);
        
        try {
            String databaseName = getDatabaseName();
            
            // Get table structure
            DatabaseStructureDto.TableStructureDto structure = getTableStructure(databaseName, tableName);
            if (structure == null) {
                throw new IllegalArgumentException("Table not found: " + tableName);
            }
            
            // Get table data
            List<Map<String, Object>> rows = getTableData(tableName);
            
            return DatabaseExportDto.TableExportDto.builder()
                    .tableName(tableName)
                    .totalRows((long) rows.size())
                    .rows(rows)
                    .structure(structure)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error exporting table: {}", tableName, e);
            throw new RuntimeException("Failed to export table " + tableName + ": " + e.getMessage(), e);
        }
    }
    
    private List<DatabaseStructureDto.TableStructureDto> getTablesStructure(String databaseName) {
        String sql = """
            SELECT 
                TABLE_NAME,
                TABLE_COMMENT,
                IFNULL(TABLE_ROWS, 0) as TABLE_ROWS
            FROM INFORMATION_SCHEMA.TABLES 
            WHERE TABLE_SCHEMA = ?
            ORDER BY TABLE_NAME
            """;
            
        List<Map<String, Object>> tables = jdbcTemplate.queryForList(sql, databaseName);
        
        return tables.stream().map(table -> {
            String tableName = (String) table.get("TABLE_NAME");
            List<DatabaseStructureDto.ColumnDto> columns = getTableColumns(databaseName, tableName);
            
            Object rowCountObj = table.get("TABLE_ROWS");
            Long rowCount = 0L;
            if (rowCountObj != null && rowCountObj instanceof Number) {
                rowCount = ((Number) rowCountObj).longValue();
            }
            
            return DatabaseStructureDto.TableStructureDto.builder()
                    .tableName(tableName)
                    .tableComment((String) table.get("TABLE_COMMENT"))
                    .rowCount(rowCount)
                    .columns(columns)
                    .build();
        }).collect(Collectors.toList());
    }
    
    private DatabaseStructureDto.TableStructureDto getTableStructure(String databaseName, String tableName) {
        String sql = """
            SELECT 
                TABLE_NAME,
                TABLE_COMMENT,
                TABLE_ROWS
            FROM INFORMATION_SCHEMA.TABLES 
            WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
            """;
            
        List<Map<String, Object>> tables = jdbcTemplate.queryForList(sql, databaseName, tableName);
        if (tables.isEmpty()) {
            return null;
        }
        
        Map<String, Object> table = tables.get(0);
        List<DatabaseStructureDto.ColumnDto> columns = getTableColumns(databaseName, tableName);
        
        Object rowCountObj = table.get("TABLE_ROWS");
        Long rowCount = 0L;
        if (rowCountObj != null && rowCountObj instanceof Number) {
            rowCount = ((Number) rowCountObj).longValue();
        }
        
        return DatabaseStructureDto.TableStructureDto.builder()
                .tableName(tableName)
                .tableComment((String) table.get("TABLE_COMMENT"))
                .rowCount(rowCount)
                .columns(columns)
                .build();
    }
    
    private List<DatabaseStructureDto.ColumnDto> getTableColumns(String databaseName, String tableName) {
        String sql = """
            SELECT 
                COLUMN_NAME,
                DATA_TYPE,
                IS_NULLABLE,
                COLUMN_DEFAULT,
                COLUMN_KEY,
                EXTRA,
                COLUMN_COMMENT,
                CHARACTER_MAXIMUM_LENGTH,
                NUMERIC_PRECISION,
                NUMERIC_SCALE
            FROM INFORMATION_SCHEMA.COLUMNS 
            WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
            ORDER BY ORDINAL_POSITION
            """;
            
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(sql, databaseName, tableName);
        
        return columns.stream().map(col -> 
            DatabaseStructureDto.ColumnDto.builder()
                    .columnName((String) col.get("COLUMN_NAME"))
                    .dataType((String) col.get("DATA_TYPE"))
                    .isNullable("YES".equals(col.get("IS_NULLABLE")))
                    .columnDefault((String) col.get("COLUMN_DEFAULT"))
                    .columnKey((String) col.get("COLUMN_KEY"))
                    .extra((String) col.get("EXTRA"))
                    .columnComment((String) col.get("COLUMN_COMMENT"))
                    .characterMaximumLength(col.get("CHARACTER_MAXIMUM_LENGTH") != null ? 
                            ((Number) col.get("CHARACTER_MAXIMUM_LENGTH")).longValue() : null)
                    .numericPrecision(col.get("NUMERIC_PRECISION") != null ? 
                            ((Number) col.get("NUMERIC_PRECISION")).longValue() : null)
                    .numericScale(col.get("NUMERIC_SCALE") != null ? 
                            ((Number) col.get("NUMERIC_SCALE")).longValue() : null)
                    .build()
        ).collect(Collectors.toList());
    }
    
    private List<DatabaseStructureDto.IndexDto> getIndexes(String databaseName) {
        String sql = """
            SELECT 
                TABLE_NAME,
                INDEX_NAME,
                COLUMN_NAME,
                NON_UNIQUE,
                INDEX_TYPE,
                SEQ_IN_INDEX
            FROM INFORMATION_SCHEMA.STATISTICS 
            WHERE TABLE_SCHEMA = ?
            ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX
            """;
            
        List<Map<String, Object>> indexes = jdbcTemplate.queryForList(sql, databaseName);
        
        return indexes.stream().map(idx -> 
            DatabaseStructureDto.IndexDto.builder()
                    .tableName((String) idx.get("TABLE_NAME"))
                    .indexName((String) idx.get("INDEX_NAME"))
                    .columnName((String) idx.get("COLUMN_NAME"))
                    .nonUnique(((Number) idx.get("NON_UNIQUE")).intValue() == 1)
                    .indexType((String) idx.get("INDEX_TYPE"))
                    .seqInIndex(((Number) idx.get("SEQ_IN_INDEX")).longValue())
                    .build()
        ).collect(Collectors.toList());
    }
    
    private List<DatabaseStructureDto.ForeignKeyDto> getForeignKeys(String databaseName) {
        String sql = """
            SELECT 
                TABLE_NAME,
                COLUMN_NAME,
                CONSTRAINT_NAME,
                REFERENCED_TABLE_NAME,
                REFERENCED_COLUMN_NAME
            FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
            WHERE TABLE_SCHEMA = ? AND REFERENCED_TABLE_NAME IS NOT NULL
            ORDER BY TABLE_NAME, CONSTRAINT_NAME
            """;
            
        List<Map<String, Object>> foreignKeys = jdbcTemplate.queryForList(sql, databaseName);
        
        return foreignKeys.stream().map(fk -> 
            DatabaseStructureDto.ForeignKeyDto.builder()
                    .tableName((String) fk.get("TABLE_NAME"))
                    .columnName((String) fk.get("COLUMN_NAME"))
                    .constraintName((String) fk.get("CONSTRAINT_NAME"))
                    .referencedTableName((String) fk.get("REFERENCED_TABLE_NAME"))
                    .referencedColumnName((String) fk.get("REFERENCED_COLUMN_NAME"))
                    .build()
        ).collect(Collectors.toList());
    }
    
    private Map<String, Long> getTableCounts(List<DatabaseStructureDto.TableStructureDto> tables) {
        Map<String, Long> counts = new HashMap<>();
        
        for (DatabaseStructureDto.TableStructureDto table : tables) {
            try {
                // Get actual count (more accurate than TABLE_ROWS from INFORMATION_SCHEMA)
                Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM `" + table.getTableName() + "`", 
                    Long.class
                );
                counts.put(table.getTableName(), count);
            } catch (Exception e) {
                log.warn("Could not get count for table {}: {}", table.getTableName(), e.getMessage());
                counts.put(table.getTableName(), table.getRowCount());
            }
        }
        
        return counts;
    }
    
    private Map<String, List<Map<String, Object>>> getAllTableData(List<DatabaseStructureDto.TableStructureDto> tables) {
        Map<String, List<Map<String, Object>>> tableData = new HashMap<>();
        
        for (DatabaseStructureDto.TableStructureDto table : tables) {
            try {
                List<Map<String, Object>> data = getTableData(table.getTableName());
                tableData.put(table.getTableName(), data);
            } catch (Exception e) {
                log.warn("Could not export data for table {}: {}", table.getTableName(), e.getMessage());
                tableData.put(table.getTableName(), Collections.emptyList());
            }
        }
        
        return tableData;
    }
    
    private List<Map<String, Object>> getTableData(String tableName) {
        try {
            // Limit to 1000 rows to prevent memory issues
            String sql = "SELECT * FROM `" + tableName + "` LIMIT 1000";
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            log.warn("Could not query table {}: {}", tableName, e.getMessage());
            return Collections.emptyList();
        }
    }
}
