package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditChainStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.time.Instant

/**
 * Datenhaltung im Speicher über den Fakes, die die Vertragsfälle von `UnitOfWork`, `RecordStore`, `TenantRegistry`,
 * `CounterStore`, `AuditLog` und `AuditChainStore` bestehen (`MemoryContracts`). Der Satzspeicher bedient die
 * Tabellen der Schemaressourcen des Klassenpfads und die der Probe-Deklaration; Ereignisse schreibt
 * `ChainedAuditWriter` in die Kette.
 */
internal class SatzWelt(val installation: String = "contract-installation", val clock: Clock = Clock { Instant.EPOCH }) {
    val database = MemoryDatabase()
    val unit = MemoryUnitOfWork(database)

    /** Transaktionen eines gleichzeitigen Aufrufers, auch aus einer offenen Transaktion von [unit]. */
    val peer: UnitOfWork = PeerUnitOfWork(unit)
    val records = MemoryRecordStore(null, deklarationen)
    val tenants = MemoryTenantRegistry(null)
    val counters = MemoryCounterStore(null)
    val chain = MemoryAuditChainStore(database)
    val log = MemoryAuditLog(database, installation)
    val writer: AuditWriter = ChainedAuditWriter(log, installation, clock)

    fun tenant(tenantId: TenantId, state: TenantState = TenantState.ACTIVE) {
        unit.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenantId, state, 1, Instant.EPOCH))
        }
    }

    /** Die Glieder der Kette von [scope] in ihrer Reihenfolge. */
    fun records(scope: TransactionScope): List<AuditRecord> =
        unit.execute(scope) { chain.records(it, scope, null, Int.MAX_VALUE) }

    companion object {
        /** Die Schemaressourcen des Klassenpfads und die Probe-Deklaration der Fälle von `RecordStore`. */
        val deklarationen: RecordDeclarations by lazy {
            RecordDeclarations.load(
                declarations = mapOf(RecordStoreContract.PROBE_RESOURCE to RecordStoreContract.probeDeclaration()),
            )
        }

        /** Installationstabelle der Probe-Deklaration mit Primärschlüssel `id` und Spalte `note`. */
        const val PROBE_INSTALLATION = "blf_installation_record_contract"
    }
}
