package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.util.UUID

/** `reasonCode` von `PSEUDONYM_KEY_CHANGE` in der Reihenfolge, in der die Ereignisse einer Fortschreibung stehen. */
internal enum class PseudonymKeyChangeReason { INTRODUCED, RETIRED, REVOKED, COMPROMISED, DESTROYED }

/** Eine Fortschreibung des erfassten Stands: [before] ist die Grundlage des Compare-and-Set auf `version`. */
internal class PseudonymKeyChange(val before: PseudonymKeyRecord?, val after: PseudonymKeyRecord) {
    val reasons: List<PseudonymKeyChangeReason> = buildList {
        if (before == null) add(PseudonymKeyChangeReason.INTRODUCED)
        if (after.retiredAt != before?.retiredAt) add(PseudonymKeyChangeReason.RETIRED)
        if (after.revokedAt != before?.revokedAt) add(PseudonymKeyChangeReason.REVOKED)
        if (after.compromisedFrom != before?.compromisedFrom) add(PseudonymKeyChangeReason.COMPROMISED)
        if (after.destroyedAt != before?.destroyedAt) add(PseudonymKeyChangeReason.DESTROYED)
    }

    val destroyed: Boolean get() = PseudonymKeyChangeReason.DESTROYED in reasons

    /** Ob ein `VAULT`-Schlüssel erstmals `revokedAt` oder `compromisedFrom` erhält. */
    val vaultExposed: Boolean
        get() = after.purpose == KeyPurpose.VAULT && (PseudonymKeyChangeReason.REVOKED in reasons ||
            (before?.compromisedFrom == null && after.compromisedFrom != null))
}

/**
 * Abgleich des erfassten Schlüsselbestands und der Siegelzeile eines Mandanten mit der Sicht einer Instanz
 * (SPEC-236 Nr. 4 und Nr. 7 d)) samt den Läufen, die daraus folgen (SPEC-241 Nr. 2 a)). Der Aufrufer hält den
 * Mandantensatz geteilt gesperrt. Ein verlorener Vergleich endet mit `CONFLICT`, die Transaktion bleibt ohne Wirkung.
 */
