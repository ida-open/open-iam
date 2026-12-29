package io.github.pt9912.openiam.blf.security.rejection

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder

/** Ein festes Fenster. [total] bleibt auch nach dem Sammelereignis bis zur nächsten Abweisung stehen. */
internal data class RejectionCounter(
    val start: Instant,
    val total: Long = 0,
    val excess: IssuerRejectionSummary? = null,
    val due: Instant? = null,
) {
    fun increment(now: Instant, limit: Int, window: Duration): RejectionCounter {
        val next = Math.incrementExact(total)
        if (next <= limit) return copy(total = next)
        val summary = IssuerRejectionSummary((excess?.count ?: 0L) + 1, excess?.from ?: now, now)
        return copy(total = next, excess = summary, due = start.plus(window))
    }
}

/** Zeiten als UTC-Text mit neun Nachkommastellen, damit auch Fenster unter einer Mikrosekunde erhalten bleiben. */
internal class RejectionCounters(private val store: RecordStore) {
    fun due(tx: Transaction, now: Instant, limit: Int): List<String> {
        val query = RecordQuery(index = DUE_INDEX, to = Bound(time(now), inclusive = true), limit = limit)
        return store.find(tx, null, TABLE, query).records.map {
            (it.fields.getValue("issuer") as TypedValue.Text).value
        }
    }

    /** Die Sperre gilt bis zum Transaktionsende auch bei fehlender Zeile. */
    fun lock(tx: Transaction, issuer: String): RejectionCounter? {
        val key = listOf(TypedValue.Text(issuer))
        val row = store.get(tx, null, TABLE, key, LockMode.EXCLUSIVE)?.fields ?: return null
        fun number(name: String) = (row.getValue(name) as TypedValue.Integer).value
        fun instant(name: String) = Instant.parse((row.getValue(name) as TypedValue.Text).value)
        val count = number("over_count")
        val start = instant("window_start")
        val total = number("total")
        if (count == 0L) return RejectionCounter(start, total)
        val summary = IssuerRejectionSummary(count, instant("over_from"), instant("over_to"))
        return RejectionCounter(start, total, summary, instant("summary_due_at"))
    }

    fun save(tx: Transaction, issuer: String, counter: RejectionCounter, insert: Boolean) {
        val key = TypedValue.Text(issuer)
        val fields = mapOf(
            "window_start" to time(counter.start),
            "total" to TypedValue.Integer(counter.total),
            "over_count" to TypedValue.Integer(counter.excess?.count ?: 0),
            "over_from" to counter.excess?.from?.let(::time),
            "over_to" to counter.excess?.to?.let(::time),
            "summary_due_at" to counter.due?.let(::time),
        )
        if (insert) {
            store.insert(tx, null, TABLE, Record(fields + ("issuer" to key)))
        } else {
            check(store.update(tx, null, TABLE, listOf(key), Record(emptyMap()), Record(fields)))
        }
    }

    private fun time(at: Instant) = TypedValue.Text(UTC.format(at))

    private companion object {
        const val TABLE = "blf_installation_issuer_rejection"
        const val DUE_INDEX = "blf_installation_issuer_rejection_due"
        val UTC = DateTimeFormatterBuilder().appendInstant(9).toFormatter()
    }
}
