package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.SourceBlockKind
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import java.time.Instant
import java.util.UUID

/** Ein Eintrag der Ablage außerhalb seiner Form oder im Widerspruch zum Bestand (SPEC-362 Nr. 6 c)), ohne Wert. */
internal class InvalidArchivedMark : IllegalStateException("ungültiger oder widersprechender Vermerk der Ablage")

/**
 * Wirkung eines archivierten Vermerks. `CLOSED` schreibt allein den ClosedMark, `CHANGED` ändert den Vermerk und
 * `UNLINKED` entfernt eine Verknüpfung; allein dort entsteht `unknown` in einem Stand. [reference] benennt den
 * Gegenstand des Nachweises (SPEC-366 Nr. 3).
 */
internal data class MarkEffect(val kind: Kind, val reference: ObjectRef? = null) {
    enum class Kind { NONE, CLOSED, CHANGED, UNLINKED }
}

/** Fachspeicher der beiden Identity-Vermerke mit dauerhafter ClosedMark-Präzedenz (SPEC-362 Nr. 5 und 6). */
internal class RecordSourceMarks(
    private val records: RecordStore,
    private val links: RecordSourceLinks,
    private val ledger: RecordDurableMarkLedger,
) {
    /** Wendet einen bereits archivierten Identity-Vermerk an. */
    fun apply(tx: Transaction, tenantId: TenantId, entry: MarkEntry, causes: CauseSet): MarkEffect {
        requireIdentityScope(tx, tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        return when (entry.category) {
            MarkCategory.SOURCE_BLOCK -> applyArchived(tx, tenantId, entry, BLOCKS, SourceBlockRecord::read,
                SourceBlockRecord::read, { objectReference(it.identity) }) { applyBlock(tx, tenantId, it, causes) }
            MarkCategory.SOURCE_HOLDBACK -> applyArchived(tx, tenantId, entry, HOLDBACKS, SourceHoldbackRecord::read,
                SourceHoldbackRecord::read, ::holdbackReference) { applyHoldback(tx, tenantId, it) }
            MarkCategory.ACCOUNT_EXEMPTION ->
                throw IllegalArgumentException("Ausnehmungen gehören zum Provisionierungsmodul")
        }
    }

    /** Ein beendeter Vermerk macht ein `SET` mit jeder Nutzlast wirkungslos, deshalb liest es erst danach (Nr. 6 c)). */
    private fun <M> applyArchived(tx: Transaction, tenantId: TenantId, entry: MarkEntry, table: String,
        stored: (Record) -> M, archived: (MarkEntry) -> M, reference: (M) -> ObjectRef, set: (M) -> MarkEffect.Kind,
    ): MarkEffect {
        val id = valid { UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) } }
        if (entry.op == MarkOp.CLEAR && entry.payload != null) throw InvalidArchivedMark()
        val before = records.get(tx, tenantId, table, key(id), LockMode.EXCLUSIVE)?.let(stored)
        if (entry.op == MarkOp.CLEAR) {
            return MarkEffect(clear(tx, tenantId, entry, table, id), before?.let(reference))
        }
        if (ledger.closed(tx, tenantId, entry.category, entry.markId)) return MarkEffect(MarkEffect.Kind.NONE)
        val mark = valid { archived(entry) }
        return MarkEffect(set(mark), reference(before ?: mark))
    }

    /** Eine Zurückhaltung der Art `create` gehört zu ihrem Lauf, jede andere zu ihrem Objekt. */
    private fun holdbackReference(mark: SourceHoldbackRecord): ObjectRef =
        mark.objectId?.let(::objectReference) ?: ObjectRef("SOURCE_RUN", null, mark.runId.toString(), null)

    private fun objectReference(identity: UUID) = ObjectRef("OBJECT", "identity", identity.toString(), null)

    /** Wandelt Sperren und die aktuelle Verknüpfung einer gelöschten Identität um; ihre Zurückhaltungen enden. */
    fun deleteIdentity(tx: Transaction, tenantId: TenantId, id: UUID, causes: CauseSet, at: Instant): Int {
        requireIdentityScope(tx, tenantId)
        var changes = 0
        val link = links.lock(tx, tenantId, id)
        if (link != null) {
            val block = SourceBlockRecord.deleted(link, at)
            val entry = block.entry(tenantId, at)
            if (ledger.closed(tx, tenantId, entry.category, entry.markId)) {
                links.remove(tx, tenantId, link, causes)
                changes++
            } else if (applyBlock(tx, tenantId, block, causes) != MarkEffect.Kind.NONE) {
                ledger.record(tx, tenantId, entry)
                changes++
            }
        }
        for (row in forObject(tx, tenantId, BLOCKS, BLOCK_IDENTITY, id)) {
            val before = SourceBlockRecord.read(row)
            if (before.kind == SourceBlockKind.DELETED) continue
            val block = before.copy(kind = SourceBlockKind.DELETED)
            val entry = block.entry(tenantId, at)
            if (!ledger.closed(tx, tenantId, entry.category, entry.markId) &&
                applyBlock(tx, tenantId, block, causes) != MarkEffect.Kind.NONE) {
                ledger.record(tx, tenantId, entry)
                changes++
            }
        }
        for (row in forObject(tx, tenantId, HOLDBACKS, HOLDBACK_OBJECT, id)) {
            val mark = SourceHoldbackRecord.read(row)
            if (records.delete(tx, tenantId, HOLDBACKS, key(mark.id), expectedVersion(mark.version))) {
                ledger.record(tx, tenantId, MarkEntry(tenantId, MarkCategory.SOURCE_HOLDBACK,
                    mark.id.toString(), MarkOp.CLEAR, null, at))
                changes++
            } else throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return changes
    }

    private fun clear(tx: Transaction, tenantId: TenantId, entry: MarkEntry, table: String, id: UUID): MarkEffect.Kind {
        val closed = ledger.closeOnce(tx, tenantId, entry.category, entry.markId, entry.recordedAt)
        val removed = records.delete(tx, tenantId, table, key(id), Record(emptyMap()))
        return if (removed) MarkEffect.Kind.CHANGED else if (closed) MarkEffect.Kind.CLOSED else MarkEffect.Kind.NONE
    }

    /** DELETED gewinnt vor UNLINKED. Ein vorhandener Vermerk behält seine Suchform. */
    private fun applyBlock(tx: Transaction, tenantId: TenantId, block: SourceBlockRecord, causes: CauseSet,
    ): MarkEffect.Kind {
        val before = records.get(tx, tenantId, BLOCKS, key(block.id), LockMode.EXCLUSIVE)?.let(SourceBlockRecord::read)
        val changed = if (before == null) {
            records.insert(tx, tenantId, BLOCKS, block.record())
            true
        } else {
            if (!before.sameMark(block)) throw InvalidArchivedMark()
            if (before.kind == SourceBlockKind.UNLINKED && block.kind == SourceBlockKind.DELETED) {
                if (!records.update(tx, tenantId, BLOCKS, key(block.id),
                    Record(mapOf("kind" to TypedValue.Text(before.kind.name))),
                        Record(mapOf("kind" to TypedValue.Text(block.kind.name))))) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
                true
            } else false
        }
        val link = links.lock(tx, tenantId, block.identity)
        if (link != null && link.sourceId == block.source) {
            links.remove(tx, tenantId, link, causes)
            return MarkEffect.Kind.UNLINKED
        }
        return if (changed) MarkEffect.Kind.CHANGED else MarkEffect.Kind.NONE
    }

    /** Ein späterer SET ergänzt allein die Menge der begünstigten Personen; die Suchform bleibt. */
    private fun applyHoldback(tx: Transaction, tenantId: TenantId, mark: SourceHoldbackRecord): MarkEffect.Kind {
        val before =
            records.get(tx, tenantId, HOLDBACKS, key(mark.id), LockMode.EXCLUSIVE)?.let(SourceHoldbackRecord::read)
        if (before == null) {
            records.insert(tx, tenantId, HOLDBACKS, mark.record())
            return MarkEffect.Kind.CHANGED
        }
        if (!before.sameMark(mark)) throw InvalidArchivedMark()
        val combined = before.beneficiaries + mark.beneficiaries
        if (combined == before.beneficiaries) return MarkEffect.Kind.NONE
        val changed = before.copy(beneficiaries = combined, version = before.version + 1).record()
        if (!records.update(tx, tenantId, HOLDBACKS, key(mark.id), expectedVersion(before.version),
                Record(changed.fields.filterKeys { it == "beneficiary_person_ids" || it == "version" }))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return MarkEffect.Kind.CHANGED
    }

    private fun forObject(tx: Transaction, tenantId: TenantId, table: String, index: String,
        id: UUID): Sequence<Record> = sequence {
        var after: RecordCursor? = null
        do {
            val page = records.find(tx, tenantId, table, RecordQuery(index, key(id), after = after,
                limit = PAGE_SIZE, lock = LockMode.EXCLUSIVE))
            yieldAll(page.records)
            after = page.next
        } while (after != null)
    }

    private companion object {
        const val BLOCKS = "iam_source_block"
        const val HOLDBACKS = "iam_source_holdback"
        const val BLOCK_IDENTITY = "iam_source_block_identity"
        const val HOLDBACK_OBJECT = "iam_source_holdback_object"
        const val PAGE_SIZE = 200

        /** Der Fehler der Form trägt keine Ursache, deren Text einen Wert nennen kann. */
        fun <T> valid(read: () -> T): T = try {
            read()
        } catch (_: RuntimeException) {
            throw InvalidArchivedMark()
        }

        fun key(id: UUID) = listOf(RecordValue.Uuid(id))
        fun expectedVersion(version: Long) = Record(mapOf("version" to TypedValue.Integer(version)))
    }
}
