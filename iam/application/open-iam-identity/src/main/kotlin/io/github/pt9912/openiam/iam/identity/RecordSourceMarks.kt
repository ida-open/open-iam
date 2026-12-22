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

/** Fachspeicher der beiden Identity-Vermerke mit dauerhafter ClosedMark-Präzedenz (SPEC-362 Nr. 5 und 6). */
internal class RecordSourceMarks(
    private val records: RecordStore,
    private val links: RecordSourceLinks,
    private val ledger: RecordDurableMarkLedger,
) {
    /** Wendet einen bereits archivierten Identity-Vermerk an. Das Ergebnis nennt eine tatsächliche Änderung. */
    fun apply(tx: Transaction, tenantId: TenantId, entry: MarkEntry, causes: CauseSet): Boolean {
        requireIdentityScope(tx, tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        require(entry.category in IDENTITY_MARKS)
        val id = UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }
        if (entry.op == MarkOp.CLEAR) return applyClear(tx, tenantId, entry, id)
        if (ledger.closed(tx, tenantId, entry.category, entry.markId)) return false
        return when (entry.category) {
            MarkCategory.SOURCE_BLOCK -> applyBlock(tx, tenantId, SourceBlockRecord.read(entry), causes)
            MarkCategory.SOURCE_HOLDBACK -> applyHoldback(tx, tenantId, SourceHoldbackRecord.read(entry))
            MarkCategory.ACCOUNT_EXEMPTION -> error("Ausnehmungen gehören zum Provisionierungsmodul")
        }
    }

    /** Bezugskennung der bestätigten Archivwirkung; ein alleiniger ClosedMark kann auch ohne Fachdatensatz bestehen. */
    internal fun archiveReference(tx: Transaction, tenantId: TenantId, entry: MarkEntry): ObjectRef {
        requireIdentityScope(tx, tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        require(entry.category in IDENTITY_MARKS)
        val id = UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }
        val identity = when (entry.category) {
            MarkCategory.SOURCE_BLOCK -> if (entry.op == MarkOp.SET) SourceBlockRecord.read(entry).identity
                else records.get(tx, tenantId, BLOCKS, key(id), LockMode.EXCLUSIVE)?.let(SourceBlockRecord::read)?.identity
            MarkCategory.SOURCE_HOLDBACK -> if (entry.op == MarkOp.SET) SourceHoldbackRecord.read(entry).objectId
                else records.get(tx, tenantId, HOLDBACKS, key(id), LockMode.EXCLUSIVE)?.let(SourceHoldbackRecord::read)?.objectId
            MarkCategory.ACCOUNT_EXEMPTION -> error("Ausnehmungen gehören zum Provisionierungsmodul")
        }
        return identity?.let { ObjectRef("OBJECT", "identity", it.toString(), null) }
            ?: ObjectRef("TENANT", null, tenantId.value, null)
    }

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
            } else if (applyBlock(tx, tenantId, block, causes)) {
                ledger.record(tx, tenantId, entry)
                changes++
            }
        }
        for (row in forObject(tx, tenantId, BLOCKS, BLOCK_IDENTITY, id)) {
            val before = SourceBlockRecord.read(row)
            if (before.kind == SourceBlockKind.DELETED) continue
            val block = before.copy(kind = SourceBlockKind.DELETED)
            val entry = block.entry(tenantId, at)
            if (!ledger.closed(tx, tenantId, entry.category, entry.markId) && applyBlock(tx, tenantId, block, causes)) {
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

    private fun applyClear(tx: Transaction, tenantId: TenantId, entry: MarkEntry, id: UUID): Boolean {
        val closed = ledger.closeArchived(tx, tenantId, entry)
        val table = if (entry.category == MarkCategory.SOURCE_BLOCK) BLOCKS else HOLDBACKS
        val removed = records.delete(tx, tenantId, table, key(id), Record(emptyMap()))
        return closed || removed
    }

    /** DELETED gewinnt vor UNLINKED. Ein vorhandener Vermerk behält seine Suchform. */
    private fun applyBlock(tx: Transaction, tenantId: TenantId, block: SourceBlockRecord, causes: CauseSet): Boolean {
        val before = records.get(tx, tenantId, BLOCKS, key(block.id), LockMode.EXCLUSIVE)?.let(SourceBlockRecord::read)
        val changed = if (before == null) {
            records.insert(tx, tenantId, BLOCKS, block.record())
            true
        } else {
            check(before.copy(kind = block.kind, createdAt = block.createdAt) == block)
            if (before.kind == SourceBlockKind.UNLINKED && block.kind == SourceBlockKind.DELETED) {
                if (!records.update(tx, tenantId, BLOCKS, key(block.id), Record(mapOf("kind" to TypedValue.Text(before.kind.name))),
                        Record(mapOf("kind" to TypedValue.Text(block.kind.name))))) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
                true
            } else false
        }
        val link = links.lock(tx, tenantId, block.identity)
        if (link != null && link.sourceId == block.source) {
            links.remove(tx, tenantId, link, causes)
            return true
        }
        return changed
    }

    /** Ein späterer SET ergänzt allein die Menge der begünstigten Personen. */
    private fun applyHoldback(tx: Transaction, tenantId: TenantId, mark: SourceHoldbackRecord): Boolean {
        val before = records.get(tx, tenantId, HOLDBACKS, key(mark.id), LockMode.EXCLUSIVE)?.let(SourceHoldbackRecord::read)
        if (before == null) {
            records.insert(tx, tenantId, HOLDBACKS, mark.record())
            return true
        }
        check(before.copy(beneficiaries = mark.beneficiaries, createdAt = mark.createdAt, version = mark.version,
            runId = mark.runId) == mark)
        val combined = before.beneficiaries + mark.beneficiaries
        if (combined == before.beneficiaries) return false
        val changed = before.copy(beneficiaries = combined, version = before.version + 1).record()
        if (!records.update(tx, tenantId, HOLDBACKS, key(mark.id), expectedVersion(before.version),
                Record(changed.fields.filterKeys { it == "beneficiary_person_ids" || it == "version" }))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return true
    }

    private fun forObject(tx: Transaction, tenantId: TenantId, table: String, index: String, id: UUID): Sequence<Record> = sequence {
        var after: RecordCursor? = null
        do {
            val page = records.find(tx, tenantId, table, RecordQuery(index, key(id), after = after,
                limit = PAGE_SIZE, lock = LockMode.EXCLUSIVE))
            yieldAll(page.records)
            after = page.next
        } while (after != null)
    }

    private companion object {
        val IDENTITY_MARKS = setOf(MarkCategory.SOURCE_BLOCK, MarkCategory.SOURCE_HOLDBACK)
        const val BLOCKS = "iam_source_block"
        const val HOLDBACKS = "iam_source_holdback"
        const val BLOCK_IDENTITY = "iam_source_block_identity"
        const val HOLDBACK_OBJECT = "iam_source_holdback_object"
        const val PAGE_SIZE = 200
        fun key(id: UUID) = listOf(RecordValue.Uuid(id))
        fun expectedVersion(version: Long) = Record(mapOf("version" to TypedValue.Integer(version)))
    }
}
