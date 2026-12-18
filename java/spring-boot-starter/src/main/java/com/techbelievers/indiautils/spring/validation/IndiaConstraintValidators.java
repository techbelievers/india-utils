package com.techbelievers.indiautils.spring.validation;

import com.techbelievers.indiautils.Gstin;
import com.techbelievers.indiautils.Ifsc;
import com.techbelievers.indiautils.Mobile;
import com.techbelievers.indiautils.Pan;
import com.techbelievers.indiautils.Pincode;
import com.techbelievers.indiautils.UpiId;
import com.techbelievers.indiautils.ValidationResult;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.annotation.Annotation;
import java.util.function.Function;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

/** {@link ConstraintValidator} implementations backed by the India Utils core library. */
public final class IndiaConstraintValidators {
  private IndiaConstraintValidators() {}

  /** Shared logic: null is valid; otherwise run the core validator and expose the reason. */
  abstract static class Base<A extends Annotation> implements ConstraintValidator<A, CharSequence> {
    private final Function<String, ValidationResult> validator;

    Base(Function<String, ValidationResult> validator) {
      this.validator = validator;
    }

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
      if (value == null) return true;
      ValidationResult result = validator.apply(value.toString());
      if (!result.valid() && context != null) {
        addReason(context, result.reason().name());
      }
      return result.valid();
    }

    private static void addReason(ConstraintValidatorContext context, String reason) {
      try {
        context
            .unwrap(HibernateConstraintValidatorContext.class)
            .addMessageParameter("reason", reason);
      } catch (RuntimeException | LinkageError ignored) {
        // Not running on Hibernate Validator: the message is still produced, just without {reason}.
      }
    }
  }

  /** Validator for {@link ValidGstin}. */
  public static final class ValidGstinValidator extends Base<ValidGstin> {
    /** Creates the validator. */
    public ValidGstinValidator() {
      super(Gstin::validate);
    }
  }

  /** Validator for {@link ValidPan}. */
  public static final class ValidPanValidator extends Base<ValidPan> {
    /** Creates the validator. */
    public ValidPanValidator() {
      super(Pan::validate);
    }
  }

  /** Validator for {@link ValidIfsc}. */
  public static final class ValidIfscValidator extends Base<ValidIfsc> {
    /** Creates the validator. */
    public ValidIfscValidator() {
      super(Ifsc::validate);
    }
  }

  /** Validator for {@link ValidIndianMobile}. */
  public static final class ValidIndianMobileValidator extends Base<ValidIndianMobile> {
    /** Creates the validator. */
    public ValidIndianMobileValidator() {
      super(Mobile::validate);
    }
  }

  /** Validator for {@link ValidPincode}. */
  public static final class ValidPincodeValidator extends Base<ValidPincode> {
    /** Creates the validator. */
    public ValidPincodeValidator() {
      super(Pincode::validate);
    }
  }

  /** Validator for {@link ValidUpiId}. */
  public static final class ValidUpiIdValidator extends Base<ValidUpiId> {
    /** Creates the validator. */
    public ValidUpiIdValidator() {
      super(UpiId::validate);
    }
  }
}
