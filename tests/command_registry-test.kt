import commands.Command
import commands.CommandRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Verifies command registration and argument dispatch through CommandRegistry.
 */
internal class CommandRegistryTest {
    private class StubCommand(
        override val name: String,
        override val description: String? = null,
        override val version: String = "1.0.0",
        override val options: List<Command.Option> = emptyList(),
    ) : Command {
        var receivedArguments: List<String>? = null
            private set

        override fun execute(arguments: List<String>) {
            receivedArguments = arguments
        }
    }

    @Test
    fun registersAndFindsCommand() {
        val registry = CommandRegistry()
        val command = StubCommand("init")

        registry.register(command)

        assertSame(command, registry.find("init"))
        assertNull(registry.find("unknown"))
    }

    @Test
    fun dispatchesArgumentsToMatchingCommand() {
        val registry = CommandRegistry()
        val initCommand = StubCommand("init")
        registry.register(initCommand)
        registry.register(StubCommand("other"))

        registry.dispatch(listOf("init", "--target", "output"))

        assertEquals(listOf("--target", "output"), initCommand.receivedArguments)
    }

    @Test
    fun rejectsDuplicateRegistration() {
        val registry = CommandRegistry()
        registry.register(StubCommand("init"))

        assertThrows(IllegalArgumentException::class.java) {
            registry.register(StubCommand("init"))
        }
    }

    @Test
    fun rejectsBlankCommandName() {
        val registry = CommandRegistry()

        assertThrows(IllegalArgumentException::class.java) {
            registry.register(StubCommand(""))
        }
    }

    @Test
    fun rejectsMissingCommandName() {
        val registry = CommandRegistry()

        val exception = assertThrows(IllegalArgumentException::class.java) {
            registry.dispatch(emptyList())
        }

        assertEquals("No command specified. Use 'van <command> [options]'.", exception.message)
    }

    @Test
    fun rejectsUnknownCommand() {
        val registry = CommandRegistry()
        registry.register(StubCommand("init"))

        val exception = assertThrows(IllegalArgumentException::class.java) {
            registry.dispatch(listOf("build"))
        }

        assertEquals("Unknown command: 'build'.", exception.message)
    }
}
