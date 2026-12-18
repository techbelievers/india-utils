/**
 * India Utils: validate and format Indian data. Zero dependencies; works in browsers and Node.
 * @packageDocumentation
 */
export type { ValidationResult, CommonReason } from './types';

export {
  validateGstin,
  isValidGstin,
  gstinCheckCharacter,
  type GstinReason,
} from './validators/gstin';
export { validatePan, isValidPan, type PanReason } from './validators/pan';
export { validateIfsc, isValidIfsc, type IfscReason } from './validators/ifsc';
export {
  validateMobile,
  isValidMobile,
  normalizeMobile,
  type MobileReason,
} from './validators/mobile';
export { validatePincode, isValidPincode, type PincodeReason } from './validators/pincode';
export { validateUpiId, isValidUpiId, type UpiReason } from './validators/upi';
export {
  validateVehicleNumber,
  isValidVehicleNumber,
  normalizeVehicleNumber,
  type VehicleReason,
} from './validators/vehicle';

export {
  formatIndianNumber,
  formatRupees,
  type FormatOptions,
  type RupeeOptions,
  type NumericInput,
} from './format/number';
export { numberToWords, rupeesToWords } from './format/words';
export { formatIndianShort, type ShortOptions } from './format/short';

export {
  getStates,
  getStateByGstCode,
  getStateByRtoCode,
  isValidGstStateCode,
  getPanHolderType,
  type IndianState,
  type PanHolderType,
  type OtherGstCode,
  type ReferenceData,
} from './data/states';
