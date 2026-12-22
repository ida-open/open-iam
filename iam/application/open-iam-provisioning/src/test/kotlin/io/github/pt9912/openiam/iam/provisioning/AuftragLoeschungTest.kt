package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

/**
 * Das Anwenden einer Löschung bereinigt die Aufträge des Quellobjekts in jedem Zustand (SPEC-125 e)); ein laufender
 * Worker schreibt danach nichts mehr. Die reguläre Löschung einer Identität weist der Kern ab, siehe
 * `ProvisioningModuleStartTest` der Referenzanwendung.
 */
class AuftragLoeschungTest : ProvisioningFixture() {
    private val participant =
        ProvisioningMutationParticipant(records, relations, CatalogView { null }, recorder, clock, audit)
    private val deletion = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
    private val ada = ActorRecord("idp", "ada")
    private val bob = ActorRecord("idp", "bob")
    private val placed = CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(ada))
    private val grant = TargetGrant("REALM_ROLE", PERSON)
    private val proof = Verification(clock.now, PERSON, listOf(grant), TargetObjectState.ACTIVE, PERSON)

    private fun delete(typeId: String = "identity", causes: CauseSet = deletion): List<AuditEventDraft> =
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            participant.replayDeletion(tx, tenant, typeId, identity, causes, "loeschung").auditEvents
        }

    /** Ein Auftrag je Zustand mit Personendaten in jedem Feld, das eine externe Kennung oder einen Wert trägt. */
    private fun order(state: OrderState, desiredVersion: Long, typeId: String = "identity"): ProvisioningOrder {
        val desired = TargetObject(identity, "user", TypedValue.Text(PERSON), PERSON, TargetObjectState.ACTIVE, listOf(grant))
        val commandId = ProvisioningOrder.commandId("kc", identity, desiredVersion)
        val order = pendingOrder(identity, desired).copy(
            orderId = ProvisioningOrder.orderId(commandId), commandId = commandId, desiredVersion = desiredVersion,
            causes = placed, correlationId = "anlass", subjectTypeId = typeId, state = state, attempts = 2, leaseVersion = 4, version = 7, externalId = PERSON,
            leaseUntil = clock.now.plus(Duration.ofMinutes(5)).takeIf { state == OrderState.IN_PROGRESS },
            lastErrorCode = "FEHLER", lastReasonCode = "GRUND", verification = proof,
        )
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
        }
        return order
    }

    private fun creation(targetId: String) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        records.insert(tx, tenant, ProvisioningRecords.CREATION_TABLE, Record(mapOf(
            "target_id" to TypedValue.Text(targetId), "object_id" to TypedValue.Text(identity.toString()),
            "marker" to TypedValue.Text("kennzeichen"), "delivered_id" to TypedValue.Text(PERSON), "created_at" to null)))
    }

    private fun creations() = records.all(tenant, ProvisioningRecords.CREATION_TABLE)

    private fun pairs() = records.all(tenant, ProvisioningRecords.PAIR_TABLE)

    private fun assertErased() {
        val all = records.all(tenant, ProvisioningRecords.ORDER_TABLE)
        assertTrue(all.isNotEmpty())
        assertFalse(all.any { PERSON in it.fields.values.toString() }, "Personendaten im Auftrag")
        assertTrue(orders().all { it.desired == null })
    }

    /** @spec SPEC-125 e) jeder nicht abgeschlossene Auftrag wird verworfen und bereinigt */
    @Test
    fun `L-1 und L-2 jeder offene Auftrag endet verworfen und ohne Angaben zum Ziel`() {
        val open = listOf(OrderState.PENDING, OrderState.RETRYABLE, OrderState.RECONCILING, OrderState.QUARANTINED,
            OrderState.IN_PROGRESS)
        val before = open.mapIndexed { index, state -> order(state, index + 1L) }

        val events = delete()

        assertErased()
        assertEquals(before.map {
            it.copy(state = OrderState.DISCARDED, desired = null, externalId = null, leaseUntil = null,
                lastReasonCode = "SOURCE_OBJECT_DELETED", leaseVersion = 5, version = 8,
                causes = CauseSet.of(setOf(CauseOrigin.ACTIVATION, CauseOrigin.DELETION), setOf(ada), unknown = true),
                verification = Verification(clock.now, null, emptyList(), TargetObjectState.ACTIVE))
        }, orders())
        assertEquals(before.map { it.orderId.toString() }, events.map { it.objectRef.id })
        assertTrue(events.all { it.action == "PROVISIONING_DECISION" && it.outcome == "DISCARDED" &&
            it.reasonCode == "SOURCE_OBJECT_DELETED" && it.correlationId == "loeschung" })
    }

    /** @spec SPEC-125 e) (2) Urheber des Auftrags und der Löschung vereinigt, `correlationId` allein im Ereignis */
    @Test
    fun `M-1 der verworfene Auftrag nennt seine Handelnde und den der Löschung, das Ereignis deren Korrelation`() {
        order(OrderState.PENDING, 1)

        val event = delete(causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(bob))).single()

        val discarded = orders().single()
        assertEquals(CauseSet.of(setOf(CauseOrigin.ACTIVATION, CauseOrigin.COMMAND), setOf(ada, bob)), discarded.causes)
        assertEquals("anlass", discarded.correlationId)
        assertEquals("loeschung", event.correlationId)
    }

    /** @spec SPEC-125 e) (1), (2) und (4) ein abgeschlossener Auftrag behält Zustand und Urheber, ohne Ereignis */
    @Test
    fun `L-3 und L-4 abgeschlossene Aufträge verlieren die Angaben einmal und behalten ihren Nachweis`() {
        val before = listOf(order(OrderState.VERIFIED, 1), order(OrderState.DISCARDED, 2))

        assertEquals(emptyList<AuditEventDraft>(), delete())

        assertErased()
        val erased = before.map {
            it.copy(desired = null, externalId = null, leaseVersion = 5, version = 8,
                verification = Verification(clock.now, null, emptyList(), TargetObjectState.ACTIVE))
        }
        assertEquals(erased, orders())
        assertEquals(emptyList<AuditEventDraft>(), delete())
        assertEquals(erased, orders(), "die zweite Anwendung ändert nichts")
    }

    /** @spec SPEC-451 Nr. 4 und SPEC-365 Nr. 3 Paar und Nachweis entfallen mit jedem Quellobjekt */
    @Test
    fun `L-5 bei einem anderen Typ entfallen Paar und Nachweis, gleiche Kennungen anderer Typen bleiben`() {
        order(OrderState.PENDING, 1, "device")
        val kept = order(OrderState.PENDING, 2)
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val pair = ProvisioningRecords.record(TargetPair("kc", identity, "fake", 1, PERSON, 1))
            records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE,
                Record(pair.fields + ("subject_type_id" to TypedValue.Text("device"))))
            records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE,
                Record(pair.fields + ("target_id" to TypedValue.Text("anderes"))))
        }
        creation("kc")
        creation("anderes")

        assertEquals(1, delete("device").size)

        assertEquals(OrderState.DISCARDED, orders().first().state)
        assertEquals(kept, orders().last())
        assertEquals(listOf(TypedValue.Text("anderes")), pairs().map { it.fields["target_id"] })
        assertEquals(listOf(TypedValue.Text("anderes")), creations().map { it.fields["target_id"] })
    }

    /** @spec SPEC-125 e) (4) PROV-E2E-011 der angehaltene Worker setzt nach dem Löschen fort */
    @Test
    fun `L-6 der nach der Anlage angehaltene Worker schreibt nach dem Löschen nichts mehr`() {
        target.delayedAnswer = { deliver ->
            assertEquals(OrderState.IN_PROGRESS, orders().single().state)
            assertNotNull(creations().single())
            delete()
            deliver()
        }
        assign()
        val before = orders().single()

        worker.runOnce()

        assertEquals(listOf("read", "create"), target.calls, "der zweite schreibende Aufruf unterbleibt")
        val order = orders().single()
        assertEquals(OrderState.DISCARDED, order.state)
        assertEquals("SOURCE_OBJECT_DELETED", order.lastReasonCode)
        assertNull(order.desired)
        assertNull(order.externalId)
        assertNull(order.verification)
        assertEquals(before.orderId, order.orderId)
        assertEquals(emptyList<Record>(), pairs())
        assertEquals(emptyList<Record>(), creations())
        assertNull(account())
        val own = target.users.values.single()
        assertFalse(listOf(own.id, own.username).any { it in records.all(tenant, ProvisioningRecords.ORDER_TABLE).toString() })
    }

    private companion object {
        const val PERSON = "ada.lovelace@example.org"
    }
}
