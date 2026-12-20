package io.github.pt9912.openiam.blf.persistence.postgresql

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
 * Schreibt Kettenglieder über den Port [AuditLog] für die Integrationsfälle der Persistenz (SPEC-123): Ein Glied
 * verweist auf den Hash des gesperrten Kopfs oder, bei leerem Kopf, auf die Wurzel seiner Kette, und sein Hash ist
 * SHA-256 des kanonischen Inhalts aus `blf-model`. Ein Entwurf außerhalb seiner Kette oder ohne I-JSON-Form bricht vor
 * dem ersten Glied ab. Die Glieder gleichen denen des Kettenschreibers im Core; `AuditKopplungCoreTest` der
 * Referenzanwendung hält das in `make test`.
 */
class Kettenglieder(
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
            TransactionScope.Installation -> AuditJson.installationRoot(
                installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID),
            )
        }
        events.forEach { draft ->
            val matchesScope = when (scope) {
                is TransactionScope.Tenant -> draft.tenantId == scope.tenantId
                TransactionScope.Installation -> draft.installationId == installationId
            }
            if (!matchesScope) throw ScopeViolation()
            AuditJson.requireAppendable(draft)
        }
        events.forEach { draft ->
            log.append(tx, scope) { head ->
                val previousHash = head.eventHash ?: root
                AuditRecord(AuditEvent(draft, previousHash, hash(draft, previousHash)), clock.now())
            }
        }
    }

    companion object {
        /** Hash eines Glieds: SHA-256 der kanonischen Bytes des Inhalts mit [previousHash]. */
        fun hash(draft: AuditEventDraft, previousHash: String): String =
            Sha256.hex(CanonicalJson.bytes(AuditJson.eventContent(draft, previousHash)))
    }
}
