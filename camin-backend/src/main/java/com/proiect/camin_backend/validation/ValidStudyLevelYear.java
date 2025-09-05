package com.proiect.camin_backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StudyLevelYearValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidStudyLevelYear {
    String message() default "Invalid study level and year combination. L=1-4, M=1-2, D=1-4";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
