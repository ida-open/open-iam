package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.time.temporal.ChronoUnit

internal class CompositionReadProbe(private val tenants: List<Tenant>) : UnitOfWork, TenantRegistry {
    val transactions = mutableListOf<Transaction>()
    val lists = mutableListOf<Pair<Transaction, TenantState?>>()
    val finds = mutableListOf<Find>()

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val transaction = SnapshotTransaction(scope)
        transactions += transaction
        return work(transaction)
    }

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        finds += Find(tx, tenantId, lock)
        return tenants.singleOrNull { it.tenantId == tenantId }
    }

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        lists += tx to state
        return if (state == null) tenants else tenants.filter { it.state == state }
    }

    override fun insert(tx: Transaction, tenant: Tenant) = throw AssertionError("Die Komposition liest den Mandantenstand")

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long) =
        throw AssertionError("Die Komposition liest den Mandantenstand")

    data class Find(val transaction: Transaction, val tenantId: TenantId, val lock: LockMode)

    private class SnapshotTransaction(override val scope: TransactionScope) : Transaction
}

/** Mandantensätze nach einem regulären Anlegen, Sperren, Vormerken und ausgeführten Löschen (SPEC-301). */
internal fun compositionTenants(): List<Tenant> {
    val createdAt = Instant.parse("2026-03-05T07:00:00Z")
    val suspendedAt = createdAt.plus(1, ChronoUnit.DAYS)
    val requestedAt = createdAt.plus(2, ChronoUnit.DAYS)
    val dueAt = requestedAt.plus(30, ChronoUnit.DAYS)
    val deletedAt = dueAt.plusSeconds(5)
    return listOf(
        Tenant(TenantId("a-werkstatt"), TenantState.ACTIVE, 1, createdAt),
        Tenant(TenantId("b-labor"), TenantState.SUSPENDED, 2, suspendedAt, locks = listOf(TenantLock(suspendedAt))),
        Tenant(
            TenantId("c-archiv"), TenantState.DELETION_PENDING, 2, requestedAt,
            locks = listOf(TenantLock(requestedAt)), deletionDueAt = dueAt,
        ),
        Tenant(
            TenantId("d-ehemalig"), TenantState.DELETED, 3, deletedAt,
            locks = listOf(TenantLock(requestedAt)), erasureStartedAt = dueAt,
        ),
    )
}
