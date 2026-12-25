package commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Command {

  protected record Option(String name, String description, String alias) {
    protected Option {
      if (name.isBlank() || description.isBlank() || alias.isBlank()) {
        throw new IllegalArgumentException("Name, Description or Alias should not be blank!");
      }
      if (name.equals(alias)) {
        throw new IllegalArgumentException("Alias should not be the Name!");
      }
    }

    @Override
    public String toString() {
      return "Name: " + name + " - Description: " + description + " - Alias: " + alias;
    }
  }

  private final String name;
  private final String description;
  private final List<Option> options = new ArrayList<>();

  Command(String name, String description) {
    if (name.isBlank() || description.isBlank()) {
      throw new IllegalArgumentException("Name or Description should not be blank!");
    }

    this.name = name;
    this.description = description;

    this.add("--version", "The Version Number!", "-v");
    this.add("--help", "How to use the Command?", "-h");
  }

  protected final Command add(String name, String description, String alias) {
    for (Option option : this.getOptions()) {
      if (name.equals(option.name()) || name.equals(option.alias())) {
        throw new IllegalArgumentException(name + " already used!");
      } else if (alias.equals(option.alias()) || alias.equals(option.name())) {
        throw new IllegalArgumentException(alias + " already used!");
      }
    }
    options.add(new Option(name, description, alias));
    return this;
  }

  public final String getName() {
    return this.name;
  }

  public final String getDescription() {
    return this.description;
  }

  public final List<Option> getOptions() {
    return Collections.unmodifiableList(options);
  }

  public final void run() {
    this.execute();
  }

  protected abstract void execute();
}
