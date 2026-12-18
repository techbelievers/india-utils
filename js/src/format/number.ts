import { groupIndian, isZero, parseDecimal, roundHalfUp, type NumericInput } from './decimal';

export type { NumericInput } from './decimal';

export interface FormatOptions {
  /**
   * Number of fraction digits, rounded half-up (away from zero).
   * When omitted, the fraction digits of the input are kept as they are.
   */
  fractionDigits?: number;
}

export interface RupeeOptions {
  /** Number of fraction digits (default 2). */
  fractionDigits?: number;
  /** Currency symbol (default "₹"). Use "Rs. " or "" if you need to. */
  symbol?: string;
}

function format(value: NumericInput, fractionDigits: number | undefined): [string, boolean] {
  let d = parseDecimal(value);
  if (fractionDigits !== undefined) d = roundHalfUp(d, fractionDigits);
  const body = groupIndian(d.int) + (d.frac ? '.' + d.frac : '');
  return [body, d.negative && !isZero(d)];
}

/**
 * Formats a number with Indian digit grouping (lakh/crore): 1234567 → "12,34,567".
 * Strings are not converted to floating point, so large or exact values work too.
 *
 * @example formatIndianNumber(1234567.891, { fractionDigits: 2 }) // "12,34,567.89"
 */
export function formatIndianNumber(value: NumericInput, options: FormatOptions = {}): string {
  const [body, negative] = format(value, options.fractionDigits);
  return (negative ? '-' : '') + body;
}

/**
 * Formats an amount in rupees: 1234567.5 → "₹12,34,567.50".
 *
 * @example formatRupees(-1500) // "-₹1,500.00"
 */
export function formatRupees(value: NumericInput, options: RupeeOptions = {}): string {
  const { fractionDigits = 2, symbol = '₹' } = options;
  const [body, negative] = format(value, fractionDigits);
  return (negative ? '-' : '') + symbol + body;
}
