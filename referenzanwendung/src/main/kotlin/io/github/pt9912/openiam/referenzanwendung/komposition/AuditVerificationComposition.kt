package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import java.sql.Connection
import java.time.Duration

/** Die separate Betreiberkomposition liest die bestehende Datenhaltung mit schreibfreien Transaktionen. */
class AuditVerificationComposition(
    connections: () -> Connection,
    installationId: String,
    keys: AuditKeyProvider,
    signingInterval: Duration = StoredAuditVerifier.MAX_SIGNING_INTERVAL,
    initialized: () -> Boolean,
) {
    private val tenants = PostgresTenantRegistry()
    private val snapshot = PostgresUnitOfWork.readOnlySnapshot(connections)
    val verifier: AuditVerifier = StoredAuditVerifier(
        snapshot, PostgresAuditChainStore(installationId), tenants, keys, installationId, signingInterval, initialized,
    )

    fun tenantIds(): List<TenantId> =
        snapshot.execute(TransactionScope.Installation) { tx -> tenants.list(tx, null).map { it.tenantId } }
}
