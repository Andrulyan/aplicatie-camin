package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.service.AdminImportService;
import com.proiect.camin_backend.service.AdminImportRoomsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/admin/import")
@RequiredArgsConstructor
@Tag(name = "admin-import-controller", description = "Admin import operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminImportController {

    private final AdminImportService userImportService;
    private final AdminImportRoomsService roomImportService;

    @PostMapping(value = "/users", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import users from CSV file")
    public ImportSummary importUsers(@RequestPart("file") MultipartFile file) throws IOException {
        return userImportService.importCsv(file.getInputStream());
    }
    
    @PostMapping(value = "/rooms", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import rooms from CSV file")
    public ImportSummary importRooms(@RequestPart("file") MultipartFile file) throws IOException {
        return roomImportService.importRoomsFromCsv(file.getInputStream());
    }
}
