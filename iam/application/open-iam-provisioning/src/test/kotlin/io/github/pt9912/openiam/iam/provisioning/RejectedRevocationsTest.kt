package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

/**
 * Vierter und fünfter Fall des Pflichtfalls zum Ausgang bei ausstehendem Entzug und die Wertung von
 * `rejectedRevocations` durch das Lesen vor dem Ende des Auftrags, gegen das Ziel-Double.
 */
class RejectedRevocationsTest : ProvisioningFixture() {
    private val adminGrant = TargetGrant("REALM_ROLE", "admin")
    private val auditor = TargetGrant("REALM_ROLE", "auditor")
    private val held = setOf("editor", "viewer")
    private val editorGrant = TargetGrant("REALM_ROLE", "editor")
    private val viewerGrant = TargetGrant("REALM_ROLE", "viewer")
    private val revokeViewer = "write:revoke:REALM_ROLE:viewer"
    private val window = Duration.ofSeconds(300)

    private fun workerOf(bound: ProvisioningTargetBinding) =
        ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(bound), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))

    private val withAuditor = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + auditor))
    private val auditorWorker = workerOf(withAuditor)
    private val delayedWorker = workerOf(binding.copy(visibilityWindow = window))

    private fun reject(code: String) = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, code)

    private fun later() = clock.advance(Duration.ofMinutes(10))

    /** Konto `u-1` mit zwei Zuordnungen, ein Auftrag `DISABLED` ohne beide und mit `admin`. */
    private fun pendingRevocations() = managedGrants(true, held, emptySet(), TargetObjectState.DISABLED, listOf(adminGrant))

    /** Das Ziel setzt `viewer` wieder, sobald es den Entzug angenommen hat: angenommen, aber ohne Wirkung. */
    private fun reinstatesViewer() {
        target.afterWrite = { if (target.calls.last() == revokeViewer) target.users.getValue("u-1").roles += "viewer" }
    }

    private fun assertOpen(state: OrderState) {
        val order = orders().single()
        assertEquals(state, order.state)
        assertNull(order.lastReasonCode, "ein Entzug steht aus: der Auftrag trägt keinen reasonCode")
    }

    private fun assertEndedWith(reason: String) {
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(reason, order.lastReasonCode)
    }

    private fun assertReadAfterLastWrite() = assertTrue(target.lastCallIsRead(), "letztes Lesen nach dem letzten Schreiben: ${target.calls}")

    /**
     * Vierter Fall (P-1): `editor` wird abgewiesen, `viewer` angenommen und am Ziel wieder gesetzt. Der Auftrag
     * bleibt `RETRYABLE` und endet nicht mit `INSUFFICIENT_RIGHTS`; die Wiederholung sendet `viewer` erneut, und mit dem
     * verifizierten Entzug endet er mit dem `reasonCode` der Abweisung von `editor`.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-450 Nr. 2 h)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 ein abgewiesener und ein angenommener, am Ziel wieder gesetzter Entzug, der Auftrag bleibt offen, bis dieser verifiziert ist`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        reinstatesViewer()

        worker.runOnce()

        assertOpen(OrderState.RETRYABLE)
        assertEquals(held, roles(), "editor abgewiesen, viewer wieder gesetzt")
        assertEquals(1, orders().single().attempts)
        assertEquals(0, orders().single().readRetries, "das Lesen zählt als Versuch, nicht als lesende Wiederholung")
        assertReadAfterLastWrite()

        target.afterWrite = {}
        later()
        worker.runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(setOf("editor"), roles(), "viewer ist entzogen, editor abgewiesen")
        assertEquals(2, orders().single().attempts)
        assertEquals(2, target.calls.count { it == revokeViewer }, "der wieder gesetzte Entzug wird erneut gesendet")
        assertReadAfterLastWrite()
    }

    /**
     * Ein Ziel ohne Angabe (`null`) verhält sich wie vor der Angabe: Der Auftrag endet mit der Abweisung, das Lesen bleibt ungewertet.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `PROV-E2E-022 liefert das Ziel die abgewiesenen Entzüge nicht, endet der Auftrag mit der Abweisung wie bisher`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.reportsRejections = false
        reinstatesViewer()

        worker.runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(held, roles(), "viewer steht wieder, der Auftrag endet dennoch")
        assertReadAfterLastWrite()
    }

    /**
     * Fünfter Fall (P-2): Das Ziel zeigt die angenommenen Entzüge im Sichtbarkeitsfenster noch nicht. Der Auftrag
     * bleibt offen (`RECONCILING`), ruft im Fenster nicht erneut, die Wiederholungen dort zählen nicht als Versuch; nach dem
     * Fenster endet er mit dem `reasonCode` der Abweisung. Im Fenster setzt der Prozessor `RECONCILING` (`visibilityWait`).
     * `CONNECTOR_RETRYABLE` ist die Klassifikation, kein gespeichertes Feld;
     * `lastErrorCode` setzt allein `quarantine`.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-138 Nr. 5
     * @spec SPEC-210
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 zeigt das Ziel einen angenommenen Entzug im Fenster noch nicht, bleibt der Auftrag bis zum Ende des Fensters offen`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.visibilityDelay = Duration.ofSeconds(60)

        delayedWorker.runOnce()

        assertOpen(OrderState.RECONCILING)
        assertTrue(orders().single().outcomeUnknown, "der gesendete Aufruf ist nicht geklärt")
        assertEquals(1, orders().single().attempts)
        assertEquals(0, orders().single().readRetries)

        repeat(3) {
            clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
            delayedWorker.runOnce()
        }

        assertOpen(OrderState.RECONCILING)
        assertEquals(1, orders().single().attempts, "die Wiederholungen im Fenster zählen nicht als Versuch")
        assertEquals(1, target.applied.size, "kein erneutes apply im Fenster")

        clock.advance(window)
        delayedWorker.runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(2, orders().single().attempts, "nach dem Fenster zählt das erneute apply als Versuch")
        assertEquals(setOf("editor"), roles())
        assertFalse(target.users.getValue("u-1").enabled)
    }

    /**
     * Abgrenzung von Versuch und Fenster: Ohne Fenster bleibt der Auftrag mit einem nicht abgewiesenen Entzug `RETRYABLE` und das
     * Lesen zählt als Versuch, nicht als lesende Wiederholung; die Wiederholung ruft `apply` erneut und zählt als zweiter Versuch.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-210
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 außerhalb des Fensters hält ein nicht abgewiesener Entzug den Auftrag als Versuch offen, die Wiederholung ruft erneut`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        reinstatesViewer()

        worker.runOnce()

        assertEquals(1, orders().single().attempts)
        assertEquals(0, orders().single().readRetries)
        assertEquals(1, target.applied.size)

        later()
        worker.runOnce()

        assertEquals(2, target.applied.size, "ohne Fenster ruft die Wiederholung apply erneut")
    }

    /**
     * Die Liste ist angegeben und leer, der Auftrag `PERMANENT` ohne abgewiesenen Entzug (die neue Zuordnung scheitert): Der
     * Auftrag fällt auf den `reasonCode` aus `failure` erst zurück, wenn das Lesen keinen Entzug mehr zeigt. Eine Differenz
     * der neuen Zuordnung ist kein Entzug.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-450 Nr. 2 h)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 bei leerer Liste endet der Auftrag mit dem Grund aus failure erst, wenn das Lesen keinen Entzug mehr zeigt`() {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")
        reinstatesViewer()

        auditorWorker.runOnce()

        assertOpen(OrderState.RETRYABLE)
        assertEquals(setOf("viewer"), roles(), "editor entzogen, viewer wieder gesetzt, auditor nicht zugeordnet")

        target.afterWrite = {}
        later()
        auditorWorker.runOnce()

        assertEndedWith("TARGET_DEFINITION_MISSING")
        assertEquals(emptySet<String>(), roles())
        assertReadAfterLastWrite()
    }

    /**
     * Ein Ziel, dessen `sameGrant` die Schreibweise ignoriert, nennt die abgewiesenen Zuordnungen in anderer Schreibweise: Sie weisen die Entzüge ab.
     *
     * @spec SPEC-138 Nr. 7
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `PROV-E2E-022 ein abgewiesener Entzug in anderer Schreibweise gilt nach dem sameGrant des Ziels als abgewiesen`() {
        pendingRevocations()
        target.grantsIgnoreCase = true
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.failOn["revoke:REALM_ROLE:viewer"] = reject("INSUFFICIENT_RIGHTS")
        val respelled = object : ProvisioningTarget by target {
            override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
                val result = target.apply(command, session)
                return result.copy(rejectedRevocations = result.rejectedRevocations?.map { it.copy(grant = it.grant?.copy(name = it.grant!!.name.uppercase())) })
            }
        }

        workerOf(binding.copy(target = respelled)).runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
    }

    /**
     * Das Ziel nennt zwei Abweisungen mit verschiedenem `reasonCode`: Der Auftrag trägt den des ersten Eintrags, nicht den aus `failure`.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `PROV-E2E-022 enden alle sichtbaren Entzüge abgewiesen, trägt der Auftrag den reasonCode des ersten Eintrags der Liste`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        target.failOn["revoke:REALM_ROLE:viewer"] = reject("OPERATION_REJECTED")
        var reported: List<RejectedRevocation>? = null
        val renamed = object : ProvisioningTarget by target {
            override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
                val result = target.apply(command, session)
                reported = result.rejectedRevocations
                return result.copy(failure = result.failure?.copy(reasonCode = "FROM_FAILURE"))
            }
        }

        workerOf(binding.copy(target = renamed)).runOnce()

        assertEquals(
            listOf(
                RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", editorGrant),
                RejectedRevocation(DifferenceKind.REVOKE, "viewer", "OPERATION_REJECTED", viewerGrant),
            ),
            reported,
        )
        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(held, roles(), "beide abgewiesen")
    }

    /**
     * Ein abgewiesener Entzug und ein angenommener, der nach jeder Annahme am Ziel wieder gesetzt wird: Jede Wiederholung sendet
     * beide Entzüge und liest; der Auftrag bleibt `RETRYABLE` und läuft nicht endlos, sondern bis zur Erschöpfung der Versuche:
     * `QUARANTINED` mit `RETRIES_EXHAUSTED`, nie `VERIFIED`, nie früher. Bei erschöpften Versuchen gilt
     * `RETRIES_EXHAUSTED`; der Grund der Abweisung steht nicht im Auftrag.
     *
     * @spec SPEC-165
     * @spec SPEC-137 Nr. 11 c)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 bleibt der angenommene Entzug wirkungslos, läuft der Auftrag bis zur Erschöpfung der Versuche`() {
        pendingRevocations()
        target.failOn["revoke:REALM_ROLE:editor"] = reject("INSUFFICIENT_RIGHTS")
        reinstatesViewer()

        var rounds = 0
        while (orders().single().state != OrderState.QUARANTINED) {
            check(++rounds <= 2 * ProvisioningLimits.MAX_ATTEMPTS) { "der Auftrag endet nicht: ${orders().single()}" }
            if (rounds > 1) later()
            worker.runOnce()
            assertNotEquals(OrderState.VERIFIED, orders().single().state)
        }

        val order = orders().single()
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, order.lastReasonCode)
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS, order.attempts)
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS, rounds, "jede Wiederholung ruft apply, bis die Versuche erschöpft sind")
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS, target.applied.size)
        assertEquals(0, order.readRetries)
    }

    private val realmOps = TargetGrant("REALM_ROLE", "ops")
    private val clientOps = TargetGrant("CLIENT_ROLE", "ops", "app")
    private val withOps = binding.copy(mapping = mapping.copy(positiveList = mapping.positiveList + realmOps + clientOps))
    private val opsWorker = workerOf(withOps)

    /** Konto mit der Realm-Rolle und der Client-Rolle `ops`; der Auftrag `DISABLED` ohne beide und mit `admin`. */
    private fun sameNamedRevocations() =
        managedGrants(true, setOf("ops"), setOf(clientOps), TargetObjectState.DISABLED, listOf(adminGrant))

    /**
     * Dritter Fall von P-3: Realm-Rolle und Client-Rolle heißen `ops`. Das Ziel weist den Entzug der Realm-Rolle ab,
     * nimmt den der Client-Rolle an und setzt sie wieder. Der Auftrag bleibt `RETRYABLE`, nicht `QUARANTINED` mit
     * `INSUFFICIENT_RIGHTS`; nach dem verifizierten Entzug endet er mit dem `reasonCode` der Realm-Rolle.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-138 Nr. 7
     * @spec SPEC-450 Nr. 2 h)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 die Abweisung der Realm-Rolle ops weist den Entzug der gleichnamigen Client-Rolle ops nicht ab`() {
        sameNamedRevocations()
        target.failOn["revoke:REALM_ROLE:ops"] = reject("INSUFFICIENT_RIGHTS")
        target.afterWrite = { if (target.calls.last() == "write:revoke:CLIENT_ROLE:ops@app") target.users.getValue("u-1").other += clientOps }

        opsWorker.runOnce()

        assertOpen(OrderState.RETRYABLE)
        assertEquals(setOf(clientOps), target.users.getValue("u-1").other, "die Client-Rolle steht wieder")

        target.afterWrite = {}
        later()
        opsWorker.runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(emptySet<TargetGrant>(), target.users.getValue("u-1").other, "die Client-Rolle ist entzogen")
        assertEquals(setOf("ops"), roles(), "die Realm-Rolle bleibt abgewiesen")
    }

    /**
     * Ein Ziel, das bei einem `REVOKE` kein `grant` nennt, liefert `null`: Der Auftrag endet mit der Abweisung wie vor der Angabe.
     *
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `PROV-E2E-022 nennt das Ziel bei einem REVOKE kein grant, liefert es null und der Auftrag endet mit der Abweisung`() {
        sameNamedRevocations()
        target.failOn["revoke:REALM_ROLE:ops"] = reject("INSUFFICIENT_RIGHTS")
        target.omitsGrant = true
        target.afterWrite = { if (target.calls.last() == "write:revoke:CLIENT_ROLE:ops@app") target.users.getValue("u-1").other += clientOps }

        opsWorker.runOnce()

        assertEndedWith("INSUFFICIENT_RIGHTS")
        assertEquals(setOf(clientOps), target.users.getValue("u-1").other, "die Client-Rolle steht wieder, der Auftrag endet dennoch")
    }

    private fun attribute(old: List<String>, new: List<String>) = Difference(
        DifferenceKind.ATTRIBUTE,
        "groups",
        old = old.map(TypedValue::Text),
        new = new.map(TypedValue::Text),
    )

    /** Die neue Zuordnung scheitert dauerhaft, die Liste ist leer; [shown] ist die Differenz eines mehrwertigen Felds, die das Lesen zeigt. */
    private fun failingAssignWith(shown: Difference) {
        managedGrants(true, held, emptySet(), TargetObjectState.ACTIVE, listOf(auditor))
        target.failOn["assign:REALM_ROLE:auditor"] = reject("TARGET_DEFINITION_MISSING")
        target.extraDifferences = listOf(shown)
        auditorWorker.runOnce()
    }

    /**
     * Fällt aus einem mehrwertigen Feld ein Wert weg (und kommt ein anderer hinzu), steht der Entzug aus: Der Auftrag bleibt offen,
     * bis das Lesen ihn nicht mehr zeigt. Das Ziel-Double führt die Differenz; kein Ziel im Repo liefert `ATTRIBUTE`.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec PROV-E2E-022 Ausgang bei ausstehendem Entzug
     */
    @Test
    fun `PROV-E2E-022 fällt aus einem mehrwertigen Feld ein Wert weg, bleibt der Auftrag offen, bis der Wegfall verifiziert ist`() {
        failingAssignWith(attribute(old = listOf("a", "b"), new = listOf("a", "c")))

        assertOpen(OrderState.RETRYABLE)

        target.extraDifferences = emptyList()
        later()
        auditorWorker.runOnce()

        assertEndedWith("TARGET_DEFINITION_MISSING")
    }

    /**
     * Eine Differenz, die allein Werte hinzufügt, ist kein Entzug: Der Auftrag endet mit dem Grund der neuen Zuordnung.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `PROV-E2E-022 fügt die Differenz eines Felds allein Werte hinzu, ist sie kein Entzug und der Auftrag endet`() {
        failingAssignWith(attribute(old = listOf("a"), new = listOf("a", "b")))

        assertEndedWith("TARGET_DEFINITION_MISSING")
    }
}
