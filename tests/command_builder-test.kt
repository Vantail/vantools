import commands.CommandBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Verifies command metadata and parameter definitions built by CommandBuilder.
 */
internal class CommandBuilderTest {
    @Test
    fun createsCommandWithoutDescription() {
        val builder = CommandBuilder.create("init", version = "1.0.0")

        assertEquals("init", builder.name)
        assertNull(builder.description)
        assertEquals("1.0.0", builder.version)
        assertTrue(builder.options.isEmpty())
    }

    @Test
    fun createsCommandWithDescription() {
        val builder = CommandBuilder.create("init", "Initialize a new project", "1.0.0")

        assertEquals("init", builder.name)
        assertEquals("Initialize a new project", builder.description)
        assertEquals("1.0.0", builder.version)
        assertTrue(builder.options.isEmpty())
    }

    @Test
    fun addsParameterWithoutAlias() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--force", "Overwrite existing files")

        assertEquals(1, builder.options.size)
        assertEquals("--force", builder.options[0].parameter)
        assertEquals("Overwrite existing files", builder.options[0].description)
        assertNull(builder.options[0].alias)
    }

    @Test
    fun addsParameterWithAlias() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory", "-t")

        assertEquals(1, builder.options.size)
        assertEquals("--target", builder.options[0].parameter)
        assertEquals("Target directory", builder.options[0].description)
        assertEquals("-t", builder.options[0].alias)
    }

    @Test
    fun chainsMultipleParametersInOrder() {
        val builder = CommandBuilder.create("init", "Initialize a new project", "1.0.0")
            .add("--target", "Target directory", "-t")
            .add("--force", "Overwrite existing files")

        assertEquals(2, builder.options.size)
        assertEquals("--target", builder.options[0].parameter)
        assertEquals("-t", builder.options[0].alias)
        assertEquals("--force", builder.options[1].parameter)
        assertNull(builder.options[1].alias)
    }

    @Test
    fun keepsOriginalBuilderUnchangedWhenAdding() {
        val original = CommandBuilder.create("init", version = "1.0.0")
        val extended = original.add("--target", "Target directory", "-t")

        assertTrue(original.options.isEmpty())
        assertEquals(1, extended.options.size)
        assertEquals("--target", extended.options[0].parameter)
    }

    @Test
    fun rejectsBlankCommandName() {
        assertThrows(IllegalArgumentException::class.java) {
            CommandBuilder.create("", version = "1.0.0")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CommandBuilder.create("   ", version = "1.0.0")
        }
    }

    @Test
    fun rejectsBlankCommandVersion() {
        assertThrows(IllegalArgumentException::class.java) {
            CommandBuilder.create("init", version = "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CommandBuilder.create("init", version = "   ")
        }
    }

    @Test
    fun rejectsBlankProvidedDescription() {
        assertThrows(IllegalArgumentException::class.java) {
            CommandBuilder.create("init", "   ", "1.0.0")
        }
    }

    @Test
    fun rejectsBlankParameterAndDescription() {
        val builder = CommandBuilder.create("init", version = "1.0.0")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("", "Target directory")
        }
        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--target", "   ")
        }
    }

    @Test
    fun rejectsBlankAlias() {
        val builder = CommandBuilder.create("init", version = "1.0.0")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--target", "Target directory", "   ")
        }
    }

    @Test
    fun rejectsAliasEqualToParameter() {
        val builder = CommandBuilder.create("init", version = "1.0.0")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--force", "Overwrite existing files", "--force")
        }
    }

    @Test
    fun rejectsDuplicateParameter() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory", "-t")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--target", "Another description")
        }
    }

    @Test
    fun rejectsDuplicateAlias() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory", "-t")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--type", "Target type", "-t")
        }
    }

    @Test
    fun rejectsAliasConflictingWithExistingParameter() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("--output", "Output directory", "--target")
        }
    }

    @Test
    fun rejectsParameterConflictingWithExistingAlias() {
        val builder = CommandBuilder.create("init", version = "1.0.0")
            .add("--target", "Target directory", "-t")

        assertThrows(IllegalArgumentException::class.java) {
            builder.add("-t", "Target alias")
        }
    }
}
