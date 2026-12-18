import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type PincodeReason =
  CommonReason | 'INVALID_CHARACTERS' | 'INVALID_LENGTH' | 'INVALID_FIRST_DIGIT';

/** Validates an Indian PIN code: exactly 6 digits, where the first digit is 1-9. Input is trimmed. */
export function validatePincode(input: unknown): ValidationResult<PincodeReason> {
  const value = clean(input);
  if (value === null) return fail('INVALID_TYPE');
  if (value === '') return fail('EMPTY');
  if (!/^\d+$/.test(value)) return fail('INVALID_CHARACTERS');
  if (value.length !== 6) return fail('INVALID_LENGTH');
  if (value.charAt(0) === '0') return fail('INVALID_FIRST_DIGIT');
  return ok;
}

/** Shorthand for `validatePincode(input).valid`. */
export function isValidPincode(input: unknown): boolean {
  return validatePincode(input).valid;
}
