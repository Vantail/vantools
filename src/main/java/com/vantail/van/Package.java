package com.vantail.van;

import com.vantail.common.Semver;
import java.util.Objects;

/**
 * A van package with a name, a version, and an entrypoint.
 */
public class Package {

  private final String name;
  private final String version;
  private final String entrypoint;

  /**
   * Creates a package and validates its fields.
   *
   * @param name the package name, not blank
   * @param version the package version in SemVer 2.0 format, not blank
   * @param entrypoint the package entrypoint, not blank
   * @throws NullPointerException if any value is null
   * @throws IllegalArgumentException if any value is blank or the version is
   *     not valid SemVer
   */
  public Package(String name, String version, String entrypoint) {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(version, "version");
    Objects.requireNonNull(entrypoint, "entrypoint");
    if (name.isBlank()) {
      throw new IllegalArgumentException("Name should not be blank!");
    }
    if (version.isBlank()) {
      throw new IllegalArgumentException("Version should not be blank!");
    }
    if (entrypoint.isBlank()) {
      throw new IllegalArgumentException("Entrypoint should not be blank!");
    }
    if (!Semver.PATTERN.matcher(version).matches()) {
      throw new IllegalArgumentException("Version number must be correct SemVer, e.g. '0.0.0'");
    }
    this.name = name;
    this.version = version;
    this.entrypoint = entrypoint;
  }
}
