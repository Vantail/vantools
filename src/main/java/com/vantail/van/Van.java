package com.vantail.van;

import com.vantail.common.Validate;

/**
 * Metadata of a van-plugin: its name, version, and entrypoint.
 */
public class Van {

  /** The plugin name. */
  private final String name;

  /** The plugin version. */
  private final String version;

  /** The plugin entrypoint. */
  private final String entrypoint;

  /**
   * Creates plugin metadata and validates all fields.
   *
   * @param name the plugin name
   * @param version the plugin version, in SemVer format
   * @param entrypoint the plugin entrypoint
   * @throws NullPointerException if any value is null
   * @throws IllegalArgumentException if any value is blank or the version is
   *     not a valid SemVer version
   */
  public Van(String name, String version, String entrypoint) {
    this.name = new Validate<>("van-plugin: Name", name).notNull().notBlank().getValue();
    this.version = new Validate<>("van-plugin: Version", version).notNull().notBlank().isSemver().getValue();
    this.entrypoint = new Validate<>("van-plugin: Entrypoint", entrypoint).notNull().notBlank().getValue();
  }

  /**
   * Returns the plugin name.
   *
   * @return the plugin name
   */
  public final String getPluginName() {
    return this.name;
  }

  /**
   * Returns the plugin version.
   *
   * @return the plugin version
   */
  public final String getPluginVersion() {
    return this.version;
  }

  /**
   * Returns the plugin entrypoint.
   *
   * @return the plugin entrypoint
   */
  public final String getPluginEntrypoint() {
    return this.entrypoint;
  }

}
