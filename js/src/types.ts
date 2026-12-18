/**
 * Result of a validator. `reason` is a stable, machine-readable code that is
 * identical in the TypeScript and Java implementations.
 */
export type ValidationResult<R extends string = string> =
  | { readonly valid: true; readonly reason?: undefined }
  | { readonly valid: false; readonly reason: R };

/** Reasons shared by every validator. */
export type CommonReason = 'EMPTY' | 'INVALID_TYPE';

/** @internal */
export const ok = { valid: true } as const;

/** @internal */
export function fail<R extends string>(reason: R): ValidationResult<R> {
  return { valid: false, reason };
}

/**
 * Trims a string input. Returns null for non-strings so validators can report
 * INVALID_TYPE, and '' for blank strings so they can report EMPTY.
 * @internal
 */
export function clean(input: unknown): string | null {
  return typeof input === 'string' ? input.trim() : null;
}
