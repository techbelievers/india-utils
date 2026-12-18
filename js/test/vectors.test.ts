/**
 * Runs every case in /data/test-vectors.json. The Java suite runs the same file, so both
 * implementations have to agree.
 */
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import * as lib from '../src';
import type { ValidationResult } from '../src';

interface ValidatorCase {
  input: string;
  valid: boolean;
  reason?: string;
  normalized?: string | null;
  note?: string;
}

const vectors = JSON.parse(
  readFileSync(new URL('../../data/test-vectors.json', import.meta.url), 'utf8'),
) as {
  validators: Record<string, ValidatorCase[]>;
  formatIndianNumber: { input: string; fractionDigits?: number; expected: string }[];
  formatInvalidInputs: string[];
  formatRupees: { input: string; expected: string }[];
  numberToWords: { input: number; expected: string }[];
  rupeesToWords: { input: string; expected: string }[];
  formatIndianShort: { input: number; expected: string; expectedLong: string }[];
};

const validators: Record<
  string,
  {
    validate: (s: unknown) => ValidationResult;
    isValid: (s: unknown) => boolean;
    normalize?: (s: unknown) => string | null;
  }
> = {
  gstin: { validate: lib.validateGstin, isValid: lib.isValidGstin },
  pan: { validate: lib.validatePan, isValid: lib.isValidPan },
  ifsc: { validate: lib.validateIfsc, isValid: lib.isValidIfsc },
  mobile: {
    validate: lib.validateMobile,
    isValid: lib.isValidMobile,
    normalize: lib.normalizeMobile,
  },
  pincode: { validate: lib.validatePincode, isValid: lib.isValidPincode },
  upi: { validate: lib.validateUpiId, isValid: lib.isValidUpiId },
  vehicle: {
    validate: lib.validateVehicleNumber,
    isValid: lib.isValidVehicleNumber,
    normalize: lib.normalizeVehicleNumber,
  },
};

describe('shared test vectors', () => {
  it('has an implementation for every validator in the vectors file', () => {
    expect(Object.keys(vectors.validators).sort()).toEqual(Object.keys(validators).sort());
  });

  for (const [name, cases] of Object.entries(vectors.validators)) {
    describe(name, () => {
      const v = validators[name];
      if (!v) return;
      it.each(cases)('$input → valid=$valid $reason', (c) => {
        const result = v.validate(c.input);
        expect(result.valid).toBe(c.valid);
        expect(result.reason).toBe(c.valid ? undefined : c.reason);
        expect(v.isValid(c.input)).toBe(c.valid);
        if ('normalized' in c && v.normalize) expect(v.normalize(c.input)).toBe(c.normalized);
      });
    });
  }

  it.each(vectors.formatIndianNumber)('formatIndianNumber($input, $fractionDigits)', (c) => {
    const opts = c.fractionDigits === undefined ? {} : { fractionDigits: c.fractionDigits };
    expect(lib.formatIndianNumber(c.input, opts)).toBe(c.expected);
  });

  it.each(vectors.formatInvalidInputs)('formatIndianNumber rejects "%s"', (input) => {
    expect(() => lib.formatIndianNumber(input)).toThrow(TypeError);
  });

  it.each(vectors.formatRupees)('formatRupees($input)', (c) => {
    expect(lib.formatRupees(c.input)).toBe(c.expected);
  });

  it.each(vectors.numberToWords)('numberToWords($input)', (c) => {
    expect(lib.numberToWords(c.input)).toBe(c.expected);
  });

  it.each(vectors.rupeesToWords)('rupeesToWords($input)', (c) => {
    expect(lib.rupeesToWords(c.input)).toBe(c.expected);
  });

  it.each(vectors.formatIndianShort)('formatIndianShort($input)', (c) => {
    expect(lib.formatIndianShort(c.input)).toBe(c.expected);
    expect(lib.formatIndianShort(c.input, { style: 'long' })).toBe(c.expectedLong);
  });
});
