package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerKeyRecordPort
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Liest die Sicherheitsabweichung des Ausstellers aus der Kette des genannten Mandanten (SPEC-480 Nr. 6 f)). */
class AuditIssuerKeyRecord(
    private val unitOfWork: UnitOfWork,
    private val chain: AuditChainStore,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    private val initialized: () -> Boolean,
) : IssuerKeyRecordPort {
    init {
        if (maxAttempts < 1) throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
    }

    override fun isRecorded(tenantId: TenantId, issuer: String, minBits: Int): Boolean {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val scope = TransactionScope.Tenant(tenantId)
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(scope) { tx -> search(tx, scope, issuer, minBits) }
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            } catch (_: AuditCursorNotFound) {
                // Ein zwischen Seiten entfernter interner Cursor lässt keinen Schluss über den Treffer zu.
                throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            }
        }
    }

    private fun search(tx: Transaction, scope: TransactionScope.Tenant, issuer: String, minBits: Int): Boolean {
        val cursors = mutableSetOf<UUID>()
        val readPositions = mutableSetOf<UUID>()
        var after: UUID? = null
        do {
            val page = chain.records(tx, scope, after, PAGE_SIZE)
            val last = page.lastOrNull()?.event?.draft?.auditId
            if (page.size > PAGE_SIZE || (last != null && !cursors.add(last))) brokenPage()
            val own = page.filter { it.event.draft.tenantId == scope.tenantId }
            if (own.size < page.size) {
                LOG.log(System.Logger.Level.WARNING, "Die Datenhaltung lieferte fremde Audit-Einträge")
            }
            // Eigene Ereignisse müssen hinter jedem verwendeten Cursor liegen, auch bei fremder Schlusszeile.
            after?.let(readPositions::add)
            if (own.any { !readPositions.add(it.event.draft.auditId) }) brokenPage()
            if (own.any { matches(it, issuer, minBits) }) return true
            after = last
        } while (page.size == PAGE_SIZE)
        return false
    }

    private fun brokenPage(): Nothing {
        LOG.log(System.Logger.Level.WARNING, "Die Datenhaltung antwortete vertragswidrig")
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun matches(record: AuditRecord, issuer: String, minBits: Int): Boolean {
        val event = record.event.draft
        val policy = event.policyChange ?: return false
        return event.action == "SECURITY_POLICY_RELAXED" &&
            policy.parameter == PolicyChangeParameter.TOKEN_RSA_MIN_BITS &&
            policy.scope == "issuer:$issuer" && (policy.newValue as? PolicyChangeValue.RsaMinBits)?.value == minBits
    }

    companion object {
        private val LOG = System.getLogger(AuditIssuerKeyRecord::class.java.name)

        /** Höchstzahl vollständiger Transaktionsversuche bei einem Konflikt (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5
        private const val PAGE_SIZE = 100
    }
}
