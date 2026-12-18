package com.techbelievers.indiautils;

import java.math.BigInteger;

/**
 * Compact Indian units: {@code 12500000 → "1.25 Cr"}, {@code 150000 → "1.5 L"}, {@code 45000 → "45
 * K"}. Up to 2 decimals, rounded half-up. If rounding reaches the next unit, the next unit is used:
 * {@code 9999999 → "1 Cr"}.
 */
public final class IndianShortFormat {

  /** Output style. */
  public enum Style {
    /** "1.25 Cr", "1.5 L", "45 K". */
    SHORT,
    /** "1.25 crore", "1.5 lakh", "45 thousand". */
    LONG
  }

  private enum Unit {
    CRORE(10_000_000L, "Cr", "crore"),
    LAKH(100_000L, "L", "lakh"),
    THOUSAND(1_000L, "K", "thousand");

    final BigInteger size;
    final String shortLabel;
    final String longLabel;

    Unit(long size, String shortLabel, String longLabel) {
      this.size = BigInteger.valueOf(size);
      this.shortLabel = shortLabel;
      this.longLabel = longLabel;
    }
  }

  private static final BigInteger HUNDRED = BigInteger.valueOf(100);
  private static final BigInteger TWO = BigInteger.TWO;

  private IndianShortFormat() {}

  /** Formats in the {@link Style#SHORT} style. */
  public static String format(long value) {
    return format(BigInteger.valueOf(value), Style.SHORT);
  }

  /** Formats a long in the given style. */
  public static String format(long value, Style style) {
    return format(BigInteger.valueOf(value), style);
  }

  /** Formats a BigInteger in the given style. */
  public static String format(BigInteger value, Style style) {
    String sign = value.signum() < 0 ? "-" : "";
    BigInteger abs = value.abs();
    Unit[] units = Unit.values();
    int index = -1;
    for (int i = 0; i < units.length; i++) {
      if (abs.compareTo(units[i].size) >= 0) {
        index = i;
        break;
      }
    }
    if (index < 0) return sign + abs;

    Unit unit = units[index];
    BigInteger scaled = scale(abs, unit);
    while (index > 0) {
      Unit bigger = units[index - 1];
      BigInteger limit = bigger.size.divide(unit.size).multiply(HUNDRED);
      if (scaled.compareTo(limit) < 0) break;
      index--;
      unit = bigger;
      scaled = scale(abs, unit);
    }
    BigInteger[] parts = scaled.divideAndRemainder(HUNDRED);
    String frac = String.format("%02d", parts[1].intValue()).replaceAll("0+$", "");
    String label = style == Style.LONG ? unit.longLabel : unit.shortLabel;
    return sign
        + IndianNumberFormat.group(parts[0].toString())
        + (frac.isEmpty() ? "" : "." + frac)
        + " "
        + label;
  }

  /** abs / unit, scaled by 100 and rounded half-up. */
  private static BigInteger scale(BigInteger abs, Unit unit) {
    return abs.multiply(HUNDRED).add(unit.size.divide(TWO)).divide(unit.size);
  }
}
