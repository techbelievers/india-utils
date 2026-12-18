import { describe, expect, it } from 'vitest';
import {
  formatIndianNumber,
  formatIndianShort,
  formatRupees,
  numberToWords,
  rupeesToWords,
} from '../src';

describe('formatIndianNumber with number and bigint input', () => {
  it('formats numbers', () => {
    expect(formatIndianNumber(1234567)).toBe('12,34,567');
    expect(formatIndianNumber(1234567.5, { fractionDigits: 2 })).toBe('12,34,567.50');
    expect(formatIndianNumber(-0)).toBe('0');
    expect(formatIndianNumber(1.005, { fractionDigits: 2 })).toBe('1.01');
  });
  it('formats very small numbers that print in exponent form', () => {
    expect(formatIndianNumber(1e-7)).toBe('0.0000001');
    expect(formatIndianNumber(1e-7, { fractionDigits: 2 })).toBe('0.00');
  });
  it('formats bigint beyond Number precision', () => {
    expect(formatIndianNumber(12345678901234567890n)).toBe('1,23,45,67,89,01,23,45,67,890');
  });
  it('rejects bad numbers and options', () => {
    expect(() => formatIndianNumber(Number.NaN)).toThrow(RangeError);
    expect(() => formatIndianNumber(Infinity)).toThrow(RangeError);
    expect(() => formatIndianNumber(1e21)).toThrow(RangeError);
    expect(() => formatIndianNumber(1, { fractionDigits: -1 })).toThrow(RangeError);
    expect(() => formatIndianNumber(1, { fractionDigits: 1.5 })).toThrow(RangeError);
    expect(() => formatIndianNumber(null as unknown as number)).toThrow(TypeError);
  });
});

describe('formatRupees options', () => {
  it('supports a custom symbol and fraction digits', () => {
    expect(formatRupees(1500, { symbol: 'Rs. ' })).toBe('Rs. 1,500.00');
    expect(formatRupees('1234567.49', { fractionDigits: 0 })).toBe('₹12,34,567');
  });
});

describe('numberToWords', () => {
  it('accepts bigint', () => {
    expect(numberToWords(10n ** 14n)).toBe('one crore crore');
  });
  it('rejects fractions and unsafe integers', () => {
    expect(() => numberToWords(1.5)).toThrow(RangeError);
    expect(() => numberToWords(2 ** 53)).toThrow(RangeError);
  });
  it('rupeesToWords handles negative zero after rounding', () => {
    expect(rupeesToWords('-0.001')).toBe('zero rupees');
  });
});

describe('formatIndianShort', () => {
  it('accepts bigint and rejects fractions', () => {
    expect(formatIndianShort(25_000_000_000n)).toBe('2,500 Cr');
    expect(() => formatIndianShort(1.5)).toThrow(RangeError);
  });
});
