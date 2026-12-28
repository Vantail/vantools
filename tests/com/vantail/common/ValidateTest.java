package com.vantail.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidateTest {

  @Test
  void constructorStoresValueWithoutValidating() {
    Validate<String> validator = new Validate<>("Name", null);

    assertNull(validator.getValue());
  }

  @Test
  void getValueReturnsStoredValue() {
    Validate<String> validator = new Validate<>("Name", "vantail");

    assertEquals("vantail", validator.getValue());
  }

  @Test
  void notNullAcceptsNonNullValueAndReturnsSameInstance() {
    Validate<String> validator = new Validate<>("Name", "vantail");

    assertSame(validator, validator.notNull());
    assertEquals("vantail", validator.getValue());
  }

  @Test
  void notNullRejectsNullValue() {
    NullPointerException error =
        assertThrows(NullPointerException.class, () -> new Validate<>("Name", null).notNull());

    assertEquals("Name should not be null!", error.getMessage());
  }

  @Test
  void notNullAcceptsNonStringValues() {
    Validate<Integer> validator = new Validate<>("Count", 42);

    assertSame(validator, validator.notNull());
    assertEquals(42, validator.getValue());
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", " a ", "0", "vantail"})
  void notBlankAcceptsNonBlankStrings(String value) {
    Validate<String> validator = new Validate<>("Name", value);

    assertSame(validator, validator.notBlank());
    assertEquals(value, validator.getValue());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "   ", "\t", "\n", " \t\r\n", "\u2003"})
  void notBlankRejectsBlankStrings(String value) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>("Name", value).notBlank());

    assertEquals("Name should not be blank!", error.getMessage());
  }

  @Test
  void notBlankRejectsNonStringValues() {
    IllegalStateException error =
        assertThrows(
            IllegalStateException.class, () -> new Validate<>("Count", 42).notBlank());

    assertEquals("Count is not a String!", error.getMessage());
  }

  @Test
  void notBlankRejectsNullValue() {
    IllegalStateException error =
        assertThrows(IllegalStateException.class, () -> new Validate<>("Name", null).notBlank());

    assertEquals("Name is not a String!", error.getMessage());
  }

  @Test
  void validationsCanBeChained() {
    Validate<String> validator = new Validate<>("Version", "1.2.3");

    Validate<String> result = validator.notNull().notBlank().isSemver();

    assertSame(validator, result);
    assertEquals("1.2.3", validator.getValue());
  }

  @Test
  void chainStopsAtFirstFailedValidation() {
    Validate<String> validator = new Validate<>("Version", "");

    assertThrows(
        IllegalArgumentException.class, () -> validator.notNull().notBlank().isSemver());
    assertEquals("", validator.getValue());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"Version", "version", "VERSION", "plugin-version", "Plugin Version", "versions"})
  void isSemverChecksFieldsWhoseNameContainsVersion(String field) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>(field, "1.2").isSemver());

    assertEquals(field + " must be a valid SemVer version!", error.getMessage());
  }

  @Test
  void isSemverAcceptsValidVersionWhenFieldNameContainsVersionIgnoringCase() {
    Validate<String> validator = new Validate<>("plugin-VERSION", "1.2.3-beta+build.7");

    assertSame(validator, validator.isSemver());
    assertEquals("1.2.3-beta+build.7", validator.getValue());
  }

  @ParameterizedTest
  @ValueSource(strings = {"Name", "Entrypoint", "ver", "release"})
  void isSemverSkipsFieldsWithoutVersionInName(String field) {
    Validate<String> validator = new Validate<>(field, "not-a-version");

    assertSame(validator, validator.isSemver());
  }

  @Test
  void isSemverSkipsNonStringValueForFieldWithoutVersionInName() {
    Validate<Integer> validator = new Validate<>("Count", 42);

    assertSame(validator, validator.isSemver());
  }

  @Test
  void isSemverSkipsNullValueForFieldWithoutVersionInName() {
    Validate<String> validator = new Validate<>("Name", null);

    assertSame(validator, validator.isSemver());
  }

  @Test
  void isSemverRejectsNonStringValueForVersionField() {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>("Version", 42).isSemver());

    assertEquals("Version must be a valid SemVer version!", error.getMessage());
  }

  @Test
  void isSemverRejectsNullValueForVersionField() {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new Validate<>("Version", null).isSemver());

    assertEquals("Version must be a valid SemVer version!", error.getMessage());
  }
}
