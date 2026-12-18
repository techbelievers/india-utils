import { getStateByRtoCode } from '../data/states';
import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type VehicleReason =
  | CommonReason
  | 'INVALID_FORMAT'
  | 'INVALID_STATE_CODE'
  | 'INVALID_DISTRICT_CODE'
  | 'INVALID_NUMBER'
  | 'INVALID_YEAR';

// State plates: MH 12 AB 1234, DL 3C AB 1234 or KA 01 A 1234. The series has 0-3 letters.
const STANDARD = /^([A-Z]{2})(\d{1,2})([A-Z]{0,3})(\d{4})$/;
// Bharat series: YY BH 1234 AB. The letters skip I and O.
const BH = /^(\d{2})BH(\d{4})([A-HJ-NP-Z]{1,2})$/;
const BH_FIRST_YEAR = 21;

type Parsed = { ok: true; normalized: string } | { ok: false; reason: VehicleReason };

function parse(input: unknown): Parsed {
  const value = clean(input);
  if (value === null) return { ok: false, reason: 'INVALID_TYPE' };
  const s = value.replace(/[\s-]/g, '').toUpperCase();
  if (s === '') return { ok: false, reason: 'EMPTY' };

  if (/^\d{2}BH/.test(s)) {
    const m = BH.exec(s);
    if (!m) return { ok: false, reason: 'INVALID_FORMAT' };
    if (Number(m[1]) < BH_FIRST_YEAR) return { ok: false, reason: 'INVALID_YEAR' };
    if (m[2] === '0000') return { ok: false, reason: 'INVALID_NUMBER' };
    return { ok: true, normalized: s };
  }

  const m = STANDARD.exec(s);
  if (!m) return { ok: false, reason: 'INVALID_FORMAT' };
  if (!getStateByRtoCode(m[1] ?? '')) return { ok: false, reason: 'INVALID_STATE_CODE' };
  if (Number(m[2]) === 0) return { ok: false, reason: 'INVALID_DISTRICT_CODE' };
  if (m[4] === '0000') return { ok: false, reason: 'INVALID_NUMBER' };
  return { ok: true, normalized: s };
}

/**
 * Validates an Indian vehicle registration number, either a state plate (MH12AB1234) or the
 * Bharat series (22BH1234AB). Spaces and dashes are ignored and case does not matter.
 */
export function validateVehicleNumber(input: unknown): ValidationResult<VehicleReason> {
  const parsed = parse(input);
  return parsed.ok ? ok : fail(parsed.reason);
}

/** Shorthand for `validateVehicleNumber(input).valid`. */
export function isValidVehicleNumber(input: unknown): boolean {
  return parse(input).ok;
}

/** Returns the number in upper case with spaces and dashes removed. Returns `null` if it is invalid. */
export function normalizeVehicleNumber(input: unknown): string | null {
  const parsed = parse(input);
  return parsed.ok ? parsed.normalized : null;
}
