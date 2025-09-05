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
public class DatabaseExportDto {
    
    private String databaseName;
    private LocalDateTime exportTimestamp;
    private DatabaseStructureDto structure;
    private Map<String, List<Map<String, Object>>> tableData;
    private Map<String, String> exportOptions;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableExportDto {
        private String tableName;
        private Long totalRows;
        private List<Map<String, Object>> rows;
        private DatabaseStructureDto.TableStructureDto structure;
    }
}
