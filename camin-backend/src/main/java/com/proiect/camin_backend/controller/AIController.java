package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.model.AssignmentBatchStatus;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.service.AIAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Assignment", description = "Endpoint-uri pentru sistemul AI de repartizare")
@SecurityRequirement(name = "bearerAuth")
public class AIController {
    
    private final AIAssignmentService aiAssignmentService;
    
    @Operation(summary = "Creează un batch de repartizare", 
               description = "Pornește procesul AI pentru generarea propunerilor de repartizare pe un cămin și gen")
    @PostMapping("/batches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BatchDto> createBatch(@Valid @RequestBody BatchCreateRequest request) {
        log.info("Creating AI assignment batch for dorm {} gender {}", request.getDormId(), request.getGender());
        BatchDto batch = aiAssignmentService.createBatch(request);
        return new ResponseEntity<>(batch, HttpStatus.CREATED);
    }
    
    @Operation(summary = "Obține detaliile unui batch", 
               description = "Returnează informații despre un batch de repartizare")
    @GetMapping("/batches/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BatchDto> getBatch(@PathVariable Long id) {
        BatchDto batch = aiAssignmentService.getBatch(id);
        return ResponseEntity.ok(batch);
    }
    
    @Operation(summary = "Listează batch-urile", 
               description = "Returnează o listă paginată de batch-uri cu filtrare opțională")
    @GetMapping("/batches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<BatchDto>> getBatches(
            @RequestParam(required = false) Long dormId,
            @RequestParam(required = false) Gender gender,
            @RequestParam(required = false) AssignmentBatchStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<BatchDto> batches = aiAssignmentService.getBatches(dormId, gender, status, pageable);
        return ResponseEntity.ok(batches);
    }
    
    @Operation(summary = "Obține propunerile unui batch", 
               description = "Returnează propunerile de repartizare generate pentru un batch, ordonate după scor")
    @GetMapping("/batches/{id}/proposals")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ProposalDto>> getBatchProposals(
            @PathVariable Long id,
            @PageableDefault(size = 50) Pageable pageable) {
        
        Page<ProposalDto> proposals = aiAssignmentService.getBatchProposals(id, pageable);
        return ResponseEntity.ok(proposals);
    }
    
    @Operation(summary = "Decide asupra unei propuneri", 
               description = "Acceptă sau respinge o propunere de repartizare")
    @PostMapping("/proposals/{id}/decide")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> decideProposal(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequest request) {
        
        log.info("Making decision {} for proposal {}", request.getDecision(), id);
        aiAssignmentService.decideProposal(id, request);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "Comite propunerile acceptate", 
               description = "Transformă propunerile acceptate în repartizări efective cu contracte și plăți")
    @PostMapping("/batches/{id}/commit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> commitBatch(@PathVariable Long id) {
        log.info("Committing batch {}", id);
        aiAssignmentService.commitBatch(id);
        return ResponseEntity.ok().build();
    }
}
