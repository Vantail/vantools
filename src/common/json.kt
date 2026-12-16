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
    val builder = StringBuilder()
    builder.append("{\n")
    builder.append("  \"name\": ")
    builder.append(encodeJsonString(manifest.name))
    builder.append(",\n")
    builder.append("  \"version\": ")
    builder.append(encodeJsonString(manifest.version))
    builder.append(",\n")
    builder.append("  \"entrypoint\": ")
    builder.append(encodeJsonString(manifest.entrypoint))
    builder.append("\n")
    builder.append("}\n")
    return builder.toString()
}

/**
 * Encodes a string as a JSON string literal with required escaping.
 *
 * @param value the raw string value.
 * @return the quoted and escaped JSON string literal.
 */
fun encodeJsonString(value: String): String {
    val builder = StringBuilder()
    builder.append('"')
    var index = 0
    while (index < value.length) {
        val character = value[index]
        when (character) {
            '"' -> builder.append("\\\"")
            '\\' -> builder.append("\\\\")
            '\b' -> builder.append("\\b")
            '\u000C' -> builder.append("\\f")
            '\n' -> builder.append("\\n")
            '\r' -> builder.append("\\r")
            '\t' -> builder.append("\\t")
            else -> {
                if (character.code < 0x20) {
                    builder.append("\\u")
                    builder.append(character.code.toString(16).padStart(4, '0'))
                } else {
                    builder.append(character)
                }
            }
        }
        index++
    }
    builder.append('"')
    return builder.toString()
}
