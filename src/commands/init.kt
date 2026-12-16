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
        throw UnsupportedOperationException(
            "Interactive project creation in '$targetDirectory' is not implemented yet.",
        )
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
