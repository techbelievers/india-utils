package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.regex.Pattern;

/** UPI ID (VPA) format validation: {@code handle@provider}. */
public final class UpiId {
  private static final Pattern HANDLE = Pattern.compile("^(?!\\.)[A-Za-z0-9._-]{2,256}(?<!\\.)$");
  private static final Pattern PROVIDER = Pattern.compile("^[A-Za-z]{2,64}$");

  private UpiId() {}

  /**
   * Validates a UPI ID such as {@code example.user@okaxis}. The handle is 2-256 letters, digits,
   * '.', '_' or '-', and cannot start or end with '.'. The provider is 2-64 letters.
   */
  public static ValidationResult validate(String input) {
    String value = Inputs.clean(input);
    if (value.isEmpty()) return ValidationResult.invalid(EMPTY);
    String[] parts = value.split("@", -1);
    if (parts.length != 2) return ValidationResult.invalid(INVALID_FORMAT);
    if (!HANDLE.matcher(parts[0]).matches()) return ValidationResult.invalid(INVALID_HANDLE);
    if (!PROVIDER.matcher(parts[1]).matches()) return ValidationResult.invalid(INVALID_PROVIDER);
    return ValidationResult.ok();
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return validate(input).valid();
  }
}
