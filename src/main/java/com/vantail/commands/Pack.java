package com.vantail.commands;

public class Pack extends Command {

  public Pack() {
    super("pack", "Pack a van-plugin folder to a .van Package");
    add("--source", "The van-plugin Folder to pack!", "-s");
    add("--target", "The folder to store the packed .van Package!", "-t");
  }

  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
