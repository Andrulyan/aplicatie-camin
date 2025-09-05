package com.proiect.camin_backend.validation;

import com.proiect.camin_backend.dto.EventCreateRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

public class EventDatesValidator implements ConstraintValidator<ValidEventDates, EventCreateRequest> {
    
    @Override
    public void initialize(ValidEventDates constraintAnnotation) {
        // No initialization needed
    }
    
    @Override
    public boolean isValid(EventCreateRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true; // Let @NotNull handle null validation
        }
        
        LocalDateTime startAt = request.getStartAt();
        LocalDateTime endAt = request.getEndAt();
        
        if (startAt == null || endAt == null) {
            return true; // Let @NotNull handle null validation
        }
        
        context.disableDefaultConstraintViolation();
        
        // Validate start date is in the future
        if (startAt.isBefore(LocalDateTime.now())) {
            context.buildConstraintViolationWithTemplate("Data de start trebuie să fie în viitor")
                   .addPropertyNode("startAt")
                   .addConstraintViolation();
            return false;
        }
        
        // Validate end date is after start date
        if (endAt.isBefore(startAt) || endAt.isEqual(startAt)) {
            context.buildConstraintViolationWithTemplate("Data de sfârșit trebuie să fie după data de start")
                   .addPropertyNode("endAt")  
                   .addConstraintViolation();
            return false;
        }
        
        return true;
    }
}
