package com.vantail.van;

import com.vantail.common.FileHandle;

import java.io.IOException;

/**
 * Writer for the {@code manifest.json} metadata of a {@link Van} plugin.
 */
public final class Manifest {

  /** The plugin name. */
  private final String name;

  /** The plugin version. */
  private final String version;

  /** The plugin entrypoint. */
  private final String entrypoint;

  /**
   * Creates a manifest from the metadata of the given plugin.
   *
   * @param van the plugin metadata
   * @throws NullPointerException if the plugin is null
   */
  public Manifest(Van van) {
    this.name = van.getPluginName();
    this.version = van.getPluginVersion();
    this.entrypoint = van.getPluginEntrypoint();
  }

  /**
   * Writes {@code manifest.json} as UTF-8 JSON to the given path. An existing
   * file is replaced.
   *
   * @param filePath the path of the manifest file
   * @return {@code true} if the file was written, {@code false} if the path
   *     is invalid, a value contains a forbidden character, or the file cannot
   *     be written
   */
  public boolean write(String filePath) {
    try {
      FileHandle file = new FileHandle(filePath);
      file.write(toJson());
      return true;
    } catch (IOException | IllegalArgumentException e) {
      return false;
    }
  }

  /**
   * Returns the manifest content as JSON.
   *
   * @return the JSON text
   * @throws IllegalArgumentException if a value contains a forbidden character
   */
  private String toJson() {
    return """
        {
          "name": "%s",
          "version": "%s",
          "entrypoint": "%s"
        }
        """
            .formatted(this.encodeString(name), this.encodeString(version), this.encodeString(entrypoint));
  }

  /**
   * Checks that a value contains no double quote, forward slash, or backslash.
   *
   * @param value the value to check
   * @return the unchanged value
   * @throws IllegalArgumentException if the value contains a forbidden
   *     character
   */
  private String encodeString(String value) {
    if (value.contains("\"") || value.contains("/") || value.contains("\\")) {
      throw new IllegalArgumentException(value + " contains illegal Char.");
    }
    return value;
  }
}
