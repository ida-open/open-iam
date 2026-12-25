package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.util.UUID

/**
 * Sollzustand eines Kontos aus Zustand und Grund der Identität, Abgleichsmerkmal ohne Wert, Felder des Auftrags und
 * der Ausgang „unbekannt“ bei verzögerter Sichtbarkeit.
 */
class SollzustandTest : ProvisioningFixture() {
    private val viewer = TargetGrant("REALM_ROLE", "viewer")

    /** Ein verwaltetes Konto mit der Rolle `viewer`, die Identität hat die Zuweisung. */
    private fun managedWithRole() {
        managed().also { target.users.getValue("u-1").roles += "viewer" }
        assign()
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
    }

    /**
     * @spec SPEC-225 Nr. 2
     */
    @Test
    fun `eine Identität in DISABLED mit LEFT deaktiviert das Konto und entzieht die Zuordnungen`() {
        managedWithRole()
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.LEFT)

        reportChange("corr-2")
        worker.runOnce()

        val order = orders().last()
        assertEquals(TargetObjectState.DISABLED, order.desired!!.state)
        assertEquals(emptyList<TargetGrant>(), order.desired!!.assignments)
        assertEquals(OrderState.VERIFIED, order.state)
        assertFalse(target.users.getValue("u-1").enabled, "das Konto ist deaktiviert")
        assertEquals(emptySet<String>(), roles(), "bei LEFT sind die Zuordnungen im Ziel entzogen")
        assertEquals(TargetObjectState.DISABLED, order.verification!!.state)
        assertEquals("DISABLED", (account()!!.properties["state"] as TypedValue.Text).value)
    }

    /**
     * @spec SPEC-225 Nr. 2
     */
    @Test
    fun `bei SECURITY_HOLD ist das Konto deaktiviert, die Zuordnungen bleiben`() = keepsAssignments(DirectoryReason.SECURITY_HOLD)

    /**
     * @spec SPEC-225 Nr. 2
     */
    @Test
    fun `bei TEMPORARY_ABSENCE ist das Konto deaktiviert, die Zuordnungen bleiben`() = keepsAssignments(DirectoryReason.TEMPORARY_ABSENCE)

    private fun keepsAssignments(reason: DirectoryReason) {
        managedWithRole()
        directory.set(identity, DirectoryState.DISABLED, reason)

        reportChange("corr-2")
        worker.runOnce()

        val order = orders().last()
        assertEquals(TargetObjectState.DISABLED, order.desired!!.state)
        assertEquals(listOf(viewer), order.desired!!.assignments)
        assertEquals(OrderState.VERIFIED, order.state)
        assertFalse(target.users.getValue("u-1").enabled)
        assertEquals(setOf("viewer"), roles(), "im System erhalten, im Ziel solange DISABLED unverändert")
    }

    /**
     * @spec SPEC-225 Nr. 2
     */
    @Test
    fun `eine gelöschte Identität ergibt DISABLED ohne Zuordnung und nie einen Löschauftrag`() {
        managedWithRole()
        directory.set(identity, DirectoryState.DELETED, DirectoryReason.LEFT)

        reportChange("corr-2")
        worker.runOnce()

        val order = orders().last()
        assertEquals(TargetObjectState.DISABLED, order.desired!!.state)
        assertEquals(emptyList<TargetGrant>(), order.desired!!.assignments)
        assertTrue(target.users.containsKey("u-1"), "das Konto bleibt im Ziel")
    }

    /**
     * @spec SPEC-225 Nr. 2
     */
    @Test
    fun `die Rückkehr nach ACTIVE aktiviert dasselbe Konto mit denselben Zuordnungen`() {
        managedWithRole()
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        reportChange("corr-2")
        worker.runOnce()
        directory.set(identity, DirectoryState.ACTIVE)

        reportChange("corr-3")
        worker.runOnce()

        assertEquals(listOf(OrderState.VERIFIED, OrderState.VERIFIED, OrderState.VERIFIED), orders().map { it.state })
        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(1, target.users.size, "kein zweites Konto")
    }

    /**
     * @spec SPEC-225 Nr. 2 und Nr. 3
     */
    @Test
    fun `für eine Identität in PLANNED entsteht kein Auftrag und kein Paar`() {
        directory.set(identity, DirectoryState.PLANNED)

        assign()
        worker.runOnce()

        assertTrue(orders().isEmpty())
        assertTrue(records.all(tenant, ProvisioningRecords.PAIR_TABLE).isEmpty())
        assertTrue(target.users.isEmpty())
    }

    /**
     * @spec SPEC-225 Nr. 3
     */
    @Test
    fun `eine Identität, die nicht ACTIVE ist, bekommt ohne verwaltetes Konto keinen anlegenden Auftrag`() {
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)

        assign()
        worker.runOnce()

        assertTrue(orders().isEmpty(), "SECURITY_HOLD behält E, aber legt kein Konto an")
        assertTrue(target.users.isEmpty())
        assertEquals(0, target.writes)
    }

    /**
     * @spec SPEC-225 Nr. 3
     */
    @Test
    fun `ein Auftrag mit Sollzustand DISABLED legt nichts an und endet ohne Konto VERIFIED`() {
        managed()
        target.users.clear()
        assign()
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        reportChange("corr-2")

        worker.runOnce()
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(TargetObjectState.DISABLED, orders().last().desired!!.state)
        assertTrue(target.users.isEmpty(), "nichts angelegt")
        assertEquals(0, target.writes)
        assertNull(orders().last().verification!!.externalId)
    }

    @Test
    fun `eine Identität ohne Datensatz des Lebenszyklus bricht die Meldung ab, es entsteht nichts`() {
        directory.absent(identity)

        assertThrows<IllegalStateException> { assign() }

        assertTrue(orders().isEmpty())
        assertTrue(records.all(tenant, ProvisioningRecords.PAIR_TABLE).isEmpty())
    }

    @Test
    fun `ein bestimmter skalarer Abgleichswert erreicht unveraendert die Zielvorgabe`() {
        val match = TypedValue.Text("neuer-abgleich")
        objects.put(ObjectInstance(tenant, identity, "identity", "", 1, mapOf("email" to match)))
        assign()
        assertEquals(match, orders().single().desired!!.matchValue)
    }

    /**
     * @spec SPEC-340 Nr. 7 d)
     */
    @Test
    fun `ein unbestimmter Abgleichswert bleibt in der Zielvorgabe leer`() {
        objects.put(ObjectInstance(tenant, identity, "identity", "", 1, mapOf("email" to UndeterminedValue)))
        assign()
        assertNull(orders().single().desired!!.matchValue)
    }

    @Test
    fun `ein inkompatibler vorhandener Abgleichswert weist die feste Bindung ohne Auftrag ab`() {
        val value = ObjectValue.TextList(listOf("fremder-wert"))
        objects.put(ObjectInstance(tenant, identity, "identity", "", 1, mapOf("email" to value)))
        val failure = assertThrows<BlfException> { assign() }
        assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, failure.code)
        assertEquals("correlation.sourceAttributeId", failure.message)
        assertTrue(orders().isEmpty())
        assertTrue(records.all(tenant, ProvisioningRecords.PAIR_TABLE).isEmpty())
    }

    /**
     * @spec SPEC-340 Nr. 7 d)
     */
    @Test
    fun `ohne Wert des Abgleichsmerkmals entsteht der Auftrag und endet ohne Aufruf mit MAPPING_VIOLATION`() {
        objects.put(ObjectInstance(tenant, identity, "identity", "", 1, emptyMap()))

        assign()
        val order = orders().single()
        assertNull(order.desired!!.matchValue)
        worker.runOnce()

        val done = orders().single()
        assertEquals(OrderState.QUARANTINED, done.state)
        assertEquals(OrderStateMachine.MAPPING_VIOLATION, done.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, done.lastErrorCode)
        assertTrue(target.users.isEmpty())
        assertEquals(0, target.writes)
    }

    /**
     * @spec SPEC-340 Nr. 7 d)
     */
    @Test
    fun `ohne Abgleichswert führt ein Auftrag mit ACTIVE allein die Entzüge aus und endet MAPPING_VIOLATION`() {
        objects.put(ObjectInstance(tenant, identity, "identity", "", 1, emptyMap()))
        managed().also { target.users.getValue("u-1").roles += "editor" }

        assign()
        worker.runOnce()

        val done = orders().single()
        assertEquals(OrderStateMachine.MAPPING_VIOLATION, done.lastReasonCode)
        assertEquals(OrderState.QUARANTINED, done.state)
        assertEquals(emptySet<String>(), roles(), "editor entzogen, viewer nicht zugeordnet")
        assertTrue(target.applied.single().assignments.orEmpty().isEmpty(), "die Zielvorgabe nennt keine neue Zuordnung")
    }

    /**
     * @spec SPEC-340 Nr. 7 d)
     */
    @Test
    fun `ohne Abgleichswert läuft ein Auftrag mit DISABLED ohne das Feld`() {
        managedWithRole()
        objects.put(ObjectInstance(tenant, identity, "identity", "", 2, emptyMap()))
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.LEFT)

        reportChange("corr-2")
        worker.runOnce()

        val order = orders().last()
        assertNull(order.desired!!.matchValue)
        assertEquals(OrderState.VERIFIED, order.state)
        assertFalse(target.users.getValue("u-1").enabled)
    }

    /**
     * @spec SPEC-451 Nr. 4 und Nr. 6
     */
    @Test
    fun `der Auftrag trägt causes, bindingId, subjectTypeId, subjectPersonIds und die correlationId der Meldung`() {
        val person = "person-1"
        directory.persons[identity] = listOf(person)

        assign()

        val order = orders().single()
        assertEquals(causes, order.causes)
        assertEquals("b-1", order.bindingId)
        assertEquals("identity", order.subjectTypeId)
        assertEquals(listOf(person), order.subjectPersonIds)
        assertEquals("corr-1", order.correlationId)
        worker.runOnce()
        assertEquals("corr-1", target.applied.single().let { orders().single().correlationId }, "die Kennung bleibt über die Versuche")
    }

    @Test
    fun `die Person im Auftrag ist ohne Angabe des Verzeichnisses die Identität selbst, nie leer`() {
        assign()

        assertEquals(listOf(identity.toString()), orders().single().subjectPersonIds)
    }

    /**
     * @spec SPEC-451 Nr. 6
     */
    @Test
    fun `jede Meldung gibt dem Auftrag die correlationId ihrer Änderung`() {
        assign()
        reportChange("corr-2")
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.LEFT)
        reportChange("corr-3")

        assertEquals(listOf("corr-1", "corr-3"), orders().map { it.correlationId })
    }

    /** @spec SPEC-225 Nr. 2 · ohne registrierte Relation ist `E` leer, und die Regel `ENTITLED` verlangt kein Konto. */
    @Test
    fun `ohne registrierte Zuordnung entsteht kein Auftrag aus Rollen`() {
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val relation = RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)
            relations.insert(tx, tenant, relation, fixtureOperationCauses)
            DesiredStateRecorder(objects, relations, records, directory, listOf(binding), clock, audit, assignsRoles = false)
                .changed(tx, tenant, listOf(identity), causes, "corr-1")
        }

        assertEquals(emptyList<ProvisioningOrder>(), orders())
    }

    private val window = Duration.ofSeconds(300)
    private val delayed = binding.copy(visibilityWindow = window)
    private val delayedRecorder = DesiredStateRecorder(objects, relations, records, directory, listOf(delayed), clock, audit)
    private val delayedWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(delayed), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))

    private fun delayedAssign() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val relation = RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)
        relations.insert(tx, tenant, relation, fixtureOperationCauses)
        assignment = relation
        delayedRecorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
    }

    private fun delayedEnd() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val relation = checkNotNull(assignment)
        check(relations.delete(tx, tenant, relation.relationTypeId, relation.relationId, relation.version, fixtureOperationCauses))
        delayedRecorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
    }

    /**
     * @spec SPEC-451 Nr. 3
     * @spec SPEC-225 Nr. 3 b)
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `bei verzögerter Sichtbarkeit gilt der entziehende Auftrag ohne gesendeten Aufruf nicht als verifiziert`() {
        managed()
        target.visibilityDelay = Duration.ofSeconds(60)
        delayedAssign()
        delayedWorker.runOnce()
        val granting = orders().single()
        assertEquals(OrderState.RECONCILING, granting.state, "die Zuordnung ist noch nicht sichtbar")
        assertTrue(granting.outcomeUnknown, "der gesendete Aufruf ist nicht geklärt")
        assertEquals(1, granting.attempts)

        delayedEnd()
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        delayedWorker.runOnce()
        assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), orders().map { it.state }, "der ältere ist nicht geklärt, der jüngere wartet")
        assertEquals(1, orders().first().attempts, "das Lesen im Fenster ist kein Versuch")

        clock.advance(Duration.ofSeconds(60))
        delayedWorker.runOnce()
        assertEquals(OrderState.DISCARDED, orders().first().state, "geklärt: die Zuordnung ist sichtbar")
        target.visibilityDelay = Duration.ZERO
        delayedWorker.runOnce()

        assertEquals(listOf(OrderState.DISCARDED, OrderState.VERIFIED), orders().map { it.state })
        assertEquals(OrderStateMachine.SUPERSEDED, orders().first().lastReasonCode)
        assertEquals(emptySet<String>(), roles(), "der jüngere sah die Zuordnung und entzog sie")
        assertEquals(2, target.writes, "Zuordnung des älteren, Entzug des jüngeren")
    }

    /**
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `im Sichtbarkeitsfenster liest ein Auftrag ohne erneutes apply, danach ruft er mit neuem Versuch`() {
        managed()
        target.visibilityDelay = Duration.ofSeconds(600)
        delayedAssign()
        delayedWorker.runOnce()

        repeat(3) {
            clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
            delayedWorker.runOnce()
        }
        assertEquals(1, orders().single().attempts, "kein erneutes apply im Fenster")
        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertEquals(1, target.applied.size)

        clock.advance(window)
        delayedWorker.runOnce()

        assertEquals(2, orders().single().attempts, "nach dem Fenster folgt apply und zählt als Versuch")
        assertEquals(2, target.applied.size)
    }

    /**
     * @spec SPEC-451 Nr. 3
     */
    @Test
    fun `ohne Sichtbarkeitsfenster ruft die Wiederholung bei abweichendem Istzustand sofort erneut`() {
        managed()
        target.acceptWithoutEffect = true
        assign()
        worker.runOnce()
        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertFalse(orders().single().outcomeUnknown, "ohne Fenster klärt die Abweichung den Ausgang")

        target.acceptWithoutEffect = false
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(2, orders().single().attempts)
    }
}
