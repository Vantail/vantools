package commands

abstract class Command(name: String, description: String) {

  data class Option(val name: String, val description: String, val alias: String) {
    override fun toString(): String {
      return "Name: $name - Description: $description - Alias: $alias"
    }
  }

  private val options: MutableList<Option> = mutableListOf<Option>()

  init {
    require(name.isNotBlank()) { "Command name should not be blank!" }
    require(description.isNotBlank()) { "Command description should not be blank!" }
    add("--version", "The version number", "-v")
    add("--help", "How to use the Command?", "-h")
  }
  
  protected fun add(name: String, description: String, alias: String) : Command {
    require(name.isNotBlank() && 
            description.isNotBlank() && 
            alias.isNotBlank()) { "Name, Description and Alias should not be blank!" }
    require(alias != name) { "Alias should not be the Name" }
    require(options.none { option -> name == option.name || name == option.alias || 
                                     alias == option.name || alias == option.alias })
    {
      "Name or Alias already created!"
    }
    options.add(Option(name, description, alias))
    return this
  }

  fun getOptions() : List<Option> {
    return options.toList()
  }

  fun run() {
    execute()
  }

  protected abstract fun execute()
}
