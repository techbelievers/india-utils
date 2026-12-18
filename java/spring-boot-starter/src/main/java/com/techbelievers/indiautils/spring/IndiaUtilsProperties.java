package com.techbelievers.indiautils.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration under the {@code india-utils} prefix. */
@ConfigurationProperties(prefix = "india-utils")
public class IndiaUtilsProperties {

  /** Formatter settings. */
  private final Formatter formatter = new Formatter();

  /** Formatter settings. */
  public Formatter getFormatter() {
    return formatter;
  }

  /** Settings for the {@code indiaFormatter} bean. */
  public static class Formatter {
    /** Whether to register the IndianFormatter bean. */
    private boolean enabled = true;

    /** Currency symbol used by rupees(). */
    private String currencySymbol = "₹";

    /** Fraction digits used by rupees(). */
    private int fractionDigits = 2;

    /** Whether the bean is registered. */
    public boolean isEnabled() {
      return enabled;
    }

    /** Sets whether the bean is registered. */
    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    /** The currency symbol. */
    public String getCurrencySymbol() {
      return currencySymbol;
    }

    /** Sets the currency symbol. */
    public void setCurrencySymbol(String currencySymbol) {
      this.currencySymbol = currencySymbol;
    }

    /** The fraction digits for rupee amounts. */
    public int getFractionDigits() {
      return fractionDigits;
    }

    /** Sets the fraction digits for rupee amounts. */
    public void setFractionDigits(int fractionDigits) {
      this.fractionDigits = fractionDigits;
    }
  }
}
