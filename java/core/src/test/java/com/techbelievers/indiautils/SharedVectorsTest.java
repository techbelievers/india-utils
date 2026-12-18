package com.techbelievers.indiautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * Runs every case in /data/test-vectors.json. The TypeScript suite runs the same file, so the two
 * implementations cannot drift apart.
 */
class SharedVectorsTest {

  private record Impl(
      Function<String, ValidationResult> validate,
      Function<String, Boolean> isValid,
      Function<String, Optional<String>> normalize) {}

  private static final Map<String, Impl> VALIDATORS =
      Map.of(
          "gstin", new Impl(Gstin::validate, Gstin::isValid, null),
          "pan", new Impl(Pan::validate, Pan::isValid, null),
          "ifsc", new Impl(Ifsc::validate, Ifsc::isValid, null),
          "mobile", new Impl(Mobile::validate, Mobile::isValid, Mobile::normalize),
          "pincode", new Impl(Pincode::validate, Pincode::isValid, null),
          "upi", new Impl(UpiId::validate, UpiId::isValid, null),
          "vehicle",
              new Impl(VehicleNumber::validate, VehicleNumber::isValid, VehicleNumber::normalize));

  @Test
  void everyValidatorInTheVectorsFileHasAnImplementation() {
    assertEquals(VALIDATORS.keySet(), TestVectors.validators().keySet());
  }

  @TestFactory
  Stream<DynamicTest> validators() {
    List<DynamicTest> tests = new ArrayList<>();
    TestVectors.validators()
        .forEach(
            (name, cases) -> {
              Impl impl = VALIDATORS.get(name);
              for (Map<String, Object> c : cases) {
                String input = (String) c.get("input");
                boolean valid = (Boolean) c.get("valid");
                String reason = (String) c.get("reason");
                tests.add(
                    dynamicTest(
                        name + ": \"" + input + "\"",
                        () -> {
                          ValidationResult r = impl.validate().apply(input);
                          assertEquals(valid, r.valid(), "valid");
                          assertEquals(
                              reason, r.reason() == null ? null : r.reason().name(), "reason");
                          assertEquals(valid, impl.isValid().apply(input), "isValid");
                          if (c.containsKey("normalized") && impl.normalize() != null) {
                            assertEquals(
                                Optional.ofNullable((String) c.get("normalized")),
                                impl.normalize().apply(input),
                                "normalized");
                          }
                        }));
              }
            });
    return tests.stream();
  }

  @TestFactory
  Stream<DynamicTest> formatIndianNumber() {
    return TestVectors.cases("formatIndianNumber").stream()
        .map(
            c -> {
              String input = (String) c.get("input");
              BigDecimal fd = (BigDecimal) c.get("fractionDigits");
              Integer digits = fd == null ? null : fd.intValueExact();
              return dynamicTest(
                  input + " / " + digits,
                  () -> assertEquals(c.get("expected"), IndianNumberFormat.format(input, digits)));
            });
  }

  @TestFactory
  Stream<DynamicTest> formatRejectsInvalidInput() {
    return TestVectors.strings("formatInvalidInputs").stream()
        .map(
            s ->
                dynamicTest(
                    "\"" + s + "\"",
                    () ->
                        assertThrows(
                            IllegalArgumentException.class, () -> IndianNumberFormat.format(s))));
  }

  @TestFactory
  Stream<DynamicTest> formatRupees() {
    return TestVectors.cases("formatRupees").stream()
        .map(
            c ->
                dynamicTest(
                    (String) c.get("input"),
                    () ->
                        assertEquals(
                            c.get("expected"),
                            IndianNumberFormat.formatRupees((String) c.get("input")))));
  }

  @TestFactory
  Stream<DynamicTest> numberToWords() {
    return TestVectors.cases("numberToWords").stream()
        .map(
            c -> {
              long n = ((BigDecimal) c.get("input")).longValueExact();
              return dynamicTest(
                  String.valueOf(n),
                  () -> assertEquals(c.get("expected"), NumberToWords.toWords(n)));
            });
  }

  @TestFactory
  Stream<DynamicTest> rupeesToWords() {
    return TestVectors.cases("rupeesToWords").stream()
        .map(
            c ->
                dynamicTest(
                    (String) c.get("input"),
                    () ->
                        assertEquals(
                            c.get("expected"),
                            NumberToWords.rupeesToWords((String) c.get("input")))));
  }

  @TestFactory
  Stream<DynamicTest> formatIndianShort() {
    return TestVectors.cases("formatIndianShort").stream()
        .map(
            c -> {
              long n = ((BigDecimal) c.get("input")).longValueExact();
              return dynamicTest(
                  String.valueOf(n),
                  () -> {
                    assertEquals(c.get("expected"), IndianShortFormat.format(n));
                    assertEquals(
                        c.get("expectedLong"),
                        IndianShortFormat.format(n, IndianShortFormat.Style.LONG));
                  });
            });
  }
}
