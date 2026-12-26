package com.vantail.commands;

public class Verify extends Command {

  public Verify() {
    super("verify", "Verify a .van Package");
    add("--source", "Folder where .van Package is stored!", "-s");
  }

  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
