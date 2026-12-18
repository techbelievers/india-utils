package com.techbelievers.indiautils.spring;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for India Utils. The validation annotations need no configuration. This class
 * registers the {@link IndianFormatter} bean unless {@code india-utils.formatter.enabled=false} is
 * set or you define your own.
 */
@AutoConfiguration
@EnableConfigurationProperties(IndiaUtilsProperties.class)
public class IndiaUtilsAutoConfiguration {

  /** The formatter bean, named {@code indiaFormatter}. */
  @Bean(name = "indiaFormatter")
  @ConditionalOnMissingBean
  @ConditionalOnProperty(
      prefix = "india-utils.formatter",
      name = "enabled",
      havingValue = "true",
      matchIfMissing = true)
  public IndianFormatter indiaFormatter(IndiaUtilsProperties properties) {
    IndiaUtilsProperties.Formatter f = properties.getFormatter();
    return new IndianFormatter(f.getCurrencySymbol(), f.getFractionDigits());
  }
}
