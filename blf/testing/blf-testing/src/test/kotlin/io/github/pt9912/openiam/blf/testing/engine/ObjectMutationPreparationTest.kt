package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.prepareObjectMutation
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung liest den Mandantensatz vor der Wahl der Sperrart.
 * @spec SPEC-441 Nr. 3 Die Vorprüfung ruft find im Raum des Mandanten mit NONE auf.
 */
class ObjectMutationPreparationTest {
    private val memory = MemoryUnitOfWork(MemoryDatabase())
    private val tenants = MemoryTenantRegistry(null)
    private val trace = mutableListOf<String>()
    private val regular = Access("regular")
    private val reads = Access("read")
    private val precheck = listOf("regular.begin", "find($A,NONE)", "regular.end")
    private val active = Tenant(A, TenantState.ACTIVE, 1, Instant.EPOCH)
    private val since = active.since.plusSeconds(1)
    private val suspended = Tenant(A, TenantState.SUSPENDED, 2, since, listOf(TenantLock(since)))
    private val due = since.plus(1, ChronoUnit.DAYS)
    private val pending = suspended.copy(state = TenantState.DELETION_PENDING, deletionDueAt = due)

    private val deleted = pending.copy(state = TenantState.DELETED, version = 3, since = due, deletionDueAt = null,
        erasureStartedAt = due, recordedDestroyedKeys = emptyList())
    private var wrongAnswer: Tenant? = null

    private val observed = object : TenantRegistry by tenants {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
            assertSame(regular.current, tx)
            trace += "find($tenantId,$lock)"
            val answer = tenants.find(tx, tenantId, lock)
            return wrongAnswer ?: answer
        }

        override fun insert(tx: Transaction, tenant: Tenant) {
            trace += "insert"
            tenants.insert(tx, tenant)
        }

        override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
            trace += "update"
            return tenants.update(tx, tenant, expectedVersion)
        }

        override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
            trace += "list"
            return tenants.list(tx, state)
        }
    }

    /**
     * @spec SPEC-302 TENANT_UNKNOWN für den fehlenden Satz
     */
    @Test
    fun `A fehlt bei aktivem B und die Sperrart bleibt ungelesen`() {
        insert(active.copy(tenantId = B))
        assertRejected(ErrorCode.TENANT_UNKNOWN)
    }

    /**
     * @spec SPEC-302 TENANT_UNKNOWN für den gelöschten Mandanten
     */
    @Test
    fun `A ist gelöscht bei aktivem B und die Sperrart bleibt ungelesen`() {
        insert(active.copy(tenantId = B))
        insert(deleted)
        assertRejected(ErrorCode.TENANT_UNKNOWN)
    }

    /**
     * @spec SPEC-302 TENANT_SUSPENDED bei SUSPENDED
     */
    @Test
    fun `die Sperre weist vor dem fehlerhaften Leseauftrag ab`() {
        insert(suspended)
        assertRejected(ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-302 TENANT_SUSPENDED bei DELETION_PENDING
     */
    @Test
    fun `die Löschvormerkung weist vor dem fehlerhaften Leseauftrag ab`() {
        insert(pending)
        assertRejected(ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-300 Nr. 2 b) Die Kennung im aktiven Satz ist wertgleich mit der des Aufrufs.
     * @spec SPEC-302 TENANT_SUSPENDED nach der Sperrung zwischen den Aufrufen
     * @spec SPEC-441 Nr. 2 Der Leseauftrag erhält die Transaktion des Lesezugangs nach Ende der Vorprüfung.
     */
    @Test
    fun `nur der Aufruf vor der Sperre liest die Sperrart in einer eigenen Transaktion`() {
        insert(active.copy(tenantId = TenantId(A.value)))
        val result = Any()
        val actual = prepareObjectMutation(A, observed, regular, reads) { tx ->
            assertSame(reads.current, tx)
            trace += "prepare"
            result
        }
        assertSame(result, actual)
        assertEquals(precheck + listOf("read.begin", "prepare", "read.end"), trace)

        memory.execute(TransactionScope.Tenant(A)) { tx ->
            check(tenants.update(tx, suspended, active.version))
        }
        trace.clear()
        assertRejected(ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-441 Nr. 1 a), 2 a) und 3 f) Der falsche Satz bricht die Vorprüfung mit PERSISTENCE_UNAVAILABLE ab.
     */
    @Test
    fun `find für das gesperrte A liefert B und die Vorprüfung bricht in jedem Zustand von B ab`() {
        insert(suspended)
        for (tenant in listOf(active, suspended, pending, deleted)) {
            trace.clear()
            wrongAnswer = tenant.copy(tenantId = B)
            assertRejected(ErrorCode.PERSISTENCE_UNAVAILABLE)
            assertFalse(regular.workReturned, tenant.state.name)
        }
    }

    private fun insert(tenant: Tenant) {
        memory.execute(TransactionScope.Installation) { tx -> tenants.insert(tx, tenant) }
    }

    private fun assertRejected(code: ErrorCode) {
        val failure = assertThrows<BlfException> {
            prepareObjectMutation<Unit>(A, observed, regular, reads) { error("Leseauftrag trotz Abweisung") }
        }
        assertEquals(code, failure.code)
        assertEquals(precheck, trace)
    }

    private inner class Access(private val name: String) : UnitOfWork {
        var current: Transaction? = null
            private set

        var workReturned = false
            private set

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            assertEquals(TransactionScope.Tenant(A), scope)
            workReturned = false
            trace += "$name.begin"
            try {
                return memory.execute(scope) { tx ->
                    current = tx
                    work(tx).also { workReturned = true }
                }
            } finally {
                current = null
                trace += "$name.end"
            }
        }
    }
}
