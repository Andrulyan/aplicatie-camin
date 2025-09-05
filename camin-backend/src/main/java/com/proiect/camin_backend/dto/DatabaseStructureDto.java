package com.proiect.camin_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatabaseStructureDto {
    
    private String databaseName;
    private LocalDateTime exportTimestamp;
    private List<TableStructureDto> tables;
    private List<IndexDto> indexes;
    private List<ForeignKeyDto> foreignKeys;
    private Map<String, Long> tableCounts;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableStructureDto {
        private String tableName;
        private String tableComment;
        private Long rowCount;
        private List<ColumnDto> columns;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnDto {
        private String columnName;
        private String dataType;
        private Boolean isNullable;
        private String columnDefault;
        private String columnKey;
        private String extra;
        private String columnComment;
        private Long characterMaximumLength;
        private Long numericPrecision;
        private Long numericScale;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndexDto {
        private String tableName;
        private String indexName;
        private String columnName;
        private Boolean nonUnique;
        private String indexType;
        private Long seqInIndex;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForeignKeyDto {
        private String tableName;
        private String columnName;
        private String constraintName;
        private String referencedTableName;
        private String referencedColumnName;
    }
}
