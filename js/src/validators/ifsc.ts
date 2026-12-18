import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type IfscReason =
  | CommonReason
  | 'INVALID_LENGTH'
  | 'INVALID_BANK_CODE'
  | 'INVALID_RESERVED_CHAR'
  | 'INVALID_BRANCH_CODE';

/**
 * Validates the format of an IFSC: 4 letters (bank), '0' (reserved), 6 alphanumerics (branch).
 * Input is trimmed and case-insensitive. This does not check that the branch exists.
 */
export function validateIfsc(input: unknown): ValidationResult<IfscReason> {
  const value = clean(input);
  if (value === null) return fail('INVALID_TYPE');
  if (value === '') return fail('EMPTY');
  const ifsc = value.toUpperCase();
  if (ifsc.length !== 11) return fail('INVALID_LENGTH');
  if (!/^[A-Z]{4}$/.test(ifsc.slice(0, 4))) return fail('INVALID_BANK_CODE');
  if (ifsc.charAt(4) !== '0') return fail('INVALID_RESERVED_CHAR');
  if (!/^[A-Z0-9]{6}$/.test(ifsc.slice(5))) return fail('INVALID_BRANCH_CODE');
  return ok;
}

/** Shorthand for `validateIfsc(input).valid`. */
export function isValidIfsc(input: unknown): boolean {
  return validateIfsc(input).valid;
}
