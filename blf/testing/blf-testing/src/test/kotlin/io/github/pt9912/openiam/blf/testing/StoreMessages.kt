package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.assertThrows

/** Meldungen von [StoreAnswers] während [work]; jede ist eine Warnung ohne Parameter und Ausnahme. */
internal fun storeMessages(work: () -> Unit): List<String> {
    val records = mutableListOf<LogRecord>()
    val handler = object : Handler() {
        override fun publish(record: LogRecord) {
            records += record
        }

        override fun flush() = Unit
        override fun close() = Unit
    }
    val logger = Logger.getLogger(StoreAnswers::class.java.name)
    logger.addHandler(handler)
    try {
        work()
    } finally {
        logger.removeHandler(handler)
    }
    for (record in records) {
        assertEquals(Level.WARNING, record.level)
        assertEquals(emptyList<Any>(), record.parameters.orEmpty().toList())
        assertNull(record.thrown)
    }
    return records.map { it.message }
}

/**
 * [work] endet mit einer Abweisung, die allein [code] trägt: keine Unterklasse mit eigenen Feldern, der Code als Text,
 * weder Ursache noch unterdrückte Ausnahme.
 */
internal fun assertRejected(code: ErrorCode, name: String? = null, work: () -> Unit) =
    assertBareRejection(code, assertThrows<Throwable>(name.orEmpty()) { work() }, name)

/** Dieselbe Prüfung an der schon gefangenen Abweisung [failure]. */
internal fun assertBareRejection(code: ErrorCode, failure: Throwable, name: String? = null) {
    assertEquals(BlfException::class.java, failure.javaClass, name)
    assertEquals(
        listOf(code, code.name, null, emptyList<Throwable>()),
        listOf((failure as BlfException).code, failure.message, failure.cause, failure.suppressed.toList()), name,
    )
}

/** Hält in [failures] jede Ausnahme fest, mit der eine Transaktion über [unit] endet, und reicht sie weiter. */
internal class ObservedUnitOfWork(private val unit: UnitOfWork) : UnitOfWork {
    val failures = mutableListOf<Throwable>()

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = try {
        unit.execute(scope, work)
    } catch (failure: RuntimeException) {
        failures += failure
        throw failure
    }
}
