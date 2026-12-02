package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Ein gebundenes Ziel gilt allein in seinem Mandanten (SPEC-453 Nr. 1, LH-FA-05 i), LH-FA-36): Zwei Mandanten führen
 * dieselbe `targetId` und dieselbe Referenz auf Zugangsdaten, jeder mit einem eigenen Ziel-Double und eigener Bindung.
 */
class MandantenbindungTest : ProvisioningFixture() {
    private val other = TenantId("t-2")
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
        objects.put(ObjectInstance("identity", otherIdentity, 1, mapOf("email" to TypedValue.Text("bob@example.org"))))
    }

    private fun report(on: DesiredStateRecorder, tenantId: TenantId, identityId: UUID) =
        uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
            relations.insert(tx, tenantId, RelationInstance(tenantId, UUID.randomUUID(), "role_assignment", role, identityId, 1))
            on.changed(tx, tenantId, listOf(identityId), causes, "corr-1")
        }

    private fun recorderOf(vararg bindings: ProvisioningTargetBinding) =
        DesiredStateRecorder(objects, relations, records, directory, bindings.toList(), clock)

    private fun workerOf(vararg bindings: ProvisioningTargetBinding) =
        ProvisioningWorker(OrderProcessor(uow, records, objects, relations, bindings.toList(), clock, random = NO_JITTER), { listOf(tenant, other) })

    @Test
    fun `die Meldung eines Mandanten ohne Bindung des Ziels ergibt weder Paar noch Auftrag`() {
        val recorder = recorderOf(ownBinding)

        report(recorder, other, otherIdentity)

        assertTrue(records.all(other, ProvisioningRecords.ORDER_TABLE).isEmpty())
        assertTrue(records.all(other, ProvisioningRecords.PAIR_TABLE).isEmpty())
        assertTrue(target.refs.isEmpty() && otherTarget.refs.isEmpty())
    }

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

    @Test
    fun `ein gespeicherter Auftrag eines Mandanten ohne Bindung des Ziels erreicht das Ziel eines anderen nicht`() {
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(other)
        }
        records.insert(tx, other, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", otherIdentity, "fake", 1, null, 1)))
        val desired = TargetObject(otherIdentity, "user", TypedValue.Text("bob@example.org"))
        records.insert(tx, other, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(pendingOrder(otherIdentity, desired).copy(tenantId = other)))

        runCatching { workerOf(ownBinding).runOnce() }

        assertTrue(target.refs.isEmpty(), "das Ziel des Mandanten ${tenant.value} sieht keinen Aufruf")
        assertTrue(target.users.isEmpty())
    }
}
