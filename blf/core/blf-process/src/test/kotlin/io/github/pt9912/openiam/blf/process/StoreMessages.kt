package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull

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
