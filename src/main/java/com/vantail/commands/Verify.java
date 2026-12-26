package com.vantail.commands;

/**
 * The {@code verify} command.
 *
 * <p>The command is intended to verify a {@code .van} package. Verification
 * is not implemented yet; {@link #execute()} prints the options instead.
 */
public class Verify extends Command {

  /**
   * Creates the {@code verify} command and its {@code --source} option.
   */
  public Verify() {
    super("verify", "Verify a .van Package");
    add("--source", "Folder where .van Package is stored!", "-s");
  }

  /**
   * Prints the options of the {@code verify} command.
   *
   * <p>Verification is not implemented yet.
   */
  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
