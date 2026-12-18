/** A decimal number split into parts, kept as strings so no precision is lost. @internal */
export interface Decimal {
  negative: boolean;
  int: string;
  frac: string;
}

/** Numbers can be given as number, bigint or a plain decimal string such as "-1234.50". */
export type NumericInput = number | bigint | string;

const DECIMAL = /^(-)?(\d+)(?:\.(\d+))?$/;

/** @internal */
export function parseDecimal(value: NumericInput): Decimal {
  let text: string;
  if (typeof value === 'bigint') {
    text = value.toString();
  } else if (typeof value === 'number') {
    if (!Number.isFinite(value)) throw new RangeError(`Not a finite number: ${value}`);
    if (Math.abs(value) >= 1e21) throw new RangeError('Number too large; pass a string or bigint');
    text = String(value);
    if (text.includes('e')) text = value.toFixed(20).replace(/\.?0+$/, '');
  } else if (typeof value === 'string') {
    text = value.trim();
  } else {
    throw new TypeError('Expected a number, bigint or numeric string');
  }
  const m = DECIMAL.exec(text);
  if (!m) throw new TypeError(`Not a plain decimal number: "${String(value)}"`);
  const int = (m[2] ?? '0').replace(/^0+(?=\d)/, '');
  return { negative: m[1] === '-', int, frac: m[3] ?? '' };
}

/** Adds one to a string of digits. @internal */
function incrementDigits(digits: string): string {
  const arr = digits.split('');
  for (let i = arr.length - 1; i >= 0; i--) {
    if (arr[i] === '9') {
      arr[i] = '0';
    } else {
      arr[i] = String(Number(arr[i]) + 1);
      return arr.join('');
    }
  }
  return '1' + arr.join('');
}

/** Rounds the magnitude half-up (half away from zero) to `digits` fraction digits. @internal */
export function roundHalfUp(d: Decimal, digits: number): Decimal {
  if (!Number.isInteger(digits) || digits < 0 || digits > 20) {
    throw new RangeError('fractionDigits must be an integer from 0 to 20');
  }
  let frac = d.frac;
  let int = d.int;
  if (frac.length <= digits) {
    frac = frac.padEnd(digits, '0');
  } else {
    const roundUp = (frac.charAt(digits) || '0') >= '5';
    let joined = int + frac.slice(0, digits);
    if (roundUp) joined = incrementDigits(joined);
    int = joined.slice(0, joined.length - digits) || '0';
    frac = joined.slice(joined.length - digits);
  }
  return { negative: d.negative, int, frac };
}

/** True if every digit is zero. @internal */
export function isZero(d: Decimal): boolean {
  return /^0*$/.test(d.int + d.frac);
}

/** Groups an integer digit string Indian style: last 3 digits, then groups of 2. @internal */
export function groupIndian(int: string): string {
  if (int.length <= 3) return int;
  const last3 = int.slice(-3);
  const rest = int.slice(0, -3);
  return rest.replace(/\B(?=(\d{2})+$)/g, ',') + ',' + last3;
}
