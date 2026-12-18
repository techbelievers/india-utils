import { describe, expect, it } from 'vitest';
import {
  gstinCheckCharacter,
  isValidGstin,
  normalizeMobile,
  normalizeVehicleNumber,
  validateGstin,
  validateIfsc,
  validateMobile,
  validatePan,
  validatePincode,
  validateUpiId,
  validateVehicleNumber,
} from '../src';

const all = [
  validateGstin,
  validatePan,
  validateIfsc,
  validateMobile,
  validatePincode,
  validateUpiId,
  validateVehicleNumber,
];

describe('every validator', () => {
  it.each([null, undefined, 42, {}, [], true])('returns INVALID_TYPE for %s', (input) => {
    for (const validate of all) {
      expect(validate(input)).toEqual({ valid: false, reason: 'INVALID_TYPE' });
    }
  });

  it('returns a result without a reason for valid input', () => {
    expect(validatePan('AAACR5055K')).toEqual({ valid: true });
  });

  it('normalizers return null for non-strings', () => {
    expect(normalizeMobile(9876543210)).toBeNull();
    expect(normalizeVehicleNumber(null)).toBeNull();
  });
});

describe('gstinCheckCharacter', () => {
  it('computes the check character of a published GSTIN', () => {
    expect(gstinCheckCharacter('27AAACR5055K1Z')).toBe('7');
    expect(gstinCheckCharacter('27aaacr5055k1z')).toBe('7');
  });

  it('rejects input of the wrong length or with bad characters', () => {
    expect(() => gstinCheckCharacter('27AAACR5055K1')).toThrow();
    expect(() => gstinCheckCharacter('27AAACR5055K1#')).toThrow('Invalid GSTIN character');
  });

  it('accepts every valid state code when the checksum is recomputed', () => {
    for (const code of ['01', '09', '26', '37', '38', '97', '99', '25', '28']) {
      const first14 = `${code}AAACR5055K1Z`;
      expect(isValidGstin(first14 + gstinCheckCharacter(first14))).toBe(true);
    }
  });

  it('catches every single-character change to the check digit', () => {
    const valid = '29AAACI4798L1ZU';
    for (const c of '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ') {
      if (c === 'U') continue;
      expect(validateGstin(valid.slice(0, 14) + c).reason).toBe('INVALID_CHECKSUM');
    }
  });
});

describe('mobile edge cases', () => {
  it('handles tabs and multiple separators', () => {
    expect(normalizeMobile('\t+91  98765-432-10 ')).toBe('+919876543210');
  });
  it('rejects "+" alone', () => {
    expect(validateMobile('+').reason).toBe('INVALID_CHARACTERS');
  });
  it('rejects only separators as EMPTY', () => {
    expect(validateMobile(' - - ').reason).toBe('EMPTY');
  });
});

describe('vehicle edge cases', () => {
  it('accepts every current RTO prefix', () => {
    for (const p of ['JK', 'LA', 'AN', 'LD', 'PY', 'DN', 'OD', 'OR', 'TS']) {
      expect(validateVehicleNumber(`${p}01AB1234`).valid).toBe(true);
    }
  });
  it('rejects a BH number with no letters', () => {
    expect(validateVehicleNumber('22BH1234').reason).toBe('INVALID_FORMAT');
  });
});

describe('other edge cases', () => {
  it('upi handle may be 256 characters but not 257', () => {
    expect(validateUpiId(`${'a'.repeat(256)}@ybl`).valid).toBe(true);
    expect(validateUpiId(`${'a'.repeat(257)}@ybl`).reason).toBe('INVALID_HANDLE');
  });
  it('ifsc is case-insensitive and trimmed', () => {
    expect(validateIfsc('  hdfc0000001 ').valid).toBe(true);
  });
  it('pincode rejects unicode digits', () => {
    expect(validatePincode('४००००१').reason).toBe('INVALID_CHARACTERS');
  });
});
