package com.vantail.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CommandTest {

  @Test
  void constructorStoresNameAndDescription() {
    TestCommand command = new TestCommand("init", "Create a plugin");

    assertEquals("init", command.getName());
    assertEquals("Create a plugin", command.getDescription());
  }

  @Test
  void constructorAddsDefaultOptions() {
    TestCommand command = new TestCommand();

    List<Command.Option> options = command.getOptions();

    assertEquals(2, options.size());
    assertEquals("--version", options.get(0).name());
    assertEquals("The Version Number!", options.get(0).description());
    assertEquals("-v", options.get(0).alias());
    assertEquals("--help", options.get(1).name());
    assertEquals("How to use the Command?", options.get(1).description());
    assertEquals("-h", options.get(1).alias());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void constructorRejectsBlankName(String name) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new TestCommand(name, "Test command"));

    assertEquals("Command: Name should not be blank!", error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void constructorRejectsBlankDescription(String description) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> new TestCommand("test", description));

    assertEquals("Command: Description should not be blank!", error.getMessage());
  }

  @Test
  void constructorRejectsNullNameAndDescription() {
    assertThrows(NullPointerException.class, () -> new TestCommand(null, "Test command"));
    assertThrows(NullPointerException.class, () -> new TestCommand("test", null));
  }

  @Test
  void addAddsOptionAndReturnsCommand() {
    TestCommand command = new TestCommand();

    Command result = command.add("--target", "The Targetfolder!", "-t");

    assertSame(command, result);
    List<Command.Option> options = command.getOptions();
    assertEquals(3, options.size());
    Command.Option option = options.get(2);
    assertEquals("--target", option.name());
    assertEquals("The Targetfolder!", option.description());
    assertEquals("-t", option.alias());
  }

  @Test
  void optionToStringFormatsNameDescriptionAndAlias() {
    TestCommand command = new TestCommand();

    assertEquals(
        "Name: --version - Description: The Version Number! - Alias: -v",
        command.getOptions().get(0).toString());
  }

  @Test
  void addRejectsAliasEqualToName() {
    TestCommand command = new TestCommand();

    assertAddRejected(
        command, "--same", "Test option", "--same", "Option: Alias should not be the Name!");
    assertEquals(2, command.getOptions().size());
  }

  @Test
  void addValidatesOptionBeforeDuplicateCheck() {
    TestCommand command = new TestCommand();

    assertAddRejected(
        command, "--version", "Version?", "--version", "Option: Alias should not be the Name!");
    assertEquals(2, command.getOptions().size());
  }

  @ParameterizedTest
  @CsvSource({
    "--foo, -z, --foo",
    "--dup, -f, -f",
    "-f, --bar, -f",
    "--bar, --foo, --foo"
  })
  void addRejectsOptionsThatCollideWithExistingOption(
      String name, String alias, String reportedValue) {
    TestCommand command = new TestCommand();
    command.add("--foo", "Foo", "-f");

    assertAddRejected(
        command, name, "Another option", alias, reportedValue + " already used!");
    assertEquals(3, command.getOptions().size());
  }

  @ParameterizedTest
  @CsvSource({
    "--version, -x, --version",
    "--x, -v, -v",
    "-v, --x, -v",
    "--x, --version, --version",
    "--help, -x, --help",
    "--x, -h, -h",
    "-h, --x, -h",
    "--x, --help, --help"
  })
  void addRejectsOptionsThatCollideWithDefaultOption(
      String name, String alias, String reportedValue) {
    TestCommand command = new TestCommand();

    assertAddRejected(
        command, name, "Another option", alias, reportedValue + " already used!");
    assertEquals(2, command.getOptions().size());
  }

  @Test
  void addRejectsBlankValues() {
    TestCommand command = new TestCommand();
    String nameMessage = "Option: Name should not be blank!";
    String descriptionMessage = "Option: Description should not be blank!";
    String aliasMessage = "Option: Alias should not be blank!";

    assertAddRejected(command, "", "Test option", "-x", nameMessage);
    assertAddRejected(command, "   ", "Test option", "-x", nameMessage);
    assertAddRejected(command, "--option", "", "-x", descriptionMessage);
    assertAddRejected(command, "--option", "   ", "-x", descriptionMessage);
    assertAddRejected(command, "--option", "Test option", "", aliasMessage);
    assertAddRejected(command, "--option", "Test option", "   ", aliasMessage);
    assertAddRejected(command, "", "Test option", "", nameMessage);

    assertEquals(2, command.getOptions().size());
  }

  @Test
  void addRejectsNullValues() {
    TestCommand command = new TestCommand();

    assertThrows(NullPointerException.class, () -> command.add(null, "Test option", "-x"));
    assertThrows(NullPointerException.class, () -> command.add("--option", null, "-x"));
    assertThrows(NullPointerException.class, () -> command.add("--option", "Test option", null));

    assertEquals(2, command.getOptions().size());
  }

  @Test
  void getOptionsReturnsUnmodifiableView() {
    TestCommand command = new TestCommand();
    List<Command.Option> options = command.getOptions();

    assertThrows(UnsupportedOperationException.class, options::clear);
    assertEquals(2, command.getOptions().size());
  }

  @Test
  void getOptionsReturnsLiveView() {
    TestCommand command = new TestCommand();
    List<Command.Option> options = command.getOptions();

    command.add("--target", "The Targetfolder!", "-t");

    assertEquals(3, options.size());
    assertEquals("--target", options.get(2).name());
  }

  @Test
  void runCallsExecute() {
    TestCommand command = new TestCommand();

    command.run();

    assertEquals(1, command.executions());
  }

  private static void assertAddRejected(
      TestCommand command,
      String name,
      String description,
      String alias,
      String expectedMessage) {
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> command.add(name, description, alias));
    assertEquals(expectedMessage, error.getMessage());
  }

  private static final class TestCommand extends Command {
    private int executions;

    TestCommand() {
      this("test", "Test command");
    }

    TestCommand(String name, String description) {
      super(name, description);
    }

    @Override
    protected void execute() {
      executions++;
    }

    int executions() {
      return executions;
    }
  }
}
