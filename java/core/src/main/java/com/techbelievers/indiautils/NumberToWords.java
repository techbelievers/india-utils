package com.techbelievers.indiautils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Spells numbers out in English using the Indian system (thousand, lakh, crore): {@code 1250000 →
 * "twelve lakh fifty thousand"}.
 */
public final class NumberToWords {
  private static final String[] ONES = {
    "zero",
    "one",
    "two",
    "three",
    "four",
    "five",
    "six",
    "seven",
    "eight",
    "nine",
    "ten",
    "eleven",
    "twelve",
    "thirteen",
    "fourteen",
    "fifteen",
    "sixteen",
    "seventeen",
    "eighteen",
    "nineteen"
  };
  private static final String[] TENS = {
    "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
  };
  private static final BigInteger CRORE = BigInteger.valueOf(10_000_000);
  private static final BigInteger LAKH = BigInteger.valueOf(100_000);
  private static final BigInteger THOUSAND = BigInteger.valueOf(1_000);

  private NumberToWords() {}

  /** Spells out a long, e.g. {@code -45 → "minus forty five"}. */
  public static String toWords(long value) {
    return toWords(BigInteger.valueOf(value));
  }

  /** Spells out a BigInteger. Above 99 crore, "crore" repeats: 10^12 → "one lakh crore". */
  public static String toWords(BigInteger value) {
    if (value.signum() == 0) return "zero";
    if (value.signum() < 0) return "minus " + positive(value.negate());
    return positive(value);
  }

  /**
   * Spells out a rupee amount, rounded half-up to paise: {@code 1234.5 → "one thousand two hundred
   * thirty four rupees and fifty paise"}.
   */
  public static String rupeesToWords(BigDecimal value) {
    BigDecimal v = value.setScale(2, RoundingMode.HALF_UP);
    BigDecimal abs = v.abs();
    BigInteger rupees = abs.toBigInteger();
    int paise = abs.subtract(new BigDecimal(rupees)).movePointRight(2).intValueExact();
    List<String> parts = new ArrayList<>();
    if (rupees.signum() > 0 || paise == 0) {
      parts.add(toWords(rupees) + (rupees.equals(BigInteger.ONE) ? " rupee" : " rupees"));
    }
    if (paise > 0) parts.add(toWords(paise) + (paise == 1 ? " paisa" : " paise"));
    String text = String.join(" and ", parts);
    return v.signum() < 0 ? "minus " + text : text;
  }

  /** {@link #rupeesToWords(BigDecimal)} for a plain decimal string. */
  public static String rupeesToWords(String value) {
    return rupeesToWords(IndianNumberFormat.parse(value));
  }

  /** {@link #rupeesToWords(BigDecimal)} for a double. */
  public static String rupeesToWords(double value) {
    return rupeesToWords(IndianNumberFormat.fromDouble(value));
  }

  private static String positive(BigInteger n) {
    List<String> parts = new ArrayList<>();
    BigInteger[] cr = n.divideAndRemainder(CRORE);
    if (cr[0].signum() > 0) parts.add(positive(cr[0]) + " crore");
    BigInteger[] lakh = cr[1].divideAndRemainder(LAKH);
    BigInteger[] th = lakh[1].divideAndRemainder(THOUSAND);
    int l = lakh[0].intValue();
    int t = th[0].intValue();
    int h = th[1].intValue();
    if (l > 0) parts.add(below100(l) + " lakh");
    if (t > 0) parts.add(below100(t) + " thousand");
    if (h > 0) parts.add(below1000(h));
    return String.join(" ", parts);
  }

  private static String below100(int n) {
    if (n < 20) return ONES[n];
    return TENS[n / 10] + (n % 10 == 0 ? "" : " " + ONES[n % 10]);
  }

  private static String below1000(int n) {
    List<String> parts = new ArrayList<>();
    if (n >= 100) parts.add(ONES[n / 100] + " hundred");
    if (n % 100 > 0) parts.add(below100(n % 100));
    return String.join(" ", parts);
  }
}
