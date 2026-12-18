package com.techbelievers.indiautils.spring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class IndiaUtilsAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(IndiaUtilsAutoConfiguration.class));

  @Test
  void registersFormatterWithDefaults() {
    runner.run(
        ctx -> {
          IndianFormatter f = ctx.getBean("indiaFormatter", IndianFormatter.class);
          assertThat(f.rupees(1234567.5)).isEqualTo("₹12,34,567.50");
          assertThat(f.rupees(new BigDecimal("10"))).isEqualTo("₹10.00");
          assertThat(f.rupees(1500)).isEqualTo("₹1,500.00");
          assertThat(f.number(new BigInteger("1234567"))).isEqualTo("12,34,567");
          assertThat(f.number(2.5f)).isEqualTo("2.5");
          assertThat(f.words(1250000)).isEqualTo("twelve lakh fifty thousand");
          assertThat(f.rupeesInWords(1.5)).isEqualTo("one rupee and fifty paise");
          assertThat(f.compact(12500000)).isEqualTo("1.25 Cr");
          assertThatThrownBy(() -> f.number(null)).isInstanceOf(IllegalArgumentException.class);
        });
  }

  @Test
  void appliesProperties() {
    runner
        .withPropertyValues(
            "india-utils.formatter.currency-symbol=Rs.", "india-utils.formatter.fraction-digits=0")
        .run(
            ctx ->
                assertThat(ctx.getBean(IndianFormatter.class).rupees(1500.6))
                    .isEqualTo("Rs.1,501"));
  }

  @Test
  void canBeDisabled() {
    runner
        .withPropertyValues("india-utils.formatter.enabled=false")
        .run(ctx -> assertThat(ctx).doesNotHaveBean(IndianFormatter.class));
  }

  @Test
  void backsOffWhenUserDefinesAFormatter() {
    runner
        .withUserConfiguration(Custom.class)
        .run(
            ctx -> {
              assertThat(ctx).hasSingleBean(IndianFormatter.class);
              assertThat(ctx.getBean(IndianFormatter.class).rupees(1)).isEqualTo("INR 1.0");
            });
  }

  @Test
  void propertiesHaveSensibleDefaults() {
    IndiaUtilsProperties p = new IndiaUtilsProperties();
    assertThat(p.getFormatter().isEnabled()).isTrue();
    assertThat(p.getFormatter().getCurrencySymbol()).isEqualTo("₹");
    assertThat(p.getFormatter().getFractionDigits()).isEqualTo(2);
  }

  @Configuration(proxyBeanMethods = false)
  static class Custom {
    @Bean
    IndianFormatter myFormatter() {
      return new IndianFormatter("INR ", 1);
    }
  }
}
