package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService service;

    @GetMapping
    public Page<UserListItemDto> list(@RequestParam(defaultValue="0") int page,
                                      @RequestParam(defaultValue="20") int size,
                                      @RequestParam(required=false) String search) {
        return service.list(search, page, size);
    }
    
    @GetMapping("/students")
    public Page<UserListItemDto> listStudents(@RequestParam(defaultValue="0") int page,
                                             @RequestParam(defaultValue="20") int size,
                                             @RequestParam(required=false) String search) {
        return service.listStudents(search, page, size);
    }

    @PostMapping
    public UserListItemDto createUser(@Valid @RequestBody UserUpdateRequest request) {
        return service.createUser(request);
    }

    @PutMapping("/{id}")
    public UserListItemDto updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return service.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
    }

    @PostMapping("/{id}/reset-password")
    public ResetPasswordResponse reset(@PathVariable Long id) {
        return service.resetPassword(id);
    }

    // deja aveai PATCH /{id}/role; il pastram:
    @PatchMapping("/{id}/role")
    public void role(@PathVariable Long id, @RequestBody RoleUpdateRequest req) {
        service.updateRole(id, req.getRole());
    }

    // alias-uri prietenoase:
    @PostMapping("/{id}/promote")
    public void promote(@PathVariable Long id) {
        service.updateRole(id, "ADMIN");
    }

    @PostMapping("/{id}/demote")
    public void demote(@PathVariable Long id) {
        service.updateRole(id, "STUDENT");
    }

    // EXPORT CSV
    @GetMapping(value="/export.csv", produces="text/csv")
    public void exportCsv(HttpServletResponse response,
                          @RequestParam(required=false) String search,
                          @RequestParam(required=false) String role,
                          @RequestParam(required=false) String studyLevel,
                          @RequestParam(required=false) String fundingType) throws IOException {

        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"users-export-"+ts+".csv\"");

        // BOM pt. Excel (opțional, util)
        response.getOutputStream().write(new byte[]{(byte)0xEF,(byte)0xBB,(byte)0xBF});

        service.exportCsv(response.getOutputStream(), search, role, studyLevel, fundingType);
    }
    
    // BULK GENDER FIX based on Romanian names
    @PostMapping("/fix-gender")
    public Map<String, Object> fixGenders(@RequestParam(defaultValue = "false") boolean dryRun,
                                         @RequestParam(defaultValue = "100") int limit) {
        return service.fixUserGenders(dryRun, limit);
    }
}
