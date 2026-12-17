package io.github.pt9912.openiam.blf.model

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/** Wert der Paketdatei: Objekt, Liste, Zeichenkette oder Wahrheitswert; Zahl und `null` führt die Datei nicht. */
sealed interface JsonValue {
    data class Obj(val fields: Map<String, JsonValue>) : JsonValue

    data class Arr(val items: List<JsonValue>) : JsonValue

    data class Str(val value: String) : JsonValue

    data class Bool(val value: Boolean) : JsonValue
}

/**
 * Verstoß gegen die Form der Paketdatei; `path` ist der Feldpfad (`$.rules[0].effect`), `reason` nennt keinen Wert.
 * `processDefinition` ist wahr, wenn der Verstoß in einer Prozessdefinition liegt (`PROCESS_DEFINITION_INVALID`).
 * `operation` ist wahr, wenn eine Operation (`op`) eines Ausdrucks an ihrer Stelle nicht zugelassen ist (SPEC-186
 * Nr. 2 und 3, SPEC-460); beim Laden ist das eine Abweisung mit Stand (SPEC-041 d)).
 */
class PackageFormatException(
    val path: String, val reason: String, val processDefinition: Boolean = false, val operation: Boolean = false,
) : RuntimeException("$path: $reason")

/**
 * Lesen der Paketdatei nach SPEC-463 Nr. 2: UTF-8 ohne Byte-Order-Mark, JSON ohne Zahl und `null`, Schlüssel allein aus
 * `[A-Za-z0-9_]` und je Objekt einmal, in Zeichenketten weder U+007F noch ein einzelnes Surrogat. Leerraum zwischen den
 * Elementen ist erlaubt; nach dem Wert folgt nichts.
 */
object PackageJson {
    fun parse(bytes: ByteArray): JsonValue {
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            throw PackageFormatException("$", "Byte-Order-Mark")
        }
        val text = try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        } catch (failure: CharacterCodingException) {
            throw PackageFormatException("$", "kein UTF-8")
        }
        val parser = Parser(text)
        val value = parser.value("$")
        parser.skipSpace()
        if (!parser.atEnd()) throw PackageFormatException("$", "Inhalt nach dem Wert")
        return value
    }

    private class Parser(private val text: String) {
        private var pos = 0

        fun atEnd() = pos >= text.length

        fun skipSpace() {
            while (pos < text.length && text[pos] in " \t\r\n") pos++
        }

        fun value(path: String): JsonValue {
            skipSpace()
            if (atEnd()) throw PackageFormatException(path, "Wert fehlt")
            return when (val c = text[pos]) {
                '{' -> obj(path)
                '[' -> arr(path)
                '"' -> JsonValue.Str(string(path))
                't' -> literal("true", path, JsonValue.Bool(true))
                'f' -> literal("false", path, JsonValue.Bool(false))
                'n' -> throw PackageFormatException(path, "null ist unzulässig")
                else -> if (c == '-' || c.isDigit()) {
                    throw PackageFormatException(path, "eine JSON-Zahl ist unzulässig, Zahlen stehen als Text")
                } else {
                    throw PackageFormatException(path, "kein JSON-Wert")
                }
            }
        }

        private fun literal(word: String, path: String, value: JsonValue): JsonValue {
            if (!text.startsWith(word, pos)) throw PackageFormatException(path, "kein JSON-Wert")
            pos += word.length
            return value
        }

        private fun obj(path: String): JsonValue {
            pos++
            val fields = LinkedHashMap<String, JsonValue>()
            skipSpace()
            if (!atEnd() && text[pos] == '}') {
                pos++
                return JsonValue.Obj(fields)
            }
            while (true) {
                skipSpace()
                if (atEnd() || text[pos] != '"') throw PackageFormatException(path, "Schlüssel erwartet")
                val key = string(path)
                if (!KEY.matches(key)) throw PackageFormatException(path, "Schlüssel nicht aus [A-Za-z0-9_]")
                if (key in fields) throw PackageFormatException("$path.$key", "doppelter Schlüssel")
                skipSpace()
                if (atEnd() || text[pos] != ':') throw PackageFormatException("$path.$key", "':' erwartet")
                pos++
                fields[key] = value("$path.$key")
                skipSpace()
                if (atEnd()) throw PackageFormatException(path, "Objekt nicht geschlossen")
                when (text[pos++]) {
                    ',' -> continue
                    '}' -> return JsonValue.Obj(fields)
                    else -> throw PackageFormatException(path, "',' oder '}' erwartet")
                }
            }
        }

        private fun arr(path: String): JsonValue {
            pos++
            val items = mutableListOf<JsonValue>()
            skipSpace()
            if (!atEnd() && text[pos] == ']') {
                pos++
                return JsonValue.Arr(items)
            }
            while (true) {
                items += value("$path[${items.size}]")
                skipSpace()
                if (atEnd()) throw PackageFormatException(path, "Liste nicht geschlossen")
                when (text[pos++]) {
                    ',' -> continue
                    ']' -> return JsonValue.Arr(items)
                    else -> throw PackageFormatException(path, "',' oder ']' erwartet")
                }
            }
        }

        private fun string(path: String): String {
            pos++
            val out = StringBuilder()
            while (true) {
                if (atEnd()) throw PackageFormatException(path, "Zeichenkette nicht geschlossen")
                val c = text[pos++]
                when {
                    c == '"' -> break
                    c == '\\' -> out.append(escape(path))
                    c < ' ' -> throw PackageFormatException(path, "Steuerzeichen in einer Zeichenkette")
                    else -> out.append(c)
                }
            }
            val value = out.toString()
            checkCodepoints(value, path)
            return value
        }

        private fun escape(path: String): Char {
            if (atEnd()) throw PackageFormatException(path, "Maskierung unvollständig")
            return when (val c = text[pos++]) {
                '"' -> '"'
                '\\' -> '\\'
                '/' -> '/'
                'b' -> '\b'
                'f' -> '\u000C'
                'n' -> '\n'
                'r' -> '\r'
                't' -> '\t'
                'u' -> {
                    if (pos + 4 > text.length) throw PackageFormatException(path, "Maskierung unvollständig")
                    val hex = text.substring(pos, pos + 4)
                    if (!HEX.matches(hex)) throw PackageFormatException(path, "Maskierung unvollständig")
                    pos += 4
                    hex.toInt(16).toChar()
                }
                else -> throw PackageFormatException(path, "unbekannte Maskierung \\$c")
            }
        }

        /** U+007F und ein einzelnes Surrogat sind unzulässig, auch maskiert (SPEC-463 Nr. 2). */
        private fun checkCodepoints(value: String, path: String) {
            var i = 0
            while (i < value.length) {
                val c = value[i]
                when {
                    c == '\u007F' -> throw PackageFormatException(path, "U+007F in einer Zeichenkette")
                    Character.isHighSurrogate(c) && i + 1 < value.length && Character.isLowSurrogate(value[i + 1]) ->
                        i++
                    Character.isSurrogate(c) -> throw PackageFormatException(path, "einzelnes Surrogat")
                }
                i++
            }
        }
    }

    private val KEY = Regex("[A-Za-z0-9_]+")
    private val HEX = Regex("[0-9A-Fa-f]{4}")
}

