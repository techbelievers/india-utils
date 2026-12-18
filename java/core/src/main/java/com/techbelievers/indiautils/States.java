package com.techbelievers.indiautils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Reference data for Indian states and union territories, GST state codes, RTO prefixes and PAN
 * holder types. It is loaded from the shared {@code states.json} bundled in the jar.
 */
public final class States {
  private static final List<IndianState> STATES;
  private static final Map<String, IndianState> BY_GST = new HashMap<>();
  private static final Map<String, IndianState> BY_RTO = new HashMap<>();
  private static final Set<String> VALID_GST_CODES = new HashSet<>();
  private static final Map<String, PanHolderType> PAN_TYPES = new HashMap<>();

  static {
    Map<String, Object> data = load();
    List<IndianState> states = new ArrayList<>();
    for (Map<String, Object> s : list(data, "states")) {
      List<String> rto = new ArrayList<>();
      for (Object o : (List<?>) s.get("rtoCodes")) rto.add((String) o);
      IndianState state =
          new IndianState(
              (String) s.get("name"),
              IndianState.Type.valueOf(Inputs.upper((String) s.get("type"))),
              (String) s.get("gstCode"),
              rto);
      states.add(state);
      BY_GST.put(state.gstCode(), state);
      VALID_GST_CODES.add(state.gstCode());
      for (String code : state.rtoCodes()) BY_RTO.put(code, state);
    }
    for (Map<String, Object> o : list(data, "otherGstCodes")) {
      VALID_GST_CODES.add((String) o.get("gstCode"));
    }
    for (Map<String, Object> p : list(data, "panHolderTypes")) {
      String code = (String) p.get("code");
      PAN_TYPES.put(code, new PanHolderType(code, (String) p.get("description")));
    }
    STATES = Collections.unmodifiableList(states);
  }

  private States() {}

  @SuppressWarnings("unchecked")
  private static Map<String, Object> load() {
    try (InputStream in = States.class.getResourceAsStream("states.json")) {
      if (in == null) throw new IllegalStateException("states.json is missing from the classpath");
      return (Map<String, Object>)
          Json.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> list(Map<String, Object> data, String key) {
    return (List<Map<String, Object>>) data.get(key);
  }

  /** All 36 states and union territories, in GST state code order. */
  public static List<IndianState> getStates() {
    return STATES;
  }

  /** Finds a state by its GST state code, e.g. "27" or "7". */
  public static Optional<IndianState> byGstCode(String code) {
    if (code == null) return Optional.empty();
    String c = code.strip();
    return Optional.ofNullable(BY_GST.get(c.length() == 1 ? "0" + c : c));
  }

  /** Finds a state by its vehicle RTO prefix, e.g. "MH". Legacy prefixes work too. */
  public static Optional<IndianState> byRtoCode(String code) {
    if (code == null) return Optional.empty();
    return Optional.ofNullable(BY_RTO.get(Inputs.upper(code.strip())));
  }

  /**
   * True if the code can be the first two digits of a GSTIN. This covers every state and UT, plus
   * 97 (Other Territory), 99 (Centre Jurisdiction) and the legacy codes 25 and 28.
   */
  public static boolean isValidGstStateCode(String code) {
    return code != null && VALID_GST_CODES.contains(code);
  }

  /** Describes the PAN holder type for the given letter, e.g. "C" → Company. */
  public static Optional<PanHolderType> panHolderType(String code) {
    if (code == null) return Optional.empty();
    return Optional.ofNullable(PAN_TYPES.get(Inputs.upper(code)));
  }
}
