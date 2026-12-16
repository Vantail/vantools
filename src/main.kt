import commands.CommandRegistry
import commands.InitCommand

/**
 * Application entry point.
 */
fun main(arguments: Array<String>) {
    val registry = CommandRegistry()
    registry.register(InitCommand())

    val argumentList = ArrayList<String>()
    for (argument in arguments) {
        argumentList.add(argument)
    }
    registry.dispatch(argumentList)
}
