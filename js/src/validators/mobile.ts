import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type MobileReason =
  | CommonReason
  | 'INVALID_CHARACTERS'
  | 'INVALID_COUNTRY_CODE'
  | 'INVALID_LENGTH'
  | 'INVALID_START_DIGIT';

type Parsed = { ok: true; digits: string } | { ok: false; reason: MobileReason };

function parse(input: unknown): Parsed {
  const value = clean(input);
  if (value === null) return { ok: false, reason: 'INVALID_TYPE' };
  const s = value.replace(/[\s-]/g, '');
  if (s === '') return { ok: false, reason: 'EMPTY' };
  if (!/^\+?\d+$/.test(s)) return { ok: false, reason: 'INVALID_CHARACTERS' };
  let digits: string;
  if (s.startsWith('+')) {
    if (!s.startsWith('+91')) return { ok: false, reason: 'INVALID_COUNTRY_CODE' };
    digits = s.slice(3);
  } else if (s.length === 12 && s.startsWith('91')) {
    digits = s.slice(2);
  } else if (s.length === 11 && s.startsWith('0')) {
    digits = s.slice(1);
  } else {
    digits = s;
  }
  if (digits.length !== 10) return { ok: false, reason: 'INVALID_LENGTH' };
  if (!/^[6-9]/.test(digits)) return { ok: false, reason: 'INVALID_START_DIGIT' };
  return { ok: true, digits };
}

/**
 * Validates an Indian mobile number: 10 digits starting with 6-9. An optional +91, 91 or 0
 * prefix is accepted, and spaces and dashes are ignored.
 */
export function validateMobile(input: unknown): ValidationResult<MobileReason> {
  const parsed = parse(input);
  return parsed.ok ? ok : fail(parsed.reason);
}

/** Shorthand for `validateMobile(input).valid`. */
export function isValidMobile(input: unknown): boolean {
  return parse(input).ok;
}

/** Normalises a valid mobile number to E.164 form (`+91XXXXXXXXXX`). Returns `null` if it is invalid. */
export function normalizeMobile(input: unknown): string | null {
  const parsed = parse(input);
  return parsed.ok ? `+91${parsed.digits}` : null;
}
