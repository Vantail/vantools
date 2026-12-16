package common

/**
 * Fixed manifest structure for a Vantail plugin project.
 */
data class Manifest(
    val name: String,
    val version: String,
    val entrypoint: String,
)

/**
 * Serializes a manifest as deterministic UTF-8 JSON text.
 *
 * Fields are always written in the order `name`, `version`, `entrypoint`.
 *
 * @param manifest the manifest values to serialize.
 * @return the formatted JSON object with a trailing newline.
 */
fun serializeManifest(manifest: Manifest): String {
    return buildString {
        append("{\n")
        append("  \"name\": ${encodeJsonString(manifest.name)},\n")
        append("  \"version\": ${encodeJsonString(manifest.version)},\n")
        append("  \"entrypoint\": ${encodeJsonString(manifest.entrypoint)}\n")
        append("}\n")
    }
}

/**
 * Encodes a string as a JSON string literal with required escaping.
 *
 * @param value the raw string value.
 * @return the quoted and escaped JSON string literal.
 */
fun encodeJsonString(value: String): String {
    return buildString {
        append('"')
        for (character in value) {
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (character.code < 0x20) {
                        append("\\u")
                        append(character.code.toString(16).padStart(4, '0'))
                    } else {
                        append(character)
                    }
                }
            }
        }
        append('"')
    }
}
