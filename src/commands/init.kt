package commands

import common.FileSystem
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.nio.charset.StandardCharsets

/**
 * Interactive command that creates a new Vantail plugin project.
 */
class InitCommand(
    private val output: PrintWriter = PrintWriter(System.out, true),
    private val input: BufferedReader = BufferedReader(InputStreamReader(System.`in`, StandardCharsets.UTF_8)),
) : Command {
    private val definition: CommandBuilder = CommandBuilder.create(
        command = "init",
        description = "Create a new Vantail plugin project.",
        version = "1.0.0",
    )
        .add("--target", "Target directory", "-t")
        .add("--help", "Display command usage", "-h")
        .add("--version", "Display the command version", "-v")

    override val name: String = definition.name
    override val description: String? = definition.description
    override val version: String = definition.version
    override val options: List<Command.Option> = definition.options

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
        FileSystem.resolveTargetDirectory(parsedArguments.target)
        validatePackageName(prompt("Package name: "))
        validatePackageVersion(prompt("Package version: "))
        validateEntrypoint(prompt("Entrypoint: "))
    }

    private fun prompt(label: String): String? {
        output.print(label)
        output.flush()
        return input.readLine()
    }

    private fun parseArguments(arguments: List<String>): ParsedArguments {
        var target: String? = null
        var help = false
        var version = false
        var index = 0
        while (index < arguments.size) {
            when (val argument = arguments[index]) {
                "--target", "-t" -> {
                    require(target == null) {
                        "Option '--target' may only be specified once."
                    }
                    require(index + 1 < arguments.size) {
                        "Option '--target' requires a directory value."
                    }
                    target = arguments[index + 1]
                    index += 2
                }
                "--help", "-h" -> {
                    require(!help) { "Option '--help' may only be specified once." }
                    help = true
                    index++
                }
                "--version", "-v" -> {
                    require(!version) {
                        "Option '--version' may only be specified once."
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

        require(!(help && version)) {
            "Options '--help' and '--version' cannot be combined."
        }
        require(!(help && target != null)) {
            "Option '--help' cannot be combined with '--target'."
        }
        require(!(version && target != null)) {
            "Option '--version' cannot be combined with '--target'."
        }

        return ParsedArguments(target, help, version)
    }

    private fun printUsage() {
        output.println("Usage: van init [options]")
        output.println()
        output.println(description)
        output.println()
        output.println("Options:")
        for (option in options) {
            val alias = option.alias
            val label = if (alias != null) "$alias, ${option.parameter}" else option.parameter
            output.println("  $label  ${option.description}")
        }
        output.flush()
    }

    private fun printVersion() {
        output.println("$name $version")
        output.flush()
    }

    private data class ParsedArguments(
        val target: String?,
        val help: Boolean,
        val version: Boolean,
    )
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
    if (value.isNullOrEmpty()) {
        throw IllegalArgumentException("Package name must not be empty.")
    }
    for (character in value) {
        val isAllowed = character in 'A'..'Z' ||
            character in 'a'..'z' ||
            character in '0'..'9'
        if (!isAllowed) {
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
    if (value.isNullOrEmpty()) {
        throw IllegalArgumentException("Package version must not be empty.")
    }
    val components = value.split('.')
    val hasValidShape = components.size == 3 && components.all { component -> component.isNotEmpty() }
    if (!hasValidShape) {
        throw IllegalArgumentException(
            "Package version must use the three-component numeric format '0.0.0': '$value'.",
        )
    }
    for (component in components) {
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
    if (value.isNullOrEmpty()) {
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
