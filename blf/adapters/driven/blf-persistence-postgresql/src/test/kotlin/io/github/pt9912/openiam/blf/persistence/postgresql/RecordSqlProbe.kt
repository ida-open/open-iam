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

    fun expectSavepoint(id: Int) {
        steps.addLast(Step(Call("savepoint"), ProbeSavepoint(id)))
    }

    fun expectRelease(id: Int) {
        steps.addLast(Step(Call("release", parameters = listOf(ProbeSavepoint(id))), null))
    }

    fun expectRollback(id: Int) {
        steps.addLast(Step(Call("rollback", parameters = listOf(ProbeSavepoint(id))), null))
    }

    fun assertComplete() {
        assertTrue(steps.isEmpty()) { "Fehlende Aufträge: ${steps.map { it.call }}" }
    }

    override fun <T> query(sql: String, parameters: List<Any?>, read: (RecordRows) -> T): T =
        read(observe(Call("query", sql, parameters)) as RecordRowsProbe)

    override fun update(sql: String, parameters: List<Any?>): Int = observe(Call("update", sql, parameters)) as Int

    override fun execute(sql: String, parameters: List<Any?>) {
        observe(Call("execute", sql, parameters))
    }

    override fun savepoint(): Savepoint = observe(Call("savepoint")) as Savepoint

    override fun rollback(savepoint: Savepoint) {
        observe(Call("rollback", parameters = listOf(savepoint)))
    }

    override fun release(savepoint: Savepoint) {
        observe(Call("release", parameters = listOf(savepoint)))
    }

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

    private data class ProbeSavepoint(val number: Int) : Savepoint {
        override fun getSavepointId(): Int = number
        override fun getSavepointName(): String = "probe_$number"
    }
}

internal class RecordRowsProbe(
    override val columns: List<RecordSqlColumn>,
    private val records: List<List<Any?>>,
) : RecordRows {
    private var row = -1

    override fun next(): Boolean = ++row < records.size
    override fun text(index: Int): String? = cell(index) as String?
    override fun boolean(index: Int): Boolean? = cell(index) as Boolean?
    override fun integer(index: Int): Long? = cell(index) as Long?
    override fun decimal(index: Int): BigDecimal? = cell(index) as BigDecimal?
    override fun <T : Any> value(index: Int, type: Class<T>): T? = type.cast(cell(index))

    private fun cell(index: Int): Any? = records[row][index - 1]
}
