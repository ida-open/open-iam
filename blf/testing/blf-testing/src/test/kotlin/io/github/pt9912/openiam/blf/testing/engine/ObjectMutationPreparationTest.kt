package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.prepareObjectMutation
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.EngineWorld
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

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

internal class ObjectMutationSuspensionTest {
    /**
     * @spec SPEC-300 Nr. 3 d) und e) Die Sperre geht dem Versionsvergleich vor, die Erhöhung wird zurückgerollt.
     * @spec SPEC-440 Nr. 5 a) und b) Beide Zählermodi und Autorisierungswege
     */
    @Test
    fun `Sperre nach der Lesetransaktion beendet den Versuch auch bei geänderter Modellversion`() {
        for (changed in listOf(false, true)) checkPaths(changed, retry = false)
    }

    /**
     * @spec SPEC-386 Nr. 6 Der Versionswechsel löst einen Konflikt und einen neuen Versuch aus.
     * @spec SPEC-300 Nr. 3 e) Die Sperre nach dem Konflikt trifft die Vorprüfung des zweiten Versuchs.
     */
    @Test
    fun `Sperre nach dem Versionskonflikt verhindert eine zweite Lesetransaktion`() {
        checkPaths(changed = true, retry = true)
    }

    private fun checkPaths(changed: Boolean, retry: Boolean) {
        for (mode in listOf(CounterMode.SHARED, CounterMode.ADVANCE)) {
            for (split in listOf(false, true)) {
                Attempt(mode, changed, retry).checkSuspension(split)
            }
        }
    }

    private class Attempt(private val mode: CounterMode, val changed: Boolean, val retry: Boolean) {
        private val world = EngineWorld(A)
        private val scope = TransactionScope.Tenant(A)
        private val trace = mutableListOf<String>()
        private val time = Instant.EPOCH.plusSeconds(1)
        private val clock = Clock { time }
        private val context = SecurityContext("caller", "USER", "issuer", A.value, null, setOf("object.create"),
            time, UUID(0, 9).toString())
        private val catalog = object : CatalogView {
            override fun snapshot(typeId: String) = SchemaSnapshot("note", "", listOf(
                PropertyDefinition("title", DataType.TEXT),
            ), emptyList())

            override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
                trace += "Regeln"
                return emptyList()
            }
        }
        private var version = ModelStand("policy", "1", 1)
        private val counted = if (mode == CounterMode.ADVANCE) setOf(CalculatedAttributeRef("note", "title")) else emptySet()
        private val rights = ObjectMutationRights(
            RuleStands(catalog, ProcessDeclarations(emptyList())),
            { _, _ ->
                trace += "Modell ${version.version}"
                ObjectMutationModel(version, counted, emptySet())
            },
            { _, _ -> trace += "Abbildungen"; RecalculationRights(null, emptyMap()) },
            MemoryPolicySystem(null).rightsGuard().guard,
        )

        private val tenants = object : TenantRegistry by world.tenants {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                assertEquals(A, tenantId)
                assertEquals(scope, tx.scope)
                trace += "Mandant $lock"
                return world.tenants.find(tx, tenantId, lock)
            }
        }
        private val counters = object : CounterStore by world.counters {
            override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
                assertEquals(CounterKey.Rights, counter)
                assertEquals(A, tenantId)
                val value = world.counters.lock(tx, tenantId, counter, mode, expected)
                trace += "Zähler $mode $value"
                return value
            }
        }
        private val policy = MemoryPolicySystem(null).policy()
        private val basic = DefaultAuthorizationStep(tenants, policy.policy, policy.dataSource, clock)
        private val twoSteps = object : AuthorizationStep by basic, MutationAuthorizationStep {
            override fun beginMutation(tx: Transaction, context: SecurityContext): Caller {
                trace += "Beginn"
                return basic.resolve(tx, context, LockMode.SHARED)
            }

            override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller =
                error("Principal vor Abweisung")
        }

        private fun suspendTenant() {
            world.memoryUnitOfWork.execute(scope) { tx ->
                val tenant = Tenant(A, TenantState.SUSPENDED, 2, time, listOf(TenantLock(time)))
                check(world.tenants.update(tx, tenant, 1))
            }
            trace += "Sperre"
        }

        private val reads = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                trace += "Lesen"
                val result = world.memoryUnitOfWork.execute(scope, work)
                trace += "gelesen"
                if (changed) version = ModelStand("policy", "2", 2)
                if (!retry) suspendTenant()
                return result
            }
        }
        private val regular = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                trace += "Aufruf"
                try {
                    return world.memoryUnitOfWork.execute(scope, work)
                } catch (failure: TransactionFailed) {
                    trace += failure.kind.name
                    if (retry) suspendTenant()
                    throw failure
                }
            }
        }

        fun checkSuspension(split: Boolean) {
            val port = ObjectComponent(regular, world.objects, OutboxEventWriter(world.outbox),
                if (split) twoSteps else basic, world.audit, catalog, emptyList(), clock,
                ledger = world.ledger(clock), counters = counters, readUnitOfWork = reads, tenants = tenants,
                rightsMutation = rights, standCauses = world.standCauses)
            val before = world.state.snapshot()
            val failure = assertThrows<BlfException> {
                port.create(context, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("Neu"))))
            }
            assertEquals(ErrorCode.TENANT_SUSPENDED, failure.code)
            assertEquals(failure.code.name, failure.message)
            val expected = buildList {
                addAll(listOf("Aufruf", "Mandant NONE", "Lesen", "Modell 1", "Abbildungen", "Regeln", "gelesen"))
                if (!retry) add("Sperre")
                add("Aufruf")
                add("Zähler $mode ${if (mode == CounterMode.ADVANCE) 1 else 0}")
                if (split) add("Beginn")
                add("Mandant SHARED")
                if (retry) addAll(listOf("Modell 2", "Regeln", "Abbildungen", "CONFLICT", "Sperre", "Aufruf", "Mandant NONE"))
            }
            assertEquals(expected, trace)
            assertEquals(before, world.state.snapshot())
            assertEquals(0L, world.memoryUnitOfWork.execute(scope) { tx ->
                world.counters.lock(tx, A, CounterKey.Rights, CounterMode.READ)
            })
        }
    }
}
