import commands.Command
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Verifies the basic behavior of the Command contract with test implementations.
 */
internal class CommandTest {
    private class StubOption(
        override val parameter: String,
        override val description: String,
        override val alias: String?,
    ) : Command.Option

    private class RecordingCommand(
        override val name: String,
        override val description: String?,
        override val version: String,
        override val options: List<Command.Option>,
    ) : Command {
        var receivedArguments: List<String>? = null
            private set

        override fun execute(arguments: List<String>) {
            receivedArguments = arguments
        }
    }

    @Test
    fun exposesCommandMetadata() {
        val option = StubOption("--target", "Target directory", "-t")
        val command = RecordingCommand("init", "Initialize a new project", "1.0.0", listOf(option))

        assertEquals("init", command.name)
        assertEquals("Initialize a new project", command.description)
        assertEquals("1.0.0", command.version)
        assertEquals(1, command.options.size)
        assertEquals("--target", command.options[0].parameter)
        assertEquals("Target directory", command.options[0].description)
        assertEquals("-t", command.options[0].alias)
    }

    @Test
    fun allowsMissingDescriptionAndAlias() {
        val option = StubOption("--force", "Overwrite existing files", null)
        val command = RecordingCommand("init", null, "1.0.0", listOf(option))

        assertNull(command.description)
        assertNull(command.options[0].alias)
    }

    @Test
    fun passesArgumentsToExecute() {
        val command = RecordingCommand("init", null, "1.0.0", emptyList())
        val arguments = listOf("--target", "output")

        command.execute(arguments)

        assertEquals(arguments, command.receivedArguments)
    }
}
