package com.proiect.camin_backend.validation;

import com.proiect.camin_backend.dto.UserUpdateRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StudyLevelYearValidator implements ConstraintValidator<ValidStudyLevelYear, UserUpdateRequest> {

    @Override
    public void initialize(ValidStudyLevelYear constraintAnnotation) {
    }

    @Override
    public boolean isValid(UserUpdateRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getStudyLevel() == null || request.getYear() == null) {
            return true; // Let other validators handle null checks
        }

        String level = request.getStudyLevel().toUpperCase();
        Integer year = request.getYear();

        boolean valid = switch (level) {
            case "L" -> year >= 1 && year <= 4; // Licența: 1-4
            case "M" -> year >= 1 && year <= 2; // Master: 1-2  
            case "D" -> year >= 1 && year <= 4; // Doctorat: 1-4
            default -> false;
        };

        if (!valid) {
            context.disableDefaultConstraintViolation();
            String message = switch (level) {
                case "L" -> "Licența supports years 1-4 only";
                case "M" -> "Master supports years 1-2 only";
                case "D" -> "Doctorat supports years 1-4 only";
                default -> "Invalid study level. Use L (Licența), M (Master), or D (Doctorat)";
            };
            context.buildConstraintViolationWithTemplate(message)
                   .addConstraintViolation();
        }

        return valid;
    }
}
