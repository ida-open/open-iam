package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ArchiveFaults
import java.security.MessageDigest
import java.text.Normalizer
import java.time.Instant
import java.util.Arrays
import java.util.UUID

/** Fehler der Ablage im Speicher: Schreiben oder Lesen scheitert (SPEC-087). */
class MemoryArchiveUnavailable(what: String) : IllegalStateException("Ablage nicht verfügbar: $what")

/** Gemeinsame Mittel der Ablagen: Fehlerinjektion und Seitenbildung nach SPEC-411 Nr. 5. */
open class MemoryArchive(private val defect: PseudonymDefect?) : ArchiveFaults {
    private var failing = false
    private var readable = true

    @Synchronized
    override fun failWrites(failing: Boolean) {
        this.failing = failing
    }

    @Synchronized
    override fun setReadable(readable: Boolean) {
        this.readable = readable
    }

    /** Wahr, wenn das Schreiben scheitern soll; die Verletzung `ARCHIVE_WRITES_ON_FAILURE` schreibt trotzdem. */
    protected fun writeFails(write: () -> Unit): Boolean {
        if (!failing) return false
        if (defect == PseudonymDefect.ARCHIVE_WRITES_ON_FAILURE) write()
        return true
    }

    protected fun requireReadable(): Boolean {
        if (readable) return true
        if (defect == PseudonymDefect.ARCHIVE_LIST_ERROR_ON_UNREADABLE) {
            throw AssertionError("list bei nicht lesbarer Ablage")
        }
        if (defect == PseudonymDefect.ARCHIVE_EMPTY_ON_UNREADABLE) return false
        throw MemoryArchiveUnavailable("lesen")
    }

    protected fun <E> page(all: List<E>, cursor: String?, limit: Int): ArchivePage<E> {
        val start = cursor?.toInt() ?: 0
        val end = if (defect == PseudonymDefect.ARCHIVE_IGNORES_LIMIT) all.size else minOf(all.size, start + limit)
        val more = end < all.size || defect == PseudonymDefect.ARCHIVE_CURSOR_ALWAYS
        return ArchivePage(all.subList(minOf(start, all.size), end), if (more) end.toString() else null)
    }

    protected fun failedWrite(): Nothing {
        if (defect == PseudonymDefect.ARCHIVE_APPEND_ERROR_ON_FAILURE) {
            throw AssertionError("append bei Schreibfehler")
        }
        throw MemoryArchiveUnavailable("schreiben")
    }
}

/** Aufsteigende vorzeichenlose UTF-8-Byteordnung ohne Normalisierung (SPEC-411 Nr. 5). */
private val archiveTextOrder = Comparator<String> { left, right ->
    Arrays.compareUnsigned(left.toByteArray(Charsets.UTF_8), right.toByteArray(Charsets.UTF_8))
}

/** Eine Kennung ohne Wert zuerst; der erste Long vorzeichenlos, der zweite vorzeichenbehaftet (die Verletzung). */
private val unsignedFirstSignedSecond = Comparator<UUID?> { left, right ->
    when {
        left == null || right == null -> compareValues(left?.let { 1 } ?: 0, right?.let { 1 } ?: 0)
        else -> {
            val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
            if (high != 0) high else left.leastSignificantBits.compareTo(right.leastSignificantBits)
        }
    }
}

/** `DeletionLogArchive` im Speicher: der Schlüssel ist `(tenantId, objectId)`, die Ordnung `(deletedAt, Schlüssel)`. */
class MemoryDeletionLog(private val defect: PseudonymDefect?) : MemoryArchive(defect), DeletionLogArchive {
    private val entries = ArrayList<Pair<String, DeletionEntry>>()

    private fun keyOf(entry: DeletionEntry) = entry.objectId?.toString().orEmpty()

    private fun store(entry: DeletionEntry) {
        val index = entries.indexOfFirst { it.second.tenantId == entry.tenantId && it.first == keyOf(entry) }
        when {
            index < 0 || defect == PseudonymDefect.ARCHIVE_DUPLICATE_LISTED -> entries += keyOf(entry) to entry
            defect == PseudonymDefect.ARCHIVE_LAST_WINS -> entries[index] = keyOf(entry) to entry
        }
    }

    @Synchronized
    override fun append(entry: DeletionEntry) {
        if (writeFails { store(entry) }) failedWrite()
        store(entry)
    }

