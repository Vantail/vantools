package com.vantail.common;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SemverTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "0.0.0",
        "1.2.3",
        "10.20.30",
        "1.0.0-alpha",
        "1.0.0-alpha.1",
        "1.0.0-0.3.7",
        "1.0.0+20130313144700",
        "1.0.0-beta+exp.sha.5114f85"
      })
  void patternMatchesValidSemVer(String version) {
    assertTrue(Semver.PATTERN.matcher(version).matches());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "1",
        "1.2",
        "v1.2.3",
        "01.2.3",
        "1.02.3",
        "1.2.3.4",
        "1.2.3-",
        "1.2.3+",
        "1.2.x",
        "1.2.3 4",
        "1.2.3-alpha..1"
      })
  void patternRejectsInvalidSemVer(String version) {
    assertFalse(Semver.PATTERN.matcher(version).matches());
  }
}
