package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.memoryRightsChangeGuard
import io.github.pt9912.openiam.iam.identity.OrganisationRootCreation
import io.github.pt9912.openiam.iam.identity.PersonCreation
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class IdentityMutationTenantTest {
    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Personenanlage liest bei Abweisung allein den Mandantensatz.
     * @spec SPEC-302 TENANT_SUSPENDED bei gesperrtem Mandanten und TENANT_UNKNOWN bei fehlendem Satz
     */
    @Test
    fun `IdentityPort create prüft den Mandanten vor Modell und Zuordnung`() {
        assertRejected { createPerson() }
    }

    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Anlage einer Organisationseinheit prüft vor der Sperrwahl.
     * @spec SPEC-302 TENANT_SUSPENDED bei gesperrtem Mandanten und TENANT_UNKNOWN bei fehlendem Satz
     */
    @Test
    fun `OrganisationPort createUnit prüft den Mandanten vor Modell und Zuordnung`() {
        assertRejected { organisation.create(caller, "root", "Labor") }
    }

    private fun assertRejected(create: Attempt.() -> Unit) {
        for ((state, code) in listOf(
            TenantState.SUSPENDED to ErrorCode.TENANT_SUSPENDED,
            null to ErrorCode.TENANT_UNKNOWN,
        )) {
            val attempt = Attempt(state)
            val failure = assertThrows<BlfException> { attempt.create() }
            attempt.assertFailure(failure, code)
            assertEquals(listOf("Aufruf", "Mandant NONE"), attempt.trace)
        }
    }

    /**
     * @spec SPEC-441 Nr. 1 a), 3 f) Eine fremde Antwort bei SHARED bricht vor der Auswertung des Zustands ab.
     * @spec SPEC-300 Nr. 3 d) und e) Kein Versionsvergleich, eine Erhöhung des Zählers wird zurückgerollt.
     */
    @Test
    fun `auch die zweite Prüfung verwirft den fremden Satz vor dem Zustand`() {
        for (state in TenantState.entries) {
            checkSecond(ErrorCode.PERSISTENCE_UNAVAILABLE) { record(TenantId("b-labor"), state) }
        }
    }

    /**
     * @spec SPEC-300 Nr. 2 b), 3 b) und e) Die zweite Prüfung unterscheidet wertgleiche Kennung und fehlenden Satz.
     * @spec SPEC-302 TENANT_UNKNOWN bei fehlendem und TENANT_SUSPENDED bei gesperrtem Mandanten
     */
    @Test
    fun `die zweite Prüfung erkennt eine wertgleiche Kennung und einen fehlenden Satz`() {
        checkSecond(ErrorCode.TENANT_SUSPENDED) { it.copy(tenantId = TenantId(it.tenantId.value)) }
        checkSecond(ErrorCode.TENANT_UNKNOWN) { null }
    }

    private fun checkSecond(expected: ErrorCode, answer: (Tenant) -> Tenant?) {
        for (split in listOf(false, true)) {
            for (mode in listOf(CounterMode.SHARED, CounterMode.ADVANCE)) {
                val path = Attempt(TenantState.ACTIVE, split, mode, answer)
                val failure = assertThrows<BlfException> { path.createPerson() }
                path.assertFailure(failure, expected)
                assertEquals(listOf("Aufruf", "Mandant NONE", "Lesen"), path.trace.take(3))
                assertEquals(listOf("Abbildungen", "Modell", "Regeln"), path.trace.subList(3, 6).sorted())
                val count = if (mode == CounterMode.ADVANCE) 1 else 0
                assertEquals(listOf("Sperre", "Aufruf", "Zähler $mode $count", "Mandant SHARED"), path.trace.drop(6))
            }
        }
    }

    private class Attempt(
        state: TenantState?, split: Boolean = true, mode: CounterMode = CounterMode.ADVANCE,
        private val answer: ((Tenant) -> Tenant?)? = null,
    ) {
        val trace = mutableListOf<String>()
        val person = PersonCreation()
        val organisation = OrganisationRootCreation()
        private val tenant = TenantId("a-labor")
        val caller = SecurityContext("writer", "USER", "https://idp.example", tenant.value, null,
            setOf("object.create", "organisation.manage"), Instant.EPOCH, UUID(0, 9).toString())
        private val database = MemoryDatabase()
        private val memory = MemoryUnitOfWork(database)
        private val registry = MemoryTenantRegistry(null)
        private val counter = MemoryCounterStore(null)
        private val outbox = MemoryOutboxStore(database)
        private val scope = TransactionScope.Tenant(tenant)
        private val clock = Clock { Instant.EPOCH }

        private val observed = object : TenantRegistry by registry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                assertEquals(tenant, tenantId)
                assertEquals(scope, tx.scope)
                trace += "Mandant $lock"
                val current = registry.find(tx, tenantId, lock)
                if (lock != LockMode.SHARED || answer == null) return current
                assertEquals(TenantState.SUSPENDED, current?.state)
                return answer.invoke(checkNotNull(current))
            }
        }
        private val revisions = object : CounterStore by counter {
            override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
                assertEquals(CounterKey.Rights, counter)
                assertEquals(tenant, tenantId)
                val value = this@Attempt.counter.lock(tx, tenantId, counter, mode, expected)
                trace += "Zähler $mode $value"
                return value
            }
        }

        private fun access(read: Boolean) = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                assertEquals(this@Attempt.scope, scope)
                trace += if (read) "Lesen" else "Aufruf"
                val result = memory.execute(scope, work)
                if (read && answer != null) {
                    memory.execute(scope) { tx ->
                        check(registry.update(tx, record(tenant, TenantState.SUSPENDED), 1))
                    }
                    trace += "Sperre"
                }
                return result
            }
        }

        init {
            if (state != null) memory.execute(scope) { tx -> registry.insert(tx, record(tenant, state)) }
            val catalog = object : CatalogView {
                private val schemas = Basiskomposition.registry()
                override fun snapshot(typeId: String) = schemas.snapshot(typeId)
                override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
                    trace += "Regeln"
                    return emptyList()
                }
            }
            val step = DefaultAuthorizationStep(observed, GrantPolicy(emptyList()), MemoryPolicyData(null, MemoryDeterminations()), clock)
            val authorization = if (!split) step else IdentityReadAuthorization(step) { _, _, actor, _, _ ->
                trace += "Principal"
                null to ActorRecord(actor.issuer, actor.principalId)
            }
            val counted = if (mode == CounterMode.ADVANCE) setOf(CalculatedAttributeRef("identity", "x_given_name")) else emptySet()
            val rights = ObjectMutationRights(
                RuleStands(catalog, ProcessDeclarations(emptyList())),
                { _, _ ->
                    trace += "Modell"
                    ObjectMutationModel(ModelStand("policy", "1", 1), counted, emptySet())
                },
                { _, _ -> trace += "Abbildungen"; RecalculationRights(null, emptyMap()) },
                memoryRightsChangeGuard(),
            )
            ObjectComponent(
                access(false), MemoryObjectStore(null), OutboxEventWriter(outbox), authorization,
                ChainedAuditWriter(MemoryAuditLog(database), clock), catalog, emptyList(), clock,
                ledger = DefaultCommandLedger(MemoryCommandStore(null), clock), counters = revisions,
                readUnitOfWork = access(true), rightsMutation = rights, tenants = observed,
                isManagedType = { it == "org_unit" }, moduleCreations = listOf(person.binding(), organisation.binding()),
            )
        }

        fun createPerson() = person.create(caller, "person", mapOf("x_given_name" to TypedValue.Text("Ada")))

        fun assertFailure(failure: BlfException, expected: ErrorCode) {
            assertEquals(expected, failure.code)
            assertEquals(expected.name, failure.message)
            assertTrue(outbox.rows.entries(tenant).isEmpty())
            assertEquals(0L, memory.execute(scope) { tx -> counter.lock(tx, tenant, CounterKey.Rights, CounterMode.READ) })
        }
    }
}

private fun record(id: TenantId, state: TenantState): Tenant {
    val since = Instant.EPOCH.plusSeconds(1)
    val due = since.plusSeconds(86400)
    val suspended = Tenant(id, TenantState.SUSPENDED, 2, since, listOf(TenantLock(since)))
    val pending = suspended.copy(state = TenantState.DELETION_PENDING, deletionDueAt = due)
    return when (state) {
        TenantState.ACTIVE -> Tenant(id, state, 1, Instant.EPOCH)
        TenantState.SUSPENDED -> suspended
        TenantState.DELETION_PENDING -> pending
        TenantState.DELETED -> pending.copy(state = state, version = 3, since = due, deletionDueAt = null,
            erasureStartedAt = due, recordedDestroyedKeys = emptyList())
    }
}
