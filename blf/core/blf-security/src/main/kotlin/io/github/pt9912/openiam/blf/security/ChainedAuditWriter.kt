package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * Versiegelt die kanonischen Ereignisinhalte einschließlich `previousHash` nach SPEC-123.
 * Die Mandantenkette wurzelt in ihrer Kennung, die Installationskette in `installation:` und der Installation-ID.
 * Der Speicher hält den beim Aufruf von `seal` gelesenen Kopf bis zum Transaktionsende gesperrt.
 */
class ChainedAuditWriter(
    private val log: AuditLog,
    private val installationId: String?,
    private val clock: Clock,
) : AuditWriter {
    constructor(log: AuditLog, clock: Clock) : this(log, null, clock)

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        if (tx.scope != TransactionScope.Installation && tx.scope != scope) throw ScopeViolation()
        if (events.isEmpty()) return
        val root = when (scope) {
            is TransactionScope.Tenant -> Sha256.hex(scope.tenantId.value)
            TransactionScope.Installation -> AuditJson.installationRoot(configuredInstallation())
        }
        events.forEach { validate(scope, it) }
        events.forEach { draft ->
            log.append(tx, scope) { head ->
                val previousHash = head.eventHash ?: root
                AuditRecord(AuditEvent(draft, previousHash, eventHash(draft, previousHash)), clock.now())
            }
        }
    }

    private fun validate(scope: TransactionScope, draft: AuditEventDraft) {
        when (scope) {
            is TransactionScope.Tenant -> require(draft.tenantId == scope.tenantId) {
                "Die Mandantenkennung des Ereignisses passt nicht zur Kette"
            }
            TransactionScope.Installation -> require(draft.installationId == configuredInstallation()) {
                "Die Installation-ID des Ereignisses passt nicht zur Kette"
            }
        }
        AuditJson.requireAppendable(draft)
    }

    private fun configuredInstallation(): String = installationId ?: throw BlfException(
        ErrorCode.INSTALLATION_CONFIGURATION_INVALID,
    )

    companion object {
        /** Kanonischer Inhalt mit `previousHash` nach SPEC-123. */
        fun content(draft: AuditEventDraft, previousHash: String): Map<String, Any> = AuditJson.eventContent(
            draft, previousHash,
        )

        /** Hash aus den vorhandenen Feldern, auch für vor der Eingangsprüfung gespeicherte Altstände. */
        fun eventHash(draft: AuditEventDraft, previousHash: String): String =
            Sha256.hex(CanonicalJson.bytes(content(draft, previousHash)))
    }
}
