package com.devpilot.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RepositoryUrlValidator.class)
public @interface RepositoryUrl {
    String message() default "must be an https URL without embedded credentials";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
