package com.vantail.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidateTest {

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
  void isSemverAcceptsValidSemVer(String version) {
    assertDoesNotThrow(() -> new Validate<>("Version", version).isSemver());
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
  void isSemverRejectsInvalidSemVer(String version) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>("Version", version).isSemver());

    assertEquals("Version must be a valid SemVer version!", error.getMessage());
  }
}
