package commands

class Init : Command("init", "Creates a new plugin folder.") {

  init {
    add("--target", "Folder where the Plugin Folder is created", "-t")
  }
  
  override fun execute() {} 
}
