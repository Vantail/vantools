package com.vantail.van;

import com.vantail.common.Semver;
import java.util.Objects;

public class Package {

  private final String name;
  private final String version;
  private final String entrypoint;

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
