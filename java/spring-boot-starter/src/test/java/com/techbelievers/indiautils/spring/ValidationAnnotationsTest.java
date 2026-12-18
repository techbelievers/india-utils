package com.techbelievers.indiautils.spring;

import static org.assertj.core.api.Assertions.assertThat;

import com.techbelievers.indiautils.spring.validation.ValidGstin;
import com.techbelievers.indiautils.spring.validation.ValidIfsc;
import com.techbelievers.indiautils.spring.validation.ValidIndianMobile;
import com.techbelievers.indiautils.spring.validation.ValidPan;
import com.techbelievers.indiautils.spring.validation.ValidPincode;
import com.techbelievers.indiautils.spring.validation.ValidUpiId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ValidationAnnotationsTest {

  static ValidatorFactory factory;
  static Validator validator;

  @BeforeAll
  static void setUp() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    factory.close();
  }

  record Supplier(
      @ValidGstin String gstin,
      @ValidPan String pan,
      @ValidIfsc String ifsc,
      @ValidIndianMobile String mobile,
      @ValidPincode String pincode,
      @ValidUpiId String upi) {}

  record WithReason(@ValidGstin(message = "GSTIN rejected: {reason}") String gstin) {}

  record Listing(List<@ValidPincode String> pincodes) {}

  private static Map<String, String> violations(Object bean) {
    Set<ConstraintViolation<Object>> v = validator.validate(bean);
    return v.stream()
        .collect(
            Collectors.toMap(c -> c.getPropertyPath().toString(), ConstraintViolation::getMessage));
  }

  @Test
  void acceptsValidValues() {
    Supplier ok =
        new Supplier(
            "27AAACR5055K1Z7",
            "AAACR5055K",
            "SBIN0000001",
            "+91 98765 43210",
            "400001",
            "example.user@okaxis");
    assertThat(violations(ok)).isEmpty();
  }

  @Test
  void nullIsValid() {
    assertThat(violations(new Supplier(null, null, null, null, null, null))).isEmpty();
  }

  @Test
  void rejectsInvalidValuesWithDefaultMessages() {
    Supplier bad =
        new Supplier("27AAACR5055K1Z8", "ABCDE1234F", "SBIN1000001", "12345", "012345", "x@y");
    assertThat(violations(bad))
        .containsOnly(
            Map.entry("gstin", "must be a valid GSTIN"),
            Map.entry("pan", "must be a valid PAN"),
            Map.entry("ifsc", "must be a valid IFSC"),
            Map.entry("mobile", "must be a valid Indian mobile number"),
            Map.entry("pincode", "must be a valid PIN code"),
            Map.entry("upi", "must be a valid UPI ID"));
  }

  @Test
  void exposesTheReasonAsAMessageParameter() {
    assertThat(violations(new WithReason("27AAACR5055K1Z8")))
        .containsEntry("gstin", "GSTIN rejected: INVALID_CHECKSUM");
    assertThat(violations(new WithReason(""))).containsEntry("gstin", "GSTIN rejected: EMPTY");
  }

  @Test
  void worksOnContainerElements() {
    assertThat(violations(new Listing(List.of("400001", "000000"))))
        .containsKey("pincodes[1].<list element>");
  }
}
