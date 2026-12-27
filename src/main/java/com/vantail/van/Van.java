package com.vantail.van;

import com.vantail.common.Validate;

public class Van {

  private final String name;
  private final String version;
  private final String entrypoint;

  public Van(String name, String version, String entrypoint) {
    this.name = new Validate<>("van-plugin: Name", name).notNull().notBlank().getValue();
    this.version = new Validate<>("van-plugin: Version", version).notNull().notBlank().isSemver().getValue();
    this.entrypoint = new Validate<>("van-plugin: Entrypoint", entrypoint).notNull().notBlank().getValue();
  }

  public final String getPluginName() {
    return this.name;
  }

  public final String getPluginVersion() {
    return this.version;
  }

  public final String getPluginEntrypoint() {
    return this.entrypoint;
  }

}
