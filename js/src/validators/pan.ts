import { getPanHolderType } from '../data/states';
import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type PanReason = CommonReason | 'INVALID_LENGTH' | 'INVALID_FORMAT' | 'INVALID_HOLDER_TYPE';

const PAN = /^[A-Z]{5}[0-9]{4}[A-Z]$/;

/**
 * Validates the format of a PAN (Permanent Account Number): AAAAA9999A, where the
 * 4th character is a valid holder type (P, C, H, F, A, T, B, L, J, G).
 * Input is trimmed and case-insensitive.
 */
export function validatePan(input: unknown): ValidationResult<PanReason> {
  const value = clean(input);
  if (value === null) return fail('INVALID_TYPE');
  if (value === '') return fail('EMPTY');
  const pan = value.toUpperCase();
  if (pan.length !== 10) return fail('INVALID_LENGTH');
  if (!PAN.test(pan)) return fail('INVALID_FORMAT');
  if (!getPanHolderType(pan.charAt(3))) return fail('INVALID_HOLDER_TYPE');
  return ok;
}

/** Shorthand for `validatePan(input).valid`. */
export function isValidPan(input: unknown): boolean {
  return validatePan(input).valid;
}
