package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

internal typealias Zeile = Map<String, Any?>

/** Spalten mit ihrem PostgreSQL-Typnamen, Pflichtspalten, Primärschlüssel und Indizes einer Tabelle des Schemas. */
internal class Tabelle(
    val name: String,
    val columns: Map<String, String>,
    val required: Set<String>,
    val key: List<String>,
    val indices: Map<String, List<String>>,
)

/** Zeile, vorgeschlagene Zeile eines `ON CONFLICT` und die Parameter der Anweisung in Textreihenfolge. */
internal class Lage(val row: Zeile, val parameters: List<Any?>, val excluded: Zeile = emptyMap())

internal class Ausdruck(val type: String?, val eval: (Lage) -> Any?)

/** Wortfolge einer Anweisung. Ein nicht erwartetes Wort endet mit einem Fehler, der die Anweisung nennt. */
internal class SqlWorte(private val sql: String) {
    private val words = WORD.findAll(sql).map { it.value }.filterNot { it.startsWith("/*") }.toList()
    private var position = 0
    private var parameters = 0

    fun peek(offset: Int = 0): String = words.getOrElse(position + offset) { "" }
    fun next(): String = peek().also { position++ }
    fun at(vararg expected: String) = expected.indices.all { peek(it).equals(expected[it], ignoreCase = true) }
    fun take(vararg expected: String): Boolean = at(*expected).also { if (it) position += expected.size }
    fun require(vararg expected: String) { if (!take(*expected)) unsupported() }
    fun end() { if (position < words.size) unsupported() }
    fun parameter(): Int = parameters++
    fun unsupported(): Nothing = error("Nicht unterstützte Anweisung bei „${peek()}“: $sql")

    fun <T> list(read: () -> T): List<T> = buildList {
        do add(read()) while (take(","))
    }

    private companion object {
        val WORD = Regex("/\\*.*?\\*/|\"[^\"]*\"|'[^']*'|[A-Za-z_][A-Za-z0-9_.]*|[0-9]+|<=|>=|<>|::|@>|[^\\s]")
    }
}

/** Ausdrücke der verwendeten Speicheranweisungen mit der dreiwertigen Logik von SQL. */
internal class SqlAusdruecke(private val words: SqlWorte, private val table: Tabelle) {
    fun condition(): Ausdruck {
        var left = conjunction()
        while (words.take("OR")) left = logic(left, conjunction(), absorbing = true)
        return left
    }

    private fun conjunction(): Ausdruck {
        var left = negation()
        while (words.take("AND")) left = logic(left, negation(), absorbing = false)
        return left
    }

    private fun logic(left: Ausdruck, right: Ausdruck, absorbing: Boolean) = Ausdruck("bool") { state ->
        val values = listOf(left.eval(state), right.eval(state))
        if (absorbing in values) absorbing else if (null in values) null else !absorbing
    }

    private fun negation(): Ausdruck {
        if (!words.take("NOT")) return predicate()
        val inner = negation()
        return Ausdruck("bool") { state -> (inner.eval(state) as Boolean?)?.not() }
    }

    private fun predicate(): Ausdruck {
        val left = operand()
        if (words.take("IS", "NOT", "NULL")) return Ausdruck("bool") { left.eval(it) != null }
        if (words.take("IS", "NULL")) return Ausdruck("bool") { left.eval(it) == null }
        if (words.take("BETWEEN")) {
            val low = operand()
            words.require("AND")
            val high = operand()
            return logic(compare(left, low) { it >= 0 }, compare(left, high) { it <= 0 }, absorbing = false)
        }
        if (words.take("IN", "(")) {
            val values = words.list(::operand)
            words.require(")")
            return member(left) { state -> values.map { it.eval(state) } }
        }
        if (words.take("=", "ANY", "(")) {
            val values = operand()
            words.require(")")
            return member(left) { state -> values.eval(state) as List<*> }
        }
        if (words.take("@>")) {
            val part = operand()
            return Ausdruck("bool") { state ->
                val whole = left.eval(state) as String?
                whole?.let { containsJson(JsonReader.read(it), JsonReader.read(part.eval(state) as String)) }
            }
        }
        if (words.peek() !in COMPARISONS) return left
        val comparison = COMPARISONS.getValue(words.next())
        return compare(left, operand(), comparison)
    }

