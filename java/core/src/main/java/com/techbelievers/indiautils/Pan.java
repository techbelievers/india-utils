package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.regex.Pattern;

/** PAN (Permanent Account Number) format validation: {@code AAAAA9999A}. */
public final class Pan {
  private static final Pattern PAN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");

  private Pan() {}

  /**
   * Validates the PAN format and checks that the 4th character is a valid holder type (P, C, H, F,
   * A, T, B, L, J, G). Input is trimmed and case-insensitive.
   */
  public static ValidationResult validate(String input) {
    String value = Inputs.clean(input);
    if (value.isEmpty()) return ValidationResult.invalid(EMPTY);
    String pan = Inputs.upper(value);
    if (pan.length() != 10) return ValidationResult.invalid(INVALID_LENGTH);
    if (!PAN.matcher(pan).matches()) return ValidationResult.invalid(INVALID_FORMAT);
    if (States.panHolderType(pan.substring(3, 4)).isEmpty()) {
      return ValidationResult.invalid(INVALID_HOLDER_TYPE);
    }
    return ValidationResult.ok();
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return validate(input).valid();
  }
}
