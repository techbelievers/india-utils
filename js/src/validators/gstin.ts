import { getPanHolderType, isValidGstStateCode } from '../data/states';
import { clean, fail, ok, type CommonReason, type ValidationResult } from '../types';

export type GstinReason =
  | CommonReason
  | 'INVALID_LENGTH'
  | 'INVALID_FORMAT'
  | 'INVALID_STATE_CODE'
  | 'INVALID_PAN'
  | 'INVALID_CHECKSUM';

const CHARS = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ';
// 2-digit state code, 10-char PAN, entity number (1-9 or A-Z), 'Z', check character.
const GSTIN = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$/;

/**
 * Computes the GSTIN check character for the first 14 characters, using the GSTN
 * mod-36 algorithm. Factors alternate 1, 2, 1, 2, … from the left. Each product is
 * split into quotient + remainder of 36 and added up. The check character is
 * (36 - sum mod 36) mod 36.
 *
 * @throws {Error} if `first14` is not 14 characters from [0-9A-Z].
 */
export function gstinCheckCharacter(first14: string): string {
  const value = first14.toUpperCase();
  if (value.length !== 14) throw new Error('Expected the first 14 characters of a GSTIN');
  let sum = 0;
  for (let i = 0; i < 14; i++) {
    const code = CHARS.indexOf(value.charAt(i));
    if (code < 0) throw new Error(`Invalid GSTIN character: ${value.charAt(i)}`);
    const product = code * (i % 2 === 0 ? 1 : 2);
    sum += Math.floor(product / 36) + (product % 36);
  }
  return CHARS.charAt((36 - (sum % 36)) % 36);
}

/**
 * Validates the format of a GSTIN (15 characters): state code + PAN + entity number + 'Z' +
 * check character. Checks that the state code is valid, the PAN holder type is valid and the check digit matches.
 * Input is trimmed and case-insensitive. Format only: this does not check that the GSTIN is
 * registered.
 */
export function validateGstin(input: unknown): ValidationResult<GstinReason> {
  const value = clean(input);
  if (value === null) return fail('INVALID_TYPE');
  if (value === '') return fail('EMPTY');
  const gstin = value.toUpperCase();
  if (gstin.length !== 15) return fail('INVALID_LENGTH');
  if (!GSTIN.test(gstin)) return fail('INVALID_FORMAT');
  if (!isValidGstStateCode(gstin.slice(0, 2))) return fail('INVALID_STATE_CODE');
  if (!getPanHolderType(gstin.charAt(5))) return fail('INVALID_PAN');
  if (gstinCheckCharacter(gstin.slice(0, 14)) !== gstin.charAt(14)) return fail('INVALID_CHECKSUM');
  return ok;
}

/** Shorthand for `validateGstin(input).valid`. */
export function isValidGstin(input: unknown): boolean {
  return validateGstin(input).valid;
}
