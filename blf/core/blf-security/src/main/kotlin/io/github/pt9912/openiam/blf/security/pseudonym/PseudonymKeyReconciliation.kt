package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.KeyPurpose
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
}

/**
 * Abgleich des erfassten Schlüsselbestands und der Siegelzeile eines Mandanten mit der Sicht einer Instanz
 * (SPEC-236 Nr. 4 und Nr. 7 d)). Der Aufrufer hält den Mandantensatz geteilt gesperrt. Ein verlorener Vergleich endet
 * mit `CONFLICT`, die Transaktion bleibt ohne Wirkung.
 */
internal class PseudonymKeyReconciliation(
    private val store: RecordPseudonymKeyStore,
    private val audit: AuditWriter,
    private val clock: Clock,
) {
    /** Der Schlüssel der Siegelzeile erhält keinen ersten Datensatz mit einem anderen Zweck als `VAULT`. */
    fun apply(tx: Transaction, tenantId: TenantId, view: PseudonymKeyView) {
        val recorded = store.readKeys(tx, tenantId).associateBy { it.keyId }
        val sealed = store.readSeal(tx, tenantId)?.keyId
        val changes = view.keys
            .filter { it.purpose == KeyPurpose.VAULT || it.keyId != sealed || it.keyId in recorded }
            .mapNotNull { key -> change(recorded[key.keyId], key, view.active[key.purpose]) }
            .sortedWith(writeOrder)
        for (change in changes) {
            if (!store.compareAndSetKey(tx, tenantId, change.before, change.after)) conflict()
        }
        val current = recorded + changes.associate { it.after.keyId to it.after }
        view.active[KeyPurpose.VAULT]?.let { adoptSeal(tx, tenantId, it, current[it.keyId]) }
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

    /** Die Zeile wechselt allein auf den aktiven Schlüssel der Sicht: späteres `validFrom`, keine erfasste Marke. */
    private fun adoptSeal(tx: Transaction, tenantId: TenantId, active: PseudonymKeyState, record: PseudonymKeyRecord?) {
        if (record == null || record.purpose != KeyPurpose.VAULT || !record.canBeActive) return
        val held = store.readSeal(tx, tenantId)
        if (held != null && (held.keyId == active.keyId || active.validFrom <= held.validFrom)) return
        val next = PseudonymSealState(active.keyId, active.validFrom)
        if (!store.compareAndSetSeal(tx, tenantId, held, next)) conflict()
    }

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
        /** Systemakteur der Arbeit `PSEUDONYMIZATION_RUN` (SPEC-300 Nr. 2 d)). */
        val ACTOR = Actor("system", "pseudonymization-run")

        /** `MAC` vor `VAULT`: Ein `VAULT`-Datensatz nimmt die ausschließliche Sperre der Siegelzeile. */
        val writeOrder = compareBy<PseudonymKeyChange>({ it.after.purpose }, { it.after.keyId })
    }
}
