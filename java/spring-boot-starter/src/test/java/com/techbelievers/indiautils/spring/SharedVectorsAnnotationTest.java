package com.techbelievers.indiautils.spring;

import static org.assertj.core.api.Assertions.assertThat;

import com.techbelievers.indiautils.TestVectors;
import com.techbelievers.indiautils.spring.validation.IndiaConstraintValidators;
import jakarta.validation.ConstraintValidator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Every annotation agrees with the shared test vectors in /data/test-vectors.json. */
class SharedVectorsAnnotationTest {

  private static final Map<String, Supplier<ConstraintValidator<?, CharSequence>>> VALIDATORS =
      Map.of(
          "gstin", IndiaConstraintValidators.ValidGstinValidator::new,
          "pan", IndiaConstraintValidators.ValidPanValidator::new,
          "ifsc", IndiaConstraintValidators.ValidIfscValidator::new,
          "mobile", IndiaConstraintValidators.ValidIndianMobileValidator::new,
          "pincode", IndiaConstraintValidators.ValidPincodeValidator::new,
          "upi", IndiaConstraintValidators.ValidUpiIdValidator::new);

  @ParameterizedTest
  @ValueSource(strings = {"gstin", "pan", "ifsc", "mobile", "pincode", "upi"})
  void annotationMatchesVectors(String name) {
    List<Map<String, Object>> cases = TestVectors.validators().get(name);
    assertThat(cases).isNotEmpty();
    ConstraintValidator<?, CharSequence> validator = VALIDATORS.get(name).get();
    for (Map<String, Object> c : cases) {
      assertThat(validator.isValid((String) c.get("input"), null))
          .as("%s \"%s\"", name, c.get("input"))
          .isEqualTo(c.get("valid"));
    }
  }
}
