package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID

/** Pflichtfälle `PROV-E2E-019` und `PROV-E2E-022` der Provisionierung (SPEC-137 Nr. 11), gegen das Ziel-Double. */
class RevocationOutcomeTest : ProvisioningFixture() {
    private val adminGrant = TargetGrant("REALM_ROLE", "admin")
    private val auditor = TargetGrant("REALM_ROLE", "auditor")
    private val withAuditor = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + auditor))
    private val auditorWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(withAuditor), clock), { listOf(tenant) })
    private val held = setOf("editor", "viewer")

    private fun reject(code: String) = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, code)

    private fun later() = clock.advance(Duration.ofMinutes(10))

    /** [pinErrorCode] falsch: Der Fall endet über `FAILED` von `apply`; `lastErrorCode` legt die Spezifikation dort nicht fest. */
    private fun endedWith(reason: String, pinErrorCode: Boolean = true) {
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(reason, order.lastReasonCode)
        if (pinErrorCode) assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
    }

    /**
     * PROV-E2E-019, Teil Deaktivieren neben (a) eine Zuordnung außerhalb der Positivliste: Das Konto mit zwei Zuordnungen ist
     * deaktiviert und beide sind entzogen, `admin` nie zugeordnet, der Auftrag endet mit `PRIVILEGE_EXCEEDED`, nie `VERIFIED`.
     * Der Auftrag `DISABLED` entsteht hier ohne Identitätsverwaltung; `SECURITY_HOLD` über den Sollzustand des Wegs führt der
     * Fall weiter unten. Als `notApplicable` geführt, weil das Ziel keine Attribute führt: (c) ein abgelehnter Attributwert,
     * die freigeschalteten und einschränkenden Felder und das unbestimmte berechnete Attribut.
     */
    @Test
    fun `PROV-E2E-019 Deaktivieren und Entzüge neben einer Zuordnung außerhalb der Positivliste wirken, der Auftrag ist nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(adminGrant))

        worker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "beide Zuordnungen entzogen, admin nie zugeordnet")
        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
    }

    private val viewerGrant = TargetGrant("REALM_ROLE", "viewer")
    private val editorGrant = TargetGrant("REALM_ROLE", "editor")

    /**
     * PROV-E2E-019, `SECURITY_HOLD` mit (a): Die Identität ist `DISABLED` mit Grund `SECURITY_HOLD`, ihre Rolle führt `viewer`,
     * `editor` und `admin` (außerhalb der Positivliste) zu. Der Sollzustand des Wegs behält die Zuordnungen und verlangt
     * `DISABLED`; im Ziel ist das Konto deaktiviert, beide Zuordnungen bleiben, `admin` ist nie zugeordnet, der Auftrag
     * endet mit `PRIVILEGE_EXCEEDED`, nie `VERIFIED`.
     */
    @Test
    fun `PROV-E2E-019 bei SECURITY_HOLD neben einer Zuordnung außerhalb der Positivliste ist das Konto deaktiviert, die Zuordnungen bleiben`() {
        val granting = binding.copy(
            mapping = mapping.copy(entitlements = listOf(EntitlementGrants("reports.read", listOf(viewerGrant, editorGrant, adminGrant)))),
        )
        val holdRecorder = DesiredStateRecorder(objects, relations, records, directory, listOf(granting), clock)
        val holdWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(granting), clock), { listOf(tenant) })
        managed().also { target.users.getValue("u-1").roles += held }
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1))
            holdRecorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        holdWorker.runOnce()

        val order = orders().single()
        assertEquals(TargetObjectState.DISABLED, order.desired.state)
        assertEquals(setOf(adminGrant, editorGrant, viewerGrant), order.desired.assignments.orEmpty().toSet())
        assertFalse(target.users.getValue("u-1").enabled, "das Konto ist deaktiviert")
        assertEquals(held, roles(), "die Zuordnungen bleiben, admin nie zugeordnet")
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

    /**
     * PROV-E2E-019, Teilfall Deaktivieren neben (b) eine nicht vorhandene Definition: `reasonCode` des anderen Teils. Der Test
     * belegt die Wirkung am Ziel und den Endzustand; dass der Auftrag vor dem Ende alle Entzüge durch Lesen verifiziert
     * (SPEC-137 Nr. 11 c)), belegt er nicht: `OrderProcessor` liest nach `FAILED` nicht mehr (slice-113).
     */
    @Test
    fun `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, Deaktivieren und Entzüge neben einer nicht vorhandenen Definition wirken, der Auftrag ist nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "beide Zuordnungen entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING", pinErrorCode = false)
    }

    /** PROV-E2E-019, Teilfall Entzug einer Zuordnung neben (b) eine nicht vorhandene Definition; wie oben ohne Lesen vor dem Ende. */
    @Test
    fun `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, der Entzug einer Zuordnung neben einer nicht vorhandenen Definition wirkt, die andere bleibt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertEquals(setOf("viewer"), roles(), "editor entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING", pinErrorCode = false)
    }

    /** Die Zuordnung `auditor` läuft in jedem Versuch in ein Timeout, bis der Auftrag endet; kein Versuch verifiziert. */
    private fun untilExhausted() {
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
    }

    /** PROV-E2E-019, Teil (d): Die neue Zuordnung läuft bis zur Erschöpfung der Versuche in ein Timeout; die Entzüge stehen. */
    @Test
    fun `PROV-E2E-019 läuft die Zuordnung neben dem Entzug bis zur Erschöpfung in ein Timeout, bleibt der Entzug wirksam, nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))

        untilExhausted()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty())
        assertEquals(3, target.writes, "Deaktivieren und beide Entzüge einmal, die Wiederholungen senden allein die Zuordnung")
    }

    /** PROV-E2E-019, Teil (d) für den Entzug einer Zuordnung: `editor` entzogen, `viewer` bleibt, `auditor` läuft in das Timeout. */
    @Test
    fun `PROV-E2E-019 läuft die Zuordnung neben dem Entzug einer Zuordnung bis zur Erschöpfung in ein Timeout, bleibt der Entzug wirksam`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), auditor))

        untilExhausted()

        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(setOf("viewer"), roles(), "editor entzogen, auditor nie zugeordnet")
        assertEquals(1, target.writes, "der Entzug einmal, die Wiederholungen senden allein die Zuordnung")
    }

    /**
     * PROV-E2E-019, Teilfall zwei Entzüge, von denen das Ziel den ersten abweist, neben einer neuen Zuordnung und dem
     * Aktivieren: der zweite wirkt, die neue Zuordnung und das Aktivieren unterbleiben, der Auftrag trägt den Grund der
     * Abweisung. Das Lesen des zweiten Entzugs vor dem Ende belegt der Test nicht (slice-113).
     */
    @Test
    fun `PROV-E2E-019 Teilfall ohne Lesen vor dem Ende, weist das Ziel den ersten von zwei Entzügen ab, wirkt der zweite, ohne neue Zuordnung und ohne Aktivieren`() {
        managedGrants(false, held, emptySet(), TargetObjectState.ACTIVE, listOf(auditor))
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled, "nicht aktiviert")
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor abgewiesen, auditor nicht zugeordnet")
        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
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
     * PROV-E2E-022, dritter Fall, in beiden Reihenfolgen, als Teilfall: Ein Entzug wird dauerhaft abgewiesen, ein anderer
     * geht vorübergehend aus. Belegt ist, dass der Auftrag im zweiten Versuch mit dem Grund der Abweisung endet und der andere
     * Entzug am Ziel wirkt. Nicht belegt ist, dass der Auftrag den anderen Entzug vor dem Ende durch Lesen verifiziert
     * (SPEC-137 Nr. 11 c)): `OrderProcessor` liest nach `FAILED` nicht mehr (slice-113). `lastErrorCode` und der Zustand nach
     * dem ersten Versuch (offen, nicht `PRIVILEGE_EXCEEDED`) legt der Test nicht fest, den Zustand allein als offen.
     */
    private fun rejectedAndTransient(rejected: String, transient: String) {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:$rejected"] = reject("INSUFFICIENT_RIGHTS")
        target.failOn["revoke:REALM_ROLE:$transient"] = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)

        worker.runOnce()

        assertNeverPrivilegeExceeded()
        assertTrue(orders().single().state in setOf(OrderState.RETRYABLE, OrderState.RECONCILING), "der vorübergehende Fehler hält den Auftrag offen")
        assertEquals(held, roles(), "beide Entzüge ohne Wirkung")

        target.failOn.remove("revoke:REALM_ROLE:$transient")
        later()
        worker.runOnce()

        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
        assertEquals(setOf(rejected), roles(), "der andere Entzug wirkt, der abgewiesene bleibt")
    }

    @Test
    fun `PROV-E2E-022 Teilfall ohne Lesen vor dem Ende, ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem anderen Entzug, erste Reihenfolge`() {
        rejectedAndTransient(rejected = "editor", transient = "viewer")
    }

    @Test
    fun `PROV-E2E-022 Teilfall ohne Lesen vor dem Ende, ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem anderen Entzug, zweite Reihenfolge`() {
        rejectedAndTransient(rejected = "viewer", transient = "editor")
    }
}
