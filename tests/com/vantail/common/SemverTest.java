package com.vantail.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SemverTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "0.0.0",
        "1.2.3",
        "10.20.30",
        "99999999999999999999999.999999999999999999.99999999999999999",
        "1.0.0-0",
        "1.0.0-alpha",
        "1.0.0-alpha.1",
        "1.0.0-alpha.beta",
        "1.0.0-beta",
        "1.0.0-rc.1",
        "1.0.0-0.3.7",
        "1.0.0-x.7.z.92",
        "1.0.0-x-y-z.--",
        "1.0.0-01a",
        "1.0.0-a01",
        "1.0.0-0A.is.legal",
        "1.0.0+001",
        "1.0.0+20130313144700",
        "1.0.0+21AF26D3----117B344092BD",
        "1.0.0-alpha+001",
        "1.0.0-alpha+exp.sha.5114f85",
        "1.0.0-rc.1+build.1",
        "1.2.3----RC-SNAPSHOT.12.9.1--.12+788"
      })
  void acceptsValidSemVer(String version) {
    assertDoesNotThrow(() -> new Validate<>("Version", version).isSemver());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "1",
        "1.2",
        "1.2.3.4",
        "v1.2.3",
        "V1.2.3",
        "01.2.3",
        "1.02.3",
        "1.2.03",
        "-1.2.3",
        "1.2.x",
        "a.b.c",
        " 1.2.3",
        "1.2.3 ",
        "1.2.3 4",
        "1.2.3-",
        "1.2.3+",
        "1.2.3-+",
        "1.2.3-alpha+",
        "1.2.3-alpha++beta",
        "1.2.3+build+1",
        "1.2.3-.alpha",
        "1.2.3+build.",
        "1.2.3-01",
        "1.2.3-alpha.01",
        "1.2.3-alpha..1",
        "1.2.3+build..1",
        "1.2.3-alpha_beta",
        "1.2.3+build_1",
        "1.2.3-\u00fc",
        "1.2.3+build-\u00fc"
      })
  void rejectsInvalidSemVer(String version) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>("Version", version).isSemver());

    assertEquals("Version must be a valid SemVer version!", error.getMessage());
  }
}
