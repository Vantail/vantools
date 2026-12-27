package com.vantail.van;

import com.vantail.common.Validate;
import java.nio.file.Path;

public class Write {

  private final Path path;

  public Write(String path) {
    this.path = Path.of(new Validate<>("Path", path).notNull().notBlank().getValue());
  }

  public final boolean manifest(Van van) {
    
    return false;
  }

  public final String getFilePath() {
    return this.path.toString();
  }
}
