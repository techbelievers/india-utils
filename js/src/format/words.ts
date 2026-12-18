import { isZero, parseDecimal, roundHalfUp, type NumericInput } from './decimal';

const ONES = [
  'zero',
  'one',
  'two',
  'three',
  'four',
  'five',
  'six',
  'seven',
  'eight',
  'nine',
  'ten',
  'eleven',
  'twelve',
  'thirteen',
  'fourteen',
  'fifteen',
  'sixteen',
  'seventeen',
  'eighteen',
  'nineteen',
];
const TENS = ['', '', 'twenty', 'thirty', 'forty', 'fifty', 'sixty', 'seventy', 'eighty', 'ninety'];

function below100(n: number): string {
  if (n < 20) return ONES[n] as string;
  const unit = n % 10;
  return (TENS[Math.floor(n / 10)] as string) + (unit ? ' ' + ONES[unit] : '');
}

function below1000(n: number): string {
  const parts: string[] = [];
  if (n >= 100) parts.push(`${ONES[Math.floor(n / 100)]} hundred`);
  if (n % 100) parts.push(below100(n % 100));
  return parts.join(' ');
}

function positiveWords(n: bigint): string {
  const parts: string[] = [];
  const crore = n / 10_000_000n;
  let rest = n % 10_000_000n;
  if (crore > 0n) parts.push(`${positiveWords(crore)} crore`);
  const lakh = Number(rest / 100_000n);
  rest %= 100_000n;
  if (lakh) parts.push(`${below100(lakh)} lakh`);
  const thousand = Number(rest / 1000n);
  const hundreds = Number(rest % 1000n);
  if (thousand) parts.push(`${below100(thousand)} thousand`);
  if (hundreds) parts.push(below1000(hundreds));
  return parts.join(' ');
}

function toBigInt(n: number | bigint): bigint {
  if (typeof n === 'bigint') return n;
  if (typeof n !== 'number' || !Number.isSafeInteger(n)) {
    throw new RangeError('Expected a safe integer or a bigint');
  }
  return BigInt(n);
}

/**
 * Spells out an integer in words using the Indian system (thousand, lakh, crore).
 * Values above 99 crore repeat "crore": 10^12 → "one lakh crore".
 *
 * @example numberToWords(1250000) // "twelve lakh fifty thousand"
 */
export function numberToWords(value: number | bigint): string {
  const n = toBigInt(value);
  if (n === 0n) return 'zero';
  if (n < 0n) return `minus ${positiveWords(-n)}`;
  return positiveWords(n);
}

/**
 * Spells out a rupee amount, rounded half-up to paise.
 *
 * @example rupeesToWords(1234.5) // "one thousand two hundred thirty four rupees and fifty paise"
 */
export function rupeesToWords(value: NumericInput): string {
  const d = roundHalfUp(parseDecimal(value), 2);
  const rupees = BigInt(d.int);
  const paise = Number(d.frac);
  const parts: string[] = [];
  if (rupees > 0n || paise === 0) {
    parts.push(`${numberToWords(rupees)} ${rupees === 1n ? 'rupee' : 'rupees'}`);
  }
  if (paise > 0) parts.push(`${numberToWords(paise)} ${paise === 1 ? 'paisa' : 'paise'}`);
  const text = parts.join(' and ');
  return d.negative && !isZero(d) ? `minus ${text}` : text;
}
