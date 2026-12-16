import common.FileSystem
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.charset.StandardCharsets
import java.nio.file.AccessDeniedException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.NoSuchFileException
import java.nio.file.NotDirectoryException
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.PosixFilePermission
import java.util.UUID

/**
 * Verifies cross-platform path resolution and filesystem helpers.
 */
internal class FileSystemTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun usesCurrentWorkingDirectoryAsDefaultTarget() {
        val expected = FileSystem.currentWorkingDirectory()

        val resolved = FileSystem.resolveTargetDirectory(null)

        assertEquals(expected, resolved)
        assertTrue(Files.isDirectory(resolved))
    }

    @Test
    fun resolvesValidExplicitTargetDirectory() {
        val expected = tempDir.toAbsolutePath().normalize()

        val resolved = FileSystem.resolveTargetDirectory(tempDir.toString())

        assertEquals(expected, resolved)
    }

    @Test
    fun resolvesRelativePathAgainstWorkingDirectory() {
        val workingDirectory = FileSystem.currentWorkingDirectory()
        assumeTrue(workingDirectory.root == tempDir.root)

        val expected = tempDir.toAbsolutePath().normalize()
        val relativePath = workingDirectory.relativize(expected)
        assumeTrue(relativePath.toString().isNotEmpty())

        val resolved = FileSystem.resolveTargetDirectory(relativePath.toString())

        assertEquals(expected, resolved)
    }

    @Test
    fun expandsLeadingTildeToHomeDirectory() {
        val homeDirectory = Paths.get(System.getProperty("user.home")).toAbsolutePath().normalize()
        assumeTrue(Files.exists(homeDirectory) && Files.isDirectory(homeDirectory))
        assumeTrue(Files.isWritable(homeDirectory))

        val resolved = FileSystem.resolveTargetDirectory("~")

        assertEquals(homeDirectory, resolved)
    }

    @Test
    fun expandsTildePrefixBeforeValidatingTarget() {
        val homeDirectory = Paths.get(System.getProperty("user.home")).toAbsolutePath().normalize()
        val missingName = "vantools-missing-" + UUID.randomUUID().toString()

        val exception = assertThrows(NoSuchFileException::class.java) {
            FileSystem.resolveTargetDirectory("~/$missingName")
        }

        assertEquals(homeDirectory.resolve(missingName).toString(), exception.file)
    }

    @Test
    fun rejectsMissingTarget() {
        val missingDirectory = tempDir.resolve("missing")

        val exception = assertThrows(NoSuchFileException::class.java) {
            FileSystem.resolveTargetDirectory(missingDirectory.toString())
        }

        val message = exception.message ?: ""
        assertTrue(message.contains("Target directory does not exist"))
    }

    @Test
    fun rejectsNonDirectoryTarget() {
        val file = tempDir.resolve("file.txt")
        Files.writeString(file, "content")

        assertThrows(NotDirectoryException::class.java) {
            FileSystem.resolveTargetDirectory(file.toString())
        }
    }

    @Test
    fun rejectsUnwritableTargetWhenPlatformPermits() {
        val fileSystem = tempDir.fileSystem
        assumeTrue(fileSystem.supportedFileAttributeViews().contains("posix"))

        val originalPermissions = Files.getPosixFilePermissions(tempDir)
        try {
            val readOnlyPermissions = setOf(
                PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_EXECUTE,
            )
            Files.setPosixFilePermissions(tempDir, readOnlyPermissions)
            assumeTrue(!Files.isWritable(tempDir))

            assertThrows(AccessDeniedException::class.java) {
                FileSystem.resolveTargetDirectory(tempDir.toString())
            }
        } finally {
            Files.setPosixFilePermissions(tempDir, originalPermissions)
        }
    }

    @Test
    fun rejectsEmptyTarget() {
        assertThrows(IllegalArgumentException::class.java) {
            FileSystem.resolveTargetDirectory("")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FileSystem.resolveTargetDirectory("   ")
        }
    }

    @Test
    fun rejectsForeignPathSyntax() {
        val osName = System.getProperty("os.name").lowercase()
        val isWindows = osName.contains("win")
        val foreignPath = if (isWindows) {
            "/usr/local/vantail-plugin"
        } else {
            "C:\\Users\\example\\vantail-plugin"
        }

        assertThrows(IllegalArgumentException::class.java) {
            FileSystem.resolveTargetDirectory(foreignPath)
        }

        if (!isWindows) {
            assertThrows(IllegalArgumentException::class.java) {
                FileSystem.resolveTargetDirectory("folder\\subfolder")
            }
        }
    }

    @Test
    fun reportsPathExistence() {
        val existing = tempDir.resolve("existing")
        FileSystem.createDirectory(existing)

        assertTrue(FileSystem.exists(existing))
        assertFalse(FileSystem.exists(tempDir.resolve("missing")))
    }

    @Test
    fun createsDirectoryAndWritesUtf8FileWithoutOverwriting() {
        val directory = tempDir.resolve("created")
        FileSystem.createDirectory(directory)

        assertTrue(Files.isDirectory(directory))
        assertThrows(FileAlreadyExistsException::class.java) {
            FileSystem.createDirectory(directory)
        }

        val file = directory.resolve("file.txt")
        FileSystem.writeUtf8File(file, "héllo")

        assertEquals("héllo", Files.readString(file, StandardCharsets.UTF_8))
        assertThrows(FileAlreadyExistsException::class.java) {
            FileSystem.writeUtf8File(file, "other")
        }
        assertEquals("héllo", Files.readString(file, StandardCharsets.UTF_8))
    }

    @Test
    fun deletesDirectoryTreeRecursively() {
        val directory = tempDir.resolve("tree")
        FileSystem.createDirectory(directory)
        FileSystem.createDirectory(directory.resolve("nested"))
        FileSystem.writeUtf8File(directory.resolve("nested").resolve("file.txt"), "content")

        FileSystem.deleteRecursively(directory)

        assertFalse(Files.exists(directory))
    }

    @Test
    fun deletingMissingPathDoesNothing() {
        val missing = tempDir.resolve("missing")

        FileSystem.deleteRecursively(missing)

        assertFalse(Files.exists(missing))
    }

    @Test
    fun wrapsInvalidPathWithCause() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            FileSystem.resolveTargetDirectory("bad\u0000name")
        }

        assertTrue(exception.cause is InvalidPathException)
    }
}
