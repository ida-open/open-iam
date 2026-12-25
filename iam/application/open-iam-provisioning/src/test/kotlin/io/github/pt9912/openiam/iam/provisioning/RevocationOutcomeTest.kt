package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID

/** Pflichtfälle der Provisionierung zu Entzügen neben einem Fehler und zum Ausgang bei ausstehendem Entzug, gegen das Ziel-Double. */
class RevocationOutcomeTest : ProvisioningFixture() {
    private val adminGrant = TargetGrant("REALM_ROLE", "admin")
    private val auditor = TargetGrant("REALM_ROLE", "auditor")
    private val withAuditor = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + auditor))
    private val auditorWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(withAuditor), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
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

    /** Der Auftrag liest nach seinem letzten schreibenden Aufruf, bevor er endet. */
    private fun assertReadAfterLastWrite() = assertTrue(target.lastCallIsRead(), "letztes Lesen nach dem letzten Schreiben: ${target.calls}")

    /**
     * Teil Deaktivieren neben (a) eine Zuordnung außerhalb der Positivliste: Das Konto mit zwei Zuordnungen ist
     * deaktiviert und beide sind entzogen, `admin` nie zugeordnet, der Auftrag endet mit `PRIVILEGE_EXCEEDED`, nie `VERIFIED`.
     * Der Auftrag `DISABLED` entsteht hier ohne Identitätsverwaltung; `SECURITY_HOLD` über den Sollzustand des Wegs führt der
     * Fall weiter unten. Als `notApplicable` geführt, weil das Ziel keine Attribute führt: (c) ein abgelehnter Attributwert,
     * die freigeschalteten und einschränkenden Felder und das unbestimmte berechnete Attribut.
     *
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-137 Nr. 11 c)
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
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
     * `SECURITY_HOLD` mit (a): Die Identität ist `DISABLED` mit Grund `SECURITY_HOLD`, ihre Rolle führt `viewer`,
     * `editor` und `admin` (außerhalb der Positivliste) zu. Der Sollzustand des Wegs behält die Zuordnungen und verlangt
     * `DISABLED`; im Ziel ist das Konto deaktiviert, beide Zuordnungen bleiben, `admin` ist nie zugeordnet, der Auftrag
     * endet mit `PRIVILEGE_EXCEEDED`, nie `VERIFIED`.
     *
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-225 Nr. 2
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 bei SECURITY_HOLD neben einer Zuordnung außerhalb der Positivliste ist das Konto deaktiviert, die Zuordnungen bleiben`() {
        val granting = binding.copy(
            mapping = mapping.copy(entitlements = listOf(EntitlementGrants("reports.read", listOf(viewerGrant, editorGrant, adminGrant)))),
        )
        val holdRecorder = DesiredStateRecorder(objects, relations, records, directory, listOf(granting), clock, audit)
        val holdWorker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(granting), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        managed().also { target.users.getValue("u-1").roles += held }
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
            holdRecorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }
        holdWorker.runOnce()

        val order = orders().single()
        assertEquals(TargetObjectState.DISABLED, order.desired!!.state)
        assertEquals(setOf(adminGrant, editorGrant, viewerGrant), order.desired!!.assignments.orEmpty().toSet())
        assertFalse(target.users.getValue("u-1").enabled, "das Konto ist deaktiviert")
        assertEquals(held, roles(), "die Zuordnungen bleiben, admin nie zugeordnet")
        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
    }

    /**
     * Teil Entzug einer Zuordnung neben (a): die andere bleibt, das Konto bleibt aktiv.
     *
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-137 Nr. 11 c)
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 der Entzug einer Zuordnung neben einer Zuordnung außerhalb der Positivliste wirkt, die andere bleibt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), adminGrant))

        worker.runOnce()

        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(setOf("viewer"), roles(), "editor entzogen, admin nie zugeordnet")
        endedWith(OrderStateMachine.PRIVILEGE_EXCEEDED)
    }

    /**
     * Deaktivieren neben (b) eine nicht vorhandene Definition: `reasonCode` des anderen Teils; der Auftrag liest
     * nach dem letzten Schreiben, bevor er endet. Dass das Lesen die Entzüge als wirksam zeigt, prüft der Test nicht.
     *
     * @spec SPEC-137 Nr. 11 c) (1)
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 Deaktivieren und Entzüge neben einer nicht vorhandenen Definition wirken, der Auftrag liest vor dem Ende und ist nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty(), "beide Zuordnungen entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING", pinErrorCode = false)
        assertReadAfterLastWrite()
    }

    /**
     * Entzug einer Zuordnung neben (b) eine nicht vorhandene Definition; wie oben mit Lesen vor dem Ende.
     *
     * @spec SPEC-137 Nr. 11 c) (1)
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 der Entzug einer Zuordnung neben einer nicht vorhandenen Definition wirkt, der Auftrag liest vor dem Ende, die andere bleibt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        assertEquals(setOf("viewer"), roles(), "editor entzogen, auditor nicht zugeordnet")
        endedWith("TARGET_DEFINITION_MISSING", pinErrorCode = false)
        assertReadAfterLastWrite()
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

    /**
     * Teil (d): Die neue Zuordnung läuft bis zur Erschöpfung der Versuche in ein Timeout; die Entzüge stehen.
     *
     * @spec SPEC-137 Nr. 11 c)
     * @spec SPEC-165
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 läuft die Zuordnung neben dem Entzug bis zur Erschöpfung in ein Timeout, bleibt der Entzug wirksam, nie verifiziert`() {
        managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(auditor))

        untilExhausted()

        assertFalse(target.users.getValue("u-1").enabled)
        assertTrue(roles().isEmpty())
        assertEquals(3, target.writes, "Deaktivieren und beide Entzüge einmal, die Wiederholungen senden allein die Zuordnung")
    }

    /**
     * Teil (d) für den Entzug einer Zuordnung: `editor` entzogen, `viewer` bleibt, `auditor` läuft in das Timeout.
     *
     * @spec SPEC-137 Nr. 11 c)
     * @spec SPEC-165
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 läuft die Zuordnung neben dem Entzug einer Zuordnung bis zur Erschöpfung in ein Timeout, bleibt der Entzug wirksam`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer"), auditor))

        untilExhausted()

        assertTrue(target.users.getValue("u-1").enabled)
        assertEquals(setOf("viewer"), roles(), "editor entzogen, auditor nie zugeordnet")
        assertEquals(1, target.writes, "der Entzug einmal, die Wiederholungen senden allein die Zuordnung")
    }

    /**
     * Zwei Entzüge, von denen das Ziel den ersten abweist, neben einer neuen Zuordnung und dem Aktivieren: der
     * zweite wirkt, die neue Zuordnung und das Aktivieren unterbleiben, der Auftrag liest vor dem Ende und trägt den Grund der
     * Abweisung.
     *
     * @spec SPEC-137 Nr. 11 c)
     * @spec SPEC-137 Nr. 11 e)
     * @spec PROV-E2E-019 Entzug neben scheiterndem Teil
     */
    @Test
    fun `PROV-E2E-019 weist das Ziel den ersten von zwei Entzügen ab, wirkt der zweite, der Auftrag liest vor dem Ende, ohne neue Zuordnung und ohne Aktivieren`() {
        managedGrants(false, held, emptySet(), TargetObjectState.ACTIVE, listOf(auditor))
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")

        auditorWorker.runOnce()

        assertFalse(target.users.getValue("u-1").enabled, "nicht aktiviert")
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor abgewiesen, auditor nicht zugeordnet")
        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
        assertReadAfterLastWrite()
    }

    /** Konto `u-1` mit zwei Zuordnungen, ein Auftrag `DISABLED` ohne beide und mit `admin`. */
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

    /**
     * Erster Fall: Das Deaktivieren geht mit Zeitüberschreitung aus, mit Wirkung, Antwort verloren.
     *
     * @spec SPEC-137 Nr. 11 c) (2)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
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

    /**
     * Zweiter Fall: Ein Entzug geht vorübergehend aus und wird danach angenommen.
     *
     * @spec SPEC-137 Nr. 11 c) (2)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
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
     * Dritter Fall, in beiden Reihenfolgen: Ein Entzug wird dauerhaft abgewiesen, ein anderer geht vorübergehend
     * aus. Der erste Versuch hält den Auftrag offen; der zweite sendet den anderen Entzug, liest danach und endet mit dem Grund
     * der Abweisung. `lastErrorCode` und der Zustand nach dem ersten Versuch (offen, nicht `PRIVILEGE_EXCEEDED`) legt die
     * Spezifikation nicht fest, den Zustand prüft der Test allein als offen.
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
        assertReadAfterLastWrite()
    }

    /**
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem Lesen des anderen Entzugs, erste Reihenfolge`() {
        rejectedAndTransient(rejected = "editor", transient = "viewer")
    }

    /**
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 ein abgewiesener Entzug und ein vorübergehend ausgegangener, der Grund der Abweisung erst nach dem Lesen des anderen Entzugs, zweite Reihenfolge`() {
        rejectedAndTransient(rejected = "viewer", transient = "editor")
    }

    /** Ein Entzug ist abgewiesen, ein anderer wirkt; das Lesen danach liefert [readFailure]; der Auftrag bleibt in der Hand des Lesens. */
    private fun rejectedThenRead(readFailure: ConnectorFailure) {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.afterWrite = { target.readFailureAfterApply = readFailure }

        worker.runOnce()
    }

    /** Das Lesen nach einem abgewiesenen Entzug scheitert mit `Retry-After` 120 s: Der Auftrag wartet nach `PROVISIONING_BACKOFF` mit `r`, nicht nur den Backoff. */
    private fun readWaitsForRetryAfter(errorClass: ConnectorFailure.ErrorClass) {
        rejectedThenRead(ConnectorFailure(errorClass, retryAfter = Duration.ofSeconds(120)))

        val open = orders().single()
        assertEquals(OrderState.RETRYABLE, open.state)
        assertEquals(clock.now.plusSeconds(120), open.nextRunAt, "r 120 s über dem Backoff 2 s")
    }

    /**
     * @spec SPEC-166
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `PROV-E2E-022 trägt das vorübergehend gescheiterte Lesen nach einem abgewiesenen Entzug ein retryAfter, wartet der Auftrag so lange`() {
        readWaitsForRetryAfter(ConnectorFailure.ErrorClass.RETRYABLE)
    }

    /**
     * @spec SPEC-166
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `PROV-E2E-022 trägt das Lesen mit unbekanntem Ausgang nach einem abgewiesenen Entzug ein retryAfter, wartet der Auftrag so lange`() {
        readWaitsForRetryAfter(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
    }

    /**
     * Ausgang des zusätzlichen Lesens, vorübergehend gescheitert: Der Auftrag bleibt offen und endet nicht mit
     * dem Grund der Abweisung. Das Lesen zählt als Versuch, nicht gegen `PROVISIONING_MAX_READ_RETRIES`. Der
     * nächste Versuch sendet und liest wieder und endet mit dem Grund der Abweisung.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-210
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 scheitert das Lesen nach einem abgewiesenen Entzug vorübergehend, bleibt der Auftrag offen und zählt nicht als lesende Wiederholung`() {
        rejectedThenRead(ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, "TARGET_UNAVAILABLE"))

        val open = orders().single()
        assertNeverPrivilegeExceeded()
        assertEquals(OrderState.RETRYABLE, open.state)
        assertFalse(open.outcomeUnknown, "die Entzüge sind beantwortet, das Lesen allein scheiterte")
        assertEquals(1, open.attempts, "das Lesen gehört zum Versuch des Auftrags")
        assertEquals(0, open.readRetries, "das zusätzliche Lesen zählt nicht gegen PROVISIONING_MAX_READ_RETRIES")

        target.readFailureAfterApply = null
        target.afterWrite = {}
        later()
        worker.runOnce()

        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor abgewiesen")
        assertReadAfterLastWrite()
    }

    /**
     * Ausgang des zusätzlichen Lesens, ohne Ergebnis: Das Ziel zeigt das Konto nicht, der Auftrag bleibt offen.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 liefert das Lesen nach einem abgewiesenen Entzug kein Ergebnis, bleibt der Auftrag offen`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.afterWrite = { target.hideNextRead = true }

        worker.runOnce()

        assertNeverPrivilegeExceeded()
        assertEquals(OrderState.RETRYABLE, orders().single().state)
        assertEquals(0, orders().single().readRetries)
    }

    /**
     * Ausgang des zusätzlichen Lesens, dauerhaft gescheitert: Der Auftrag endet mit dem `reasonCode` des Lesens.
     *
     * @spec SPEC-137 Nr. 11 c) (1)
     */
    @Test
    fun `PROV-E2E-022 scheitert das Lesen nach einem abgewiesenen Entzug dauerhaft, endet der Auftrag mit dessen Grund`() {
        rejectedThenRead(reject("TARGET_DEFINITION_MISSING"))

        endedWith("TARGET_DEFINITION_MISSING")
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor abgewiesen")
    }

    /**
     * Ein Fehler ohne verlangten Entzug endet ohne zusätzliches Lesen.
     *
     * @spec SPEC-137 Nr. 11 c)
     */
    @Test
    fun `PROV-E2E-022 endet ein Auftrag ohne verlangten Entzug mit der Abweisung, liest er nach dem Schreiben nicht zusätzlich`() {
        managedGrants(true, setOf("viewer"), emptySet(), TargetObjectState.ACTIVE, listOf(viewerGrant, auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")

        auditorWorker.runOnce()

        endedWith("TARGET_DEFINITION_MISSING", pinErrorCode = false)
        assertEquals("write:assign:REALM_ROLE:auditor", target.calls.last(), "kein Lesen nach der Abweisung der Zuordnung")
    }

    /** Ein Entzug geht vorübergehend aus, danach scheitert jedes Lesen mit [readFailure]; der Aufruf endet nicht dauerhaft. */
    private fun transientThenRead(readFailure: ConnectorFailure) {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        target.afterWrite = { target.readFailureAfterApply = readFailure }

        worker.runOnce()
    }

    /**
     * Eintritt des zusätzlichen Lesens: Ein vorübergehend ausgegangener Entzug lässt den Auftrag offen. Das Lesen
     * danach findet nicht statt, ein dauerhafter Lesefehler beendet ihn nicht, solange der Entzug aussteht.
     *
     * @spec SPEC-137 Nr. 11 c) (2)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 geht ein Entzug vorübergehend aus, liest der Versuch nicht zusätzlich und der Auftrag bleibt offen`() {
        transientThenRead(reject("TARGET_DEFINITION_MISSING"))

        assertNeverPrivilegeExceeded()
        assertEquals(OrderState.RETRYABLE, orders().single().state)
        assertEquals(setOf("editor"), roles(), "viewer entzogen, editor ohne Wirkung")
        assertFalse(target.lastCallIsRead(), "kein Lesen nach dem vorübergehenden Fehler: ${target.calls}")
    }

    /**
     * Eintritt des zusätzlichen Lesens: Weist das Ziel vor jedem schreibenden Aufruf ab, endet der Auftrag ohne Lesen.
     *
     * @spec SPEC-119 Nr. 3
     */
    @Test
    fun `PROV-E2E-022 weist das Ziel ab, bevor ein schreibender Aufruf geht, endet der Auftrag ohne zusätzliches Lesen`() {
        pendingRevocations()
        target.rejectApply = reject("INSUFFICIENT_RIGHTS")
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)

        worker.runOnce()

        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
        assertEquals(listOf("read"), target.calls, "allein das Lesen vor dem Aufruf")
    }

    /**
     * Ausgang des zusätzlichen Lesens, mehrere Treffer: Der Auftrag endet wie nach dem ersten Lesen mit `MATCH_AMBIGUOUS`.
     *
     * @spec SPEC-139
     */
    @Test
    fun `PROV-E2E-022 trägt das Lesen nach einem abgewiesenen Entzug mehrere Treffer, endet der Auftrag mit MATCH_AMBIGUOUS`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.duplicateMatchAfterApply = true

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.MATCH_AMBIGUOUS, order.lastReasonCode)
    }

    /**
     * Ausgang des zusätzlichen Lesens, unbekannter Ausgang: gilt wie vorübergehend, der Auftrag liest im nächsten Versuch zuerst.
     *
     * @spec SPEC-139
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 endet das Lesen nach einem abgewiesenen Entzug mit unbekanntem Ausgang, bleibt der Auftrag RETRYABLE`() {
        rejectedThenRead(ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN))

        val open = orders().single()
        assertEquals(OrderState.RETRYABLE, open.state)
        assertFalse(open.outcomeUnknown)
        assertEquals(0, open.readRetries)
    }

    /**
     * Ein Aufruf, der nach seinen schreibenden Aufrufen mit `FAILED` ohne Fehler endet, gilt als unbekannter Ausgang: Der Auftrag
     * liest nicht zusätzlich und bleibt `RECONCILING`, nicht beendet.
     *
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 endet apply nach den Entzügen mit FAILED ohne Fehler, bleibt der Ausgang unbekannt und der Auftrag offen`() {
        pendingRevocations()
        target.failsWithoutError = true

        worker.runOnce()

        val open = orders().single()
        assertEquals(OrderState.RECONCILING, open.state)
        assertTrue(open.outcomeUnknown)
        assertFalse(target.lastCallIsRead(), "kein Lesen nach einem Aufruf ohne Fehler: ${target.calls}")
    }

    /**
     * Das Konto hat im Auftrag keine Kennung (kein `account`, allein der Nachweis der Anlage): Das zusätzliche Lesen geht mit der
     * Kennung des Treffers und findet das Konto, auch wenn das Ziel nach dem Aufruf allein über die Kennung antwortet.
     *
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 liest der Auftrag nach einem abgewiesenen Entzug mit der Kennung des Treffers, endet er mit dem Grund der Abweisung`() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, held.toMutableSet(), marker = "m-1")
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(TargetPair("kc", identity, "fake", 1, null, 1, everManaged = true)))
        uow.execute(TransactionScope.Tenant(tenant)) { Accounts(objects, relations, records, clock, standCauses = objects.standCauses).recordCreation(it, tenant, "kc", identity, CreationProof("m-1")) }
        val desired = TargetObject(identity, "user", TypedValue.Text("ada@example.org"), state = TargetObjectState.DISABLED, assignments = listOf(adminGrant))
        records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(pendingOrder(identity, desired)))
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.readsByIdAfterApply = true

        worker.runOnce()

        endedWith("INSUFFICIENT_RIGHTS", pinErrorCode = false)
        assertReadAfterLastWrite()
    }
}
