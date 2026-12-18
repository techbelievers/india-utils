package com.techbelievers.indiautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JsonTest {
  @Test
  void parsesAllValueTypes() {
    Object v =
        Json.parse(
            "{\"a\": [1, -2.5e1, true, false, null], \"b\": \"x\\n\\t\\\"\\\\\\/\\u20b9\\b\\f\\r\","
                + " \"c\": {}, \"d\": []}");
    Map<?, ?> m = (Map<?, ?>) v;
    List<?> a = (List<?>) m.get("a");
    assertEquals(new BigDecimal("1"), a.get(0));
    assertEquals(new BigDecimal("-2.5e1"), a.get(1));
    assertEquals(Boolean.TRUE, a.get(2));
    assertEquals(Boolean.FALSE, a.get(3));
    assertEquals(null, a.get(4));
    assertEquals("x\n\t\"\\/₹\b\f\r", m.get("b"));
    assertEquals(Map.of(), m.get("c"));
    assertEquals(List.of(), m.get("d"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "{",
        "[1,",
        "\"abc",
        "\"\\x\"",
        "\"\\u12\"",
        "tru",
        "{} x",
        "{\"a\" 1}",
        "-",
        "#",
        "\"\\"
      })
  void rejectsMalformedInput(String text) {
    assertThrows(IllegalArgumentException.class, () -> Json.parse(text));
  }
}
