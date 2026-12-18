package com.techbelievers.indiautils.spring.validation;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * The annotated {@code CharSequence} must be a valid PIN code (6 digits, not starting with 0).
 *
 * <p>{@code null} is valid; add {@code @NotNull} or {@code @NotBlank} if the value is required. The
 * failure reason (for example {@code INVALID_CHECKSUM}) is available in messages as {@code
 * {reason}}.
 */
@Documented
@Constraint(validatedBy = IndiaConstraintValidators.ValidPincodeValidator.class)
@Target({FIELD, METHOD, PARAMETER, ANNOTATION_TYPE, TYPE_USE})
@Retention(RUNTIME)
public @interface ValidPincode {
  /** The error message template. */
  String message() default "{com.techbelievers.indiautils.ValidPincode.message}";

  /** Validation groups. */
  Class<?>[] groups() default {};

  /** Payload for clients. */
  Class<? extends Payload>[] payload() default {};
}
