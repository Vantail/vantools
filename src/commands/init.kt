package commands

import java.io.PrintWriter

/**
 * Interactive command that creates a new Vantail plugin project.
 */
class InitCommand(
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
