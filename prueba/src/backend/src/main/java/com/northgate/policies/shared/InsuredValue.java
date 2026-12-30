package com.northgate.policies.shared;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/** The allowed insured value, shared by quotes and endorsements. */
@Target({FIELD, RECORD_COMPONENT})
@Retention(RUNTIME)
@Constraint(validatedBy = {})
@NotNull(message = "is required")
@DecimalMin(value = "10000", message = "must be between 10000 and 2000000")
@DecimalMax(value = "2000000", message = "must be between 10000 and 2000000")
@Digits(integer = 7, fraction = 2, message = "must have at most 2 decimals")
public @interface InsuredValue {

    String message() default "is not a valid insured value";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
