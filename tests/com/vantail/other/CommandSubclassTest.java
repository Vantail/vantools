package com.vantail.other;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vantail.commands.Command;
import org.junit.jupiter.api.Test;

class CommandSubclassTest {

  @Test
  void subclassInAnotherPackageCanUseProtectedApi() {
    ExternalCommand command = new ExternalCommand();

    assertEquals("external", command.getName());
    assertEquals(3, command.optionCount());
    assertEquals("--external", command.lastOptionName());

    command.run();

    assertEquals(1, command.executions());
  }

  private static final class ExternalCommand extends Command {
    private int executions;

    ExternalCommand() {
      super("external", "External command");
      add("--external", "External option", "-e");
    }

    @Override
    protected void execute() {
      executions++;
    }

    int optionCount() {
      return getOptions().size();
    }

    String lastOptionName() {
      return getOptions().get(2).name();
    }

    int executions() {
      return executions;
    }
  }
}
