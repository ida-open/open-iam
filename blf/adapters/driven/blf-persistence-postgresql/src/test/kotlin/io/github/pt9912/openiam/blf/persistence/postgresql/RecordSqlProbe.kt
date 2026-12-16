package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import java.math.BigDecimal
import java.sql.Savepoint
import java.sql.SQLException

/** Skript für den Auftrag des Adapters an die bestehende Transaktion. */
internal class RecordSqlProbe : RecordSql {
    private data class Call(val operation: String, val sql: String = "", val parameters: List<Any?> = emptyList())
    private data class Step(val call: Call, val response: Any?)
    private data class AdvisoryKey(val identity: String)

    private val steps = ArrayDeque<Step>()
    var checkAdvisory = true

    private val lockNumbers = mutableMapOf<AdvisoryKey, Long>()

    fun expectQuery(sql: String, parameters: List<Any?>, response: RecordRowsProbe) {
        steps.addLast(Step(Call("query", sql, parameters), response))
    }

    fun expectUpdate(sql: String, parameters: List<Any?>, changed: Int) {
        steps.addLast(Step(Call("update", sql, parameters), changed))
    }

    fun expectWriteError(sql: String, parameters: List<Any?>, failure: SQLException) {
        steps.addLast(Step(Call("update", sql, parameters), failure))
    }

    fun expectAdvisory(function: String, identity: String) {
        steps.addLast(Step(Call("execute", "SELECT $function(?)", listOf(AdvisoryKey(identity))), null))
    }

    fun assertComplete() {
        assertTrue(steps.isEmpty()) { "Fehlende Aufträge: ${steps.map { it.call }}" }
    }

    override fun <T> query(sql: String, parameters: List<Any?>, read: (RecordRows) -> T): T =
        read(observe(Call("query", sql, parameters)) as RecordRowsProbe)

    override fun update(sql: String, parameters: List<Any?>): Int = observe(Call("update", sql, parameters)) as Int

    override fun updateEach(sql: String, parameters: List<List<Any?>>) =
        parameters.forEach { update(sql, it) }

    override fun execute(sql: String, parameters: List<Any?>) {
        if (checkAdvisory) observe(Call("execute", sql, parameters))
    }

    override fun savepoint(): Savepoint = ProbeSavepoint
    override fun rollback(savepoint: Savepoint) = Unit
    override fun release(savepoint: Savepoint) = Unit

    private fun observe(call: Call): Any? {
        val step = checkNotNull(steps.removeFirstOrNull()) { "Unerwarteter Auftrag: $call" }
        checkCall(step.call, call)
        val response = step.response
        if (response is SQLException) throw response
        return response
    }

    private fun checkCall(expected: Call, actual: Call) {
        val key = expected.parameters.singleOrNull() as? AdvisoryKey
        if (key == null) {
            assertEquals(expected, actual)
            return
        }
        assertEquals(expected.copy(parameters = emptyList()), actual.copy(parameters = emptyList()))
        val number = checkNotNull(actual.parameters.single() as? Long) { "Advisory-Sperre erwartet bigint" }
        val previous = lockNumbers[key]
        if (previous == null) {
            assertFalse(number in lockNumbers.values) { "Verschiedene Schlüssel belegen dieselbe Sperre: $key" }
            lockNumbers[key] = number
        } else {
            assertEquals(previous, number, "Gleicher Schlüssel: $key")
        }
    }

    private object ProbeSavepoint : Savepoint {
        override fun getSavepointId(): Int = 1
        override fun getSavepointName(): String = "probe"
    }
}

internal data class RecordSqlColumn(val name: String, val type: String, val precision: Int = 0, val scale: Int = 0)

internal class RecordRowsProbe(
    private val columns: List<RecordSqlColumn>,
    private val records: List<List<Any?>>,
) : RecordRows {
    override val metadata: RecordMetadata = object : RecordMetadata {
        override val count = columns.size
        override fun name(index: Int): String = columns[index - 1].name
        override fun type(index: Int): String = columns[index - 1].type
        override fun precision(index: Int): Int = columns[index - 1].precision
        override fun scale(index: Int): Int = columns[index - 1].scale
    }
    private var row = -1

    override fun next(): Boolean = ++row < records.size
    override fun index(column: String): Int {
        val index = columns.indexOfFirst { it.name == column }
        check(index >= 0) { "Unbekannte Spalte: $column" }
        return index + 1
    }
    override fun text(index: Int): String? = cell(index) as String?
    override fun boolean(index: Int): Boolean? = cell(index) as Boolean?
    override fun integer(index: Int): Long? = cell(index) as Long?
    override fun int32(index: Int): Int = Math.toIntExact(integer(index) ?: 0L)
    override fun decimal(index: Int): BigDecimal? = cell(index) as BigDecimal?
    override fun <T : Any> value(index: Int, type: Class<T>): T? = type.cast(cell(index))

    private fun cell(index: Int): Any? = records[row][index - 1]
}
