import { describe, expect, it } from 'vitest';
import {
  getPanHolderType,
  getStateByGstCode,
  getStateByRtoCode,
  getStates,
  isValidGstStateCode,
} from '../src';

describe('reference data', () => {
  it('has 28 states and 8 union territories', () => {
    const states = getStates();
    expect(states.filter((s) => s.type === 'state')).toHaveLength(28);
    expect(states.filter((s) => s.type === 'ut')).toHaveLength(8);
  });
  it('has unique GST codes and RTO codes', () => {
    const gst = getStates().map((s) => s.gstCode);
    const rto = getStates().flatMap((s) => s.rtoCodes);
    expect(new Set(gst).size).toBe(gst.length);
    expect(new Set(rto).size).toBe(rto.length);
  });
  it('looks up by GST code and RTO code', () => {
    expect(getStateByGstCode('27')?.name).toBe('Maharashtra');
    expect(getStateByGstCode('7')?.name).toBe('Delhi');
    expect(getStateByRtoCode('ka')?.gstCode).toBe('29');
    expect(getStateByRtoCode('TG')?.name).toBe('Telangana');
    expect(getStateByGstCode('40')).toBeUndefined();
    expect(getStateByRtoCode('XX')).toBeUndefined();
  });
  it('treats special and legacy GST codes as valid', () => {
    expect(isValidGstStateCode('97')).toBe(true);
    expect(isValidGstStateCode('99')).toBe(true);
    expect(isValidGstStateCode('00')).toBe(false);
  });
  it('describes PAN holder types', () => {
    expect(getPanHolderType('c')?.description).toBe('Company');
    expect(getPanHolderType('Z')).toBeUndefined();
  });
});
