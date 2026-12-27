package com.vantail.van;

import com.vantail.common.FileHandle;

import java.io.IOException;

public final class Manifest {

  private final String name;
  private final String version;
  private final String entrypoint;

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
   * @return {@code true} if the file was written, {@code false} otherwise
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

  private String encodeString(String value) {
    if (value.contains("\"") || value.contains("/") || value.contains("\\")) {
      throw new IllegalArgumentException(value + " contains illegal Char.");
    }
    return value;
  }
}
