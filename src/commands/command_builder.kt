package commands
/**
 * Declarative immutable builder for command metadata and parameters.
 *
 * The builder only defines metadata. Concrete [Command] implementations
 * delegate their metadata to a builder and provide their own execution logic.
 */
class CommandBuilder private constructor(
    /** The command name. */
    val name: String,
    /** The optional human-readable command description. */
    val description: String?,
    /** The declared parameters in declaration order. */
    val options: List<Command.Option>,
) {
    /**
     * Adds a parameter and returns a new builder with the updated definition.
     *
     * @param parameter the parameter name.
     * @param description the human-readable parameter description.
     * @param alias an optional short alias.
     * @return a new builder containing the added parameter.
     * @throws IllegalArgumentException when a value is blank or conflicts
     *     with an existing parameter or alias.
     */
    fun add(parameter: String, description: String, alias: String? = null): CommandBuilder {
        require(parameter.isNotBlank()) { "Parameter must not be blank." }
        require(description.isNotBlank()) { "Description must not be blank." }
        if (alias != null) {
            require(alias.isNotBlank()) { "Alias must not be blank." }
        }

        for (existingOption in options) {
            require(existingOption.parameter != parameter) {
                "Parameter '$parameter' is already defined."
            }
            if (alias != null) {
                require(existingOption.parameter != alias) {
                    "Alias '$alias' conflicts with parameter '${existingOption.parameter}'."
                }
            }
            if (existingOption.alias != null) {
                require(existingOption.alias != parameter) {
                    "Parameter '$parameter' conflicts with alias '${existingOption.alias}'."
                }
                if (alias != null) {
                    require(existingOption.alias != alias) {
                        "Alias '$alias' is already defined."
                    }
                }
            }
        }

        if (alias != null) {
            require(alias != parameter) {
                "Alias '$alias' must differ from parameter '$parameter'."
            }
        }

        val option = BuilderOption(parameter, description, alias)
        return CommandBuilder(name, this.description, options + option)
    }

    private data class BuilderOption(
        override val parameter: String,
        override val description: String,
        override val alias: String?,
    ) : Command.Option

    companion object {
        /**
         * Creates a command builder with the given name and optional description.
         *
         * @param command the command name.
         * @param description the optional human-readable command description.
         * @return a new builder with no parameters.
         * @throws IllegalArgumentException when the command name or supplied
         *     description is blank.
         */
        fun create(command: String, description: String? = null): CommandBuilder {
            require(command.isNotBlank()) { "Command name must not be blank." }
            if (description != null) {
                require(description.isNotBlank()) { "Description must not be blank." }
            }
            return CommandBuilder(command, description, emptyList())
        }
    }
}
