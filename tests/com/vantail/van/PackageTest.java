package com.vantail.van;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PackageTest {

  @Test
  void constructorAcceptsValidPackage() {
    assertDoesNotThrow(() -> new Package("my-plugin", "1.2.3", "src/main.js"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void constructorRejectsBlankName(String name) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Package(name, "1.2.3", "src/main.js"));

    assertEquals("Name should not be blank!", error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void constructorRejectsBlankVersion(String version) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Package("my-plugin", version, "src/main.js"));

    assertEquals("Version should not be blank!", error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void constructorRejectsBlankEntrypoint(String entrypoint) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Package("my-plugin", "1.2.3", entrypoint));

    assertEquals("Entrypoint should not be blank!", error.getMessage());
  }

  @Test
  void constructorRejectsNullFields() {
    assertThrows(NullPointerException.class, () -> new Package(null, "1.2.3", "src/main.js"));
    assertThrows(NullPointerException.class, () -> new Package("my-plugin", null, "src/main.js"));
    assertThrows(NullPointerException.class, () -> new Package("my-plugin", "1.2.3", null));
  }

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
  void constructorAcceptsValidSemVer(String version) {
    assertDoesNotThrow(() -> new Package("my-plugin", version, "src/main.js"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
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
  void constructorRejectsInvalidSemVer(String version) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Package("my-plugin", version, "src/main.js"));

    assertEquals("Version number must be correct SemVer, e.g. '0.0.0'", error.getMessage());
  }
}
