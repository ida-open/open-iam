package io.github.pt9912.openiam.blf.model

import java.math.BigDecimal
import java.security.MessageDigest

/**
 * Kanonisches JSON nach RFC 8785 für die Werte unten: Schlüssel aufsteigend nach UTF-16-Codeeinheiten, keine
 * Leerzeichen, Zahlen als ganze Dezimalzahl, Listen in der übergebenen Reihenfolge; in Zeichenketten sind allein `"`,
 * `\` und die Zeichen unter U+0020 maskiert, diese als `\b`, `\t`, `\n`, `\f`, `\r` oder `\u00xx`. Werte: `String`,
 * `Long`, `Int`, `Boolean`, `null`, `Map<String, *>` und `List<*>`; ein anderer Wert ist ein Fehler des Aufrufers.
 *
 * Grenzen gegenüber RFC 8785: Eine ganze Zahl über 2^53 schreibt [write] als exakte Ganzzahl, RFC 8785 gibt den
 * Doppelwert aus; ein einzelnes Surrogat in einer Zeichenkette weist [write] nicht ab, [bytes] kodiert es als `?`
 * (RFC 8785 verlangt wohlgeformten Text). Zahlen unter 2^53 und wohlgeformte Zeichenketten stimmen überein.
 */
object CanonicalJson {
    fun write(value: Any?): String = render(value, decimals = null)

    fun bytes(value: Any?): ByteArray = write(value).toByteArray(Charsets.UTF_8)

    /** Kanonischer Befehlsinhalt mit exakten Dezimalzahlen nach SPEC-443 Nr. 3. */
    fun writeCommand(value: Any?): String = render(value, CommandDecimals())

    class CommandDecimalTooLarge : RuntimeException()

    private fun render(value: Any?, decimals: CommandDecimals?): String =
        StringBuilder().also { append(it, value, decimals) }.toString()

    private fun append(out: StringBuilder, value: Any?, decimals: CommandDecimals?) {
        when (value) {
            null -> out.append("null")
            is String -> appendString(out, value)
            is Boolean -> out.append(value)
            is Long, is Int -> out.append(value.toString())
            is BigDecimal -> out.append(requireNotNull(decimals) { "kein Wert des kanonischen JSON: BigDecimal" }.text(value))
            is Map<*, *> -> {
                out.append('{')
                value.entries
                    .map { (key, item) -> requireNotNull(key as? String) { "Schlüssel ist kein Text" } to item }
                    .sortedBy { it.first }
                    .forEachIndexed { index, (key, item) ->
                        if (index > 0) out.append(',')
                        appendString(out, key)
                        out.append(':')
                        append(out, item, decimals)
                    }
                out.append('}')
            }
            is List<*> -> {
                out.append('[')
                value.forEachIndexed { index, item ->
                    if (index > 0) out.append(',')
                    append(out, item, decimals)
                }
                out.append(']')
            }
            else -> throw IllegalArgumentException("kein Wert des kanonischen JSON: ${value::class.simpleName}")
        }
    }

    /** Jede Befehlsdarstellung erhält ein eigenes Budget für die expandierten Dezimalzahlen. */
    private class CommandDecimals {
        private var remaining = 1_048_576L

        fun text(value: BigDecimal): String {
            val normalized = try {
                value.stripTrailingZeros()
            } catch (_: ArithmeticException) {
                throw CommandDecimalTooLarge()
            }
            val digits = normalized.precision().toLong()
            val scale = normalized.scale().toLong()
            val length = when {
                scale <= 0 -> digits - scale
                digits > scale -> digits + 1
                else -> scale + 2
            } + if (normalized.signum() < 0) 1 else 0
            if (length > remaining) throw CommandDecimalTooLarge()
            remaining -= length
            return normalized.toPlainString()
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

/** Prüft, dass jede UTF-16-Codeeinheit zu einem Unicode-Codepunkt gehört. */
fun String.isWellFormedUtf16(): Boolean {
    var offset = 0
    while (offset < length) {
        val codePoint = codePointAt(offset)
        if (codePoint in Char.MIN_SURROGATE.code..Char.MAX_SURROGATE.code) return false
        offset += Character.charCount(codePoint)
    }
    return true
}
