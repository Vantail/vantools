package com.vantail.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CommandsTest {

  @Test
  void packRegistersSourceAndTargetOptions() {
    Pack command = new Pack();
    List<Command.Option> options = command.getOptions();

    assertEquals("pack", command.getName());
    assertEquals("Pack a van-plugin folder to a .van Package", command.getDescription());
    assertEquals(4, options.size());
    assertOption(options.get(2), "--source", "The van-plugin Folder to pack!", "-s");
    assertOption(options.get(3), "--target", "The folder to store the packed .van Package!", "-t");
  }

  @Test
  void unpackRegistersSourceAndTargetOptions() {
    Unpack command = new Unpack();
    List<Command.Option> options = command.getOptions();

    assertEquals("unpack", command.getName());
    assertEquals("Unpack a .van Archive", command.getDescription());
    assertEquals(4, options.size());
    assertOption(options.get(2), "--source", "The .van Package to unpack!", "-s");
    assertOption(options.get(3), "--target", "The folder where .van should be unpacked", "-t");
  }

  @Test
  void verifyRegistersSourceOption() {
    Verify command = new Verify();
    List<Command.Option> options = command.getOptions();

    assertEquals("verify", command.getName());
    assertEquals("Verify a .van Package", command.getDescription());
    assertEquals(3, options.size());
    assertOption(options.get(2), "--source", "Folder where .van Package is stored!", "-s");
  }

  @Test
  void commandsRun() {
    new Pack().run();
    new Unpack().run();
    new Verify().run();
  }

  private static void assertOption(
      Command.Option option, String name, String description, String alias) {
    assertEquals(name, option.name());
    assertEquals(description, option.description());
    assertEquals(alias, option.alias());
  }
}
