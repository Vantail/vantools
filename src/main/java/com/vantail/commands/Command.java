package com.vantail.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class for all commands in the vantools command-line tool.
 *
 * <p>Each command has a name, a description, and a list of options. The
 * constructor adds the default {@code --version} and {@code --help} options.
 * Subclasses add their own options and implement {@link #execute()}.
 */
public abstract class Command {

  /**
   * A command-line option with a long name, a description, and a short alias.
   *
   * @param name the long option name, such as {@code --target}
   * @param description the option description
   * @param alias the short option alias, such as {@code -t}
   */
  protected record Option(String name, String description, String alias) {
    /**
     * Creates an option and validates its fields.
     *
     * @throws IllegalArgumentException if a value is blank or if the alias
     *     equals the name
     * @throws NullPointerException if any value is null
     */
    protected Option {
      Objects.requireNonNull(name, "Option: Name");
      Objects.requireNonNull(description, "Option: Description");
      Objects.requireNonNull(alias, "Option: Alias");
      if (name.isBlank()) {
        throw new IllegalArgumentException("Option: Name should not be blank!");
      }
      if (description.isBlank()) {
        throw new IllegalArgumentException("Option: Description should not be blank!");
      }
      if (alias.isBlank()) {
        throw new IllegalArgumentException("Option: Alias should not be blank!");
      }
      if (name.equals(alias)) {
        throw new IllegalArgumentException("Option: Alias should not be the Name!");
      }
    }

    /**
     * Returns a readable line with the name, description, and alias.
     *
     * @return the formatted option
     */
    @Override
    public String toString() {
      return "Name: " + name + " - Description: " + description + " - Alias: " + alias;
    }
  }

  private final String name;
  private final String description;
  private final List<Option> options = new ArrayList<>();

  /**
   * Creates a command with the given name and description.
   *
   * <p>The default {@code --version} and {@code --help} options are added to
   * the new command.
   *
   * @param name the command name
   * @param description the command description
   * @throws IllegalArgumentException if the name or description is blank
   * @throws NullPointerException if the name or description is null
   */
  protected Command(String name, String description) {
    Objects.requireNonNull(name, "Command: Name");
    Objects.requireNonNull(description, "Command: Description");
    if (name.isBlank()) {
      throw new IllegalArgumentException("Command: Name should not be blank!");
    }
    if (description.isBlank()) {
      throw new IllegalArgumentException("Command: Description should not be blank!");
    }

    this.name = name;
    this.description = description;

    this.add("--version", "The Version Number!", "-v");
    this.add("--help", "How to use the Command?", "-h");
  }

  /**
   * Adds a new option to this command.
   *
   * <p>The option name and alias must not match the name or alias of any
   * existing option. This includes the default {@code --version},
   * {@code --help}, {@code -v}, and {@code -h} options.
   *
   * @param name the long option name, such as {@code --target}
   * @param description the option description
   * @param alias the short option alias, such as {@code -t}
   * @return this command
   * @throws IllegalArgumentException if the name or alias is already used, a
   *     value is blank, or the alias equals the name
   * @throws NullPointerException if any value is null
   */
  protected final Command add(String name, String description, String alias) {
    Option toAdd = new Option(name, description, alias);
    for (Option option : this.getOptions()) {
      if (toAdd.name().equals(option.name()) || toAdd.name().equals(option.alias())) {
        throw new IllegalArgumentException(name + " already used!");
      } else if (toAdd.alias().equals(option.alias()) || toAdd.alias().equals(option.name())) {
        throw new IllegalArgumentException(alias + " already used!");
      }
    }
    options.add(toAdd);
    return this;
  }

  /**
   * Returns the name of this command.
   *
   * @return the command name
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the description of this command.
   *
   * @return the command description
   */
  public final String getDescription() {
    return this.description;
  }

  /**
   * Returns an unmodifiable view of the options of this command, including
   * the default options.
   *
   * @return the command options
   */
  public final List<Option> getOptions() {
    return Collections.unmodifiableList(options);
  }

  /**
   * Runs this command by calling {@link #execute()}.
   */
  public final void run() {
    this.execute();
  }

  /**
   * Executes the command logic.
   */
  protected abstract void execute();
}
