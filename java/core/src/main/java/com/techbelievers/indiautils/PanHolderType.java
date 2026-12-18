package com.techbelievers.indiautils;

/**
 * A PAN holder type, given by the 4th character of a PAN.
 *
 * @param code the letter, e.g. "C"
 * @param description e.g. "Company"
 */
public record PanHolderType(String code, String description) {}
