package io.github.pt9912.openiam.blf.security.rejection

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder
import java.util.Arrays

/** Ein festes Fenster. [total] bleibt auch nach dem Sammelereignis bis zur nächsten Abweisung stehen. */
internal data class RejectionCounter(
    val start: Instant,
    val end: Instant,
    val limit: Long,
    val total: Long = 0,
    val excess: IssuerRejectionSummary? = null,
) {
    val due: Instant? get() = excess?.let { end }
    val closed: Boolean get() = total > limit && excess == null

    fun increment(now: Instant): RejectionCounter {
        val next = Math.incrementExact(total)
        if (next <= limit) return copy(total = next)
        val from = minOf(excess?.from ?: now, now)
        val to = maxOf(excess?.to ?: now, now)
        return copy(total = next, excess = IssuerRejectionSummary(next - limit, from, to))
    }
}

/** Zeiten als UTC-Text mit neun Nachkommastellen, damit auch Fenster unter einer Mikrosekunde erhalten bleiben. */
internal class RejectionCounters(private val store: RecordStore) {
    fun due(tx: Transaction, now: Instant, limit: Int): List<String> {
        val query = RecordQuery(index = DUE_INDEX, to = Bound(time(now), inclusive = true), limit = limit)
        val page = store.find(tx, null, TABLE, query)
        check(page.records.size <= limit)
        val issuers = linkedSetOf<String>()
        var previous: DueKey? = null
        for (record in page.records) {
            val issuer = (record.fields["issuer"] as TypedValue.Text).value
            val due = checkNotNull(decode(record).due)
            check(due <= now && issuers.add(issuer))
            val current = DueKey(due, issuer)
            check(previous == null || previous < current)
            previous = current
        }
        page.next?.let { cursor ->
            val last = checkNotNull(previous)
            check(cursor.position == listOf(time(last.due), TypedValue.Text(last.issuer)))
        }
        return issuers.toList()
    }

    /** Die Textspalte ordnet bei gleicher Fälligkeit nach Unicode-Codepunkten. */
    private data class DueKey(val due: Instant, val issuer: String) : Comparable<DueKey> {
        override fun compareTo(other: DueKey): Int = if (due == other.due) {
            Arrays.compareUnsigned(issuer.toByteArray(), other.issuer.toByteArray())
        } else due.compareTo(other.due)
    }

    /** Die Sperre gilt bis zum Transaktionsende auch bei fehlender Zeile. */
    fun lock(tx: Transaction, issuer: String): RejectionCounter? {
        val key = TypedValue.Text(issuer)
        val record = store.get(tx, null, TABLE, listOf(key), LockMode.EXCLUSIVE) ?: return null
        check(record.fields["issuer"] == key)
        return decode(record)
    }

    private fun decode(record: Record): RejectionCounter {
        val row = record.fields
        fun number(name: String) = (row[name] as TypedValue.Integer).value
        fun instant(name: String): Instant {
            val text = row[name] as TypedValue.Text
            return Instant.parse(text.value).also { check(time(it) == text) }
        }
        val count = number("over_count")
        val start = instant("window_start")
        val end = instant("window_end")
        val limit = number("window_limit")
        val total = number("total")
        check(start < end && limit in 1L..Int.MAX_VALUE.toLong())
        check(total > 0 && count >= 0)
        if (count == 0L) {
            check(row["over_from"] == null && row["over_to"] == null && row["summary_due_at"] == null)
            return RejectionCounter(start, end, limit, total)
        }
        val summary = IssuerRejectionSummary(count, instant("over_from"), instant("over_to"))
        check(count == total - limit && instant("summary_due_at") == end)
        check(summary.from <= summary.to && summary.to < end)
        return RejectionCounter(start, end, limit, total, summary)
    }

    fun save(tx: Transaction, issuer: String, counter: RejectionCounter, insert: Boolean) {
        val key = TypedValue.Text(issuer)
        val fields = mapOf(
            "window_start" to time(counter.start),
            "window_end" to time(counter.end),
            "window_limit" to TypedValue.Integer(counter.limit),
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
