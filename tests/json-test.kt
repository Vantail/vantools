import common.FileSystem
import common.Manifest
import common.encodeJsonString
import common.serializeManifest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Verifies manifest JSON serialization and string escaping.
 */
internal class JsonTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun serializesManifestWithDeterministicFieldOrder() {
        val manifest = Manifest("myPlugin123", "0.1.0", "index.js")

        val expected = "{\n" +
            "  \"name\": \"myPlugin123\",\n" +
            "  \"version\": \"0.1.0\",\n" +
            "  \"entrypoint\": \"index.js\"\n" +
            "}\n"

        assertEquals(expected, serializeManifest(manifest))
    }

    @Test
    fun escapesQuotesBackslashesAndControlCharacters() {
        val value = "quote\" backslash\\ newline\n carriage\r tab\t backspace\b formfeed\u000C control\u0001 café"

        val expected = "\"quote\\\" backslash\\\\ newline\\n carriage\\r tab\\t " +
            "backspace\\b formfeed\\f control\\u0001 café\""

        assertEquals(expected, encodeJsonString(value))
    }

    @Test
    fun escapesEveryControlCharacter() {
        var code = 0
        while (code < 0x20) {
            val encoded = encodeJsonString(String(charArrayOf(code.toChar())))
            var index = 0
            while (index < encoded.length) {
                val encodedCharacter = encoded[index]
                assertTrue(encodedCharacter.code >= 0x20)
                index++
            }
            code++
        }
    }

    @Test
    fun serializesValuesRequiringEscaping() {
        val manifest = Manifest("na\"me", "1.0.0", "back\\slash")

        val serialized = serializeManifest(manifest)

        assertTrue(serialized.contains("\"name\": \"na\\\"me\""))
        assertTrue(serialized.contains("\"entrypoint\": \"back\\\\slash\""))
        assertFalse(serialized.contains("\"name\": \"na\"me\""))
    }

    @Test
    fun writesValidUtf8Json() {
        val manifest = Manifest("plugin", "1.0.0", "入口.js")
        val serialized = serializeManifest(manifest)
        val file = tempDir.resolve("manifest.json")

        FileSystem.writeUtf8File(file, serialized)

        val bytes = Files.readAllBytes(file)
        val expectedBytes = serialized.toByteArray(StandardCharsets.UTF_8)
        assertTrue(bytes.contentEquals(expectedBytes))

        val decoder = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        assertEquals(serialized, decoder.decode(ByteBuffer.wrap(bytes)).toString())
    }
}
