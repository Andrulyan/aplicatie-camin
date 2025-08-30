package com.proiect.camin.util;

import androidx.annotation.Nullable;
import java.util.List;

/**
 * Utility class for checking gender policy compliance in dorm rooms
 * @verificare gender policy
 */
public final class GenderPolicy {
    
    public static class Policy {
        public boolean mixed;
        @Nullable public List<String> allowed; // "male","female"
        
        public Policy(boolean mixed, @Nullable List<String> allowed) { 
            this.mixed = mixed; 
            this.allowed = allowed; 
        }
    }
    
    public static class Check { 
        public final boolean ok; 
        @Nullable public final String reason;
        
        public Check(boolean ok, @Nullable String reason) { 
            this.ok = ok; 
            this.reason = reason; 
        } 
    }
    
    /**
     * @verificare gender policy
     * Checks if a student can be assigned to a room based on gender policy
     * @param policy The room's gender policy
     * @param studentGender The student's gender ("male" or "female")
     * @return Check result with boolean success and optional reason
     */
    public static Check verificareGenderPolicy(Policy policy, String studentGender) {
        if (policy.mixed) return new Check(true, null);
        if (policy.allowed != null && policy.allowed.contains(studentGender)) {
            return new Check(true, null);
        }
        return new Check(false, "Camera nu permite acest gen");
    }
}
