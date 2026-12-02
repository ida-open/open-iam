package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Weg von der Meldung über `DesiredStateParticipant` bis zur Wirkung im Ziel, gegen Testdoubles von Speicher und Ziel
 * (LH-FA-05). Die Meldung übernimmt hier der Test als Double der Zuweisungsschranke: Er setzt die Relation
 * `role_assignment` und ruft `changed` in derselben Transaktion.
 */
class ProvisioningTest : ProvisioningFixture() {
    @Test
    fun `Zuweisung legt Konto und Recht an, verifiziert erst nach dem Lesen`() {
        assign()
        val pending = orders().single()
        assertEquals(OrderState.PENDING, pending.state)
        assertEquals(1, pending.desiredVersion)
        assertEquals("provisioning:kc:$identity:1", pending.commandId)
        assertTrue(target.users.isEmpty(), "vor dem Worker kein Aufruf des Ziels")

        assertEquals(1, worker.runOnce())

        val done = orders().single()
        assertEquals(OrderState.VERIFIED, done.state)
        assertEquals(setOf("viewer"), roles())
        assertEquals(listOf(TargetGrant("REALM_ROLE", "viewer")), done.verification!!.assignments)
        val account = checkNotNull(account())
        assertEquals(TypedValue.Text(target.user("ada@example.org")!!.id), account.properties["external_id"])
        assertEquals(TypedValue.Text("ACTIVE"), account.properties["state"])
        assertEquals(TypedValue.Bool(false), account.properties["service_account"])
        assertTrue(pair().everManaged, "everManaged wird mit dem Konto wahr")
        assertNull(pair().externalId, "das Paar führt die Kennung allein für Subjekte ohne account")
        assertEquals(1, done.attempts)
    }