internal class PseudonymKeyReconciliation(
    private val store: RecordPseudonymKeyStore,
    private val runs: PseudonymizationRunRecords,
    private val audit: AuditWriter,
    private val clock: Clock,
) {
    /** Der Schlüssel der Siegelzeile erhält keinen ersten Datensatz mit einem anderen Zweck als `VAULT`. */
    fun apply(tx: Transaction, tenantId: TenantId, view: PseudonymKeyView) {
        val recorded = store.readKeys(tx, tenantId).associateBy { it.keyId }
        val held = store.readSeal(tx, tenantId)
        val changes = view.keys
            .filter { it.purpose == KeyPurpose.VAULT || it.keyId != held?.keyId || it.keyId in recorded }
            .mapNotNull { key -> change(recorded[key.keyId], key, view.active[key.purpose]) }
            .sortedWith(writeOrder)
        for (change in changes) {
            if (!store.compareAndSetKey(tx, tenantId, change.before, change.after)) conflict()
        }
        val current = recorded + changes.associate { it.after.keyId to it.after }
        val active = view.active[KeyPurpose.VAULT]
        val adopted = active != null && adoptSeal(tx, tenantId, held, active, current[active.keyId])
        createRuns(tx, tenantId, recorded, current, changes, sealChanged = adopted && held != null)
        val events = events(tenantId, changes)
        if (events.isNotEmpty()) audit.append(tx, tx.scope, events)
    }

    private fun change(
        before: PseudonymKeyRecord?, key: PseudonymKeyState, active: PseudonymKeyState?,
    ): PseudonymKeyChange? {
        if (before != null && before.purpose != key.purpose) return null
        val base = before ?: PseudonymKeyRecord(key.keyId, key.purpose, version = 0)
        val marked = base.copy(
            retiredAt = base.retiredAt ?: key.retiredAt,
            revokedAt = base.revokedAt ?: key.revokedAt,
            compromisedFrom = listOfNotNull(base.compromisedFrom, key.compromisedFrom).minOrNull(),
            destroyedAt = base.destroyedAt ?: key.destroyedAt,
        )
        val activated = if (active?.keyId == key.keyId && marked.canBeActive) key.validFrom else null
        val next = marked.copy(activatedAt = base.activatedAt ?: activated)
        if (next == before) return null
        return PseudonymKeyChange(before, next.copy(version = Math.addExact(base.version, 1L)))
    }

    /** Ob die Zeile auf den aktiven Schlüssel der Sicht ging: späteres `validFrom`, keine erfasste Marke. */
    private fun adoptSeal(
        tx: Transaction, tenantId: TenantId, held: PseudonymSealState?, active: PseudonymKeyState,
        record: PseudonymKeyRecord?,
    ): Boolean {
        if (record == null || record.purpose != KeyPurpose.VAULT || !record.canBeActive) return false
        if (held != null && (held.keyId == active.keyId || active.validFrom <= held.validFrom)) return false
        val next = PseudonymSealState(active.keyId, active.validFrom)
        if (!store.compareAndSetSeal(tx, tenantId, held, next)) conflict()
        return true
    }

    /**
     * Mehrere Anlässe eines Abgleichs ergeben je Attribut einen Lauf `REKEY_VAULT`. Bei der ersten Erfassung des
     * Mandanten entsteht er allein mit dem Wechsel der Zeile; das Anlegen der fehlenden Zeile ist kein Wechsel.
     */
    private fun createRuns(
        tx: Transaction, tenantId: TenantId, recorded: Map<String, PseudonymKeyRecord>,
        current: Map<String, PseudonymKeyRecord>, changes: List<PseudonymKeyChange>, sealChanged: Boolean,
    ) {
        val destroyedMacs = changes.filter { it.after.purpose == KeyPurpose.MAC && it.destroyed }.map { it.after.keyId }
        val later = recorded.isNotEmpty() && (
            activeMac(recorded) != activeMac(current) || destroyedMacs.isNotEmpty() || changes.any { it.vaultExposed }
        )
        if (sealChanged || later) {
            runs.rekeyVault(tx, tenantId, store.readSeal(tx, tenantId, LockMode.SHARED)?.keyId)
        }
        for (keyId in destroyedMacs) runs.purgeKeyForms(tx, tenantId, keyId)
    }

    /** Der erfasste aktive `MAC`-Schlüssel: der mit dem jüngsten `activatedAt`. */
    private fun activeMac(keys: Map<String, PseudonymKeyRecord>): String? = keys.values
        .filter { it.purpose == KeyPurpose.MAC && it.activatedAt != null }.maxByOrNull { checkNotNull(it.activatedAt) }
        ?.keyId

    private fun events(tenantId: TenantId, changes: List<PseudonymKeyChange>): List<AuditEventDraft> {
        val now = clock.now()
        val correlation = UUID.randomUUID().toString()
        return changes.flatMap { change ->
            change.reasons.map { reason ->
                AuditEventDraft(
                    tenantId = tenantId,
                    auditId = UUID.randomUUID(),
                    actor = ACTOR,
                    action = "PSEUDONYM_KEY_CHANGE",
                    objectRef = ObjectRef("PSEUDONYM_KEY", null, change.after.keyId, null),
                    occurredAt = now,
                    correlationId = correlation,
                    outcome = "EXECUTED",
                    reasonCode = reason.name,
                )
            }
        }
    }

    private fun conflict(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

    private companion object {
        /** Systemakteur der Arbeit `PSEUDONYMIZATION_RUN` (SPEC-300 Nr. 2 d), SPEC-239 Nr. 7). */
        val ACTOR = Actor("system", "pseudonymization-run")

        /** `MAC` vor `VAULT`: Ein `VAULT`-Datensatz nimmt die ausschließliche Sperre der Siegelzeile. */
        val writeOrder = compareBy<PseudonymKeyChange>({ it.after.purpose }, { it.after.keyId })
    }
}
