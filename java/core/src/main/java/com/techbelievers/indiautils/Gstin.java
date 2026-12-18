package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.regex.Pattern;

/**
 * GSTIN (Goods and Services Tax Identification Number) format validation, including the GSTN check
 * digit.
 *
 * <p>Structure (15 characters): 2-digit state code, 10-character PAN, entity number (1-9 or A-Z),
 * the letter {@code Z}, then a check character.
 */
public final class Gstin {
  private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
  private static final Pattern GSTIN =
      Pattern.compile("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$");

  private Gstin() {}

  /**
   * Validates the format, state code, PAN holder type and check digit of a GSTIN. Input is trimmed
   * and case-insensitive. Format only: this does not check that the GSTIN is registered.
   */
  public static ValidationResult validate(String input) {
    String value = Inputs.clean(input);
    if (value.isEmpty()) return ValidationResult.invalid(EMPTY);
    String gstin = Inputs.upper(value);
    if (gstin.length() != 15) return ValidationResult.invalid(INVALID_LENGTH);
    if (!GSTIN.matcher(gstin).matches()) return ValidationResult.invalid(INVALID_FORMAT);
    if (!States.isValidGstStateCode(gstin.substring(0, 2))) {
      return ValidationResult.invalid(INVALID_STATE_CODE);
    }
    if (States.panHolderType(gstin.substring(5, 6)).isEmpty()) {
      return ValidationResult.invalid(INVALID_PAN);
    }
    if (checkCharacter(gstin.substring(0, 14)) != gstin.charAt(14)) {
      return ValidationResult.invalid(INVALID_CHECKSUM);
    }
    return ValidationResult.ok();
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return validate(input).valid();
  }

  /**
   * Computes the check character for the first 14 characters of a GSTIN, using the GSTN mod-36
   * algorithm. Factors alternate 1, 2, 1, 2, … from the left. Each product is split into quotient +
   * remainder of 36 and added up. The check character is {@code (36 - sum % 36) % 36}.
   *
   * @throws IllegalArgumentException if the input is not 14 characters from [0-9A-Z]
   */
  public static char checkCharacter(String first14) {
    if (first14 == null || first14.length() != 14) {
      throw new IllegalArgumentException("Expected the first 14 characters of a GSTIN");
    }
    String value = Inputs.upper(first14);
    int sum = 0;
    for (int i = 0; i < 14; i++) {
      int code = CHARS.indexOf(value.charAt(i));
      if (code < 0)
        throw new IllegalArgumentException("Invalid GSTIN character: " + value.charAt(i));
      int product = code * (i % 2 == 0 ? 1 : 2);
      sum += product / 36 + product % 36;
    }
    return CHARS.charAt((36 - sum % 36) % 36);
  }
}
