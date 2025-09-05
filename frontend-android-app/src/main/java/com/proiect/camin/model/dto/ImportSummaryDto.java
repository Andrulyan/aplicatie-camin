package com.proiect.camin.model.dto;

import java.util.List;

public class ImportSummaryDto {
    private int created;
    private int updated;
    private int skipped;
    private List<String> errors;
    
    public ImportSummaryDto() {}
    
    public ImportSummaryDto(int created, int updated, int skipped, List<String> errors) {
        this.created = created;
        this.updated = updated;
        this.skipped = skipped;
        this.errors = errors;
    }
    
    public int getCreated() { return created; }
    public void setCreated(int created) { this.created = created; }
    
    public int getUpdated() { return updated; }
    public void setUpdated(int updated) { this.updated = updated; }
    
    public int getSkipped() { return skipped; }
    public void setSkipped(int skipped) { this.skipped = skipped; }
    
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}