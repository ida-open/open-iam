package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID

/**
 * Ein gebundenes Ziel gilt allein in seinem Mandanten: Zwei Mandanten führen dieselbe `targetId` und dieselbe Referenz
 * auf Zugangsdaten, jeder mit einem eigenen Ziel-Double und eigener Bindung. Die Fälle halten, dass die Bindung
 * selbst den Mandanten trennt. Ein Auftrag, dessen Mandant das Ziel nicht bindet, ist ohne Zielwirkung `RETRYABLE`,
 * und der Worker läuft mit den übrigen Mandanten weiter.
 */
class MandantenbindungTest : ProvisioningFixture() {
    private val other = TenantId("t-2")
    private val before = TenantId("t-0")
    private val otherIdentity = UUID.fromString("00000000-0000-0000-0000-000000000002")
    private val shared = SecretRef("test", "kc")
    private val otherTarget = FakeTarget { clock.now }
    private val ownBinding = binding.copy(access = TargetAccess("b-1", listOf(Endpoint("https", "eins.invalid", 1)), listOf(shared)))
    private val otherBinding = binding.copy(
        tenantId = other,
        access = TargetAccess("b-2", listOf(Endpoint("https", "zwei.invalid", 2)), listOf(shared)),
        target = otherTarget,
    )

    init {
        objects.put(
            ObjectInstance(
                other, otherIdentity, "identity", "", 1,
                mapOf("email" to TypedValue.Text("bob@example.org")),
            ),
        )
    }

