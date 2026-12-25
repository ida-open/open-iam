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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Weg von der Meldung über `DesiredStateParticipant` bis zur Wirkung im Ziel, gegen Testdoubles von Speicher und Ziel.
 * Die Meldung übernimmt hier der Test als Double der Zuweisungsschranke: Er setzt die Relation
 * `role_assignment` und ruft `changed` in derselben Transaktion.
 */
class ProvisioningTest : ProvisioningFixture() {
    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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
        assertEquals(done.verification!!.externalId, pair().externalId, "das Paar führt die Kennung des Zielobjekts")
        assertEquals(1, done.attempts)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `scheitert die Transaktion der Meldung, entsteht weder Paar noch Auftrag`() {
        assertThrows<IllegalStateException> {
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
                recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
                error("Abbruch nach der Meldung")
            }
        }
        assertTrue(orders().isEmpty())
        assertTrue(records.all(tenant, ProvisioningRecords.PAIR_TABLE).isEmpty())
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `die Zufallsquelle des Prozessors bestimmt die Frist des Auftrags im Jitter-Band`() {
        target.unavailable = true
        val lowest = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, random = FixedRandom(0.0), standCauses = objects.standCauses))
        val started = clock.now
        assign()

        lowest.runOnce()

        assertEquals(started.plusMillis(1_600), orders().single().nextRunAt, "2 s − 20 %")
        clock.advance(Duration.ofMillis(1_599))
        assertEquals(0, lowest.runOnce(), "eine Millisekunde vor der Frist nicht fällig")
        clock.advance(Duration.ofMillis(1))
        target.unavailable = false
        lowest.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `retryAfter des Ziels bestimmt die Frist des Auftrags beim Lesen`() {
        target.unavailable = true
        target.unavailableRetryAfter = Duration.ofSeconds(30)
        assign()

        worker.runOnce()

        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertEquals(clock.now.plusSeconds(30), waiting.nextRunAt, "r 30 s über dem Backoff 2 s")
        clock.advance(Duration.ofSeconds(29))
        assertEquals(0, worker.runOnce(), "vor Ablauf von retryAfter nicht fällig")
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `retryAfter über der Höchstwartezeit wartet genau sie`() {
        target.unavailable = true
        target.unavailableRetryAfter = Duration.ofSeconds(3_600)
        assign()

        worker.runOnce()

        assertEquals(clock.now.plusSeconds(300), orders().single().nextRunAt)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `retryAfter einer Antwort auf den schreibenden Aufruf bestimmt die Frist`() {
        target.failOn["assign:REALM_ROLE:viewer"] = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, retryAfter = Duration.ofSeconds(45))
        assign()

        worker.runOnce()

        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertEquals(1, waiting.attempts)
        assertEquals(clock.now.plusSeconds(45), waiting.nextRunAt, "r 45 s über dem Backoff 2 s")
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `retryAfter einer Antwort vor dem ersten schreibenden Aufruf bestimmt die Frist`() {
        target.rejectApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, retryAfter = Duration.ofSeconds(90))
        assign()

        worker.runOnce()

        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertEquals(0, waiting.attempts, "kein Aufruf gesendet")
        assertEquals(clock.now.plusSeconds(90), waiting.nextRunAt, "r 90 s über dem Backoff 2 s")
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `retryAfter des Lesefehlers nach ACCEPTED bestimmt die Frist`() {
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, retryAfter = Duration.ofSeconds(45))
        assign()

        worker.runOnce()

        val waiting = orders().single()
        assertEquals(OrderState.RECONCILING, waiting.state)
        assertEquals(clock.now.plusSeconds(45), waiting.nextRunAt)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `unbekannter Ausgang wird durch Lesen geklärt, ohne zweites Schreiben`() {
        managed()
        target.loseNextWriteResponse = true
        assign()

        worker.runOnce()
        val unknown = orders().single()
        assertEquals(OrderState.RECONCILING, unknown.state)
        assertTrue(unknown.outcomeUnknown)
        assertEquals(setOf("viewer"), roles(), "der Aufruf hat gewirkt, die Antwort ging verloren")
        val writes = target.writes

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(writes, target.writes, "kein zweites Schreiben")
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `ein Ziel, das annimmt und nicht wirkt, verifiziert nicht`() {
        target.acceptWithoutEffect = true
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state)
        assertNull(order.verification)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `ein jüngerer Auftrag wartet, bis der ältere mit unbekanntem Ausgang geklärt ist`() {
        managed()
        target.loseNextWriteResponse = true
        assign()
        worker.runOnce()
        assertEquals(OrderState.RECONCILING, orders().single().state)

        end()
        assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), orders().map { it.state }, "der ältere wird nicht sofort verworfen")

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()

        assertEquals(OrderState.DISCARDED, orders().first().state)
        assertEquals(OrderStateMachine.SUPERSEDED, orders().first().lastReasonCode)
        assertEquals(OrderState.PENDING, orders().last().state, "der jüngere begann nicht vor der Klärung des älteren")
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(emptySet<String>(), roles())
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `ein Auftrag in RETRYABLE mit unbekanntem Ausgang wird nicht sofort verworfen`() {
        managed()
        target.loseNextWriteResponse = true
        assign()
        worker.runOnce()
        target.unavailable = true
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()
        val waiting = orders().single()
        assertEquals(OrderState.RETRYABLE, waiting.state)
        assertTrue(waiting.outcomeUnknown)

        end()

        assertEquals(listOf(OrderState.RETRYABLE, OrderState.PENDING), orders().map { it.state })
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `eine verlangte Zuordnung außerhalb der Positivliste wird nie aufgerufen, nach den Entzügen PRIVILEGE_EXCEEDED`() {
        val outside = binding.copy(
            mapping = mapping.copy(
                entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "admin")))),
            ),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(outside), clock, audit)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(outside), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        managed().also { target.users.getValue("u-1").roles += setOf("editor", "fremd") }

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
        assertEquals(setOf("fremd"), roles(), "admin nie zugeordnet, editor aus der Positivliste entzogen")
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `ohne Konto legt eine Zuordnung außerhalb der Positivliste nichts an`() {
        val outside = binding.copy(
            mapping = mapping.copy(
                entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "admin")))),
            ),
        )
        val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(outside), clock, audit)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(outside), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `steht neben einer verbotenen Zuordnung kein Entzug aus, endet der Auftrag ohne Aufruf`() {
        managedOrder(enabled = false, roles = setOf("fremd"), state = TargetObjectState.DISABLED, wanted = listOf("admin"))

        worker.runOnce()

        assertTrue(target.applied.isEmpty(), "kein Aufruf des Ziels")
        assertEquals(0, target.writes)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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
    private val kindsWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(allKinds), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `eine Zuordnung in anderer Art als die der Positivliste wird nie aufgerufen, auch bei gleichem Namen`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(TargetGrant("CLIENT_ROLE", "viewer", "app")))

        worker.runOnce()

        assertTrue(target.applied.isEmpty(), "REALM_ROLE viewer in der Positivliste, CLIENT_ROLE viewer nie aufgerufen")
        assertEquals(0, target.writes)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `eine Client-Rolle eines anderen Clients als in der Positivliste wird nie aufgerufen`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(TargetGrant("CLIENT_ROLE", "viewer", "anderer")))

        kindsWorker.runOnce()

        assertTrue(target.applied.isEmpty())
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, orders().single().lastReasonCode)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `Zuordnung und Entzug einer Client-Rolle und einer Gruppe sind erst nach dem Lesen verifiziert`() {
        managedGrants(true, emptySet(), emptySet(), null, listOf(clientRole, group))
        kindsWorker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(setOf(clientRole, group), target.users.getValue("u-1").other)
        assertEquals(listOf(clientRole, group), orders().single().verification!!.assignments)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `der Entzug einer Client-Rolle und einer Gruppe, deren Recht danach im Ziel fehlt, ist verifiziert`() {
        managedGrants(true, emptySet(), setOf(clientRole, group), null, emptyList())
        kindsWorker.runOnce()
        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state)
        assertTrue(target.users.getValue("u-1").other.isEmpty())
        assertEquals(emptyList<TargetGrant>(), order.verification!!.assignments)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `ein Entzug, der nicht wirkt, ist nie verifiziert, gleich in welcher Art`() {
        managedGrants(true, emptySet(), setOf(clientRole, group), null, emptyList())
        target.acceptWithoutEffect = true

        kindsWorker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertEquals(setOf(clientRole, group), target.users.getValue("u-1").other)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `steht neben einer verbotenen Zuordnung ein Entzug aus, endet der Auftrag nicht mit PRIVILEGE_EXCEEDED`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, listOf(TargetGrant("REALM_ROLE", "admin")))
        target.acceptWithoutEffect = true

        kindsWorker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state, "der Entzug ist nicht verifiziert")
        assertNull(order.lastReasonCode)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `neben einer verbotenen Zuordnung trägt der Auftrag den Grund des abgewiesenen Entzugs, nie PRIVILEGE_EXCEEDED`() {
        managedGrants(true, emptySet(), setOf(clientRole), null, listOf(TargetGrant("REALM_ROLE", "admin")))
        target.failOn["revoke:CLIENT_ROLE:viewer@app"] = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")

        kindsWorker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals("INSUFFICIENT_RIGHTS", order.lastReasonCode)
        assertEquals(setOf(clientRole), target.users.getValue("u-1").other)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `nach einem fehlgeschlagenen Deaktivieren schreibt der Entzug nur im Schreibbudget`() {
        managedGrants(true, emptySet(), setOf(group), TargetObjectState.DISABLED, emptyList())
        target.failOn["disable"] = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
        target.failedWritesTakeEffect = true
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(1), request = Duration.ofSeconds(2))
        val budgeted = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(allKinds.copy(timeouts = timeouts)), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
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
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(binding.copy(timeouts = timeouts)), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        target.onApply = { clock.advance(ProvisioningLimits.LEASE.minus(rest)) }
        assign()
        worker.runOnce()
        return target.writes
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `das Schreibbudget ist die Summe der Zeitgrenzen des Ziels, mit Rest darüber wird geschrieben`() {
        assertEquals(1, writeWithRest(Duration.ofMillis(3500)))
        assertEquals(setOf("viewer"), roles())
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
    @Test
    fun `mit einem Rest unter der Summe der Zeitgrenzen wird nicht geschrieben`() {
        assertEquals(0, writeWithRest(Duration.ofMillis(2500)))
        assertEquals(OrderState.RETRYABLE, orders().single().state)
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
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
        val first = processor.runProvisioning(tenant)
        assertEquals(500, first.processed)
        assertTrue(first.more)
        val rest = processor.runProvisioning(tenant)
        assertEquals(1, rest.processed)
        assertFalse(rest.more)

        dueOrders(3)
        val group = OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, groupSize = 2, random = NO_JITTER, standCauses = objects.standCauses).runProvisioning(tenant)
        assertEquals(2, group.processed)
        assertTrue(group.more)
        assertThrows<IllegalArgumentException> { OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, groupSize = 0, random = NO_JITTER, standCauses = objects.standCauses) }
    }

    /** @spec LH-FA-05 Weg von der Meldung bis zur Wirkung im Ziel */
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
}
