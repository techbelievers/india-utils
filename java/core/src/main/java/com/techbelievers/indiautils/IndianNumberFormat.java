package com.techbelievers.indiautils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Indian digit grouping (lakh/crore): {@code 1234567 → "12,34,567"}, and rupee amounts: {@code
 * "₹12,34,567.50"}. Rounding is {@link RoundingMode#HALF_UP} (half away from zero).
 */
public final class IndianNumberFormat {
  private static final Pattern DECIMAL = Pattern.compile("^-?[0-9]+(\\.[0-9]+)?$");
  private static final String RUPEE = "₹";

  private IndianNumberFormat() {}

  /**
   * Parses a plain decimal string such as {@code "-1234.50"}. Exponents, grouping separators and
   * leading '+' are rejected so the result matches the TypeScript library exactly.
   *
   * @throws IllegalArgumentException if the string is not a plain decimal number
   */
  public static BigDecimal parse(String value) {
    if (value == null || !DECIMAL.matcher(value.strip()).matches()) {
      throw new IllegalArgumentException("Not a plain decimal number: \"" + value + "\"");
    }
    return new BigDecimal(value.strip());
  }

  /** Formats with Indian grouping, keeping the value's own scale: {@code 1234567 → "12,34,567"}. */
  public static String format(BigDecimal value) {
    return format(value, null);
  }

  /**
   * Formats with Indian grouping. If {@code fractionDigits} is not null, the value is rounded
   * half-up to that many fraction digits.
   */
  public static String format(BigDecimal value, Integer fractionDigits) {
    BigDecimal v = round(value, fractionDigits);
    return (v.signum() < 0 ? "-" : "") + body(v);
  }

  /** {@link #format(BigDecimal, Integer)} for a plain decimal string. */
  public static String format(String value, Integer fractionDigits) {
    return format(parse(value), fractionDigits);
  }

  /** {@link #format(BigDecimal)} for a plain decimal string. */
  public static String format(String value) {
    return format(parse(value), null);
  }

  /** {@link #format(BigDecimal)} for a long. */
  public static String format(long value) {
    return format(BigDecimal.valueOf(value), null);
  }

  /** {@link #format(BigDecimal)} for a BigInteger. */
  public static String format(BigInteger value) {
    return format(new BigDecimal(value), null);
  }

  /**
   * {@link #format(BigDecimal, Integer)} for a double, converted with {@link
   * BigDecimal#valueOf(double)}. Prefer BigDecimal or String for money.
   */
  public static String format(double value, Integer fractionDigits) {
    return format(fromDouble(value), fractionDigits);
  }

  /** Formats a rupee amount with 2 decimals: {@code 1234567.5 → "₹12,34,567.50"}. */
  public static String formatRupees(BigDecimal value) {
    return formatRupees(value, 2, RUPEE);
  }

  /** {@link #formatRupees(BigDecimal)} for a plain decimal string. */
  public static String formatRupees(String value) {
    return formatRupees(parse(value), 2, RUPEE);
  }

  /** {@link #formatRupees(BigDecimal)} for a double. */
  public static String formatRupees(double value) {
    return formatRupees(fromDouble(value), 2, RUPEE);
  }

  /** {@link #formatRupees(BigDecimal)} for a long. */
  public static String formatRupees(long value) {
    return formatRupees(BigDecimal.valueOf(value), 2, RUPEE);
  }

  /**
   * Formats an amount with a custom symbol and number of fraction digits, e.g. {@code
   * formatRupees(amount, 0, "Rs. ")}.
   */
  public static String formatRupees(BigDecimal value, int fractionDigits, String symbol) {
    BigDecimal v = round(value, fractionDigits);
    return (v.signum() < 0 ? "-" : "") + symbol + body(v);
  }

  static BigDecimal fromDouble(double value) {
    if (Double.isNaN(value) || Double.isInfinite(value)) {
      throw new IllegalArgumentException("Not a finite number: " + value);
    }
    return BigDecimal.valueOf(value);
  }

  static BigDecimal round(BigDecimal value, Integer fractionDigits) {
    if (value == null) throw new IllegalArgumentException("value must not be null");
    if (fractionDigits == null) return value;
    if (fractionDigits < 0 || fractionDigits > 20) {
      throw new IllegalArgumentException("fractionDigits must be from 0 to 20");
    }
    return value.setScale(fractionDigits, RoundingMode.HALF_UP);
  }

  private static String body(BigDecimal v) {
    String plain = v.abs().toPlainString();
    int dot = plain.indexOf('.');
    String intPart = dot < 0 ? plain : plain.substring(0, dot);
    String frac = dot < 0 ? "" : plain.substring(dot);
    return group(intPart) + frac;
  }

  /** Groups a string of digits Indian style: the last 3 digits, then groups of 2. */
  static String group(String digits) {
    if (digits.length() <= 3) return digits;
    StringBuilder sb = new StringBuilder(digits.substring(digits.length() - 3));
    int end = digits.length() - 3;
    while (end > 0) {
      int start = Math.max(0, end - 2);
      sb.insert(0, digits.substring(start, end) + ",");
      end = start;
    }
    return sb.toString();
  }
}
