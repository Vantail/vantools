package com.vantail.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * File-system helpers.
 */
public final class FileHandle {

  private final Path path;

  /**
   * Creates a file-system helper.
   */
  public FileHandle(String input) {
    this.path = Path.of(new Validate<>("Path", input).notNull().notBlank().getValue());
  }

  /**
   * Writes text to the path as UTF-8. Existing content is replaced.
   *
   * @param content the text to write
   * @throws IOException if the file cannot be written
   */
  public void write(String content) throws IOException {
    Files.writeString(path, content, StandardCharsets.UTF_8);
  }

  /**
   * Reads text from the path as UTF-8.
   *
   * @return the file content
   * @throws IOException if the file cannot be read
   */
  public String read() throws IOException {
    return Files.readString(path, StandardCharsets.UTF_8);
  }
}
