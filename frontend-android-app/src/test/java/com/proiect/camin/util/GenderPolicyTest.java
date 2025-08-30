package com.proiect.camin.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class GenderPolicyTest {
    
    @Test
    public void testMixedPolicy() {
        GenderPolicy.Policy policy = new GenderPolicy.Policy(true, null);
        
        GenderPolicy.Check result1 = GenderPolicy.verificareGenderPolicy(policy, "male");
        assertTrue("Mixed policy should allow male students", result1.ok);
        assertNull("Mixed policy should not have reason", result1.reason);
        
        GenderPolicy.Check result2 = GenderPolicy.verificareGenderPolicy(policy, "female");
        assertTrue("Mixed policy should allow female students", result2.ok);
        assertNull("Mixed policy should not have reason", result2.reason);
    }
    
    @Test
    public void testAllowedPolicy() {
        GenderPolicy.Policy policy = new GenderPolicy.Policy(false, Arrays.asList("male"));
        
        GenderPolicy.Check result1 = GenderPolicy.verificareGenderPolicy(policy, "male");
        assertTrue("Allowed policy should allow male students", result1.ok);
        assertNull("Allowed policy should not have reason", result1.reason);
        
        GenderPolicy.Check result2 = GenderPolicy.verificareGenderPolicy(policy, "female");
        assertFalse("Allowed policy should deny female students", result2.ok);
        assertEquals("Camera nu permite acest gen", result2.reason);
    }
    
    @Test
    public void testDeniedPolicy() {
        GenderPolicy.Policy policy = new GenderPolicy.Policy(false, Collections.emptyList());
        
        GenderPolicy.Check result1 = GenderPolicy.verificareGenderPolicy(policy, "male");
        assertFalse("Empty allowed list should deny male students", result1.ok);
        assertEquals("Camera nu permite acest gen", result1.reason);
        
        GenderPolicy.Check result2 = GenderPolicy.verificareGenderPolicy(policy, "female");
        assertFalse("Empty allowed list should deny female students", result2.ok);
        assertEquals("Camera nu permite acest gen", result2.reason);
    }
    
    @Test
    public void testNullAllowedPolicy() {
        GenderPolicy.Policy policy = new GenderPolicy.Policy(false, null);
        
        GenderPolicy.Check result1 = GenderPolicy.verificareGenderPolicy(policy, "male");
        assertFalse("Null allowed list should deny male students", result1.ok);
        assertEquals("Camera nu permite acest gen", result1.reason);
        
        GenderPolicy.Check result2 = GenderPolicy.verificareGenderPolicy(policy, "female");
        assertFalse("Null allowed list should deny female students", result2.ok);
        assertEquals("Camera nu permite acest gen", result2.reason);
    }
}
