package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.AdminDashboardDto;
import com.proiect.camin_backend.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "admin-dashboard-controller", description = "Admin dashboard operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(
        summary = "Get admin dashboard KPIs and statistics",
        description = "Returns comprehensive dashboard with KPIs (students, rooms, requests, tickets, payments, events, AI batches) and latest items. Response is cached for 45 seconds to optimize performance."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - valid JWT token required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    public ResponseEntity<AdminDashboardDto> getDashboard() {
        log.info("Admin dashboard requested");
        AdminDashboardDto dashboard = dashboardService.getDashboard();
        log.debug("Dashboard computed with {} students, {} rooms, {} pending requests", 
                dashboard.getStudents().getTotal(),
                dashboard.getRooms().getTotal(),
                dashboard.getRequests().getSubmitted());
        return ResponseEntity.ok(dashboard);
    }
}
