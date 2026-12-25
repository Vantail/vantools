package commands;

public class Init extends Command {

  public Init() {
    super("init", "Creates a new plugin Folder");
    add("--target", "The Targetfolder!", "-t");
  }

  @Override
  protected void execute() {
    for (Option option : this.getOptions()) {
      System.out.println(option.toString());
    }
  }
}
