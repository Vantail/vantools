import commands.validateEntrypoint
import commands.validatePackageName
import commands.validatePackageVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Verifies validation of interactive init input values.
 */
internal class InitValidationTest {
    @Test
    fun acceptsValidPackageNames() {
        val validNames = listOf("myPlugin123", "Plugin2026", "a", "ABC123xyz")
        for (name in validNames) {
            assertEquals(name, validatePackageName(name))
        }
    }

    @Test
    fun rejectsInvalidPackageNames() {
        val invalidNames = listOf(
            "",
            "my-plugin",
            "my_plugin",
            "my plugin",
            "my.plugin",
            "name123!",
            "café",
            "name\n",
        )
        for (name in invalidNames) {
            assertThrows(IllegalArgumentException::class.java) {
                validatePackageName(name)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            validatePackageName(null)
        }
    }

    @Test
    fun acceptsValidPackageVersions() {
        val validVersions = listOf("0.1.0", "1.0.0", "12.34.56", "0.0.0")
        for (version in validVersions) {
            assertEquals(version, validatePackageVersion(version))
        }
    }

    @Test
    fun rejectsInvalidPackageVersions() {
        val invalidVersions = listOf(
            "",
            "1.0",
            "1.0.0.0",
            "a.b.c",
            "1..0",
            ".1.0",
            "1.0.",
            "-1.0.0",
            "1.0.0-beta",
            "1.0.0 ",
            " 1.0.0",
        )
        for (version in invalidVersions) {
            assertThrows(IllegalArgumentException::class.java) {
                validatePackageVersion(version)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            validatePackageVersion(null)
        }
    }

    @Test
    fun acceptsValidEntrypoints() {
        val validEntrypoints = listOf("index.js", "main.ts", "index", "index.v2.js")
        for (entrypoint in validEntrypoints) {
            assertEquals(entrypoint, validateEntrypoint(entrypoint))
        }
    }

    @Test
    fun rejectsInvalidEntrypoints() {
        val invalidEntrypoints = listOf(
            "",
            "dist/index.js",
            "folder/file.js",
            "folder\\file.js",
            "/index.js",
            ".",
            "..",
        )
        for (entrypoint in invalidEntrypoints) {
            assertThrows(IllegalArgumentException::class.java) {
                validateEntrypoint(entrypoint)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            validateEntrypoint(null)
        }
    }
}