/**
 * Kanonische Form nach RFC 8785 für die Werte der Paketdatei (SPEC-463 Nr. 3): ohne Leerraum, Schlüssel aufsteigend
 * nach UTF-16-Codeeinheiten (bei Schlüsseln aus `[A-Za-z0-9_]` gleich der Bytefolge), Listen in ihrer Reihenfolge; in
 * Zeichenketten allein `"`, `\` und die Zeichen unter U+0020 maskiert, diese als `\b`, `\t`, `\n`, `\f`, `\r` oder
 * `\u00xx`.
 */
object Jcs {
    fun write(value: JsonValue): String = StringBuilder().also { append(it, value) }.toString()

    fun bytes(value: JsonValue): ByteArray = write(value).toByteArray(Charsets.UTF_8)

    /** Digest `sha256:<64 Hexziffern>` über die kanonische Form (SPEC-463 Nr. 4). */
    fun digest(value: JsonValue): String = "sha256:" + Sha256.hex(bytes(value))

    private fun append(out: StringBuilder, value: JsonValue) {
        when (value) {
            is JsonValue.Str -> string(out, value.value)
            is JsonValue.Bool -> out.append(value.value)
            is JsonValue.Arr -> {
                out.append('[')
                value.items.forEachIndexed { index, item ->
                    if (index > 0) out.append(',')
                    append(out, item)
                }
                out.append(']')
            }
            is JsonValue.Obj -> {
                out.append('{')
                value.fields.entries.sortedBy { it.key }.forEachIndexed { index, (key, item) ->
                    if (index > 0) out.append(',')
                    string(out, key)
                    out.append(':')
                    append(out, item)
                }
                out.append('}')
            }
        }
    }

    private fun string(out: StringBuilder, value: String) {
        out.append('"')
        for (c in value) {
            when (c) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\t' -> out.append("\\t")
                '\n' -> out.append("\\n")
                '\u000C' -> out.append("\\f")
                '\r' -> out.append("\\r")
                else -> if (c < ' ') out.append("\\u%04x".format(c.code)) else out.append(c)
            }
        }
        out.append('"')
    }
}
