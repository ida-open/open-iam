package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger

/** Meldungen von [StoreAnswers] während [work], in ihrer Folge und ohne Ausgabe auf der Konsole. */
internal fun storeLog(work: () -> Unit): List<String> {
    val logger = Logger.getLogger(StoreAnswers::class.java.name)
    val messages = mutableListOf<String>()
    val handler = object : Handler() {
        override fun publish(record: LogRecord) {
            check(record.parameters.isNullOrEmpty() && record.thrown == null)
            messages += record.message
        }

        override fun flush() = Unit

        override fun close() = Unit
    }
    val parents = logger.useParentHandlers
    logger.useParentHandlers = false
    logger.addHandler(handler)
    try {
        work()
    } finally {
        logger.removeHandler(handler)
        logger.useParentHandlers = parents
    }
    return messages
}
