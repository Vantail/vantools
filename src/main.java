import commands.Init;

public static void main(String[] args) {
  try {
    Init init = new Init();
    init.run();
  } catch (Exception e) {
    System.err.println(e.getMessage());
  }
}
