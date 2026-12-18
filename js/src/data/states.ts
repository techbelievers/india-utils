import { DATA } from './generated';
import type { IndianState, PanHolderType } from './types';

export type { IndianState, PanHolderType, OtherGstCode, ReferenceData } from './types';

const byGst = new Map<string, IndianState>(DATA.states.map((s) => [s.gstCode, s]));
const byRto = new Map<string, IndianState>(
  DATA.states.flatMap((s) => s.rtoCodes.map((c) => [c, s] as [string, IndianState])),
);
const validGstCodes = new Set<string>([
  ...DATA.states.map((s) => s.gstCode),
  ...DATA.otherGstCodes.map((c) => c.gstCode),
]);
const panTypes = new Map<string, PanHolderType>(DATA.panHolderTypes.map((p) => [p.code, p]));

/** All 36 states and union territories, in GST state code order. */
export function getStates(): readonly IndianState[] {
  return DATA.states;
}

/** Looks up a state by its two-digit GST state code, e.g. "27" → Maharashtra. */
export function getStateByGstCode(code: string): IndianState | undefined {
  return byGst.get(code.trim().padStart(2, '0'));
}

/** Looks up a state by its vehicle RTO prefix, e.g. "MH" → Maharashtra. Legacy prefixes work too. */
export function getStateByRtoCode(code: string): IndianState | undefined {
  return byRto.get(code.trim().toUpperCase());
}

/**
 * True if the code may appear as the first two digits of a GSTIN. This covers every
 * state and UT, plus 97 (Other Territory), 99 (Centre Jurisdiction) and the legacy codes 25 and 28.
 */
export function isValidGstStateCode(code: string): boolean {
  return validGstCodes.has(code);
}

/** Describes the PAN holder type for the 4th character of a PAN, e.g. "C" → Company. */
export function getPanHolderType(code: string): PanHolderType | undefined {
  return panTypes.get(code.toUpperCase());
}
