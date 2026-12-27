package com.vantail.common;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Validate<T> {

  private static final Pattern SEMVER = Pattern.compile(
          "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)" +
          "(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)" +
          "(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?" +
          "(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?");

  private final T value;
  private final String field;

  public Validate(String field, T value) {
    this.value = value;
    this.field = field;
  }

  public Validate<T> notNull() {
    Objects.requireNonNull(this.value, this.field + " should not be null!");
    return this;
  }

  public Validate<T> notBlank() {
    if (!(this.value instanceof String string)) {
      throw new IllegalStateException(this.field + " is not a String!");
    }
    if (string.isBlank()) {
      throw new IllegalArgumentException(this.field + " should not be blank!");
    }
    return this;
  }

  public Validate<T> isSemver() {
    if (this.field.toLowerCase().contains("version")) {
      if (!(this.value instanceof String string) || !SEMVER.matcher(string).matches()) {
        throw new IllegalArgumentException(this.field + " must be a valid SemVer version!");
      }
    }
    return this;
  }

  public T getValue() {
    return this.value;
  }
}
