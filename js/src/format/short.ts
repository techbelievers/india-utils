import { groupIndian } from './decimal';

export interface ShortOptions {
  /** "short" → "1.25 Cr", "1.5 L", "45 K" (default). "long" → "1.25 crore", "1.5 lakh", "45 thousand". */
  style?: 'short' | 'long';
}

const UNITS = [
  { size: 10_000_000n, short: 'Cr', long: 'crore' },
  { size: 100_000n, short: 'L', long: 'lakh' },
  { size: 1_000n, short: 'K', long: 'thousand' },
] as const;

/**
 * Formats an integer compactly in Indian units, with up to 2 decimals (rounded half-up).
 *
 * @example formatIndianShort(12500000) // "1.25 Cr"
 * @example formatIndianShort(150000, { style: 'long' }) // "1.5 lakh"
 */
export function formatIndianShort(value: number | bigint, options: ShortOptions = {}): string {
  if (typeof value === 'number' && !Number.isSafeInteger(value)) {
    throw new RangeError('Expected a safe integer or a bigint');
  }
  const n = BigInt(value);
  const sign = n < 0n ? '-' : '';
  const abs = n < 0n ? -n : n;
  let index = UNITS.findIndex((u) => abs >= u.size);
  if (index < 0) return sign + abs.toString();

  // Scaled by 100 and rounded half-up. If rounding reaches the next unit, move up to it.
  let unit = UNITS[index] as (typeof UNITS)[number];
  let scaled = (abs * 100n + unit.size / 2n) / unit.size;
  while (index > 0) {
    const bigger = UNITS[index - 1] as (typeof UNITS)[number];
    if (scaled < (bigger.size / unit.size) * 100n) break;
    index -= 1;
    unit = bigger;
    scaled = (abs * 100n + unit.size / 2n) / unit.size;
  }
  const whole = groupIndian((scaled / 100n).toString());
  const frac = (scaled % 100n).toString().padStart(2, '0').replace(/0+$/, '');
  const label = options.style === 'long' ? unit.long : unit.short;
  return `${sign}${whole}${frac ? '.' + frac : ''} ${label}`;
}
