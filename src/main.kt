import commands.Init

fun main() {
  val init = Init()
  for (option in init.getOptions()) {
    println(option.toString())
  }
  try {
    init.run()
  } catch (e: Exception) {
    val message: String = e.message ?: e.toString()
    System.err.println("Error while running: $message")
    System.exit(1)
  }
}
