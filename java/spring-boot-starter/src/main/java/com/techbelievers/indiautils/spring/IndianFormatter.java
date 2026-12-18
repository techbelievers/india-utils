package com.techbelievers.indiautils.spring;

import com.techbelievers.indiautils.IndianNumberFormat;
import com.techbelievers.indiautils.IndianShortFormat;
import com.techbelievers.indiautils.NumberToWords;
import java.math.BigDecimal;

/**
 * Indian number formatting as a Spring bean named {@code indiaFormatter}, so templates can call it,
 * e.g. {@code ${@indiaFormatter.rupees(order.total)}} in Thymeleaf.
 */
public class IndianFormatter {
  private final String currencySymbol;
  private final int fractionDigits;

  /**
   * Creates a formatter.
   *
   * @param currencySymbol symbol used by {@link #rupees(Number)}
   * @param fractionDigits fraction digits used by {@link #rupees(Number)}
   */
  public IndianFormatter(String currencySymbol, int fractionDigits) {
    this.currencySymbol = currencySymbol;
    this.fractionDigits = fractionDigits;
  }

  /** {@code 1234567 → "12,34,567"}. */
  public String number(Number value) {
    return IndianNumberFormat.format(toBigDecimal(value));
  }

  /** {@code 1234567.5 → "₹12,34,567.50"} using the configured symbol and fraction digits. */
  public String rupees(Number value) {
    return IndianNumberFormat.formatRupees(toBigDecimal(value), fractionDigits, currencySymbol);
  }

  /** {@code 1250000 → "twelve lakh fifty thousand"}. */
  public String words(long value) {
    return NumberToWords.toWords(value);
  }

  /** {@code 1234.5 → "one thousand two hundred thirty four rupees and fifty paise"}. */
  public String rupeesInWords(Number value) {
    return NumberToWords.rupeesToWords(toBigDecimal(value));
  }

  /** {@code 12500000 → "1.25 Cr"}. */
  public String compact(long value) {
    return IndianShortFormat.format(value);
  }

  private static BigDecimal toBigDecimal(Number value) {
    if (value == null) throw new IllegalArgumentException("value must not be null");
    if (value instanceof BigDecimal bd) return bd;
    if (value instanceof Double || value instanceof Float) {
      return BigDecimal.valueOf(value.doubleValue());
    }
    return new BigDecimal(value.toString());
  }
}
