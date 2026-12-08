package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Sammelt Audit-Entwürfe der synchronen Teilnehmer eines Schritts bis nach dessen Prozess-CAS. */
class ProcessStepAudit(private val writer: AuditWriter) : AuditWriter {
    private class Batch(val tx: Transaction, val events: MutableList<AuditEventDraft> = mutableListOf())

    private val current = ThreadLocal<Batch>()

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        val batch = current.get()
        if (batch == null || batch.tx !== tx) {
            writer.append(tx, scope, events)
            return
        }
        require(tx.scope == scope) { "Audit-Geltungsraum passt nicht zum Prozessschritt" }
        batch.events.addAll(events)
    }

    internal fun <T> afterStep(tx: Transaction, step: () -> T): T {
        check(current.get() == null) { "Prozessschritte laufen in eigenen Transaktionen" }
        val batch = Batch(tx)
        current.set(batch)
        try {
            val result = step()
            if (batch.events.isNotEmpty()) writer.append(tx, tx.scope, batch.events)
            return result
        } finally {
            current.remove()
        }
    }
}
