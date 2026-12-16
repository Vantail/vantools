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
    /** The command-specific version value. */
    val version: String,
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
        return CommandBuilder(name, this.description, version, options + option)
    }

    private data class BuilderOption(
        override val parameter: String,
        override val description: String,
        override val alias: String?,
    ) : Command.Option

    companion object {
        /**
         * Creates a command builder with the given name, optional description,
         * and explicit command-specific version.
         *
         * @param command the command name.
         * @param description the optional human-readable command description.
         * @param version the command-specific version value.
         * @return a new builder with no parameters.
         * @throws IllegalArgumentException when the command name, version, or
         *     supplied description is blank.
         */
        fun create(command: String, description: String? = null, version: String): CommandBuilder {
            require(command.isNotBlank()) { "Command name must not be blank." }
            if (description != null) {
                require(description.isNotBlank()) { "Description must not be blank." }
            }
            require(version.isNotBlank()) { "Command version must not be blank." }
            return CommandBuilder(command, description, version, emptyList())
        }
    }
}

/**
 * Registry that maps command names to concrete commands and dispatches
 * command-line arguments to the matching command.
 */
class CommandRegistry {
    private val commands: MutableMap<String, Command> = LinkedHashMap()

    /**
     * Registers a command under its name.
     *
     * @param command the command to register.
     * @throws IllegalArgumentException when the command name is blank or
     *     already registered.
     */
    fun register(command: Command) {
        require(command.name.isNotBlank()) { "Command name must not be blank." }
        require(!commands.containsKey(command.name)) {
            "Command '${command.name}' is already registered."
        }
        commands[command.name] = command
    }

    /**
     * Finds a registered command by name.
     *
     * @param name the command name.
     * @return the registered command, or null when no command matches.
     */
    fun find(name: String): Command? {
        return commands[name]
    }

    /**
     * Dispatches raw application arguments to the matching registered command.
     *
     * @param arguments the ordered application argument strings.
     * @throws IllegalArgumentException when no command is given or the
     *     command name is not registered.
     */
    fun dispatch(arguments: List<String>) {
        if (arguments.isEmpty()) {
            throw IllegalArgumentException("No command specified. Use 'van <command> [options]'.")
        }
        val commandName = arguments[0]
        val command = find(commandName) ?: throw IllegalArgumentException("Unknown command: '$commandName'.")

        val commandArguments = ArrayList<String>()
        var index = 1
        while (index < arguments.size) {
            commandArguments.add(arguments[index])
            index++
        }
        command.execute(commandArguments)
    }
}