    private fun compare(left: Ausdruck, right: Ausdruck, comparison: (Int) -> Boolean): Ausdruck {
        return Ausdruck("bool") { state ->
            val a = left.eval(state)
            val b = right.eval(state)
            if (a == null || b == null) null else comparison(compareSql(a, b))
        }
    }

    private fun member(left: Ausdruck, values: (Lage) -> List<*>) = Ausdruck("bool") { state ->
        left.eval(state)?.let { value -> values(state).any { it != null && compareSql(value, it) == 0 } }
    }

    /** `::jsonb` und `COLLATE` ändern den gespeicherten Wert nicht. */
    fun operand(): Ausdruck = primary().also {
        words.take("::", "jsonb")
        if (words.take("COLLATE")) words.next()
    }

    /** Enthaltensein eines JSON-Werts nach der Regel von `jsonb @>` für Objekte, Felder und skalare Werte. */
    private fun containsJson(whole: Any?, part: Any?): Boolean = when {
        whole is Map<*, *> && part is Map<*, *> -> part.all { (key, value) -> key in whole && containsJson(whole[key], value) }
        whole is List<*> && part is List<*> -> part.all { value -> whole.any { containsJson(it, value) } }
        else -> whole == part
    }

    private fun primary(): Ausdruck {
        if (words.take("(")) return condition().also { words.require(")") }
        if (words.take("?")) {
            val index = words.parameter()
            return Ausdruck(null) { it.parameters[index] }
        }
        if (words.take("CAST", "(")) {
            val value = operand()
            words.require("AS")
            return Ausdruck(words.next(), value.eval).also { words.require(")") }
        }
        if (words.peek(1) == "(") return function(words.next())
        val word = words.next()
        return literal(word) ?: column(word)
    }

    private fun literal(word: String): Ausdruck? = when {
        word.equals("TRUE", ignoreCase = true) -> Ausdruck("bool") { true }
        word.equals("FALSE", ignoreCase = true) -> Ausdruck("bool") { false }
        word.equals("NULL", ignoreCase = true) -> Ausdruck(null) { null }
        word.startsWith("'") -> Ausdruck("text") { word.trim('\'') }
        word.all(Char::isDigit) -> Ausdruck("int8") { word.toLong() }
        else -> null
    }

    private fun column(word: String): Ausdruck {
        val name = word.substringAfterLast('.')
        val type = table.columns[name] ?: words.unsupported()
        return if (word.startsWith("excluded.", ignoreCase = true)) Ausdruck(type) { it.excluded[name] }
        else Ausdruck(type) { it.row[name] }
    }

    private fun function(name: String): Ausdruck {
        words.require("(")
        val arguments = words.list(::operand)
        words.require(")")
        return when (name.lowercase()) {
            "row" -> Ausdruck("record") { state ->
                arguments.map { it.eval(state) }.takeUnless { null in it }
            }
            "coalesce" -> Ausdruck(arguments.first().type) { state -> arguments.firstNotNullOfOrNull { it.eval(state) } }
            "to_jsonb", "convert_to" -> arguments.first()
            else -> error("Nicht unterstützte Funktion: $name")
        }
    }

    private companion object {
        val COMPARISONS: Map<String, (Int) -> Boolean> = mapOf(
            "=" to { it == 0 }, "<>" to { it != 0 }, "<" to { it < 0 }, "<=" to { it <= 0 }, ">" to { it > 0 }, ">=" to { it >= 0 },
        )
    }
}

/** Vergleich zweier Werte derselben Spaltenart; UUID in der Ordnung ihrer vorzeichenlosen Bytefolge. */
internal fun compareSql(left: Any, right: Any): Int = when {
    left is OffsetDateTime && right is OffsetDateTime -> left.toInstant().compareTo(right.toInstant())
    left is List<*> && right is List<*> -> compareRows(left, right)
    left is Number && right is Number -> BigDecimal(left.toString()).compareTo(BigDecimal(right.toString()))
    left is Boolean && right is Boolean -> left.compareTo(right)
    left is String && right is String || left is UUID && right is UUID -> left.toString().compareTo(right.toString())
    else -> error("Unvergleichbare Werte: ${left.javaClass} und ${right.javaClass}")
}

private fun compareRows(left: List<*>, right: List<*>): Int {
    require(left.size == right.size)
    for (i in left.indices) {
        val result = compareSql(checkNotNull(left[i]), checkNotNull(right[i]))
        if (result != 0) return result
    }
    return 0
}
