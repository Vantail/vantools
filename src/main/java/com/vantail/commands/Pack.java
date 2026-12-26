package com.vantail.commands;

/**
 * The {@code pack} command.
 *
 * <p>The command is intended to pack a van-plugin folder into a {@code .van}
 * package. Packing is not implemented yet; {@link #execute()} prints the
 * options instead.
 */
public class Pack extends Command {

  /**
   * Creates the {@code pack} command and its {@code --source} and
   * {@code --target} options.
   */
  public Pack() {
    super("pack", "Pack a van-plugin folder to a .van Package");
    add("--source", "The van-plugin Folder to pack!", "-s");
    add("--target", "The folder to store the packed .van Package!", "-t");
  }

  /**
   * Prints the options of the {@code pack} command.
   *
   * <p>Packing is not implemented yet.
   */
  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
