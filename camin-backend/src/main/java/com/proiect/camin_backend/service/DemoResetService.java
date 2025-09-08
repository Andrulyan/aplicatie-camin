package com.proiect.camin_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 🎬 Demo Reset Service
 * 
 * Provides controlled database reset operations for live demos and presentations.
 * Allows admins to quickly reset specific system components without affecting
 * core configuration data (users, dorms, rooms, preferences).
 * 
 * Reset Types:
 * - QUICK: Room assignments + housing request status
 * - FULL: + Contracts + payments 
 * - AI_ONLY: Assignment batches + proposals
 * - ROOMS_ONLY: Room bed occupancy
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DemoResetService {

    private final JdbcTemplate jdbcTemplate;

    public enum ResetType {
        QUICK("Quick Reset - Assignments & Status"),
        FULL("Full Reset - Everything Except Users/Config"), 
        AI_ONLY("AI Reset - Batches & Proposals Only"),
        ROOMS_ONLY("Room Reset - Bed Occupancy Only");

        private final String description;

        ResetType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 🎯 Execute specific reset type
     */
    @Transactional
    public Map<String, Object> executeReset(ResetType resetType) {
        Map<String, Object> result = new HashMap<>();
        result.put("resetType", resetType.name());
        result.put("description", resetType.getDescription());
        result.put("timestamp", System.currentTimeMillis());
        
        try {
            switch (resetType) {
                case QUICK -> result = executeQuickReset();
                case FULL -> result = executeFullReset();
                case AI_ONLY -> result = executeAIReset();
                case ROOMS_ONLY -> result = executeRoomsReset();
            }
            
            result.put("success", true);
            log.info("✅ Demo reset completed successfully: {}", resetType);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            log.error("❌ Demo reset failed: {}", resetType, e);
            throw new RuntimeException("Reset operation failed: " + e.getMessage(), e);
        }
        
        return result;
    }

    /**
     * 🔄 Quick Reset - Room assignments + housing request status
     * Perfect for testing roommate recommendations and assignments
     */
    @Transactional
    public Map<String, Object> executeQuickReset() {
        Map<String, Object> result = new HashMap<>();
        result.put("resetType", "QUICK");
        
        // Count before cleanup
        int assignmentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM room_assignments", Integer.class);
        int assignedRequestCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM housing_requests WHERE status IN ('ASSIGNED', 'PROPOSED')", Integer.class);
        
        // Execute cleanup
        jdbcTemplate.update("DELETE FROM room_assignments");
        jdbcTemplate.update("UPDATE housing_requests SET status = 'SUBMITTED' WHERE status IN ('ASSIGNED', 'PROPOSED')");
        jdbcTemplate.update("UPDATE rooms SET beds_occupied = 0");
        
        result.put("roomAssignmentsDeleted", assignmentCount);
        result.put("housingRequestsReset", assignedRequestCount);
        result.put("roomsReset", "All beds_occupied set to 0");
        
        log.info("🔄 Quick reset completed - {} assignments, {} requests reset", 
                assignmentCount, assignedRequestCount);
        
        return result;
    }

    /**
     * 💥 Full Reset - Everything except core config
     * Complete reset for fresh demo start
     */
    @Transactional
    public Map<String, Object> executeFullReset() {
        Map<String, Object> result = new HashMap<>();
        result.put("resetType", "FULL");
        
        // Count before cleanup
        int contractCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM contracts", Integer.class);
        int paymentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM payments", Integer.class);
        int assignmentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM room_assignments", Integer.class);
        int proposalCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM proposals", Integer.class);
        int batchCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM assignment_batches", Integer.class);
        
        // Execute full cleanup (order matters due to foreign keys)
        jdbcTemplate.update("DELETE FROM payments");  // First - references contracts
        jdbcTemplate.update("DELETE FROM contracts"); // Second - references room_assignments
        jdbcTemplate.update("DELETE FROM room_assignments"); // Third
        jdbcTemplate.update("DELETE FROM proposals"); // Fourth - references batches
        jdbcTemplate.update("DELETE FROM assignment_batches"); // Fifth
        
        jdbcTemplate.update("UPDATE housing_requests SET status = 'SUBMITTED' WHERE status IN ('ASSIGNED', 'PROPOSED')");
        jdbcTemplate.update("UPDATE rooms SET beds_occupied = 0");
        
        result.put("contractsDeleted", contractCount);
        result.put("paymentsDeleted", paymentCount);
        result.put("roomAssignmentsDeleted", assignmentCount);
        result.put("proposalsDeleted", proposalCount);
        result.put("batchesDeleted", batchCount);
        
        log.info("💥 Full reset completed - {} contracts, {} payments, {} assignments deleted", 
                contractCount, paymentCount, assignmentCount);
        
        return result;
    }

    /**
     * 🤖 AI Reset - Only batch assignments and proposals
     * Reset AI batch system while keeping manual assignments
     */
    @Transactional
    public Map<String, Object> executeAIReset() {
        Map<String, Object> result = new HashMap<>();
        result.put("resetType", "AI_ONLY");
        
        int proposalCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM proposals", Integer.class);
        int batchCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM assignment_batches", Integer.class);
        
        jdbcTemplate.update("DELETE FROM proposals");
        jdbcTemplate.update("DELETE FROM assignment_batches");
        
        result.put("proposalsDeleted", proposalCount);
        result.put("batchesDeleted", batchCount);
        
        log.info("🤖 AI reset completed - {} proposals, {} batches deleted", proposalCount, batchCount);
        
        return result;
    }

    /**
     * 🏠 Room Reset - Only bed occupancy
     * Reset room occupancy counters
     */
    @Transactional  
    public Map<String, Object> executeRoomsReset() {
        Map<String, Object> result = new HashMap<>();
        result.put("resetType", "ROOMS_ONLY");
        
        int roomCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM rooms WHERE beds_occupied > 0", Integer.class);
        
        jdbcTemplate.update("UPDATE rooms SET beds_occupied = 0");
        
        result.put("roomsReset", roomCount);
        
        log.info("🏠 Room reset completed - {} rooms reset", roomCount);
        
        return result;
    }

    /**
     * 📊 Get system statistics before reset
     */
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("activeRoomAssignments", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM room_assignments WHERE to_date IS NULL", Integer.class));
        stats.put("activeContracts", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM contracts WHERE status = 'ACTIVE'", Integer.class));
        stats.put("pendingPayments", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM payments WHERE status = 'PENDING'", Integer.class));
        stats.put("assignedHousingRequests", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM housing_requests WHERE status = 'ASSIGNED'", Integer.class));
        stats.put("occupiedBeds", jdbcTemplate.queryForObject(
            "SELECT SUM(beds_occupied) FROM rooms", Integer.class));
        stats.put("activeBatches", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM assignment_batches WHERE status != 'COMMITTED'", Integer.class));
        stats.put("activeProposals", jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM proposals WHERE status = 'ACCEPTED'", Integer.class));
        
        return stats;
    }

    /**
     * ⚠️ Validate if reset is safe to execute
     */
    public Map<String, Object> validateResetSafety(ResetType resetType) {
        Map<String, Object> validation = new HashMap<>();
        validation.put("resetType", resetType.name());
        validation.put("safe", true);
        validation.put("warnings", new java.util.ArrayList<String>());
        
        @SuppressWarnings("unchecked")
        java.util.List<String> warnings = (java.util.List<String>) validation.get("warnings");
        
        // Check for potential data loss
        if (resetType == ResetType.FULL) {
            int activeContracts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM contracts WHERE status = 'ACTIVE'", Integer.class);
            if (activeContracts > 0) {
                warnings.add(String.format("⚠️ %d active contracts will be deleted", activeContracts));
            }
            
            int paidPayments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM payments WHERE status = 'PAID'", Integer.class);
            if (paidPayments > 0) {
                warnings.add(String.format("⚠️ %d paid payments will be deleted", paidPayments));
            }
        }
        
        if (resetType == ResetType.QUICK || resetType == ResetType.FULL) {
            int activeAssignments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM room_assignments WHERE to_date IS NULL", Integer.class);
            if (activeAssignments > 0) {
                warnings.add(String.format("⚠️ %d active room assignments will be deleted", activeAssignments));
            }
        }
        
        return validation;
    }
}
