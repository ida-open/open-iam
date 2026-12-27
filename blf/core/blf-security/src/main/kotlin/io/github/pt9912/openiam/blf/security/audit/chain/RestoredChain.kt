package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.AuditJson
import java.time.Instant
import java.time.temporal.ChronoUnit

/** Die Restore-Angabe für eine Kette (SPEC-428 Nr. 6); [lastKnown] fehlt, wo der Betreiber keine Nummer nennt. */
internal data class ChainRestore(val restoreId: String, val restoredAt: Instant, val lastKnown: Long?)

/**
 * Stand einer Kette, gelesen unter der Sperre ihres Kettenkopfs [head]. Ein beschädigter Prüfpunkt zählt mit seiner
 * `sequence`, ein beschädigtes Ereignis als vorhanden, aber ohne Inhalt.
 *
 * Grenze: Ein beschädigtes `AUDIT_RESTORE` zählt nicht als erfasst; dieselbe Angabe ergibt dann ein weiteres.
 */
internal class RestoredChain private constructor(
    val head: AuditHead,
    private val newestSequence: Long?,
    private val firstRow: AuditVerificationRecord?,
    private val headTime: Instant?,
    private val restores: List<AuditChainMaintenance>,
) {
    /** Weder Ereignis noch Prüfpunkt; der Kettenkopf einer entfernten Kette steht weiter. */
    val empty: Boolean get() = firstRow == null && newestSequence == null

    /** Das jüngste `AUDIT_RESTORE`; allein sein Prüfpunkt darf nachgeholt werden (SPEC-222 Nr. 5 (g)). */
    val newestRestore: AuditChainMaintenance? get() = restores.lastOrNull()

    /** Hinter der Lücke des jüngsten `AUDIT_RESTORE` steht kein Prüfpunkt. */
    val checkpointPending: Boolean
        get() = newestRestore?.gap?.let { (newestSequence ?: 0L) <= it.toSequence } ?: false

    fun recorded(restoreId: String): Boolean = restores.any { it.restoreId == restoreId }

    /**
     * Der Mandant ist nach dem Restore angelegt: Das erste Ereignis schließt an die Kettenwurzel an, ist kein
     * `AUDIT_RESTORE` und liegt nach [restoredAt] (SPEC-222 Nr. 5 (a)).
     */
    fun startedAfter(restoredAt: Instant, root: String): Boolean {
        val first = (firstRow as? AuditVerificationRecord.Readable)?.record?.event ?: return false
        return first.previousHash == root && first.draft.action != RESTORE && first.draft.occurredAt > restoredAt
    }

    /**
     * Lücke nach SPEC-222 Nr. 5 (b) und (d): vom Kettenkopf bis zum Restore, auf Millisekunden abgeschnitten; die
     * Nummern reichen ohne bekannte Nummer bis zu den Sekunden von [ChainRestore.restoredAt]. `null`, wenn die Nummer
     * dahinter in keinem Audit-Ereignis mehr steht.
     */
    fun gap(restore: ChainRestore): AuditGap? {
        val newest = newestSequence ?: 0L
        val to = restore.restoredAt.truncatedTo(ChronoUnit.MILLIS)
        val from = (headTime ?: Instant.EPOCH).truncatedTo(ChronoUnit.MILLIS)
        val last = maxOf(newest, restore.lastKnown ?: restore.restoredAt.epochSecond)
        if (last >= AuditJson.MAX_EXACT_INTEGER) return null
        return AuditGap(newest + 1, last, minOf(from, to), to)
    }

    companion object {
        const val RESTORE = "AUDIT_RESTORE"
        private const val PAGE_SIZE = 100

        fun read(tx: Transaction, chain: AuditChainStore, chainId: AuditChainId): RestoredChain {
            val head = chain.lockHead(tx, chainId.scope)
            var first: AuditVerificationRecord? = null
            var headTime: Instant? = null
            val restores = mutableListOf<AuditChainMaintenance>()
            var last: AuditVerificationRecord? = null
            do {
                val page = chain.verificationRecords(tx, chainId.scope, last?.auditId, PAGE_SIZE)
                for (row in page) {
                    val event = (row as? AuditVerificationRecord.Readable)?.record?.event
                    if (event != null && !chainId.includes(event.draft)) continue
                    if (first == null) first = row
                    if (event != null && event.draft.auditId == head.auditId) headTime = event.draft.occurredAt
                    event?.restore()?.let(restores::add)
                }
                last = page.lastOrNull()
            } while (page.size == PAGE_SIZE)
            val newest = chain.verificationCheckpoints(tx, chainId.scope).lastOrNull()?.sequence
            return RestoredChain(head, newest, first, headTime, restores)
        }

        private fun AuditEvent.restore(): AuditChainMaintenance? =
            draft.chainMaintenance.takeIf { draft.action == RESTORE }
    }
}
