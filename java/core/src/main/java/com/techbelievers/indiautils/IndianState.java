package com.techbelievers.indiautils;

import java.util.List;

/**
 * A state or union territory of India.
 *
 * @param name official name, e.g. "Maharashtra"
 * @param type whether it is a state or a union territory
 * @param gstCode two-digit GST state code, e.g. "27"
 * @param rtoCodes vehicle registration prefixes; the first is current, the others are legacy
 */
public record IndianState(String name, Type type, String gstCode, List<String> rtoCodes) {

  /** State or union territory. */
  public enum Type {
    /** A state. */
    STATE,
    /** A union territory. */
    UT
  }

  /** Makes {@code rtoCodes} an unmodifiable copy. */
  public IndianState {
    rtoCodes = List.copyOf(rtoCodes);
  }
}
