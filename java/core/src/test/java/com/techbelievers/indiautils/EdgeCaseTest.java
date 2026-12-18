package com.techbelievers.indiautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EdgeCaseTest {

  @Test
  void nullInputIsEmptyForEveryValidator() {
    for (Function<String, ValidationResult> v :
        java.util.List.<Function<String, ValidationResult>>of(
            Gstin::validate,
            Pan::validate,
            Ifsc::validate,
            Mobile::validate,
            Pincode::validate,
            UpiId::validate,
            VehicleNumber::validate)) {
      assertEquals(ValidationReason.EMPTY, v.apply(null).reason());
    }
    assertEquals(Optional.empty(), Mobile.normalize(null));
    assertEquals(Optional.empty(), VehicleNumber.normalize(null));
  }

  @Test
  void validationResultInvariants() {
    assertTrue(ValidationResult.ok().valid());
    assertEquals(Optional.empty(), ValidationResult.ok().reasonOptional());
    assertEquals(
        Optional.of(ValidationReason.EMPTY),
        ValidationResult.invalid(ValidationReason.EMPTY).reasonOptional());
    assertThrows(
        IllegalArgumentException.class, () -> new ValidationResult(true, ValidationReason.EMPTY));
    assertThrows(IllegalArgumentException.class, () -> new ValidationResult(false, null));
    assertThrows(NullPointerException.class, () -> ValidationResult.invalid(null));
  }

  @Test
  void gstinCheckCharacter() {
    assertEquals('7', Gstin.checkCharacter("27AAACR5055K1Z"));
    assertEquals('7', Gstin.checkCharacter("27aaacr5055k1z"));
    assertThrows(IllegalArgumentException.class, () -> Gstin.checkCharacter(null));
    assertThrows(IllegalArgumentException.class, () -> Gstin.checkCharacter("27AAACR5055K1"));
    assertThrows(IllegalArgumentException.class, () -> Gstin.checkCharacter("27AAACR5055K1#"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"01", "09", "26", "37", "38", "97", "99", "25", "28"})
  void everyValidGstStateCodeIsAccepted(String code) {
    String first14 = code + "AAACR5055K1Z";
    assertTrue(Gstin.isValid(first14 + Gstin.checkCharacter(first14)));
  }

  @Test
  void gstinCatchesEveryWrongCheckCharacter() {
    for (char c : "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()) {
      if (c == 'U') continue;
      assertEquals(
          ValidationReason.INVALID_CHECKSUM, Gstin.validate("29AAACI4798L1Z" + c).reason());
    }
  }

  @Test
  void upperCasingDoesNotDependOnDefaultLocale() {
    Locale original = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertTrue(Ifsc.isValid("icic0abc123"));
      assertTrue(VehicleNumber.isValid("mh12ab1234"));
    } finally {
      Locale.setDefault(original);
    }
  }

  @Test
  void mobileEdgeCases() {
    assertEquals(Optional.of("+919876543210"), Mobile.normalize("\t+91  98765-432-10 "));
    assertEquals(ValidationReason.INVALID_CHARACTERS, Mobile.validate("+").reason());
    assertEquals(ValidationReason.EMPTY, Mobile.validate(" - - ").reason());
  }

  @Test
  void vehicleEdgeCases() {
    for (String p : new String[] {"JK", "LA", "AN", "LD", "PY", "DN", "OD", "OR", "TS"}) {
      assertTrue(VehicleNumber.isValid(p + "01AB1234"), p);
    }
    assertEquals(ValidationReason.INVALID_FORMAT, VehicleNumber.validate("22BH1234").reason());
  }

  @Test
  void upiHandleLength() {
    assertTrue(UpiId.isValid("a".repeat(256) + "@ybl"));
    assertEquals(
        ValidationReason.INVALID_HANDLE, UpiId.validate("a".repeat(257) + "@ybl").reason());
  }

  @Test
  void pincodeRejectsNonAsciiDigits() {
    assertEquals(ValidationReason.INVALID_CHARACTERS, Pincode.validate("४००००१").reason());
  }

  @Test
  void formatOverloads() {
    assertEquals("12,34,567", IndianNumberFormat.format(1234567L));
    assertEquals("12,34,567.50", IndianNumberFormat.format(1234567.5, 2));
    assertEquals("1.01", IndianNumberFormat.format(1.005, 2));
    assertEquals(
        "1,23,45,67,89,01,23,45,67,890",
        IndianNumberFormat.format(new BigInteger("12345678901234567890")));
    assertEquals("12,34,567", IndianNumberFormat.format(new BigDecimal("1234567")));
    assertEquals("Rs. 1,500.00", IndianNumberFormat.formatRupees(new BigDecimal(1500), 2, "Rs. "));
    assertEquals(
        "₹12,34,567", IndianNumberFormat.formatRupees(new BigDecimal("1234567.49"), 0, "₹"));
    assertEquals("₹1,500.00", IndianNumberFormat.formatRupees(1500L));
    assertEquals("₹1,500.25", IndianNumberFormat.formatRupees(1500.25));
  }

  @Test
  void formatRejectsBadInput() {
    assertThrows(IllegalArgumentException.class, () -> IndianNumberFormat.format(Double.NaN, null));
    assertThrows(
        IllegalArgumentException.class,
        () -> IndianNumberFormat.format(Double.POSITIVE_INFINITY, null));
    assertThrows(IllegalArgumentException.class, () -> IndianNumberFormat.format((String) null));
    assertThrows(
        IllegalArgumentException.class, () -> IndianNumberFormat.format((BigDecimal) null, 2));
    assertThrows(IllegalArgumentException.class, () -> IndianNumberFormat.format("1", -1));
    assertThrows(IllegalArgumentException.class, () -> IndianNumberFormat.format("1", 21));
  }

  @Test
  void wordsEdgeCases() {
    assertEquals(
        "minus ninety two thousand two hundred thirty three crore seventy two lakh three"
            + " thousand six hundred eighty five crore forty seven lakh seventy five thousand"
            + " eight hundred eight",
        NumberToWords.toWords(Long.MIN_VALUE));
    assertEquals("one crore crore", NumberToWords.toWords(BigInteger.TEN.pow(14)));
    assertEquals("zero rupees", NumberToWords.rupeesToWords("-0.001"));
    assertEquals("one rupee and fifty paise", NumberToWords.rupeesToWords(1.5));
  }

  @Test
  void shortFormatBigInteger() {
    assertEquals(
        "2,500 Cr",
        IndianShortFormat.format(new BigInteger("25000000000"), IndianShortFormat.Style.SHORT));
  }

  @Test
  void referenceData() {
    assertEquals(
        28, States.getStates().stream().filter(s -> s.type() == IndianState.Type.STATE).count());
    assertEquals(
        8, States.getStates().stream().filter(s -> s.type() == IndianState.Type.UT).count());
    assertEquals("Maharashtra", States.byGstCode("27").orElseThrow().name());
    assertEquals("Delhi", States.byGstCode("7").orElseThrow().name());
    assertEquals("29", States.byRtoCode("ka").orElseThrow().gstCode());
    assertEquals("Telangana", States.byRtoCode("TG").orElseThrow().name());
    assertFalse(States.byGstCode("40").isPresent());
    assertFalse(States.byGstCode(null).isPresent());
    assertFalse(States.byRtoCode(null).isPresent());
    assertTrue(States.isValidGstStateCode("97"));
    assertFalse(States.isValidGstStateCode(null));
    assertEquals("Company", States.panHolderType("c").orElseThrow().description());
    assertFalse(States.panHolderType(null).isPresent());
    assertThrows(UnsupportedOperationException.class, () -> States.getStates().clear());
  }
}
