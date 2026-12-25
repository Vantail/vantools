package com.vantail;

import com.vantail.commands.Init;

/**
 * Application entry point for the vantools command-line tool.
 *
 * <p>Creates the {@code init} command and runs it. Any exception is printed
 * to standard error.
 */
public class Main {

  private Main() {}

  /**
   * Runs the vantools command-line tool.
   *
   * @param args the command-line arguments, currently unused
   */
  public static void main(String[] args) {
    try {
      Init init = new Init();
      init.run();
    } catch (Exception e) {
      System.err.println(e.getMessage());
    }
  }
}
