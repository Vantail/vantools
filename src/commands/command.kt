package commands

/**
 * Contract for an executable Vantools command.
 *
 * Each command exposes its metadata and implements its own execution logic.
 */
interface Command {
    /** The command name, for example `init`. */
    val name: String

    /** A human-readable description of the command, when supplied. */
    val description: String?

    /** The command-specific version value, for example `1.0.0`. */
    val version: String

    /** The command parameters in declaration order. */
    val options: List<Option>

    /**
     * Executes the command with the supplied raw arguments.
     *
     * @param arguments the ordered argument strings passed to the command.
     */
    fun execute(arguments: List<String>)

    /** Declarative metadata for one command parameter. */
    interface Option {
        /** The parameter name, for example `--target`. */
        val parameter: String

        /** A human-readable description of the parameter. */
        val description: String

        /** An optional short alias, for example `-t`. */
        val alias: String?
    }
}
