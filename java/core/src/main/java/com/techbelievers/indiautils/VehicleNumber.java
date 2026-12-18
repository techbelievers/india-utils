package com.techbelievers.indiautils;

import static com.techbelievers.indiautils.ValidationReason.*;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Indian vehicle registration number validation, for state plates ({@code MH12AB1234}) and the
 * Bharat series ({@code 22BH1234AB}).
 */
public final class VehicleNumber {
  private static final Pattern STANDARD =
      Pattern.compile("^([A-Z]{2})([0-9]{1,2})([A-Z]{0,3})([0-9]{4})$");
  private static final Pattern BH_PREFIX = Pattern.compile("^[0-9]{2}BH.*");
  private static final Pattern BH = Pattern.compile("^([0-9]{2})BH([0-9]{4})([A-HJ-NP-Z]{1,2})$");
  private static final int BH_FIRST_YEAR = 21;

  private VehicleNumber() {}

  private record Parsed(String normalized, ValidationReason reason) {
    static Parsed fail(ValidationReason r) {
      return new Parsed(null, r);
    }
  }

  private static Parsed parse(String input) {
    String s = Inputs.upper(Inputs.removeSeparators(Inputs.clean(input)));
    if (s.isEmpty()) return Parsed.fail(EMPTY);

    if (BH_PREFIX.matcher(s).matches()) {
      Matcher m = BH.matcher(s);
      if (!m.matches()) return Parsed.fail(INVALID_FORMAT);
      if (Integer.parseInt(m.group(1)) < BH_FIRST_YEAR) return Parsed.fail(INVALID_YEAR);
      if (m.group(2).equals("0000")) return Parsed.fail(INVALID_NUMBER);
      return new Parsed(s, null);
    }

    Matcher m = STANDARD.matcher(s);
    if (!m.matches()) return Parsed.fail(INVALID_FORMAT);
    if (States.byRtoCode(m.group(1)).isEmpty()) return Parsed.fail(INVALID_STATE_CODE);
    if (Integer.parseInt(m.group(2)) == 0) return Parsed.fail(INVALID_DISTRICT_CODE);
    if (m.group(4).equals("0000")) return Parsed.fail(INVALID_NUMBER);
    return new Parsed(s, null);
  }

  /** Validates a registration number. Spaces and dashes are ignored and case does not matter. */
  public static ValidationResult validate(String input) {
    Parsed p = parse(input);
    return p.reason() == null ? ValidationResult.ok() : ValidationResult.invalid(p.reason());
  }

  /** Shorthand for {@code validate(input).valid()}. */
  public static boolean isValid(String input) {
    return parse(input).reason() == null;
  }

  /** Returns the number in upper case without spaces or dashes, or empty if it is invalid. */
  public static Optional<String> normalize(String input) {
    return Optional.ofNullable(parse(input).normalized());
  }
}
