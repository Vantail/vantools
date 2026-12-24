import commands.Init

fun main() {
  val init = Init()
  for (option in init.getOptions()) {
    println(option.toString())
  }
}
