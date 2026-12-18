package com.techbelievers.indiautils;

import java.util.Locale;

/** Small input helpers shared by the validators. */
final class Inputs {
  private Inputs() {}

  /** Strips surrounding whitespace; returns "" for null. */
  static String clean(String input) {
    return input == null ? "" : input.strip();
  }

  static String upper(String s) {
    return s.toUpperCase(Locale.ROOT);
  }

  /** Removes whitespace and dashes anywhere in the string. */
  static String removeSeparators(String s) {
    return s.replaceAll("[\\s-]", "");
  }
}
