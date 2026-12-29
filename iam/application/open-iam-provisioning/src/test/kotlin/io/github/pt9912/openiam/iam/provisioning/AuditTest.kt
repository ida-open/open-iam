package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Jeder Ausgang eines Auftrags steht in derselben Transaktion als genau ein Ereignis in der Kette des Mandanten, und der
 * Nachweis eines Auftrags führt allein Zuordnungen der Positivliste: Die Fälle zu den Ausgängen vergleichen
 * das ganze Ereignis mit dem erwarteten, bis auf die Kennung des Ereignisses; die Fälle zu Nachweis, Entzugsvorgabe und
 * `sameGrant` vergleichen Auftrag und Vorgabe.
 */
class AuditTest : ProvisioningFixture() {
    private val noId = UUID(0, 0)
    private val provisioningActor = Actor("system", "provisioning-worker")

    private fun events() = audit.events.map { it.copy(auditId = noId) }

    private fun expected(order: ProvisioningOrder, action: String, outcome: String, reasonCode: String?, correlationId: String = order.correlationId) =
        AuditEventDraft(
            tenant, noId, provisioningActor, action, ObjectRef("PROVISIONING_ORDER", null, order.orderId.toString(), null), clock.now, correlationId, outcome, reasonCode,
        )

    private fun result(order: ProvisioningOrder, outcome: String, reasonCode: String?) = expected(order, "PROVISIONING_RESULT", outcome, reasonCode)

    /**
     * @spec LH-FA-05 c)
     */
    @Test
    fun `VERIFIED schreibt je Auftrag ein Ereignis, das Entziehen ebenso`() {
        assign()
        worker.runOnce()
        assertEquals(listOf(result(orders().single(), "VERIFIED", null)), events())

        end()
        worker.runOnce()

        val all = orders()
        assertEquals(listOf(result(all[0], "VERIFIED", null), result(all[1], "VERIFIED", null)), events())
        assertEquals(2, audit.events.map { it.auditId }.toSet().size, "je Ereignis eine eigene Kennung")
    }

