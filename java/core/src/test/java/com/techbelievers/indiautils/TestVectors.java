package com.techbelievers.indiautils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Loads /data/test-vectors.json, the same file the TypeScript suite uses. Published as part of the
 * core test-jar so the Spring Boot starter tests use the same vectors.
 */
public final class TestVectors {
  private TestVectors() {}

  static final Map<String, Object> ROOT = load();

  @SuppressWarnings("unchecked")
  private static Map<String, Object> load() {
    String path = System.getProperty("indiautils.testVectors", "../../data/test-vectors.json");
    try {
      return (Map<String, Object>)
          Json.parse(Files.readString(Path.of(path), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @SuppressWarnings("unchecked")
  public static Map<String, List<Map<String, Object>>> validators() {
    return (Map<String, List<Map<String, Object>>>) ROOT.get("validators");
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cases(String key) {
    return (List<Map<String, Object>>) ROOT.get(key);
  }

  @SuppressWarnings("unchecked")
  public static List<String> strings(String key) {
    return (List<String>) ROOT.get(key);
  }
}
