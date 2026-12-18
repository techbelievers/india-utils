package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.regex.Pattern;

/** Indian PIN code validation: 6 digits, the first being 1-9. */
public final class Pincode {
  private static final Pattern DIGITS = Pattern.compile("^[0-9]+$");

  private Pincode() {}

  /** Validates a PIN code. Input is trimmed. */
  public static ValidationResult validate(String input) {
    String value = Inputs.clean(input);
    if (value.isEmpty()) return ValidationResult.invalid(EMPTY);
    if (!DIGITS.matcher(value).matches()) return ValidationResult.invalid(INVALID_CHARACTERS);
    if (value.length() != 6) return ValidationResult.invalid(INVALID_LENGTH);
    if (value.charAt(0) == '0') return ValidationResult.invalid(INVALID_FIRST_DIGIT);
    return ValidationResult.ok();
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return validate(input).valid();
  }
}
