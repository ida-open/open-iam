package io.github.pt9912.openiam.blf.model

import java.math.BigDecimal
import java.security.MessageDigest

/**
 * Kanonisches JSON nach RFC 8785 für die Werte unten: Schlüssel aufsteigend nach UTF-16-Codeeinheiten, keine
 * Leerzeichen, Zahlen als exakte Dezimalzahl, Listen in der übergebenen Reihenfolge; in Zeichenketten sind allein `"`,
 * `\` und die Zeichen unter U+0020 maskiert, diese als `\b`, `\t`, `\n`, `\f`, `\r` oder `\u00xx`. Werte: `String`,
 * `Long`, `Int`, `BigDecimal`, `Boolean`, `null`, `Map<String, *>` und `List<*>`; ein anderer Wert ist ein Fehler des Aufrufers.
 *
 * Ganze Zahlen und `BigDecimal` bleiben exakt. Dezimalzahlen stehen ohne Exponent und ohne nachgestellte Nullen.
 * Ein einzelnes Surrogat in einer Zeichenkette kodiert [bytes] als `?` (RFC 8785 verlangt wohlgeformten Text).
 */
object CanonicalJson {
    fun write(value: Any?): String = StringBuilder().also { append(it, value) }.toString()

    fun bytes(value: Any?): ByteArray = write(value).toByteArray(Charsets.UTF_8)

    private fun append(out: StringBuilder, value: Any?) {
        when (value) {
            null -> out.append("null")
            is String -> appendString(out, value)
            is Boolean -> out.append(value)
            is Long, is Int -> out.append(value.toString())
            is BigDecimal -> out.append(value.stripTrailingZeros().toPlainString())
            is Map<*, *> -> {
                out.append('{')
                value.entries
                    .map { (key, item) -> requireNotNull(key as? String) { "Schlüssel ist kein Text" } to item }
                    .sortedBy { it.first }
                    .forEachIndexed { index, (key, item) ->
                        if (index > 0) out.append(',')
                        appendString(out, key)
                        out.append(':')
                        append(out, item)
                    }
                out.append('}')
            }
            is List<*> -> {
                out.append('[')
                value.forEachIndexed { index, item ->
                    if (index > 0) out.append(',')
                    append(out, item)
                }
                out.append(']')
            }
            else -> throw IllegalArgumentException("kein Wert des kanonischen JSON: ${value::class.simpleName}")
        }
    }

    private fun appendString(out: StringBuilder, value: String) {
        out.append('"')
        for (char in value) {
            when {
                char == '"' -> out.append("\\\"")
                char == '\\' -> out.append("\\\\")
                char == '\b' -> out.append("\\b")
                char == '\t' -> out.append("\\t")
                char == '\n' -> out.append("\\n")
                char == '\u000C' -> out.append("\\f")
                char == '\r' -> out.append("\\r")
                char < ' ' -> out.append("\\u%04x".format(char.code))
                else -> out.append(char)
            }
        }
        out.append('"')
    }
}

/** SHA-256 (FIPS 180-4) als Hex in Kleinbuchstaben. */
object Sha256 {
    fun hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    fun hex(text: String): String = hex(text.toByteArray(Charsets.UTF_8))
}