    private fun report(on: DesiredStateRecorder, tenantId: TenantId, identityId: UUID) =
        uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
            relations.insert(tx, tenantId, RelationInstance(tenantId, UUID.randomUUID(), "role_assignment", role, identityId, 1), fixtureOperationCauses)
            on.changed(tx, tenantId, listOf(identityId), causes, "corr-1")
        }

    private fun recorderOf(vararg bindings: ProvisioningTargetBinding) =
        DesiredStateRecorder(objects, relations, records, directory, bindings.toList(), clock, audit)

    private fun workerOf(vararg bindings: ProvisioningTargetBinding) =
        ProvisioningWorker(OrderProcessor(uow, records, objects, relations, bindings.toList(), clock, audit, activeTenants(tenant, other), counters, random = NO_JITTER, standCauses = objects.standCauses))

    /**
     * @spec LH-FA-05 i)
     */
    @Test
    fun `die Meldung eines Mandanten ohne Bindung des Ziels ergibt weder Paar noch Auftrag`() {
        val recorder = recorderOf(ownBinding)

        report(recorder, other, otherIdentity)

        assertTrue(records.all(other, ProvisioningRecords.ORDER_TABLE).isEmpty())
        assertTrue(records.all(other, ProvisioningRecords.PAIR_TABLE).isEmpty())
        assertTrue(target.refs.isEmpty() && otherTarget.refs.isEmpty())
    }

    /**
     * @spec LH-FA-05 i)
     * @spec SPEC-357 Nr. 5
     */
    @Test
    fun `jeder Auftrag erreicht allein das Ziel seines Mandanten, mit dessen Mandant und Zugang`() {
        val recorder = recorderOf(ownBinding, otherBinding)
        report(recorder, tenant, identity)
        report(recorder, other, otherIdentity)

        workerOf(ownBinding, otherBinding).runOnce()

        assertEquals(listOf(tenant), target.refs.map { it.tenantId }.distinct())
        assertEquals(listOf(other), otherTarget.refs.map { it.tenantId }.distinct())
        assertEquals(setOf(ownBinding.access), target.refs.map { it.access }.toSet())
        assertEquals(setOf(otherBinding.access), otherTarget.refs.map { it.access }.toSet())
        assertEquals(setOf("ada@example.org"), target.users.values.map { it.username }.toSet())
        assertEquals(setOf("bob@example.org"), otherTarget.users.values.map { it.username }.toSet())
        assertEquals(OrderState.VERIFIED, ProvisioningRecords.order(tenant, records.all(tenant, ProvisioningRecords.ORDER_TABLE).single()).state)
        assertEquals(OrderState.VERIFIED, ProvisioningRecords.order(other, records.all(other, ProvisioningRecords.ORDER_TABLE).single()).state)
    }

    private fun storePoison(unbound: TenantId = other): ProvisioningOrder {
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(unbound)
        }
        records.insert(tx, unbound, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", otherIdentity, "fake", 1, null, 1)))
        val desired = TargetObject(otherIdentity, "user", TypedValue.Text("bob@example.org"))
        val order = pendingOrder(otherIdentity, desired).copy(tenantId = unbound)
        records.insert(tx, unbound, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
        return order
    }

    private fun poison(unbound: TenantId = other) =
        ProvisioningRecords.order(unbound, records.all(unbound, ProvisioningRecords.ORDER_TABLE).single())

    /** Der Mandant [unbound] ohne Bindung sortiert vor oder nach dem gebundenen; `ALL_TENANTS` liest aufsteigend. */
    private fun assertOwnTenantServedAndPoisonRetryable(unbound: TenantId) {
        report(recorderOf(ownBinding), tenant, identity)
        storePoison(unbound)
        val registry = activeTenants(tenant, unbound)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(ownBinding), clock, audit, registry, counters, random = NO_JITTER, standCauses = objects.standCauses))

        worker.runOnce()

        assertEquals(setOf("ada@example.org"), target.users.values.map { it.username }.toSet(), "der gebundene Mandant ist bedient")
        assertEquals(OrderState.VERIFIED, ProvisioningRecords.order(tenant, records.all(tenant, ProvisioningRecords.ORDER_TABLE).single()).state)
        val stored = poison(unbound)
        assertEquals(OrderState.RETRYABLE, stored.state)
        assertEquals(0, stored.attempts, "ohne Zielwirkung zählt kein Versuch")
        assertEquals(1, stored.readRetries)
        assertTrue(stored.nextRunAt.isAfter(clock.now), "Backoff")
        assertNull(stored.leaseUntil)
        assertTrue(target.refs.all { it.tenantId == tenant } && otherTarget.refs.isEmpty(), "kein Aufruf für den Mandanten ohne Bindung")
    }

    /**
     * @spec SPEC-357 Nr. 5
     * @spec SPEC-210
     */
    @Test
    fun `ein Auftrag eines Mandanten ohne Bindung ist RETRYABLE ohne Zielwirkung, der gebundene Mandant dahinter wird bedient`() {
        assertOwnTenantServedAndPoisonRetryable(before)
    }

    /**
     * @spec SPEC-357 Nr. 5
     * @spec SPEC-210
     */
    @Test
    fun `ein Auftrag eines Mandanten ohne Bindung ist RETRYABLE ohne Zielwirkung, der gebundene Mandant davor wird bedient`() {
        assertOwnTenantServedAndPoisonRetryable(other)
    }

    /**
     * @spec SPEC-357 Nr. 5
     * @spec SPEC-210
     */
    @Test
    fun `fehlt die Bindung bis zur Höchstzahl lesender Wiederholungen, endet der Auftrag mit RETRIES_EXHAUSTED`() {
        storePoison()
        val worker = workerOf(ownBinding)

        repeat(ProvisioningLimits.MAX_READ_RETRIES + 1) {
            clock.advance(Duration.ofMinutes(10))
            worker.runOnce()
        }

        assertEquals(OrderState.QUARANTINED, poison().state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, poison().lastReasonCode)
        assertEquals(0, poison().attempts)
    }

    /**
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `der Worker ruft PROVISIONING_ORDER mit ALL_TENANTS, ohne Kennung eines Mandanten`() {
        val calls = mutableListOf<Pair<IamBackgroundWork, WorkScope>>()
        val port = IamBackgroundWorkPort { work, scope ->
            calls += work to scope
            WorkResult(1, more = calls.size < 3)
        }

        assertEquals(3, ProvisioningWorker(port).runOnce())

        assertEquals(List(3) { IamBackgroundWork.PROVISIONING_ORDER to WorkScope.AllTenants }, calls)
    }

    @Test
    fun `die Ausnahme eines Aufrufs beendet den Lauf, der Worker hält sie und liefert 0`() {
        val port = IamBackgroundWorkPort { _, _ -> error("Ausfall") }
        val worker = ProvisioningWorker(port)

        assertEquals(0, worker.runOnce())

        assertEquals("Ausfall", worker.lastFailure.get()?.message)
    }
}
