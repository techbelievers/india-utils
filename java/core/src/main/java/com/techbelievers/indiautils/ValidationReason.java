package com.techbelievers.indiautils;

/**
 * Why a value failed validation. The constant names are the same reason codes the TypeScript
 * library returns, so clients can share error messages across both.
 */
public enum ValidationReason {
  /** The input was null, empty or only whitespace. */
  EMPTY,
  /** The input has the wrong number of characters. */
  INVALID_LENGTH,
  /** The input does not match the expected pattern. */
  INVALID_FORMAT,
  /** GSTIN: unknown state code. Vehicle: unknown RTO prefix. */
  INVALID_STATE_CODE,
  /** GSTIN: the embedded PAN has an invalid holder type. */
  INVALID_PAN,
  /** GSTIN: the check character does not match. */
  INVALID_CHECKSUM,
  /** PAN: the 4th character is not a valid holder type. */
  INVALID_HOLDER_TYPE,
  /** IFSC: the first 4 characters are not letters. */
  INVALID_BANK_CODE,
  /** IFSC: the 5th character is not '0'. */
  INVALID_RESERVED_CHAR,
  /** IFSC: the last 6 characters are not alphanumeric. */
  INVALID_BRANCH_CODE,
  /** The input contains characters that are not allowed. */
  INVALID_CHARACTERS,
  /** Mobile: the number has a country code other than +91. */
  INVALID_COUNTRY_CODE,
  /** Mobile: the number does not start with 6, 7, 8 or 9. */
  INVALID_START_DIGIT,
  /** PIN code: the number starts with 0. */
  INVALID_FIRST_DIGIT,
  /** UPI: the part before '@' is invalid. */
  INVALID_HANDLE,
  /** UPI: the part after '@' is invalid. */
  INVALID_PROVIDER,
  /** Vehicle: the district code is 0. */
  INVALID_DISTRICT_CODE,
  /** Vehicle: the number is 0000. */
  INVALID_NUMBER,
  /** Vehicle: the BH-series year is before 2021. */
  INVALID_YEAR
}
