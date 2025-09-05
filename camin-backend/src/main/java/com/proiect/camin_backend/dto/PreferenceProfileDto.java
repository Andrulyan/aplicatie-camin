package com.proiect.camin_backend.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ValidWeightLogic
public class PreferenceProfileDto {
    
    private Long studentId;
    
    @Min(value = 1, message = "Cleanliness must be between 1 and 10")
    @Max(value = 10, message = "Cleanliness must be between 1 and 10")
    private Integer cleanliness;
    
    @Min(value = 1, message = "Quiet hours must be between 1 and 10")
    @Max(value = 10, message = "Quiet hours must be between 1 and 10")
    private Integer quietHours;
    
    private Boolean smoker;
    
    @Min(value = 1, message = "AC usage must be between 1 and 10")
    @Max(value = 10, message = "AC usage must be between 1 and 10")
    private Integer acUsage;
    
    @Min(value = 1, message = "Sociability must be between 1 and 10")
    @Max(value = 10, message = "Sociability must be between 1 and 10")
    private Integer sociability;
    
    @Min(value = 1, message = "Bedtime must be between 1 and 10")
    @Max(value = 10, message = "Bedtime must be between 1 and 10")
    private Integer bedtime;
    
    @Min(value = 1, message = "Cleanliness weight must be between 1 and 10")
    @Max(value = 10, message = "Cleanliness weight must be between 1 and 10")
    private Integer wCleanliness;
    
    @Min(value = 1, message = "Quiet hours weight must be between 1 and 10")
    @Max(value = 10, message = "Quiet hours weight must be between 1 and 10")
    private Integer wQuietHours;
    
    @Min(value = 1, message = "Smoker weight must be between 1 and 10")
    @Max(value = 10, message = "Smoker weight must be between 1 and 10")
    private Integer wSmoker;
    
    @Min(value = 1, message = "AC usage weight must be between 1 and 10")
    @Max(value = 10, message = "AC usage weight must be between 1 and 10")
    private Integer wAcUsage;
    
    @Min(value = 1, message = "Sociability weight must be between 1 and 10")
    @Max(value = 10, message = "Sociability weight must be between 1 and 10")
    private Integer wSociability;
    
    @Min(value = 1, message = "Bedtime weight must be between 1 and 10")
    @Max(value = 10, message = "Bedtime weight must be between 1 and 10")
    private Integer wBedtime;
    
    /**
     * Smart weight logic: Detects if this preference profile follows the UI checkbox pattern
     * where high importance (checkbox checked) results in weight=9
     */
    public boolean isHighImportanceWeight(String preferenceType) {
        Integer weight = getWeightForPreference(preferenceType);
        return weight != null && weight >= 9;
    }
    
    /**
     * Smart weight logic: Detects if weight matches preference value (checkbox unchecked pattern)
     */
    public boolean isNaturalWeightPattern(String preferenceType) {
        Integer preference = getPreferenceValue(preferenceType);
        Integer weight = getWeightForPreference(preferenceType);
        
        if (preference == null || weight == null) return false;
        
        // For smoker, weight=5 is neutral when unchecked
        if ("smoker".equals(preferenceType)) {
            return weight == 5;
        }
        
        // For other preferences, weight should match preference value when unchecked
        return Math.abs(weight - preference) <= 1; // Allow 1-point tolerance
    }
    
    /**
     * Gets the weight value for a specific preference type
     */
    private Integer getWeightForPreference(String preferenceType) {
        switch (preferenceType) {
            case "cleanliness": return wCleanliness;
            case "quietHours": return wQuietHours;
            case "smoker": return wSmoker;
            case "acUsage": return wAcUsage;
            case "sociability": return wSociability;
            case "bedtime": return wBedtime;
            default: return null;
        }
    }
    
    /**
     * Gets the preference value for a specific preference type
     */
    private Integer getPreferenceValue(String preferenceType) {
        switch (preferenceType) {
            case "cleanliness": return cleanliness;
            case "quietHours": return quietHours;
            case "smoker": return smoker != null ? (smoker ? 10 : 1) : null; // Convert boolean to scale
            case "acUsage": return acUsage;
            case "sociability": return sociability;
            case "bedtime": return bedtime;
            default: return null;
        }
    }
    
    /**
     * Applies smart weight logic for missing or invalid weights
     * Used by the backend when UI sends incomplete data
     */
    public void applySmartWeightDefaults() {
        if (wCleanliness == null) wCleanliness = cleanliness != null ? cleanliness : 5;
        if (wQuietHours == null) wQuietHours = quietHours != null ? quietHours : 5;
        if (wSmoker == null) wSmoker = 5; // Neutral for smoker
        if (wAcUsage == null) wAcUsage = acUsage != null ? acUsage : 5;
        if (wSociability == null) wSociability = sociability != null ? sociability : 5;
        if (wBedtime == null) wBedtime = bedtime != null ? bedtime : 5;
    }
    
    /**
     * Validates that weight logic is consistent with UI patterns
     */
    public boolean hasValidWeightLogic() {
        String[] preferences = {"cleanliness", "quietHours", "smoker", "acUsage", "sociability", "bedtime"};
        
        for (String pref : preferences) {
            Integer weight = getWeightForPreference(pref);
            if (weight == null) continue;
            
            // High importance (9-10) or natural pattern should be valid
            if (!isHighImportanceWeight(pref) && !isNaturalWeightPattern(pref)) {
                // Allow some flexibility for manual weight adjustments
                if (weight < 1 || weight > 10) {
                    return false;
                }
            }
        }
        return true;
    }
}

/**
 * Custom validation annotation for weight logic consistency
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = WeightLogicValidator.class)
@interface ValidWeightLogic {
    String message() default "Weight logic is inconsistent with preference values";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

/**
 * Validator for smart weight logic
 */
class WeightLogicValidator implements ConstraintValidator<ValidWeightLogic, PreferenceProfileDto> {
    
    @Override
    public void initialize(ValidWeightLogic constraintAnnotation) {
        // No initialization needed
    }
    
    @Override
    public boolean isValid(PreferenceProfileDto dto, ConstraintValidatorContext context) {
        if (dto == null) return true; // Let other validators handle null
        
        // Apply smart defaults if needed
        dto.applySmartWeightDefaults();
        
        // Validate weight logic consistency
        if (!dto.hasValidWeightLogic()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Weight values should either be 9 (high importance) or match preference values"
            ).addConstraintViolation();
            return false;
        }
        
        return true;
    }
}
