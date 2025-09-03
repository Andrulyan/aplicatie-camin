package com.proiect.camin_backend.service;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuditLoggingService {

    public void logUserAction(String userId, String action, String resource, String details) {
        log.info("AUDIT: userId={}, action={}, resource={}, details={}, requestId={}", 
                userId, action, resource, details, MDC.get("requestId"));
    }

    public void logAuthenticationEvent(String email, String event, boolean success, String details) {
        log.info("AUTH: email={}, event={}, success={}, details={}, requestId={}", 
                email, event, success, details, MDC.get("requestId"));
    }

    public void logAdminAction(String adminId, String action, String targetResource, String details) {
        log.info("ADMIN_AUDIT: adminId={}, action={}, targetResource={}, details={}, requestId={}", 
                adminId, action, targetResource, details, MDC.get("requestId"));
    }

    public void logDataAccess(String userId, String operation, String table, String recordId) {
        log.debug("DATA_ACCESS: userId={}, operation={}, table={}, recordId={}, requestId={}", 
                userId, operation, table, recordId, MDC.get("requestId"));
    }

    public void logSystemEvent(String component, String event, String details) {
        log.info("SYSTEM: component={}, event={}, details={}, requestId={}", 
                component, event, details, MDC.get("requestId"));
    }

    public void logPerformanceMetric(String operation, long durationMs, String details) {
        log.info("PERFORMANCE: operation={}, durationMs={}, details={}, requestId={}", 
                operation, durationMs, details, MDC.get("requestId"));
    }
}
