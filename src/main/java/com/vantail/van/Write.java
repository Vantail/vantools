package com.vantail.van;

import com.vantail.common.Validate;
import java.nio.file.Path;

/**
 * Helper that writes plugin files below a root path.
 */
public class Write {

  /** The root path. */
  private final Path path;

  /**
   * Creates a write helper for the given root path.
   *
   * @param path the root path
   * @throws NullPointerException if the path is null
   * @throws IllegalArgumentException if the path is blank
   * @throws java.nio.file.InvalidPathException if the path is not valid
   */
  public Write(String path) {
    this.path = Path.of(new Validate<>("Path", path).notNull().notBlank().getValue());
  }

  /**
   * Writes the manifest for the given plugin. Not implemented yet; this method
   * always returns {@code false}.
   *
   * @param van the plugin metadata
   * @return {@code true} if the manifest was written, {@code false} otherwise
   */
  public final boolean manifest(Van van) {
    
    return false;
  }

  /**
   * Returns the root path as a string.
   *
   * @return the root path
   */
  public final String getFilePath() {
    return this.path.toString();
  }
}
