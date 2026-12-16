import commands.InitCommand
import commands.ProjectFileOperations
import commands.createProject
import common.FileSystem
import common.Manifest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.BufferedReader
import java.io.IOException
import java.io.PrintWriter
import java.io.StringReader
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.nio.file.FileAlreadyExistsException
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

    @Test
    fun createsProjectWithLongTargetOption() {
        val output = runCommand(
            listOf("--target", tempDir.toString()),
            "myPlugin123\n0.1.0\nindex.js\n",
        )

        val projectDirectory = tempDir.resolve("vantail-plugin")
        assertTrue(Files.isDirectory(projectDirectory))

        val manifestFile = projectDirectory.resolve("manifest.json")
        assertTrue(Files.isRegularFile(manifestFile))
        val expectedManifest = "{\n" +
            "  \"name\": \"myPlugin123\",\n" +
            "  \"version\": \"0.1.0\",\n" +
            "  \"entrypoint\": \"index.js\"\n" +
            "}\n"
        assertEquals(expectedManifest, Files.readString(manifestFile, StandardCharsets.UTF_8))

        val distDirectory = projectDirectory.resolve("dist")
        assertTrue(Files.isDirectory(distDirectory))
        Files.newDirectoryStream(distDirectory).use { stream ->
            assertFalse(stream.iterator().hasNext())
        }

        assertTrue(output.contains("Package name: "))
        assertTrue(output.contains("Package version: "))
        assertTrue(output.contains("Entrypoint: "))
        assertTrue(output.contains("Created Vantail plugin project at $projectDirectory"))
    }

    @Test
    fun createsProjectWithShortTargetOptionAndEntrypointWithoutExtension() {
        runCommand(
            listOf("-t", tempDir.toString()),
            "Plugin2026\n10.20.30\nindex\n",
        )

        val manifestFile = tempDir.resolve("vantail-plugin").resolve("manifest.json")
        val manifest = Files.readString(manifestFile, StandardCharsets.UTF_8)
        assertTrue(manifest.contains("\"name\": \"Plugin2026\""))
        assertTrue(manifest.contains("\"version\": \"10.20.30\""))
        assertTrue(manifest.contains("\"entrypoint\": \"index\""))
    }

    @Test
    fun escapesEntrypointValueInCreatedManifest() {
        runCommand(
            listOf("--target", tempDir.toString()),
            "myPlugin\n1.2.3\nindex\".js\n",
        )

        val manifestFile = tempDir.resolve("vantail-plugin").resolve("manifest.json")
        val expectedManifest = "{\n" +
            "  \"name\": \"myPlugin\",\n" +
            "  \"version\": \"1.2.3\",\n" +
            "  \"entrypoint\": \"index\\\".js\"\n" +
            "}\n"
        assertEquals(expectedManifest, Files.readString(manifestFile, StandardCharsets.UTF_8))
    }

    @Test
    fun refusesExistingProjectDirectoryWithoutModifyingIt() {
        val projectDirectory = tempDir.resolve("vantail-plugin")
        Files.createDirectory(projectDirectory)
        val existingFile = projectDirectory.resolve("existing.txt")
        Files.writeString(existingFile, "keep")

        assertThrows(FileAlreadyExistsException::class.java) {
            runCommand(
                listOf("--target", tempDir.toString()),
                "myPlugin\n0.1.0\nindex.js\n",
            )
        }

        assertTrue(Files.isDirectory(projectDirectory))
        assertTrue(Files.isRegularFile(existingFile))
        assertEquals("keep", Files.readString(existingFile, StandardCharsets.UTF_8))
        assertFalse(Files.exists(projectDirectory.resolve("manifest.json")))
        assertFalse(Files.exists(projectDirectory.resolve("dist")))
    }

    @Test
    fun cleansUpPartiallyCreatedProjectOnFailure() {
        val failingOperations = object : ProjectFileOperations {
            override fun createDirectory(path: Path) {
                FileSystem.createDirectory(path)
            }

            override fun writeUtf8File(path: Path, content: String) {
                throw IOException("simulated manifest write failure")
            }

            override fun deleteRecursively(path: Path) {
                FileSystem.deleteRecursively(path)
            }
        }
        val manifest = Manifest("myPlugin", "0.1.0", "index.js")

        val exception = assertThrows(IOException::class.java) {
            createProject(tempDir, manifest, failingOperations)
        }

        assertEquals("simulated manifest write failure", exception.message)
        assertFalse(Files.exists(tempDir.resolve("vantail-plugin")))
    }

    @Test
    fun preservesOriginalFailureWhenCleanupFails() {
        val failingOperations = object : ProjectFileOperations {
            override fun createDirectory(path: Path) {
                FileSystem.createDirectory(path)
            }

            override fun writeUtf8File(path: Path, content: String) {
                throw IOException("simulated manifest write failure")
            }

            override fun deleteRecursively(path: Path) {
                throw IOException("simulated cleanup failure")
            }
        }
        val manifest = Manifest("myPlugin", "0.1.0", "index.js")

        val exception = assertThrows(IOException::class.java) {
            createProject(tempDir, manifest, failingOperations)
        }

        assertEquals("simulated manifest write failure", exception.message)
        assertEquals(1, exception.suppressed.size)
        assertEquals("simulated cleanup failure", exception.suppressed[0].message)
    }
}
