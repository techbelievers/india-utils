package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.Optional;
import java.util.regex.Pattern;

/** Indian mobile number validation and normalisation to {@code +91XXXXXXXXXX}. */
public final class Mobile {
  private static final Pattern ALLOWED = Pattern.compile("^\\+?[0-9]+$");

  private Mobile() {}

  private record Parsed(String digits, ValidationReason reason) {}

  private static Parsed parse(String input) {
    String s = Inputs.removeSeparators(Inputs.clean(input));
    if (s.isEmpty()) return new Parsed(null, EMPTY);
    if (!ALLOWED.matcher(s).matches()) return new Parsed(null, INVALID_CHARACTERS);
    String digits;
    if (s.startsWith("+")) {
      if (!s.startsWith("+91")) return new Parsed(null, INVALID_COUNTRY_CODE);
      digits = s.substring(3);
    } else if (s.length() == 12 && s.startsWith("91")) {
      digits = s.substring(2);
    } else if (s.length() == 11 && s.startsWith("0")) {
      digits = s.substring(1);
    } else {
      digits = s;
    }
    if (digits.length() != 10) return new Parsed(null, INVALID_LENGTH);
    if (digits.charAt(0) < '6') return new Parsed(null, INVALID_START_DIGIT);
    return new Parsed(digits, null);
  }

  /**
   * Validates an Indian mobile number: 10 digits starting with 6-9. An optional {@code +91}, {@code
   * 91} or {@code 0} prefix is accepted, and spaces and dashes are ignored.
   */
  public static ValidationResult validate(String input) {
    Parsed p = parse(input);
    return p.reason() == null ? ValidationResult.ok() : ValidationResult.invalid(p.reason());
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return parse(input).reason() == null;
  }

  /** Returns the number as {@code +91XXXXXXXXXX}, or empty if it is invalid. */
  public static Optional<String> normalize(String input) {
    Parsed p = parse(input);
    return p.reason() == null ? Optional.of("+91" + p.digits()) : Optional.empty();
  }
}
