package com.vantail.common;

import java.util.regex.Pattern;

/**
 * Holds the regular expression that matches a SemVer 2.0 version string.
 */
public final class Semver {

  /**
   * The compiled regular expression for a SemVer 2.0 version string.
   *
   * <p>The pattern matches a major, minor, and patch number, an optional
   * pre-release suffix, and optional build metadata.
   */
  public static final Pattern PATTERN = Pattern.compile(
    "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)"
      + "(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)"
      + "(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?"
      + "(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?"
  );

  /**
   * Prevents instantiation.
   */
  private Semver() {}
}
