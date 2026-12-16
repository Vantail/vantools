package common

import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.AccessDeniedException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.NoSuchFileException
import java.nio.file.NotDirectoryException
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.BasicFileAttributes

/**
 * Centralized cross-platform filesystem and path operations.
 */
object FileSystem {
    /**
     * Returns the current working directory as an absolute normalized path.
     */
    fun currentWorkingDirectory(): Path {
        return Paths.get("").toAbsolutePath().normalize()
    }

    /**
     * Resolves and validates a target directory.
     *
     * When no target is supplied, the current working directory is used.
     * Relative paths resolve against the current working directory. A leading
     * `~` expands to the current user's home directory.
     *
     * @param target the raw target path, or null to use the current working
     *     directory.
     * @return the resolved absolute target directory.
     * @throws IllegalArgumentException when the target is empty, invalid, or
     *     uses foreign operating-system path syntax.
     * @throws NoSuchFileException when the target does not exist.
     * @throws NotDirectoryException when the target is not a directory.
     * @throws AccessDeniedException when the target is not writable.
     */
    fun resolveTargetDirectory(target: String?): Path {
        if (target == null) {
            val currentDirectory = currentWorkingDirectory()
            validateTargetDirectory(currentDirectory)
            return currentDirectory
        }
        if (target.isBlank()) {
            throw IllegalArgumentException("Target directory must not be empty.")
        }
        rejectForeignPathSyntax(target)
        val targetPath = parsePath(target)
        val resolvedPath = resolveAgainstWorkingDirectory(targetPath)
        validateTargetDirectory(resolvedPath)
        return resolvedPath
    }

    /**
     * Creates a single directory.
     *
     * @param path the directory path to create.
     * @throws java.nio.file.FileAlreadyExistsException when the path already
     *     exists.
     * @throws IOException when the directory cannot be created.
     */
    fun createDirectory(path: Path) {
        Files.createDirectory(path)
    }

    /**
     * Writes UTF-8 text to a new file without overwriting existing files.
     *
     * @param path the file path to create.
     * @param content the UTF-8 text content.
     * @throws java.nio.file.FileAlreadyExistsException when the file already
     *     exists.
     * @throws IOException when the file cannot be created or written.
     */
    fun writeUtf8File(path: Path, content: String) {
        Files.writeString(
            path,
            content,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE_NEW,
            StandardOpenOption.WRITE,
        )
    }

    /**
     * Deletes a file or directory tree recursively.
     *
     * Only call this for resources owned by the current operation.
     *
     * @param path the path to delete.
     * @throws IOException when a file or directory cannot be deleted.
     */
    fun deleteRecursively(path: Path) {
        if (!Files.exists(path)) {
            return
        }
        Files.walkFileTree(path, object : SimpleFileVisitor<Path>() {
            override fun visitFile(file: Path, attributes: BasicFileAttributes): FileVisitResult {
                Files.delete(file)
                return FileVisitResult.CONTINUE
            }

            override fun postVisitDirectory(directory: Path, exception: IOException?): FileVisitResult {
                if (exception != null) {
                    throw exception
                }
                Files.delete(directory)
                return FileVisitResult.CONTINUE
            }
        })
    }

    private fun parsePath(target: String): Path {
        val expandedHomePath = expandHomeDirectory(target)
        try {
            if (expandedHomePath != null) {
                return expandedHomePath
            }
            return Paths.get(target)
        } catch (exception: InvalidPathException) {
            throw IllegalArgumentException(
                "Invalid target path '$target': ${exception.reason}.",
                exception,
            )
        }
    }

    private fun expandHomeDirectory(target: String): Path? {
        val homeDirectory = Paths.get(System.getProperty("user.home"))
        if (target == "~") {
            return homeDirectory
        }
        val isWindows = isWindowsPlatform()
        if (target.startsWith("~/") || (isWindows && target.startsWith("~\\"))) {
            val remainder = target.substring(2)
            if (remainder.isEmpty()) {
                return homeDirectory
            }
            return homeDirectory.resolve(Paths.get(remainder))
        }
        return null
    }

    private fun resolveAgainstWorkingDirectory(targetPath: Path): Path {
        if (targetPath.isAbsolute) {
            return targetPath.normalize()
        }
        return currentWorkingDirectory().resolve(targetPath).normalize()
    }

    private fun validateTargetDirectory(path: Path) {
        if (!Files.exists(path)) {
            throw NoSuchFileException(path.toString(), null, "Target directory does not exist.")
        }
        if (!Files.isDirectory(path)) {
            throw NotDirectoryException(path.toString())
        }
        if (!Files.isWritable(path)) {
            throw AccessDeniedException(path.toString(), null, "Target directory is not writable.")
        }
    }

    private fun rejectForeignPathSyntax(target: String) {
        if (isWindowsPlatform()) {
            if (target.startsWith("/")) {
                throw IllegalArgumentException(
                    "Target path uses Unix-style absolute path syntax, which is not supported on Windows: '$target'. Use a native path.",
                )
            }
            return
        }
        if (target.length >= 2 && isAsciiLetter(target[0]) && target[1] == ':') {
            throw IllegalArgumentException(
                "Target path uses Windows drive syntax, which is not supported on this platform: '$target'. Use a native path.",
            )
        }
        if (target.contains('\\')) {
            throw IllegalArgumentException(
                "Target path uses Windows path separators, which are not supported on this platform: '$target'. Use native path separators.",
            )
        }
    }

    private fun isWindowsPlatform(): Boolean {
        val osName = System.getProperty("os.name")
        if (osName == null) {
            return false
        }
        return osName.lowercase().contains("win")
    }

    private fun isAsciiLetter(character: Char): Boolean {
        return character in 'A'..'Z' || character in 'a'..'z'
    }
}
