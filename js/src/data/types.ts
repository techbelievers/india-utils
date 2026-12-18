/** A state or union territory of India. */
export interface IndianState {
  /** Official name, e.g. "Maharashtra". */
  name: string;
  /** Whether this is a state or a union territory. */
  type: 'state' | 'ut';
  /** Two-digit GST state code, e.g. "27". */
  gstCode: string;
  /** Vehicle registration (RTO) prefixes. The first is current; others are legacy. */
  rtoCodes: string[];
}

export interface OtherGstCode {
  gstCode: string;
  name: string;
}

export interface PanHolderType {
  code: string;
  description: string;
}

export interface ReferenceData {
  states: IndianState[];
  otherGstCodes: OtherGstCode[];
  panHolderTypes: PanHolderType[];
}
