package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Die Quelle des `OrderProcessor` erreicht die Frist an jeder Stelle, an der ein Übergang wartet: Die Quelle am
 * unteren Rand liefert 1,6 s, und jeder Übergang zieht genau einmal aus ihr. Eine andere Quelle, auch `Random.Default`,
 * zieht nicht aus ihr und besteht diese Fälle in keinem Lauf.
 *
 * @spec SPEC-166
 */
class JitterQuelleTest : ProvisioningFixture() {
    private val firstWait = Duration.ofMillis(1_600)
    private val window = Duration.ofSeconds(300)
    private val delayed = binding.copy(visibilityWindow = window)
    private val viewer = TargetGrant("REALM_ROLE", "viewer")
    private val admin = TargetGrant("REALM_ROLE", "admin")

    private fun workerOn(source: FixedRandom, bound: ProvisioningTargetBinding = binding) =
        ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(bound), clock, audit, activeTenants(tenant), counters, random = source, standCauses = objects.standCauses))

    /** Der Übergang hat genau einmal aus [source] gezogen und die Frist des unteren Rands gesetzt. */
    private fun assertWaitFrom(source: FixedRandom, since: Instant, state: OrderState) {
        val order = orders().last()
        assertEquals(state, order.state)
        assertEquals(since.plus(firstWait), order.nextRunAt)
        assertEquals(1, source.draws, "ein Übergang zieht einmal aus der Quelle des Prozessors")
    }

    private fun assertWaitFrom(source: FixedRandom, since: Instant) = assertWaitFrom(source, since, OrderState.RECONCILING)

    @Test
    fun `die Abweichung im Sichtbarkeitsfenster und das Warten im Fenster ziehen aus der Quelle des Prozessors`() {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        target.visibilityDelay = Duration.ofSeconds(600)
        val source = FixedRandom(0.0)
        val worker = workerOn(source, delayed)
        val start = clock.now

        worker.runOnce()
        assertWaitFrom(source, start)

        clock.advance(Duration.ofSeconds(3))
        val second = clock.now
        val again = FixedRandom(0.0)
        workerOn(again, delayed).runOnce()
        assertWaitFrom(again, second)
    }

    @Test
    fun `das Warten im Fenster neben einem verbotenen Teil zieht aus der Quelle des Prozessors`() {
        managedGrants(true, setOf("editor", "viewer"), emptySet(), TargetObjectState.ACTIVE, listOf(viewer, admin))
        target.visibilityDelay = Duration.ofSeconds(600)
        workerOn(FixedRandom(0.0), delayed).runOnce()
        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertTrue(orders().single().outcomeUnknown)

        clock.advance(Duration.ofSeconds(3))
        val second = clock.now
        val source = FixedRandom(0.0)
        workerOn(source, delayed).runOnce()

        assertWaitFrom(source, second)
        assertEquals(setOf("editor", "viewer"), roles(), "der Entzug ist im Ziel noch nicht sichtbar")
    }

    @Test
    fun `ein überholter Auftrag im Sichtbarkeitsfenster wartet mit der Frist aus der Quelle des Prozessors`() {
        managed()
        target.visibilityDelay = Duration.ofSeconds(60)
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(delayed), clock, audit)
        val tenantScope = TransactionScope.Tenant(tenant)
        uow.execute(tenantScope) { tx ->
            val relation = RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)
            relations.insert(tx, tenant, relation, fixtureOperationCauses)
            assignment = relation
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        workerOn(FixedRandom(0.0), delayed).runOnce()
        uow.execute(tenantScope) { tx ->
            val relation = checkNotNull(assignment)
            check(relations.delete(tx, tenant, relation.relationTypeId, relation.relationId, relation.version, fixtureOperationCauses))
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        clock.advance(Duration.ofSeconds(3))
        val now = clock.now
        val source = FixedRandom(0.0)

        workerOn(source, delayed).runOnce()

        val older = orders().first()
        assertEquals(OrderState.RECONCILING, older.state)
        assertEquals(now.plus(firstWait), older.nextRunAt)
        assertEquals(1, source.draws)
    }

    @Test
    fun `ein nicht lesbarer Istzustand nach ACCEPTED wartet mit der Frist aus der Quelle des Prozessors`() {
        managed()
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        val source = FixedRandom(0.0)
        val start = clock.now
        assign()

        workerOn(source).runOnce()

        assertWaitFrom(source, start)
    }

    @Test
    fun `das Lesen nach einem abgewiesenen Entzug wartet mit der Frist aus der Quelle des Prozessors`() {
        managedGrants(true, setOf("editor", "viewer"), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        target.failOn["revoke:REALM_ROLE:editor"] = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        val source = FixedRandom(0.0)
        val start = clock.now

        workerOn(source).runOnce()

        assertWaitFrom(source, start, OrderState.RETRYABLE)
    }

    @Test
    fun `meldet das Ziel ein bestehendes Objekt im Sichtbarkeitsfenster, wartet der Auftrag mit der Frist aus der Quelle des Prozessors`() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf(), marker = "m-1")
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", identity, "fake", 1, null, 1, everManaged = false)))
        val desired = TargetObject(
            identity, "user", TypedValue.Text("ada@example.org"), state = TargetObjectState.ACTIVE, assignments = listOf(viewer),
        )
        records.insert(
            tx, tenant, ProvisioningRecords.ORDER_TABLE,
            ProvisioningRecords.record(pendingOrder(identity, desired).copy(visibleUntil = clock.now.plus(window))),
        )
        uow.execute(TransactionScope.Tenant(tenant)) { Accounts(objects, relations, records, clock, standCauses = objects.standCauses).recordCreation(it, tenant, "kc", identity, CreationProof("m-1")) }
        target.hideNextRead = true
        val source = FixedRandom(0.0)
        val start = clock.now

        workerOn(source, delayed).runOnce()

        assertEquals(1, target.applied.size)
        assertWaitFrom(source, start)
    }
}
