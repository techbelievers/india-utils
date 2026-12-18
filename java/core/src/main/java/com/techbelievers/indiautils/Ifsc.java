package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.regex.Pattern;

/** IFSC (Indian Financial System Code) format validation: 4 letters, '0', 6 alphanumerics. */
public final class Ifsc {
  private static final Pattern BANK = Pattern.compile("^[A-Z]{4}$");
  private static final Pattern BRANCH = Pattern.compile("^[A-Z0-9]{6}$");

  private Ifsc() {}

  /** Validates the IFSC format. Input is trimmed and case-insensitive. */
  public static ValidationResult validate(String input) {
    String value = Inputs.clean(input);
    if (value.isEmpty()) return ValidationResult.invalid(EMPTY);
    String ifsc = Inputs.upper(value);
    if (ifsc.length() != 11) return ValidationResult.invalid(INVALID_LENGTH);
    if (!BANK.matcher(ifsc.substring(0, 4)).matches()) {
      return ValidationResult.invalid(INVALID_BANK_CODE);
    }
    if (ifsc.charAt(4) != '0') return ValidationResult.invalid(INVALID_RESERVED_CHAR);
    if (!BRANCH.matcher(ifsc.substring(5)).matches()) {
      return ValidationResult.invalid(INVALID_BRANCH_CODE);
    }
    return ValidationResult.ok();
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return validate(input).valid();
  }
}
