import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type UpiReason = CommonReason | 'INVALID_FORMAT' | 'INVALID_HANDLE' | 'INVALID_PROVIDER';

// Handle: 2-256 of letters, digits, '.', '_' or '-', and it cannot start or end with '.'.
const HANDLE = /^(?!\.)[A-Za-z0-9._-]{2,256}(?<!\.)$/;
// Provider (PSP handle such as okaxis, ybl or paytm): 2-64 letters.
const PROVIDER = /^[A-Za-z]{2,64}$/;

/** Validates the format of a UPI ID (VPA): `handle@provider`, e.g. `example.user@okaxis`. */
export function validateUpiId(input: unknown): ValidationResult<UpiReason> {
  const value = clean(input);
  if (value === null) return fail('INVALID_TYPE');
  if (value === '') return fail('EMPTY');
  const parts = value.split('@');
  if (parts.length !== 2) return fail('INVALID_FORMAT');
  const [handle = '', provider = ''] = parts;
  if (!HANDLE.test(handle)) return fail('INVALID_HANDLE');
  if (!PROVIDER.test(provider)) return fail('INVALID_PROVIDER');
  return ok;
}

/** Shorthand for `validateUpiId(input).valid`. */
export function isValidUpiId(input: unknown): boolean {
  return validateUpiId(input).valid;
}
