package com.quickdrop.quickdrop.catalog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** An Indian pincode: 6 digits, not starting with 0. */
@NotNull
@Pattern(regexp = "[1-9][0-9]{5}")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPincode {

	String message() default "Pincode must be 6 digits";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
