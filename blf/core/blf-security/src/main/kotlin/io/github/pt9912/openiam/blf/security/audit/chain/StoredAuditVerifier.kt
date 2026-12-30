package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Duration
import java.time.Instant

/** Prüft eine Kette in einem schreibfreien Lesebild und verwendet allein den zugehörigen Schlüsselbestand. */
class StoredAuditVerifier(
    private val snapshot: UnitOfWork,
    private val chain: AuditChainStore,
    private val tenants: TenantRegistry,
    private val keyProvider: AuditKeyProvider,
    private val installationId: String,
    private val signingInterval: Duration = MAX_SIGNING_INTERVAL,
    private val initialized: () -> Boolean,
) : AuditVerifier {
    init {
        if (signingInterval <= Duration.ZERO || signingInterval > MAX_SIGNING_INTERVAL) {
            throw BlfException(ErrorCode.AUDIT_CONFIGURATION_INVALID)
        }
    }

    override fun verifyChain(tenantId: TenantId, lastKnownSequence: Long?): ChainVerification =
        verify(TransactionScope.Tenant(tenantId), lastKnownSequence)

    override fun verifyInstallationChain(lastKnownSequence: Long?): ChainVerification =
        verify(TransactionScope.Installation, lastKnownSequence)

    private fun verify(scope: TransactionScope, lastKnown: Long?): ChainVerification {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId
        val notExecuted = ChainVerification(tenantId, VerificationResult.NOT_EXECUTED)
        return try {
            snapshot.execute(scope) { tx -> verifyInSnapshot(tx, scope, lastKnown, notExecuted) }
        } catch (_: TransactionFailed) {
            notExecuted
        } catch (_: AuditCursorNotFound) {
            notExecuted
        }
    }

    private fun verifyInSnapshot(
        tx: Transaction,
        scope: TransactionScope,
        lastKnown: Long?,
        notExecuted: ChainVerification,
    ): ChainVerification {
        val tenantId = notExecuted.tenantId
        val deletedAt = tenantId?.let { deletionTime(tx, it) }
        val keys = try {
            keyProvider.keys(scope).toList()
        } catch (_: Exception) {
            return notExecuted
        }
        val findings = mutableListOf<Finding>()
        val checkpoints = AuditCheckpointChecks(tenantId, signingInterval, findings)
            .check(chain.verificationCheckpoints(tx, scope), keys, lastKnown, deletedAt)
        val root = tenantId?.let { Sha256.hex(it.value) } ?: AuditJson.installationRoot(installationId)
        val records = AuditRecordChecks(scope, installationId, root, checkpoints, findings)
        do {
            val page = chain.verificationRecords(tx, scope, records.lastId, PAGE_SIZE)
            page.forEach(records::accept)
        } while (page.size == PAGE_SIZE)
        records.finish(chain.readHead(tx, scope))
        if (tenantId == null) {
            val registered = try {
                tenants.list(tx, null).mapTo(mutableSetOf()) { it.tenantId.value }
            } catch (_: Exception) {
                return notExecuted
            }
            for (id in chain.chainTenantIds(tx)) {
                if (id !in registered) {
                    val validId = try {
                        TenantId(id)
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                    findings.add(Finding(FindingCode.TENANT_RECORD_MISSING, tenantId = validId))
                }
            }
        }
        return ChainVerification(
            tenantId, if (findings.isEmpty()) VerificationResult.OK else VerificationResult.FINDINGS,
            records.firstId, records.lastId, records.unprotectedFrom, findings.toList(),
        )
    }

    private fun deletionTime(tx: Transaction, tenantId: TenantId): Instant? {
        val tenant = tenants.find(tx, tenantId, LockMode.NONE) ?: throw BlfException(ErrorCode.TENANT_UNKNOWN)
        return tenant.since.takeIf { tenant.state == TenantState.DELETED }
    }

    companion object {
        val MAX_SIGNING_INTERVAL: Duration = Duration.ofHours(24)
        private const val PAGE_SIZE = 100

        /** Beim Lesen des Kopfes prüft der gebundene Speicher Kennung und Wurzel der Installation (SPEC-354). */
        fun requireInstallationBinding(chain: AuditChainStore, tx: Transaction) {
            chain.readHead(tx, TransactionScope.Installation)
        }
    }
}
