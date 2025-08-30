package com.proiect.camin_backend.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ImportSummary {
    private int created;
    private int updated;
    private int skipped;
    private List<String> errors;
    
    // Extended fields for rooms import
    private int createdRooms;
    private int updatedRooms;
    private int createdDorms;
}