    @Test
    fun `scheitert die Transaktion der Meldung, entsteht weder Paar noch Auftrag`() {
        assertThrows<IllegalStateException> {
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1))
                recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
                error("Abbruch nach der Meldung")
            }
        }
        assertTrue(orders().isEmpty())
        assertTrue(records.all(tenant, ProvisioningRecords.PAIR_TABLE).isEmpty())
    }

    @Test
    fun `Ende der Zuweisung entfernt das Recht, das Konto bleibt`() {
        assign()
        worker.runOnce()
        end()

        assertEquals(listOf(OrderState.VERIFIED, OrderState.PENDING), orders().map { it.state })
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(emptySet<String>(), roles())
        assertTrue(target.user("ada@example.org") != null)
    }

    @Test
    fun `eine Meldung ohne Änderung des Sollzustands erzeugt keinen Auftrag und keinen Aufruf`() {
        assign()
        worker.runOnce()
        val writes = target.writes

        uow.execute(TransactionScope.Tenant(tenant)) { tx -> recorder.changed(tx, tenant, listOf(identity), causes, "corr-1") }

        assertEquals(1, orders().size)
        assertEquals(0, worker.runOnce())
        assertEquals(writes, target.writes)
    }

    @Test
    fun `nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach`() {
        target.unavailable = true
        assign()

        worker.runOnce()
        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertEquals(1, waiting.readRetries)
        assertEquals(0, waiting.attempts)
        assertEquals(clock.now.plusSeconds(2), waiting.nextRunAt)

        target.unavailable = false
        assertEquals(0, worker.runOnce(), "vor Ablauf des Backoffs nicht fällig")
        clock.advance(Duration.ofSeconds(2))
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(setOf("viewer"), roles())
    }

    @Test
    fun `unbekannter Ausgang wird durch Lesen geklärt, ohne zweites Schreiben`() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf())
        records.insert(
            object : Transaction {
                override val scope = TransactionScope.Tenant(tenant)
            },
            tenant,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.record(TargetPair("kc", identity, "fake", 0, null, 1, everManaged = true)),
        )
        account("u-1")
        target.loseNextWriteResponse = true
        assign()

        worker.runOnce()
        val unknown = orders().single()
        assertEquals(OrderState.RECONCILING, unknown.state)
        assertTrue(unknown.outcomeUnknown)
        assertEquals(setOf("viewer"), roles(), "der Aufruf hat gewirkt, die Antwort ging verloren")
        val writes = target.writes

        clock.advance(ProvisioningLimits.backoff(1))
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(writes, target.writes, "kein zweites Schreiben")
    }

    @Test
    fun `ein Ziel, das annimmt und nicht wirkt, verifiziert nicht`() {
        target.acceptWithoutEffect = true
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state)
        assertNull(order.verification)
    }

    @Test
    fun `ein überholter Auftrag wird ohne Zielwirkung verworfen, ein Paar ohne Kontobedarf legt nichts an`() {
        assign()
        end()

        assertEquals(listOf(OrderState.DISCARDED, OrderState.PENDING), orders().map { it.state })
        assertEquals(OrderStateMachine.SUPERSEDED, orders().first().lastReasonCode)
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertTrue(target.users.isEmpty(), "ohne Zuordnung verlangt ENTITLED kein Konto")
        assertEquals(0, target.writes)
    }

    @Test
    fun `ein vorhandener, nicht verwalteter Benutzer wird nicht übernommen`() {
        target.users["fremd"] = FakeTarget.User("fremd", "ada@example.org", true, mutableSetOf())
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(0, target.writes)
    }

    @Test
    fun `ein jüngerer Auftrag wartet, bis der ältere mit unbekanntem Ausgang geklärt ist`() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf())
        records.insert(
            object : Transaction {
                override val scope = TransactionScope.Tenant(tenant)
            },
            tenant,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.record(TargetPair("kc", identity, "fake", 0, null, 1, everManaged = true)),
        )
        account("u-1")
        target.loseNextWriteResponse = true
        assign()
        worker.runOnce()
        assertEquals(OrderState.RECONCILING, orders().single().state)

        end()
        assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), orders().map { it.state }, "der ältere wird nicht sofort verworfen")

        clock.advance(ProvisioningLimits.backoff(1))
        worker.runOnce()

        assertEquals(OrderState.DISCARDED, orders().first().state)
        assertEquals(OrderStateMachine.SUPERSEDED, orders().first().lastReasonCode)
        assertEquals(OrderState.PENDING, orders().last().state, "der jüngere begann nicht vor der Klärung des älteren")
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(emptySet<String>(), roles())
    }

    @Test
    fun `ein Auftrag in RETRYABLE mit unbekanntem Ausgang wird nicht sofort verworfen`() {
        managed()
        target.loseNextWriteResponse = true
        assign()
        worker.runOnce()
        target.unavailable = true
        clock.advance(ProvisioningLimits.backoff(1))
        worker.runOnce()
        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertTrue(waiting.outcomeUnknown)

        end()

        assertEquals(listOf(OrderState.RETRYABLE, OrderState.PENDING), orders().map { it.state })
    }

    @Test
    fun `ohne Rest der Lease für ein Schreiben sendet der Versuch nichts`() {
        managed()
        target.onApply = { clock.advance(ProvisioningLimits.LEASE.minus(TargetTimeouts().writeBudget).plusSeconds(1)) }
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(0, target.writes)
        assertEquals(0, order.attempts)
        assertEquals(OrderState.RETRYABLE, order.state)
        assertTrue(roles().isEmpty())
    }

    @Test
    fun `eine verlangte Zuordnung außerhalb der Positivliste wird nie aufgerufen, nach den Entzügen PRIVILEGE_EXCEEDED`() {
        val outside = binding.copy(
            mapping = mapping.copy(
                entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "admin")))),
            ),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(outside), clock)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(outside), clock), { listOf(tenant) })
        managed().also { target.users.getValue("u-1").roles += setOf("editor", "fremd") }

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1))
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
        assertEquals(setOf("fremd"), roles(), "admin nie zugeordnet, editor aus der Positivliste entzogen")
    }

    @Test
    fun `ohne Konto legt eine Zuordnung außerhalb der Positivliste nichts an`() {
        val outside = binding.copy(
            mapping = mapping.copy(
                entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "admin")))),
            ),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(outside), clock)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(outside), clock), { listOf(tenant) })
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1))
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }

        worker.runOnce()

        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
        assertTrue(target.users.isEmpty())
        assertEquals(0, target.writes)
    }

    /**
     * Ein verwaltetes Konto `u-1` mit [enabled] und [roles] und ein Auftrag in `PENDING`, dessen Zielvorgabe [state] und
     * [wanted] verlangt; der Sollzustand des Wegs kennt `DISABLED` nicht, deshalb schreibt der Test den Auftrag selbst.
     */
    private fun managedOrder(enabled: Boolean, roles: Set<String>, state: TargetObjectState, wanted: List<String>) =
        managedGrants(enabled, roles, emptySet(), state, wanted.map { TargetGrant("REALM_ROLE", it) })

    /** Wie [managedOrder], mit Zuordnungen beliebiger Art: [other] trägt das Konto, [wanted] verlangt die Zielvorgabe. */
    private fun managedGrants(enabled: Boolean, roles: Set<String>, other: Set<TargetGrant>, state: TargetObjectState?, wanted: List<TargetGrant>) {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", enabled, roles.toMutableSet(), other.toMutableSet())
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", identity, "fake", 1, null, 1, everManaged = true)))
        account("u-1", if (enabled) "ACTIVE" else "DISABLED")
        val desired = TargetObject(identity, "user", TypedValue.Text("ada@example.org"), state = state, assignments = wanted)
        records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(pendingOrder(identity, desired)))
    }

    private fun pendingOrder(subject: UUID, desired: TargetObject): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId("kc", subject, 1)
        return ProvisioningOrder(
            tenant, ProvisioningOrder.orderId(commandId), commandId, "kc", "b-1", "identity", subject, emptyList(), 1, 1, desired,
            causes, OrderState.PENDING,
            attempts = 0, readRetries = 0, nextRunAt = clock.now, leaseVersion = 0, leaseUntil = null, outcomeUnknown = false,
            visibleUntil = null, externalId = null, lastErrorCode = null, lastReasonCode = null, verification = null,
            correlationId = "c", createdAt = clock.now, version = 1,
        )
    }

    @Test
    fun `neben einer verbotenen Zuordnung wird ein verlangtes Deaktivieren ohne Rollenentzug gesendet`() {
        managedOrder(enabled = true, roles = setOf("fremd"), state = TargetObjectState.DISABLED, wanted = listOf("admin"))

        worker.runOnce()

        val goal = target.applied.single()
        assertEquals(TargetObjectState.DISABLED, goal.state)
        assertEquals(emptyList<TargetGrant>(), goal.assignments)
        assertFalse(target.users.getValue("u-1").enabled, "das Konto ist deaktiviert")
        assertEquals(setOf("fremd"), roles())
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
    }

    @Test
    fun `neben einer verbotenen Zuordnung entzieht der Auftrag allein, ohne Aktivieren und ohne neue Zuordnung`() {
        managedOrder(enabled = false, roles = setOf("editor", "fremd"), state = TargetObjectState.ACTIVE, wanted = listOf("viewer", "admin"))

        worker.runOnce()

        val goal = target.applied.single()
        assertNull(goal.state, "kein Aktivieren in der Zielvorgabe")
        assertEquals(emptyList<TargetGrant>(), goal.assignments, "allein getragene Zuordnungen")
        assertFalse(target.users.getValue("u-1").enabled, "das Konto bleibt deaktiviert")
        assertEquals(setOf("fremd"), roles(), "editor entzogen, viewer nicht zugeordnet")
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    @Test
    fun `steht neben einer verbotenen Zuordnung kein Entzug aus, endet der Auftrag ohne Aufruf`() {
        managedOrder(enabled = false, roles = setOf("fremd"), state = TargetObjectState.DISABLED, wanted = listOf("admin"))

        worker.runOnce()

        assertTrue(target.applied.isEmpty(), "kein Aufruf des Ziels")
        assertEquals(0, target.writes)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    @Test
    fun `Deaktivieren und Entzug neben einer verbotenen Zuordnung, der Auftrag gilt nicht als erfolgreich`() {
        managedOrder(enabled = true, roles = setOf("editor"), state = TargetObjectState.DISABLED, wanted = listOf("admin"))

        worker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "editor entzogen, admin nie zugeordnet")
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
    }

    private val clientRole = TargetGrant("CLIENT_ROLE", "viewer", "app")
    private val group = TargetGrant("GROUP", "/team/a")
    private val allKinds = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + clientRole + group))
    private val kindsWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(allKinds), clock), { listOf(tenant) })

    @Test
    fun `eine Zuordnung in anderer Art als die der Positivliste wird nie aufgerufen, auch bei gleichem Namen`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(TargetGrant("CLIENT_ROLE", "viewer", "app")))

        worker.runOnce()

        assertTrue(target.applied.isEmpty(), "REALM_ROLE viewer in der Positivliste, CLIENT_ROLE viewer nie aufgerufen")
        assertEquals(0, target.writes)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    @Test
    fun `eine Client-Rolle eines anderen Clients als in der Positivliste wird nie aufgerufen`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(TargetGrant("CLIENT_ROLE", "viewer", "anderer")))

        kindsWorker.runOnce()

        assertTrue(target.applied.isEmpty())
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    @Test
    fun `Zuordnung und Entzug einer Client-Rolle und einer Gruppe sind erst nach dem Lesen verifiziert`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(clientRole, group))
        kindsWorker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(setOf(clientRole, group), target.users.getValue("u-1").other)
        assertEquals(listOf(clientRole, group), orders().single().verification!!.assignments)
    }

    @Test
    fun `der Entzug einer Client-Rolle und einer Gruppe, deren Recht danach im Ziel fehlt, ist verifiziert`() {
        managedGrants(true, emptySet(), setOf(clientRole, group), null, emptyList())
        kindsWorker.runOnce()
        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state)
        assertTrue(target.users.getValue("u-1").other.isEmpty())
        assertEquals(emptyList<TargetGrant>(), order.verification!!.assignments)
    }

    @Test
    fun `ein Entzug, der nicht wirkt, ist nie verifiziert, gleich in welcher Art`() {
        managedGrants(true, emptySet(), setOf(clientRole, group), null, emptyList())
        target.acceptWithoutEffect = true

        kindsWorker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertEquals(setOf(clientRole, group), target.users.getValue("u-1").other)
    }

    @Test
    fun `steht neben einer verbotenen Zuordnung ein Entzug aus, endet der Auftrag nicht mit PRIVILEGE_EXCEEDED`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, listOf(TargetGrant("REALM_ROLE", "admin")))
        target.acceptWithoutEffect = true

        kindsWorker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state, "der Entzug ist nicht verifiziert")
        assertNull(order.lastReasonCode)
    }

    @Test
    fun `neben einer verbotenen Zuordnung trägt der Auftrag den Grund des abgewiesenen Entzugs, nie PRIVILEGE_EXCEEDED`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, listOf(TargetGrant("REALM_ROLE", "admin")))
        target.failOn["revoke:CLIENT_ROLE:viewer"] = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")

        kindsWorker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals("INSUFFICIENT_RIGHTS", order.lastReasonCode)
        assertEquals(setOf(clientRole), target.users.getValue("u-1").other)
    }

    @Test
    fun `scheitert das Lesen nach dem Entzug dauerhaft, endet der Auftrag mit dessen Grund, der Entzug ist verifiziert gelesen`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, emptyList())
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "TARGET_DEFINITION_MISSING")

        kindsWorker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals("TARGET_DEFINITION_MISSING", order.lastReasonCode)
        assertTrue(target.users.getValue("u-1").other.isEmpty(), "der Entzug ging vorher raus")
    }

    @Test
    fun `scheitert das Lesen nach dem Entzug vorübergehend, bleibt der Auftrag offen`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, emptyList())
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)

        kindsWorker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
    }

    /** Deaktivieren geht mit unbekanntem Ausgang aus, der Entzug einer Gruppe folgt im selben `apply`. */
    private fun disableUnknown(takesEffect: Boolean) {
        managedGrants(true, emptySet(), setOf(group), TargetObjectState.DISABLED, emptyList())
        target.failOn["disable"] = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
        target.failedWritesTakeEffect = takesEffect
        kindsWorker.runOnce()
    }

    @Test
    fun `ging das Deaktivieren mit unbekanntem Ausgang aus, folgt der Entzug im selben Aufruf, die Wiederholung wirkt nicht doppelt`() {
        disableUnknown(takesEffect = true)

        assertTrue(target.users.getValue("u-1").other.isEmpty(), "der Entzug ging im selben Aufruf raus")
        assertEquals(OrderState.RECONCILING, orders().single().state, "unbekannter Ausgang: erst lesen")
        assertEquals(2, target.writes)

        target.failOn.clear()
        clock.advance(Duration.ofMinutes(10))
        kindsWorker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(2, target.writes, "Deaktivieren und Entzug nicht ein zweites Mal gesendet")
    }

    @Test
    fun `hat das Deaktivieren trotz unbekanntem Ausgang nicht gewirkt, holt die Wiederholung es nach, der Entzug bleibt einmalig`() {
        disableUnknown(takesEffect = false)

        assertTrue(target.users.getValue("u-1").other.isEmpty(), "der Entzug ging im selben Aufruf raus")
        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(1, target.writes)

        target.failOn.clear()
        clock.advance(Duration.ofMinutes(10))
        kindsWorker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertFalse(target.users.getValue("u-1").enabled)
        assertEquals(2, target.writes)
    }

    @Test
    fun `nach einem fehlgeschlagenen Deaktivieren schreibt der Entzug nur im Schreibbudget`() {
        managedGrants(true, emptySet(), setOf(group), TargetObjectState.DISABLED, emptyList())
        target.failOn["disable"] = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
        target.failedWritesTakeEffect = true
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(1), request = Duration.ofSeconds(2))
        val budgeted = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(allKinds.copy(timeouts = timeouts)), clock), { listOf(tenant) })
        target.afterWrite = { clock.advance(ProvisioningLimits.LEASE) }

        budgeted.runOnce()

        assertEquals(setOf(group), target.users.getValue("u-1").other, "der Entzug nach dem Fehler fragt beforeWrite, die Lease ist abgelaufen")
        assertEquals(1, target.writes, "allein das Deaktivieren")
    }

    @Test
    fun `die Zeitgrenzen eines Ziels sind die der Spezifikation, eine ohne Dauer wird abgewiesen`() {
        assertEquals(Duration.ofSeconds(5), TargetTimeouts().connect)
        assertEquals(Duration.ofSeconds(30), TargetTimeouts().request)
        assertEquals(Duration.ofSeconds(35), TargetTimeouts().writeBudget)
        assertThrows<IllegalArgumentException> { TargetTimeouts(connect = Duration.ZERO) }
        assertThrows<IllegalArgumentException> { TargetTimeouts(request = Duration.ofSeconds(-1)) }
    }

    /** Ein Versuch, bei dessen `apply` die Lease noch [rest] gilt, mit einem Schreibbudget aus 1 s und 2 s. */
    private fun writeWithRest(rest: Duration): Int {
        managed()
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(1), request = Duration.ofSeconds(2))
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(binding.copy(timeouts = timeouts)), clock), { listOf(tenant) })
        target.onApply = { clock.advance(ProvisioningLimits.LEASE.minus(rest)) }
        assign()
        worker.runOnce()
        return target.writes
    }

    @Test
    fun `das Schreibbudget ist die Summe der Zeitgrenzen des Ziels, mit Rest darüber wird geschrieben`() {
        assertEquals(1, writeWithRest(Duration.ofMillis(3500)))
        assertEquals(setOf("viewer"), roles())
    }

    @Test
    fun `mit einem Rest unter der Summe der Zeitgrenzen wird nicht geschrieben`() {
        assertEquals(0, writeWithRest(Duration.ofMillis(2500)))
        assertEquals(OrderState.RETRYABLE, orders().single().state)
    }

    @Test
    fun `die Lease wird mit jedem Schreiben verlängert, ein Versuch über mehr als eine Lease schreibt zu Ende`() {
        managed().also { target.users.getValue("u-1").roles += "editor" }
        val step = ProvisioningLimits.LEASE.minusSeconds(60)
        val leases = mutableListOf<Pair<Instant, Instant?>>()
        target.onApply = { clock.advance(step) }
        target.afterWrite = {
            leases += clock.now to orders().single().leaseUntil
            clock.advance(step)
        }
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1))
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }

        worker.runOnce()

        assertEquals(2, target.writes, "editor entzogen, viewer zugeordnet")
        assertEquals(setOf("viewer"), roles())
        assertEquals(OrderState.VERIFIED, orders().single().state)
        leases.forEach { (at, until) -> assertEquals(at.plus(ProvisioningLimits.LEASE), until) }
    }

    private fun dueOrders(count: Int) {
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        repeat(count) { i ->
            val subject = UUID.randomUUID()
            records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", subject, "fake", 1, null, 1, everManaged = true)))
            val desired = TargetObject(subject, "user", TypedValue.Text("$subject@example.org"), state = TargetObjectState.ACTIVE, assignments = emptyList())
            records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(pendingOrder(subject, desired)))
        }
    }

    @Test
    fun `ein Aufruf bearbeitet eine Gruppe von höchstens EVENT_CAUSES_CLEANUP_BATCH_SIZE, 500`() {
        dueOrders(501)
        val first = processor.runDue(tenant)
        assertEquals(500, first.processed)
        assertTrue(first.more)
        val rest = processor.runDue(tenant)
        assertEquals(1, rest.processed)
        assertFalse(rest.more)

        dueOrders(3)
        val group = OrderProcessor(uow, records, objects, relations, listOf(binding), clock, groupSize = 2).runDue(tenant)
        assertEquals(2, group.processed)
        assertTrue(group.more)
        assertThrows<IllegalArgumentException> { OrderProcessor(uow, records, objects, relations, listOf(binding), clock, groupSize = 0) }
    }

    @Test
    fun `ein Versuch, dessen Lease ein anderer Worker übernommen hat, schreibt nichts mehr`() {
        managed()
        target.onApply = {
            val claimed = orders().single()
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                val takeover = mapOf(
                    "lease_version" to TypedValue.Integer(claimed.leaseVersion + 1),
                    "version" to TypedValue.Integer(claimed.version + 1),
                )
                check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(claimed.orderId), Record(emptyMap()), Record(takeover)))
            }
        }
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(0, target.writes, "kein schreibender Aufruf nach verlorener Lease")
        assertEquals(0, order.attempts)
        assertEquals(2, order.leaseVersion, "der Stand des übernehmenden Workers bleibt")
        assertEquals(OrderState.IN_PROGRESS, order.state)
    }

    private val adminGrant = TargetGrant("REALM_ROLE", "admin")
    private val auditor = TargetGrant("REALM_ROLE", "auditor")
    private val withAuditor = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + auditor))
    private val auditorWorker = ProvisioningWorker(OrderProcessor(uow, records, listOf(withAuditor), clock), { listOf(tenant) })
    private val held = setOf("editor", "viewer")

    private fun reject(code: String) = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, code)

    private fun later() = clock.advance(Duration.ofMinutes(10))

    private fun endedWith(reason: String) {
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(reason, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
    }

    /**
     * PROV-E2E-019, Teil Deaktivieren neben (a) eine Zuordnung außerhalb der Positivliste: Das Konto mit zwei Zuordnungen ist
     * deaktiviert und beide sind entzogen, `admin` nie zugeordnet, der Auftrag endet mit `PRIVILEGE_EXCEEDED`, nie `VERIFIED`.
     * Nicht ausführbar an dieser Stelle: `SECURITY_HOLD` (der Sollzustand des Wegs kennt `DISABLED` nicht, der Test schreibt
     * den Auftrag selbst), (c) ein abgelehnter Attributwert, die freigeschalteten und einschränkenden Felder und das unbestimmte
     * berechnete Attribut (das Ziel führt keine Attribute: `notApplicable`).
     */
    @Test
    fun `PROV-E2E-019 Deaktivieren und Entzüge neben einer Zuordnung außerhalb der Positivliste wirken, der Auftrag ist nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(adminGrant))

        worker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "beide Zuordnungen entzogen, admin nie zugeordnet")
        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
    }

    /** PROV-E2E-019, Teil Entzug einer Zuordnung neben (a): die andere bleibt, das Konto bleibt aktiv. */
    @Test
    fun `PROV-E2E-019 der Entzug einer Zuordnung neben einer Zuordnung außerhalb der Positivliste wirkt, die andere bleibt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), adminGrant))

        worker.runOnce()

        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(setOf("viewer"), roles(), "editor entzogen, admin nie zugeordnet")
        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
    }

    /** PROV-E2E-019, Teil Deaktivieren neben (b) eine nicht vorhandene Definition: `reasonCode` des anderen Teils. */
    @Test
    fun `PROV-E2E-019 Deaktivieren und Entzüge neben einer nicht vorhandenen Definition wirken, der Auftrag ist nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "beide Zuordnungen entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING")
    }

    /** PROV-E2E-019, Teil Entzug einer Zuordnung neben (b) eine nicht vorhandene Definition. */
    @Test
    fun `PROV-E2E-019 der Entzug einer Zuordnung neben einer nicht vorhandenen Definition wirkt, die andere bleibt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertEquals(setOf("viewer"), roles(), "editor entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING")
    }

    /** PROV-E2E-019, Teil (d): Die neue Zuordnung läuft bis zur Erschöpfung der Versuche in ein Timeout; die Entzüge stehen. */
    @Test
    fun `PROV-E2E-019 läuft die Zuordnung neben dem Entzug bis zur Erschöpfung in ein Timeout, bleibt der Entzug wirksam, nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)

        var rounds = 0
        while (orders().single().state != OrderState.QUARANTINED) {
            check(++rounds <= 2 * ProvisioningLimits.MAX_ATTEMPTS) { "der Auftrag endet nicht: ${orders().single()}" }
            later()
            auditorWorker.runOnce()
            assertNotEquals(OrderState.VERIFIED, orders().single().state)
        }

        val order = orders().single()
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, order.lastReasonCode)
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS, order.attempts)
        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty())
        assertEquals(3, target.writes, "Deaktivieren und beide Entzüge einmal, die Wiederholungen senden allein die Zuordnung")
    }

    /**
     * PROV-E2E-019, Teil zwei Entzüge, von denen das Ziel den ersten abweist, neben einer neuen Zuordnung und dem Aktivieren:
     * der zweite wirkt, die neue Zuordnung und das Aktivieren unterbleiben, der Auftrag trägt den Grund der Abweisung.
     */
    @Test
    fun `PROV-E2E-019 weist das Ziel den ersten von zwei Entzügen ab, wirkt der zweite, ohne neue Zuordnung und ohne Aktivieren`() {
        managedGrants(false, held, emptySet(), TargetObjectState.ACTIVE, listOf(auditor))
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled, "nicht aktiviert")
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor abgewiesen, auditor nicht zugeordnet")
        endedWith("INSUFFICIENT_RIGHTS")
    }

    /** Konto `u-1` mit zwei Zuordnungen, ein Auftrag `DISABLED` ohne beide und mit `admin` (PROV-E2E-022). */
    private fun pendingRevocations() = managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(adminGrant))

    private fun assertNeverPrivilegeExceeded() {
        val order = orders().single()
        assertNotEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode, "ein Entzug steht aus")
        assertNotEquals(OrderState.QUARANTINED, order.state)
        assertNotEquals(OrderState.VERIFIED, order.state)
    }

    private fun assertRevoked() {
        assertFalse(target.users.getValue("u-1").enabled, "das Deaktivieren wirkt im Ziel")
        assertTrue(roles().isEmpty(), "beide Entzüge wirken im Ziel, admin nie zugeordnet")
    }

    /** PROV-E2E-022, erster Fall: Das Deaktivieren geht mit Zeitüberschreitung aus, mit Wirkung, Antwort verloren. */
    @Test
    fun `PROV-E2E-022 ging das Deaktivieren mit Wirkung in eine Zeitüberschreitung, folgen die Entzüge, die Wiederholung liest und sendet nichts doppelt`() {
        pendingRevocations()
        target.failOn["disable"] = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
        target.failedWritesTakeEffect = true

        worker.runOnce()

        assertNeverPrivilegeExceeded()
        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertRevoked()
        assertEquals(3, target.writes, "Deaktivieren und beide Entzüge im selben Versuch")

        target.failOn.clear()
        later()
        worker.runOnce()

        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
        assertRevoked()
        assertEquals(3, target.writes, "die Wiederholung sendet nichts doppelt")
        assertEquals(1, target.applied.size, "der zweite Versuch liest zuerst und ruft das Ziel nicht mehr auf")
    }

    /** PROV-E2E-022, zweiter Fall: Ein Entzug geht vorübergehend aus und wird danach angenommen. */
    @Test
    fun `PROV-E2E-022 geht ein Entzug vorübergehend aus, folgen die übrigen, die Wiederholung sendet allein ihn`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)

        worker.runOnce()

        assertNeverPrivilegeExceeded()
        assertFalse(target.users.getValue("u-1").enabled)
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor ohne Wirkung")
        assertEquals(2, target.writes, "Deaktivieren und der andere Entzug")

        target.failOn.clear()
        later()
        worker.runOnce()

        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
        assertRevoked()
        assertEquals(3, target.writes, "die Wiederholung sendet allein den fehlenden Entzug")
    }

    /**
     * PROV-E2E-022, dritter Fall, in beiden Reihenfolgen: Ein Entzug wird dauerhaft abgewiesen, ein anderer geht vorübergehend
     * aus; der Auftrag endet erst mit dem Grund der Abweisung, wenn der andere Entzug gewirkt hat.
     */
    private fun rejectedAndTransient(rejected: String, transient: String) {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:$rejected"] = reject("INSUFFICIENT_RIGHTS")
        target.failOn["revoke:REALM_ROLE:$transient"] = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)

        worker.runOnce()

        assertNeverPrivilegeExceeded()
        assertEquals(OrderState.RETRYABLE, orders().single().state, "der vorübergehende Fehler hält den Auftrag offen")
        assertEquals(held, roles(), "beide Entzüge ohne Wirkung")

        target.failOn.remove("revoke:REALM_ROLE:$transient")
        later()
        worker.runOnce()

        endedWith("INSUFFICIENT_RIGHTS")
        assertEquals(setOf(rejected), roles(), "der andere Entzug wirkt, der abgewiesene bleibt")
    }

    @Test
    fun `PROV-E2E-022 ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem anderen Entzug, erste Reihenfolge`() {
        rejectedAndTransient(rejected = "editor", transient = "viewer")
    }

    @Test
    fun `PROV-E2E-022 ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem anderen Entzug, zweite Reihenfolge`() {
        rejectedAndTransient(rejected = "viewer", transient = "editor")
    }
}
