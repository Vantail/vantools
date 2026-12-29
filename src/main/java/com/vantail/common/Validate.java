package com.vantail.common;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Fluent validator for a single named field value.
 *
 * <p>Each validation method returns this object, so checks can be chained:
 *
 * <pre>{@code
 * new Validate<>("Name", name).notNull().notBlank().getValue();
 * }</pre>
 *
 * @param <T> the type of the value
 */
public final class Validate<T> {

  /** Pattern for a Semantic Versioning 2.0.0 version string. */
  private static final Pattern SEMVER = Pattern.compile(
          "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)" +
          "(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)" +
          "(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?" +
          "(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?");

  /** The value to validate. */
  private final T value;

  /** The field name used in error messages. */
  private final String field;

  /**
   * Creates a validator for a field value. Does not check the value yet.
   *
   * @param field the field name used in error messages
   * @param value the value to check
   */
  public Validate(String field, T value) {
    this.value = value;
    this.field = field;
  }

  /**
   * Checks that the value is not null.
   *
   * @return this validator, for chaining
   * @throws NullPointerException if the value is null
   */
  public Validate<T> notNull() {
    Objects.requireNonNull(this.value, this.field + " should not be null!");
    return this;
  }

  /**
   * Checks that the value is a String that contains non-whitespace characters.
   *
   * @return this validator, for chaining
   * @throws IllegalStateException if the value is not a String
   * @throws IllegalArgumentException if the String is blank
   */
  public Validate<T> notBlank() {
    if (!(this.value instanceof String string)) {
      throw new IllegalStateException(this.field + " is not a String!");
    }
    if (string.isBlank()) {
      throw new IllegalArgumentException(this.field + " should not be blank!");
    }
    return this;
  }

  /**
   * Checks that the value is a SemVer version. The check runs only when the
   * field name contains "version", ignoring case. Other fields pass unchanged.
   *
   * @return this validator, for chaining
   * @throws IllegalArgumentException if the field name contains "version" and
   *     the value is not a String or does not match SemVer
   */
  public Validate<T> isSemver() {
    if (this.field.toLowerCase().contains("version")) {
      if (!(this.value instanceof String string) || !SEMVER.matcher(string).matches()) {
        throw new IllegalArgumentException(this.field + " must be a valid SemVer version!");
      }
    }
    return this;
  }

  /**
   * Returns the validated value.
   *
   * @return the value
   */
  public T getValue() {
    return this.value;
  }
}
