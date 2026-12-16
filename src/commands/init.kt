package commands

import common.FileSystem
import common.Manifest
import common.serializeManifest
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.nio.charset.StandardCharsets
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path

private const val PROJECT_DIRECTORY_NAME = "vantail-plugin"
private const val DIST_DIRECTORY_NAME = "dist"
private const val MANIFEST_FILE_NAME = "manifest.json"

/**
 * Interactive command that creates a new Vantail plugin project.
 */
class InitCommand(
    private val input: BufferedReader = BufferedReader(InputStreamReader(System.`in`, StandardCharsets.UTF_8)),
    private val output: PrintWriter = PrintWriter(System.out, true),
) : Command {
    private val definition: CommandBuilder = CommandBuilder.create(
        command = "init",
        description = "Create a new Vantail plugin project.",
        version = "1.0.0",
    )
        .add("--target", "Target directory", "-t")
        .add("--help", "Display command usage", "-h")
        .add("--version", "Display the command version", "-v")

    override val name: String
        get() = definition.name

    override val description: String?
        get() = definition.description

    override val version: String
        get() = definition.version

    override val options: List<Command.Option>
        get() = definition.options

    override fun execute(arguments: List<String>) {
        val parsedArguments = parseArguments(arguments)
        if (parsedArguments.help) {
            printUsage()
            return
        }
        if (parsedArguments.version) {
            printVersion()
            return
        }
        val targetDirectory = FileSystem.resolveTargetDirectory(parsedArguments.target)
        val packageName = validatePackageName(prompt("Package name: "))
        val packageVersion = validatePackageVersion(prompt("Package version: "))
        val entrypoint = validateEntrypoint(prompt("Entrypoint: "))
        val manifest = Manifest(packageName, packageVersion, entrypoint)
        val projectDirectory = createProject(targetDirectory, manifest)
        output.println("Created Vantail plugin project at $projectDirectory")
        output.flush()
    }

    private fun prompt(label: String): String? {
        output.print(label)
        output.flush()
        return input.readLine()
    }

    private fun parseArguments(arguments: List<String>): ParsedArguments {
        var target: String? = null
        var isTargetSpecified = false
        var help = false
        var version = false
        var index = 0
        while (index < arguments.size) {
            val argument = arguments[index]
            when (argument) {
                "--target", "-t" -> {
                    if (isTargetSpecified) {
                        throw IllegalArgumentException("Option '--target' may only be specified once.")
                    }
                    if (index + 1 >= arguments.size) {
                        throw IllegalArgumentException("Option '--target' requires a directory value.")
                    }
                    target = arguments[index + 1]
                    isTargetSpecified = true
                    index += 2
                }
                "--help", "-h" -> {
                    if (help) {
                        throw IllegalArgumentException("Option '--help' may only be specified once.")
                    }
                    help = true
                    index++
                }
                "--version", "-v" -> {
                    if (version) {
                        throw IllegalArgumentException("Option '--version' may only be specified once.")
                    }
                    version = true
                    index++
                }
                else -> {
                    if (argument.startsWith("-")) {
                        throw IllegalArgumentException("Unknown option: '$argument'.")
                    }
                    throw IllegalArgumentException("Unexpected argument: '$argument'.")
                }
            }
        }

        if (help && version) {
            throw IllegalArgumentException("Options '--help' and '--version' cannot be combined.")
        }
        if (help && isTargetSpecified) {
            throw IllegalArgumentException("Option '--help' cannot be combined with '--target'.")
        }
        if (version && isTargetSpecified) {
            throw IllegalArgumentException("Option '--version' cannot be combined with '--target'.")
        }

        return ParsedArguments(target, help, version)
    }

    private fun printUsage() {
        output.println("Usage: van init [options]")
        output.println()
        output.println(definition.description)
        output.println()
        output.println("Options:")
        for (option in options) {
            val alias = option.alias
            if (alias != null) {
                output.println("  $alias, ${option.parameter}  ${option.description}")
            } else {
                output.println("  ${option.parameter}  ${option.description}")
            }
        }
        output.flush()
    }

    private fun printVersion() {
        output.println("${definition.name} ${definition.version}")
        output.flush()
    }

    private data class ParsedArguments(
        val target: String?,
        val help: Boolean,
        val version: Boolean,
    )
}

/**
 * Filesystem operations required to create a plugin project.
 */
internal interface ProjectFileOperations {
    fun createDirectory(path: Path)
    fun writeUtf8File(path: Path, content: String)
    fun deleteRecursively(path: Path)
}

private object DefaultProjectFileOperations : ProjectFileOperations {
    override fun createDirectory(path: Path) {
        FileSystem.createDirectory(path)
    }

