import commands.Command
import commands.CommandBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Verifies that CommandBuilder definitions integrate with Command implementations.
 */
internal class CommandIntegrationTest {
    private class BuilderBackedCommand(
        private val definition: CommandBuilder,
    ) : Command {
        var receivedArguments: List<String>? = null
            private set

        override val name: String
            get() = definition.name

        override val description: String?
            get() = definition.description

        override val version: String
            get() = definition.version

        override val options: List<Command.Option>
            get() = definition.options

        override fun execute(arguments: List<String>) {
            receivedArguments = arguments
        }
    }

    @Test
    fun definesCommandWithoutDescription() {
        val definition = CommandBuilder.create("init", version = "1.0.0")
            .add("--force", "Overwrite existing files")
            .add("--target", "Target directory", "-t")
        val command: Command = BuilderBackedCommand(definition)

        assertEquals("init", command.name)
        assertNull(command.description)
        assertEquals("1.0.0", command.version)
        assertEquals(2, command.options.size)
        assertEquals("--force", command.options[0].parameter)
        assertNull(command.options[0].alias)
        assertEquals("--target", command.options[1].parameter)
        assertEquals("-t", command.options[1].alias)
    }

    @Test
    fun definesCommandWithDescriptionAndPreservesOptionOrder() {
        val definition = CommandBuilder.create("init", "Initialize a new project", "1.0.0")
            .add("--target", "Target directory", "-t")
            .add("--force", "Overwrite existing files")
        val command: Command = BuilderBackedCommand(definition)

        assertEquals("init", command.name)
        assertEquals("Initialize a new project", command.description)
        assertEquals("1.0.0", command.version)
        assertEquals(2, command.options.size)
        assertEquals("--target", command.options[0].parameter)
        assertEquals("Target directory", command.options[0].description)
        assertEquals("-t", command.options[0].alias)
        assertEquals("--force", command.options[1].parameter)
        assertEquals("Overwrite existing files", command.options[1].description)
        assertNull(command.options[1].alias)
    }

    @Test
    fun concreteImplementationOwnsExecution() {
        val definition = CommandBuilder.create("init", "Initialize a new project", "1.0.0")
            .add("--target", "Target directory", "-t")
        val command = BuilderBackedCommand(definition)
        val commandContract: Command = command
        val arguments = listOf("--target", "output")

        commandContract.execute(arguments)

        assertEquals(arguments, command.receivedArguments)
    }

    @Test
    fun invalidBuilderDefinitionIsRejectedBeforeCommandUse() {
        val definition = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory", "-t")

        assertThrows(IllegalArgumentException::class.java) {
            definition.add("--type", "Target type", "-t")
        }
        assertThrows(IllegalArgumentException::class.java) {
            definition.add("-t", "Target alias")
        }
        assertEquals(1, definition.options.size)
    }
}
