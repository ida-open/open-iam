package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReplaySubjectBindingTest {
    private val tenant = TenantId("werk")
    private val id = UUID.randomUUID()
    private val entry = DeletionEntry(tenant, id, Instant.EPOCH)
    private val identity = ReplaySubject("identity", emptySet())
    private val registry = CompositionReadProbe(listOf(Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH)))
    private val steps = mutableListOf<String>()
    private var revision = 0

    /** @spec SPEC-125 g) (7) Ein nach leerer Planung gefundenes Objekt erzwingt die typisierte Neuplanung. */
    @Test
    fun planAgainWhenTheLockedTypeChanges() {
        val plans = ArrayDeque(listOf<String?>(null, "identity"))
        val binding = binding(planned = { plans.removeFirst() }, present = { identity })
        assertTrue(binding.applicable(entry))
        assertEquals(listOf("plan", "rechte", "lock:null", "zeile", "plan", "rechte",
            "lock:identity", "bezug:identity", "zeile"), steps)
        assertEquals(4, registry.transactions.size)
        assertEquals(0, revision)
    }

    /** @spec SPEC-125 g) (7) Das unter der Sperre verschwundene Objekt lässt frühere Revisionsänderungen zurückrollen. */
    @Test
    fun disappearAfterPlanning() {
        assertFalse(binding({ "identity" }, { null }).applicable(entry))
        assertEquals(listOf("plan", "rechte", "lock:identity", "bezug:identity", "zeile"), steps)
        assertEquals(0, revision)
        assertEquals(2, registry.transactions.size)
    }

    /** @spec SPEC-125 g) (8) Die fehlende Registrierung nennt die tatsächliche Kennung nach den Sperrschritten. */
    @Test
    fun actualRelationEndsTheAttempt() {
        val failure = assertThrows<InitializationFailed> {
            binding({ "identity" }, { ReplaySubject("identity", setOf("dienststelle")) }).applicable(entry)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("dienststelle", failure.parameter)
        assertEquals(tenant, failure.tenantId)
        assertEquals(0, revision)
    }

    /** @spec SPEC-441 Nr. 2 e) · Eine nicht stabile Planung verbraucht für diesen Eintrag das gemeinsame Versuchslimit. */
    @Test
    fun repeatedChangeUsesTheEntryBudget() {
        val failure = assertThrows<InitializationFailed> { binding({ null }, { identity }).applicable(entry) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(ObjectComponent.TRANSACTION_MAX_ATTEMPTS, steps.count { it == "zeile" })
        assertEquals(0, revision)
    }

    private fun binding(planned: () -> String?, present: () -> ReplaySubject?): ReplaySubjectBinding {
        val objects = object : ObjectStore by PostgresObjectStore() {
            override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
                steps += "plan"
                return planned()
            }
            override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? {
                steps += "zeile"
                return present()
            }
        }
        return ReplaySubjectBinding(work(), registry, objects, counters(), listOf(participant()), listOf(
            SchemaSnapshot("identity", "", emptyList(), emptyList()),
        ))
    }

    private fun counters() = object : CounterStore {
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("Kein Löschlauf")

        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            assertEquals(CounterKey.Rights, counter)
            assertEquals(CounterMode.EXCLUSIVE, mode)
            steps += "rechte"
            return 0
        }
    }

    private fun participant() = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            assertTrue(targets.deletesObject)
            steps += "lock:${targets.objectTypeId}"
            revision++
        }
        override fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
            assertEquals(id, objects.single().objectId)
            steps += "bezug:${objects.single().typeId}"
        }
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = error("Kein Replay")
    }

    private fun work() = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val saved = revision
            assertEquals(TransactionScope.Tenant(tenant), scope)
            return try {
                registry.execute(scope, work)
            } catch (failure: RuntimeException) {
                revision = saved
                throw failure
            }
        }
    }
}