    /**
     * @spec LH-FA-05 c)
     */
    @Test
    fun `ein Auftrag ohne Ausgang schreibt kein Ereignis`() {
        target.unavailable = true
        assign()

        worker.runOnce()

        assertEquals(OrderState.RETRYABLE, orders().single().state)
        assertTrue(audit.events.isEmpty())
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `eine Zuordnung außerhalb der Positivliste endet als PERMANENT_FAILURE mit dem reasonCode, ohne lastErrorCode`() {
        val outside = binding.copy(
            mapping = mapping.copy(entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "admin"))))),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(outside), clock, audit)
        val own = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(outside), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        own.runOnce()

        val order = orders().single()
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
        assertEquals(listOf(result(order, "PERMANENT_FAILURE", OrderStateMachine.PRIVILEGE_EXCEEDED)), events())
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     * @spec SPEC-253 Nr. 10 c) Rollback nach einem Zielschreiben führt nach RECONCILING.
     */
    @Test
    fun `erschöpfte Wiederholungen enden als QUARANTINED, ein zurückgerollter Übergang nach VERIFIED schreibt nichts`() {
        assign()
        objects.failInserts = IllegalStateException("Konto nicht schreibbar")

        repeat(ProvisioningLimits.MAX_READ_RETRIES) {
            worker.runOnce()
            assertEquals(OrderState.RECONCILING, orders().single().state)
            assertTrue(audit.events.isEmpty(), "der Versuch mit zurückgerolltem VERIFIED hinterlässt kein Ereignis")
            clock.advance(Duration.ofSeconds(300))
        }
        worker.runOnce()

        val order = orders().single()
        assertEquals(listOf(result(order, "QUARANTINED", OrderStateMachine.RETRIES_EXHAUSTED)), events())
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `ein Ziel, das annimmt und nicht wirkt, endet nach den Versuchen als QUARANTINED mit VERIFICATION_MISMATCH`() {
        target.acceptWithoutEffect = true
        assign()

        var rounds = 0
        while (orders().single().state != OrderState.QUARANTINED) {
            check(++rounds <= 2 * ProvisioningLimits.MAX_ATTEMPTS) { "der Auftrag endet nicht: ${orders().single()}" }
            worker.runOnce()
            assertTrue(audit.events.size <= 1)
        }

        assertEquals(listOf(result(orders().single(), "QUARANTINED", OrderStateMachine.VERIFICATION_MISMATCH)), events())
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `zwei Treffer im Ziel enden als QUARANTINED mit MATCH_AMBIGUOUS`() {
        target.duplicateMatchAfterApply = true
        assign()

        worker.runOnce()
        assertTrue(audit.events.isEmpty())
        worker.runOnce()

        assertEquals(listOf(result(orders().single(), "QUARANTINED", OrderStateMachine.MATCH_AMBIGUOUS)), events())
    }

    /**
     * @spec SPEC-225 Nr. 3 b)
     */
    @Test
    fun `das Verwerfen in der Transaktion der Änderung trägt den Handelnden der Provisionierung, nicht den der Änderung`() {
        assign()
        val first = orders().single()
        val principal = Actor("https://idp.example", "admin-1")
        val change = AuditEventDraft(
            tenant, noId, principal, "ROLE_ASSIGNMENT_CHANGE", ObjectRef("ROLE_ASSIGNMENT", null, "a-1", 1), clock.now, "corr-2", "EXECUTED",
        )

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            audit.append(tx, tx.scope, listOf(change))
            val relation = checkNotNull(assignment)
            check(relations.delete(tx, tenant, relation.relationTypeId, relation.relationId, relation.version, fixtureOperationCauses))
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-2")
        }

        assertEquals(
            listOf(change, expected(first, "PROVISIONING_DECISION", "DISCARDED", OrderStateMachine.SUPERSEDED, correlationId = "corr-2")),
            events(),
            "das Ereignis der Änderung trägt ihren Principal, das Verwerfen den Handelnden der Provisionierung mit der Kennung der Änderung",
        )
    }

    /**
     * @spec SPEC-225 Nr. 3 b)
     */
    @Test
    fun `ein Lauf, der nach dem Lesen die Überholung feststellt, verwirft den Auftrag mit einem Ereignis`() {
        assign()
        var fired = false
        target.onRead = {
            if (!fired) {
                fired = true
                end()
            }
        }

        worker.runOnce()

        val all = orders()
        assertEquals(listOf(OrderState.DISCARDED, OrderState.PENDING), all.map { it.state })
        assertEquals(listOf(expected(all[0], "PROVISIONING_DECISION", "DISCARDED", OrderStateMachine.SUPERSEDED)), events())
    }

    /**
     * @spec SPEC-225 Nr. 3 b)
     */
    @Test
    fun `die Übernahme eines überholten Auftrags verwirft ihn mit einem Ereignis`() {
        assign()
        val first = orders().single()
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val leaseExpired = first.copy(state = OrderState.IN_PROGRESS, leaseVersion = 1, leaseUntil = clock.now, nextRunAt = clock.now, version = first.version + 1)
            check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(first.orderId), Record(emptyMap()), Record(ProvisioningRecords.mutable(leaseExpired))))
        }
        end()
        assertTrue(audit.events.isEmpty(), "ein Auftrag in IN_PROGRESS wird bei der Änderung nicht verworfen")

        worker.runOnce()

        val all = orders()
        assertEquals(OrderState.DISCARDED, all[0].state)
        assertEquals(listOf(expected(all[0], "PROVISIONING_DECISION", "DISCARDED", OrderStateMachine.SUPERSEDED)), events().take(1))
    }

    @Test
    fun `scheitert der Compare-and-Set, weil ein anderer Worker die Lease hat, entsteht kein Ereignis`() {
        var reads = 0
        target.onRead = {
            if (++reads == 2) {
                val claimed = orders().single()
                uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val takeover = mapOf("lease_version" to TypedValue.Integer(claimed.leaseVersion + 1), "version" to TypedValue.Integer(claimed.version + 1))
                    check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(claimed.orderId), Record(emptyMap()), Record(takeover)))
                }
            }
        }
        assign()

        worker.runOnce()

        assertEquals(2, reads, "das Lesen nach der Annahme sieht den Zielzustand, danach scheitert das Schreiben von VERIFIED")
        assertEquals(OrderState.IN_PROGRESS, orders().single().state)
        assertTrue(audit.events.isEmpty())
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-253 Nr. 10 c) Rollback nach einem Zielschreiben führt nach RECONCILING.
     */
    @Test
    fun `scheitert das Anfügen des Ereignisses von VERIFIED, bleibt der Auftrag offen und ohne Konto`() {
        audit.failAppends = IllegalStateException("Kette nicht schreibbar")
        assign()

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertNull(account())
        assertTrue(audit.events.isEmpty())
    }

    /**
     * @spec LH-FA-05 c)
     */
    @Test
    fun `scheitert das Anfügen des Ereignisses einer Quarantäne, bleibt der Auftrag ohne Ausgang`() {
        target.acceptWithoutEffect = true
        assign()
        repeat(ProvisioningLimits.MAX_ATTEMPTS - 1) { worker.runOnce() }
        audit.failAppends = IllegalStateException("Kette nicht schreibbar")

        val failure = assertThrows<BlfException> { processor.runProvisioning(tenant) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(audit.failAppends, failure.cause)

        assertEquals(false, orders().single().state.terminalForPair)
        assertTrue(audit.events.isEmpty())
    }

    /**
     * @spec SPEC-451 Nr. 3
     */
    @Test
    fun `eine Rolle außerhalb der Positivliste im Ziel steht nicht im Nachweis des Auftrags`() {
        managed().also { target.users.getValue("u-1").roles += "fremd" }
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state)
        assertEquals(setOf("fremd", "viewer"), roles())
        assertEquals(listOf(TargetGrant("REALM_ROLE", "viewer")), order.verification!!.assignments)
    }

    /**
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `ob eine verlangte Zuordnung zur Positivliste gehört, entscheiden die Vergleichsregeln des Ziels, auch vor dem Aufruf`() {
        target.grantsIgnoreCase = true
        val grantsViewerInCapitals = binding.copy(
            mapping = mapping.copy(entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "VIEWER"))))),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(grantsViewerInCapitals), clock, audit)
        val own = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(grantsViewerInCapitals), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }

        own.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state, "vor dem Aufruf nicht als außerhalb der Positivliste abgewiesen")
        assertEquals(listOf(TargetGrant("REALM_ROLE", "VIEWER")), order.verification!!.assignments, "im Nachweis nach den Regeln des Ziels")
    }

    /**
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `ein Ziel ohne eigene Vergleichsregel vergleicht Art, Name und qualifier genau`() {
        val plain = object : ProvisioningTarget {
            override val targetType = "plain"

            override fun readState(target: TargetRef, obj: TargetObject) = TargetState(emptyList())

            override fun apply(command: ProvisioningCommand, session: ApplySession) = ProvisioningResult(ProvisioningResult.Outcome.STOPPED)
        }
        val client = TargetGrant("CLIENT_ROLE", "viewer", "app")

        assertTrue(plain.sameGrant(client, client.copy()))
        assertFalse(plain.sameGrant(client, client.copy(name = "Viewer")))
        assertFalse(plain.sameGrant(client, client.copy(qualifier = "other")))
        assertFalse(plain.sameGrant(client, client.copy(kind = "REALM_ROLE")))
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `ein dauerhafter Fehler ohne reasonCode des Ziels steht als OPERATION_REJECTED im Ereignis`() {
        target.rejectApply = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT)
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertNull(order.lastReasonCode)
        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "OPERATION_REJECTED")), events())
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `die Zielvorgabe der Entzüge führt eine getragene Zuordnung nach dem sameGrant des Ziels`() {
        target.grantsIgnoreCase = true
        val viewer = TargetGrant("REALM_ROLE", "VIEWER")
        managedGrants(true, setOf("viewer", "editor"), emptySet(), TargetObjectState.ACTIVE, listOf(viewer, TargetGrant("REALM_ROLE", "admin")))

        worker.runOnce()

        assertEquals(listOf(viewer), target.applied.single().assignments)
    }

    private fun permanentWith(code: String): Pair<ProvisioningOrder, List<AuditEventDraft>> {
        target.rejectApply = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, code)
        assign()
        worker.runOnce()
        return orders().single() to events()
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `TARGET_DEFINITION_MISSING endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("TARGET_DEFINITION_MISSING")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "TARGET_DEFINITION_MISSING")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `ein Code außerhalb der Menge nach SPEC-139 steht nie im Ereignis, ein Antworttext wird OPERATION_REJECTED`() {
        val (order, events) = permanentWith("Zugriff verweigert fuer ada@example.org")

        assertEquals("Zugriff verweigert fuer ada@example.org", order.lastReasonCode)
        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "OPERATION_REJECTED")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `SCOPE_VIOLATION endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("SCOPE_VIOLATION")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "SCOPE_VIOLATION")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `INSUFFICIENT_RIGHTS endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("INSUFFICIENT_RIGHTS")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "INSUFFICIENT_RIGHTS")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `CREDENTIALS_INVALID endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("CREDENTIALS_INVALID")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "CREDENTIALS_INVALID")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `OPERATION_UNSUPPORTED endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("OPERATION_UNSUPPORTED")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "OPERATION_UNSUPPORTED")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `TRANSPORT_NOT_SECURED endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("TRANSPORT_NOT_SECURED")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "TRANSPORT_NOT_SECURED")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `MAPPING_VIOLATION endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("MAPPING_VIOLATION")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "MAPPING_VIOLATION")), events)
    }

    /**
     * @spec LH-FA-05 c)
     * @spec SPEC-139
     */
    @Test
    fun `BINDING_VIOLATION endet als PERMANENT_FAILURE mit seinem Code`() {
        val (order, events) = permanentWith("BINDING_VIOLATION")

        assertEquals(listOf(result(order, "PERMANENT_FAILURE", "BINDING_VIOLATION")), events)
    }
}
