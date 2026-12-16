import commands.CommandRegistry
import commands.InitCommand
import java.io.IOException
import java.nio.file.NotDirectoryException
import kotlin.system.exitProcess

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

    try {
        registry.dispatch(argumentList)
    } catch (exception: IllegalArgumentException) {
        reportError(exception.message ?: "Invalid input.")
        exitProcess(1)
    } catch (exception: NotDirectoryException) {
        reportError("Target is not a directory: $exception")
        exitProcess(1)
    } catch (exception: IOException) {
        reportError(exception.message ?: "A filesystem error occurred.")
        exitProcess(1)
    } catch (exception: SecurityException) {
        reportError(exception.message ?: "Permission denied.")
        exitProcess(1)
    }
}

private fun reportError(message: String) {
    System.err.println("Error: $message")
}
