package com.techbelievers.indiautils;

import java.util.Objects;
import java.util.Optional;

/**
 * The result of a validator: {@code valid}, and for invalid input the {@link ValidationReason}.
 *
 * @param valid whether the input is valid
 * @param reason why it is invalid; {@code null} when {@code valid} is true
 */
public record ValidationResult(boolean valid, ValidationReason reason) {

  private static final ValidationResult OK = new ValidationResult(true, null);

  /** Checks that {@code reason} is set exactly when the result is invalid. */
  public ValidationResult {
    if (valid != (reason == null)) {
      throw new IllegalArgumentException("reason must be null exactly when valid is true");
    }
  }

  /** The shared valid result. */
  public static ValidationResult ok() {
    return OK;
  }

  /** An invalid result with the given reason. */
  public static ValidationResult invalid(ValidationReason reason) {
    return new ValidationResult(false, Objects.requireNonNull(reason, "reason"));
  }

  /** The reason as an {@link Optional}. */
  public Optional<ValidationReason> reasonOptional() {
    return Optional.ofNullable(reason);
  }
}
