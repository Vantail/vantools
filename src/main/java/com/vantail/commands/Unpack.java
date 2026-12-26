package com.vantail.commands;

public class Unpack extends Command {

  public Unpack() {
    super("unpack", "Unpack a .van Archive");
    add("--source", "The .van Package to unpack!", "-s");
    add("--target", "The folder where .van should be unpacked", "-t");
  }

  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
