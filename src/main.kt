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

    try {
        registry.dispatch(arguments.toList())
    } catch (exception: IllegalArgumentException) {
        fail(exception.message ?: "Invalid input.")
    } catch (exception: NotDirectoryException) {
        fail("Target is not a directory: ${exception.file}")
    } catch (exception: IOException) {
        fail(exception.message ?: "A filesystem error occurred.")
    } catch (exception: SecurityException) {
        fail(exception.message ?: "Permission denied.")
    }
}

private fun fail(message: String): Nothing {
    System.err.println("Error: $message")
    exitProcess(1)
}
