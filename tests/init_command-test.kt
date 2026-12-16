import commands.InitCommand
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.BufferedReader
import java.io.PrintWriter
import java.io.StringReader
import java.io.StringWriter
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path

/**
 * Verifies the init command interface, options, prompts, and input handling.
 */
internal class InitCommandTest {
    @TempDir
    lateinit var tempDir: Path

    private fun createCommand(inputText: String = ""): Pair<InitCommand, StringWriter> {
        val outputWriter = StringWriter()
        val output = PrintWriter(outputWriter, true)
        val inputReader = BufferedReader(StringReader(inputText))
        return Pair(InitCommand(output, inputReader), outputWriter)
    }

    private fun runCommand(arguments: List<String>, inputText: String = ""): String {
        val (command, outputWriter) = createCommand(inputText)
        command.execute(arguments)
        return outputWriter.toString()
    }

    @Test
    fun exposesInitCommandMetadata() {
        val (command, _) = createCommand()

        assertEquals("init", command.name)
        assertEquals("1.0.0", command.version)
        assertNotNull(command.description)
        assertEquals(3, command.options.size)

        assertEquals("--target", command.options[0].parameter)
        assertEquals("Target directory", command.options[0].description)
        assertEquals("-t", command.options[0].alias)
        assertEquals("--help", command.options[1].parameter)
        assertEquals("Display command usage", command.options[1].description)
        assertEquals("-h", command.options[1].alias)
        assertEquals("--version", command.options[2].parameter)
        assertEquals("Display the command version", command.options[2].description)
        assertEquals("-v", command.options[2].alias)
    }

    @Test
    fun printsHelpForHelpOptions() {
        val helpOptions = listOf("--help", "-h")
        for (helpOption in helpOptions) {
            val output = runCommand(listOf(helpOption))

            assertTrue(output.contains("Usage: van init [options]"))
            assertTrue(output.contains("-t, --target"))
            assertTrue(output.contains("-h, --help"))
            assertTrue(output.contains("-v, --version"))
        }
    }

    @Test
    fun printsVersionForVersionOptions() {
        val versionOptions = listOf("--version", "-v")
        for (versionOption in versionOptions) {
            val output = runCommand(listOf(versionOption))

            assertEquals("init 1.0.0\n", output)
        }
    }

    @Test
    fun rejectsHelpCombinedWithVersion() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--help", "--version"))
        }

        val message = exception.message ?: ""
        assertTrue(message.contains("cannot be combined"))
    }

    @Test
    fun rejectsHelpAndVersionCombinedWithTarget() {
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--help", "--target", "output"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--version", "--target", "output"))
        }
    }

    @Test
    fun rejectsInvalidOptionUsage() {
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--unknown"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("extra"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target", "one", "--target", "two"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--help", "--help"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--version", "--version"))
        }
    }

    @Test
    fun promptsForRequiredValuesInOrder() {
        val output = runCommand(
            listOf("--target", tempDir.toString()),
            "myPlugin123\n0.1.0\nindex.js\n",
        )

        val nameIndex = output.indexOf("Package name: ")
        val versionIndex = output.indexOf("Package version: ")
        val entrypointIndex = output.indexOf("Entrypoint: ")
        assertTrue(nameIndex >= 0)
        assertTrue(versionIndex > nameIndex)
        assertTrue(entrypointIndex > versionIndex)
    }

    @Test
    fun rejectsEmptyInputForEveryPrompt() {
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target", tempDir.toString()), "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target", tempDir.toString()), "\n")
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target", tempDir.toString()), "myPlugin\n\nindex.js\n")
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(listOf("--target", tempDir.toString()), "myPlugin\n0.1.0\n\n")
        }

        assertFalse(Files.exists(tempDir.resolve("vantail-plugin")))
    }

    @Test
    fun rejectsInvalidInputWithoutCreatingProject() {
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(
                listOf("--target", tempDir.toString()),
                "my-plugin\n0.1.0\nindex.js\n",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(
                listOf("--target", tempDir.toString()),
                "myPlugin\n1.0\nindex.js\n",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            runCommand(
                listOf("--target", tempDir.toString()),
                "myPlugin\n0.1.0\ndist/index.js\n",
            )
        }

        assertFalse(Files.exists(tempDir.resolve("vantail-plugin")))
    }

    @Test
    fun rejectsInvalidTargetBeforePrompting() {
        val missingTarget = tempDir.resolve("missing")

        assertThrows(NoSuchFileException::class.java) {
            runCommand(
                listOf("--target", missingTarget.toString()),
                "myPlugin\n0.1.0\nindex.js\n",
            )
        }

        assertFalse(Files.exists(tempDir.resolve("vantail-plugin")))
    }
}
