package com.vantail;

import com.vantail.commands.Init;
import com.vantail.van.Write;
import com.vantail.van.Van;

/**
 * Application entry point for the vantools command-line tool.
 *
 * <p>Writes a manifest through {@link Write} and runs the {@link Init}
 * command. Any exception is printed to standard error.
 */
public class Main {

  /**
   * Creates the application entry point.
   */
  public Main() {}

  /**
   * Runs the vantools command-line tool.
   *
   * @param args the command-line arguments, currently unused
   */
  public static void main(String[] args) {
    try {
      Write write = new Write("/");
      if(write.manifest(new Van("", "", ""))) {
        System.out.println("Worked!");
      } else {
        System.out.println("Not worked!");
      }
      Init init = new Init();
      init.run();
    } catch (Exception e) {
      System.err.println(e.getMessage());
    }
  }
}