    override fun writeUtf8File(path: Path, content: String) {
        FileSystem.writeUtf8File(path, content)
    }

    override fun deleteRecursively(path: Path) {
        FileSystem.deleteRecursively(path)
    }
}

/**
 * Creates a plugin project directory with its manifest and empty dist directory.
 *
 * @param targetDirectory the validated parent directory.
 * @param manifest the manifest values to write.
 * @param fileOperations the filesystem operations to use.
 * @return the created project directory.
 * @throws FileAlreadyExistsException when the project directory already exists.
 * @throws IOException when project creation fails.
 */
internal fun createProject(
    targetDirectory: Path,
    manifest: Manifest,
    fileOperations: ProjectFileOperations = DefaultProjectFileOperations,
): Path {
    val projectDirectory = targetDirectory.resolve(PROJECT_DIRECTORY_NAME)
    if (Files.exists(projectDirectory)) {
        throw FileAlreadyExistsException(
            projectDirectory.toString(),
            null,
            "Project directory already exists.",
        )
    }
    val manifestContent = serializeManifest(manifest)
    var projectCreated = false
    try {
        fileOperations.createDirectory(projectDirectory)
        projectCreated = true
        fileOperations.createDirectory(projectDirectory.resolve(DIST_DIRECTORY_NAME))
        fileOperations.writeUtf8File(projectDirectory.resolve(MANIFEST_FILE_NAME), manifestContent)
    } catch (exception: IOException) {
        if (projectCreated) {
            cleanupCreatedProject(projectDirectory, exception, fileOperations)
        }
        throw exception
    } catch (exception: SecurityException) {
        if (projectCreated) {
            cleanupCreatedProject(projectDirectory, exception, fileOperations)
        }
        throw exception
    }
    return projectDirectory
}

private fun cleanupCreatedProject(
    projectDirectory: Path,
    originalException: Exception,
    fileOperations: ProjectFileOperations,
) {
    try {
        fileOperations.deleteRecursively(projectDirectory)
    } catch (cleanupException: IOException) {
        originalException.addSuppressed(cleanupException)
    } catch (cleanupException: SecurityException) {
        originalException.addSuppressed(cleanupException)
    }
}

/**
 * Validates a package name for a new plugin project.
 *
 * @param value the entered package name, or null when input ended.
 * @return the unchanged validated package name.
 * @throws IllegalArgumentException when the value is empty or contains
 *     characters other than ASCII letters and digits.
 */
internal fun validatePackageName(value: String?): String {
    if (value == null || value.isEmpty()) {
        throw IllegalArgumentException("Package name must not be empty.")
    }
    for (character in value) {
        val isUppercaseLetter = character in 'A'..'Z'
        val isLowercaseLetter = character in 'a'..'z'
        val isDigit = character in '0'..'9'
        if (!isUppercaseLetter && !isLowercaseLetter && !isDigit) {
            throw IllegalArgumentException(
                "Package name may contain only ASCII letters and digits: '$value'.",
            )
        }
    }
    return value
}

/**
 * Validates a package version in three numeric components.
 *
 * @param value the entered package version, or null when input ended.
 * @return the unchanged validated package version.
 * @throws IllegalArgumentException when the value is empty or does not use
 *     the `0.0.0` format.
 */
internal fun validatePackageVersion(value: String?): String {
    if (value == null || value.isEmpty()) {
        throw IllegalArgumentException("Package version must not be empty.")
    }
    val components = value.split('.')
    if (components.size != 3) {
        throw IllegalArgumentException(
            "Package version must use the three-component numeric format '0.0.0': '$value'.",
        )
    }
    for (component in components) {
        if (component.isEmpty()) {
            throw IllegalArgumentException(
                "Package version must use the three-component numeric format '0.0.0': '$value'.",
            )
        }
        for (character in component) {
            if (character !in '0'..'9') {
                throw IllegalArgumentException(
                    "Package version components must contain only digits: '$value'.",
                )
            }
        }
    }
    return value
}

/**
 * Validates an entrypoint filename for a new plugin project.
 *
 * @param value the entered entrypoint, or null when input ended.
 * @return the unchanged validated entrypoint.
 * @throws IllegalArgumentException when the value is empty, is a directory
 *     reference, or contains path separators.
 */
internal fun validateEntrypoint(value: String?): String {
    if (value == null || value.isEmpty()) {
        throw IllegalArgumentException("Entrypoint must not be empty.")
    }
    if (value == "." || value == "..") {
        throw IllegalArgumentException("Entrypoint must be a single filename: '$value'.")
    }
    for (character in value) {
        if (character == '/' || character == '\\') {
            throw IllegalArgumentException(
                "Entrypoint must be a single filename without path separators: '$value'.",
            )
        }
    }
    return value
}
