package io.github.pt9912.openiam.blf.model

import java.math.BigDecimal

/**
 * Liest JSON (RFC 8259) in die Werte, die [CanonicalJson] schreibt: `String`, `Long`, `Boolean`, `null`,
 * `Map<String, Any?>` und `List<Any?>`; eine Zahl mit Bruch oder Exponent wird `BigDecimal`. Eingaben gelten als
 * unvertrauenswürdig: Verschachtelung über [MAX_DEPTH], ein doppelter Schlüssel, ein ungültiges Zeichen und Text nach
 * dem Wert sind ein Fehler ([IllegalArgumentException]); die Meldung nennt die Stelle, nicht den Inhalt.
 */
object JsonReader {
    const val MAX_DEPTH = 64

    fun read(text: String): Any? = read(text, MAX_DEPTH)

    /** Liest persistiertes Audit-JSON ohne Aufrufstack je Container und ohne zusätzliche fachliche Tiefengrenze. */
    internal fun readStoredAudit(text: String): Any? = read(text, null)

    private fun read(text: String, maxDepth: Int?): Any? {
        val parser = Parser(text)
        val value = parser.value(maxDepth)
        parser.whitespace()
        parser.require(parser.atEnd(), "Text nach dem Wert")
        return value
    }

    private class Parser(private val text: String) {
        private var pos = 0

        fun atEnd() = pos >= text.length

        fun require(condition: Boolean, what: String) {
            if (!condition) throw IllegalArgumentException("JSON ungültig an Stelle $pos: $what")
        }

        fun whitespace() {
            while (!atEnd() && text[pos] in " \t\r\n") pos++
        }

        fun value(maxDepth: Int?): Any? {
            val pending = ArrayDeque<Frame>()
            while (true) {
                if (maxDepth != null) require(pending.size <= maxDepth, "Verschachtelung über $maxDepth")
                whitespace()
                require(!atEnd(), "Wert erwartet")
                val frame = startContainer()
                if (frame != null && !take(frame.end)) {
                    pending.addLast(frame)
                    frame.startItem(this)
                    continue
                }
                var value = if (frame != null) frame.contents else scalar()
                while (true) {
                    val parent = pending.lastOrNull() ?: return value
                    parent.add(value)
                    if (take(parent.end)) {
                        value = pending.removeLast().contents
                    } else {
                        require(take(','), "',' oder '${parent.end}' erwartet")
                        parent.startItem(this)
                        break
                    }
                }
            }
        }

        private fun startContainer(): Frame? = when (text[pos]) {
            '{' -> ObjectFrame().also { pos++ }
            '[' -> ArrayFrame().also { pos++ }
            else -> null
        }

        private fun take(token: Char): Boolean {
            whitespace()
            if (atEnd() || text[pos] != token) return false
            pos++
            return true
        }

        private fun scalar(): Any? = when (text[pos]) {
            '"' -> string()
            't' -> literal("true", true)
            'f' -> literal("false", false)
            'n' -> literal("null", null)
            else -> number()
        }

        private fun literal(word: String, value: Any?): Any? {
            require(text.startsWith(word, pos), "unbekanntes Literal")
            pos += word.length
            return value
        }

        private sealed interface Frame {
            val end: Char
            val contents: Any
            fun startItem(parser: Parser)
            fun add(value: Any?)
        }

        private class ObjectFrame : Frame {
            private val fields = LinkedHashMap<String, Any?>()
            private var key = ""
            override val end = '}'
            override val contents get() = fields

            override fun startItem(parser: Parser) = with(parser) {
                whitespace()
                require(!atEnd() && text[pos] == '"', "Schlüssel erwartet")
                key = string()
                require(take(':'), "':' erwartet")
                require(key !in fields, "doppelter Schlüssel")
            }

            override fun add(value: Any?) {
                fields[key] = value
            }
        }

        private class ArrayFrame : Frame {
            private val items = ArrayList<Any?>()
            override val end = ']'
            override val contents get() = items

            override fun startItem(parser: Parser) = Unit

            override fun add(value: Any?) {
                items += value
            }
        }

        private fun string(): String {
            pos++
            val out = StringBuilder()
            while (true) {
                require(!atEnd(), "Text nicht beendet")
                val char = text[pos++]
                when {
                    char == '"' -> return out.toString()
                    char == '\\' -> escape(out)
                    char < ' ' -> require(false, "Steuerzeichen im Text")
                    else -> out.append(char)
                }
            }
        }

        private fun escape(out: StringBuilder) {
            require(!atEnd(), "Escape nicht beendet")
            when (val char = text[pos++]) {
                '"', '\\', '/' -> out.append(char)
                'b' -> out.append('\b')
                'f' -> out.append('\u000C')
                'n' -> out.append('\n')
                'r' -> out.append('\r')
                't' -> out.append('\t')
                'u' -> {
                    require(pos + 4 <= text.length, "\\u ohne vier Hex-Ziffern")
                    val code = text.substring(pos, pos + 4).toIntOrNull(16)
                    require(code != null, "\\u ohne vier Hex-Ziffern")
                    out.append(code!!.toChar())
                    pos += 4
                }
                else -> require(false, "unbekanntes Escape")
            }
        }

        private fun number(): Any {
            val start = pos
            if (text[pos] == '-') pos++
            require(digitAhead(), "Zahl erwartet")
            if (text[pos] == '0') pos++ else skipDigits()
            val fractional = fraction()
            val exponential = exponent()
            val literal = text.substring(start, pos)
            val integral = !fractional && !exponential
            return if (integral) literal.toLongOrNull() ?: BigDecimal(literal) else BigDecimal(literal)
        }

        private fun fraction(): Boolean {
            if (atEnd() || text[pos] != '.') return false
            pos++
            require(digitAhead(), "Ziffer nach '.' erwartet")
            skipDigits()
            return true
        }

        private fun exponent(): Boolean {
            if (atEnd() || (text[pos] != 'e' && text[pos] != 'E')) return false
            pos++
            if (!atEnd() && (text[pos] == '+' || text[pos] == '-')) pos++
            require(digitAhead(), "Ziffer im Exponenten erwartet")
            skipDigits()
            return true
        }

        private fun digitAhead() = !atEnd() && text[pos].isAsciiDigit()

        private fun skipDigits() {
            while (digitAhead()) pos++
        }

        private fun Char.isAsciiDigit() = this in '0'..'9'
    }
}