    @Synchronized
    override fun list(tenantId: TenantId, since: Instant, cursor: String?, limit: Int): ArchivePage<DeletionEntry> {
        if (!requireReadable()) return ArchivePage(emptyList(), null)
        val ignoreTenant = defect == PseudonymDefect.ARCHIVE_IGNORES_TENANT
        val exclusive = defect == PseudonymDefect.ARCHIVE_SINCE_EXCLUSIVE
        val inRange = entries.filter {
            (ignoreTenant || it.second.tenantId == tenantId) && !it.second.deletedAt.isBefore(since)
        }
            .filter { !exclusive || it.second.deletedAt.isAfter(since) }
        val byTime = compareBy<Pair<String, DeletionEntry>> { it.second.deletedAt }
        val signed = compareBy<Pair<String, DeletionEntry>, UUID?>(nullsFirst()) { it.second.objectId }
        val ordered = when (defect) {
            PseudonymDefect.ARCHIVE_TIE_BY_LOW_BITS_SIGNED ->
                inRange.sortedWith(byTime.then(compareBy(unsignedFirstSignedSecond) { it.second.objectId }))
            PseudonymDefect.ARCHIVE_TIE_BY_INSERTION -> inRange.sortedWith(byTime)
            PseudonymDefect.ARCHIVE_TIE_BY_SIGNED_UUID -> inRange.sortedWith(byTime.then(signed))
            PseudonymDefect.ARCHIVE_DELETION_CURSOR_SIGNED_UUID ->
                inRange.sortedWith(if (cursor == null) byTime.thenBy(archiveTextOrder) { it.first } else byTime.then(signed))
            else -> inRange.sortedWith(byTime.thenBy(archiveTextOrder) { it.first })
        }
        return page(ordered.map { it.second }, cursor, limit)
    }
}

/** `DurableMarkArchive` im Speicher: Schlüssel `(tenantId, category, markId, op, Digest der Nutzlast)`. */
class MemoryMarkArchive(private val defect: PseudonymDefect?) : MemoryArchive(defect), DurableMarkArchive {
    private val entries = ArrayList<Pair<String, MarkEntry>>()
    private val purged = HashSet<TenantId>()

    private fun digest(entry: MarkEntry): String =
        if (defect == PseudonymDefect.ARCHIVE_PAYLOAD_IGNORED) {
            ""
        } else {
            MessageDigest.getInstance("SHA-256").digest(entry.payload.orEmpty().toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }

    private fun sameKey(left: Pair<String, MarkEntry>, right: Pair<String, MarkEntry>) =
        left.first == right.first && left.second.tenantId == right.second.tenantId &&
            left.second.category == right.second.category && left.second.markId == right.second.markId &&
            left.second.op == right.second.op

    private fun store(entry: MarkEntry) {
        val candidate = digest(entry) to entry
        val index = entries.indexOfFirst { sameKey(it, candidate) }
        when {
            index < 0 || defect == PseudonymDefect.ARCHIVE_DUPLICATE_LISTED -> entries += candidate
            defect == PseudonymDefect.ARCHIVE_LAST_WINS -> entries[index] = candidate
        }
    }

    @Synchronized
    override fun append(entry: MarkEntry) {
        if (writeFails { store(entry) }) failedWrite()
        store(entry)
    }

    @Synchronized
    override fun list(tenantId: TenantId, category: MarkCategory, cursor: String?, limit: Int): ArchivePage<MarkEntry> {
        if (!requireReadable()) return ArchivePage(emptyList(), null)
        val ignoreTenant = defect == PseudonymDefect.ARCHIVE_IGNORES_TENANT
        val ignoreCategory = defect == PseudonymDefect.ARCHIVE_IGNORES_CATEGORY
        val rows = entries.filter {
            (ignoreTenant || it.second.tenantId == tenantId) && (ignoreCategory || it.second.category == category)
        }
        val byName = MarkOp.entries.sortedBy { it.name }
        val clearFirst = if (defect == PseudonymDefect.ARCHIVE_SET_BEFORE_CLEAR) byName.reversed() else byName
        val byKey = compareBy<Pair<String, MarkEntry>, String>(markOrder(cursor)) { it.second.markId }
        val order = byKey.thenBy { clearFirst.indexOf(it.second.op) }.let {
            if (defect == PseudonymDefect.ARCHIVE_MARK_IGNORES_DIGEST_ORDER) it
            else it.thenBy(archiveTextOrder) { row -> row.first }
        }
        return page(rows.sortedWith(order).map { it.second }, cursor, limit)
    }

    private fun markOrder(cursor: String?): Comparator<String> = when (defect) {
        PseudonymDefect.ARCHIVE_MARK_UTF16_ORDER -> naturalOrder()
        PseudonymDefect.ARCHIVE_MARK_CURSOR_UTF16 -> if (cursor == null) archiveTextOrder else naturalOrder()
        PseudonymDefect.ARCHIVE_MARK_SIGNED_BYTES -> Comparator { left, right ->
            Arrays.compare(left.toByteArray(Charsets.UTF_8), right.toByteArray(Charsets.UTF_8))
        }
        PseudonymDefect.ARCHIVE_MARK_NORMALIZED -> compareBy(archiveTextOrder) {
            Normalizer.normalize(it, Normalizer.Form.NFC)
        }
        else -> archiveTextOrder
    }

    @Synchronized
    override fun purge(tenantId: TenantId) {
        if (defect == PseudonymDefect.ARCHIVE_PURGE_NOT_IDEMPOTENT && !purged.add(tenantId)) {
            throw IllegalStateException("zweites purge")
        }
        val all = defect == PseudonymDefect.ARCHIVE_PURGE_ALL_TENANTS
        val oneCategory = defect == PseudonymDefect.ARCHIVE_PURGE_ONE_CATEGORY
        entries.removeAll {
            (all || it.second.tenantId == tenantId) && (!oneCategory || it.second.category == MarkCategory.SOURCE_BLOCK)
        }
    }
}
