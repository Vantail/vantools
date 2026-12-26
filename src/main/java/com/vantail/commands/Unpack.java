package com.vantail.commands;

/**
 * The {@code unpack} command.
 *
 * <p>The command is intended to unpack a {@code .van} archive into a folder.
 * Unpacking is not implemented yet; {@link #execute()} prints the options
 * instead.
 */
public class Unpack extends Command {

  /**
   * Creates the {@code unpack} command and its {@code --source} and
   * {@code --target} options.
   */
  public Unpack() {
    super("unpack", "Unpack a .van Archive");
    add("--source", "The .van Package to unpack!", "-s");
    add("--target", "The folder where .van should be unpacked", "-t");
  }

  /**
   * Prints the options of the {@code unpack} command.
   *
   * <p>Unpacking is not implemented yet.
   */
  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
