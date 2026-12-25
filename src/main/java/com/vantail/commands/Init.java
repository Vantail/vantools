package com.vantail.commands;

/**
 * The {@code init} command.
 *
 * <p>The command is intended to create a new plugin folder. Folder creation
 * is not implemented yet; {@link #execute()} prints the options instead.
 */
public class Init extends Command {

  /**
   * Creates the {@code init} command and its {@code --target} option.
   */
  public Init() {
    super("init", "Creates a new plugin Folder");
    add("--target", "The Targetfolder!", "-t");
  }

  /**
   * Prints the options of the {@code init} command.
   *
   * <p>Creating the plugin folder is not implemented yet.
   */
  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
