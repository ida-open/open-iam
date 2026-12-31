package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Companion.CHECK
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Companion.DEPARTMENT
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Companion.attribute
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Companion.text
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Kind
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.State
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Trigger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Validierungen im Prozessschritt: Versuch, Rückgriff auf den Stand des Ereignisses, `FAILED` und Aufzeichnung, je Fall
 * mit dem Objekt- und dem Relationsbefehl. `offen` ist überall zugelassen.
 */
internal class ProcessValidationStepTest {
    private val done = State("beenden", "RUNNING", 0)
    private val broken = State("setzen", "FAILED", 1)
    private fun tried(attempts: Long) = State("setzen", "RUNNING", attempts)

    private fun evaluated(vararg matched: String) = AuditEvaluation(CHECK, "1", matchedRuleIds = matched.toList())

    private val secretCheck = """{"op":"ne","args":[${attribute("secret")},${attribute("secret", "peer")}]}"""

    /**
     * N setzt den Namen des geänderten Auftrags. Nach seinem Vorteil gilt der ursprüngliche Name auch
     * für das geschützte Attribut. Nur er stimmt mit dem gespeicherten Wert des Partners überein.
     *
     * @spec SPEC-238 Nr. 1 a), c) Eine Sicht für beide Kandidaten, Formen je Änderung
     * @spec SPEC-401 Nr. 4 d) Validierung des Rückgriffs
     */
    @Test
    fun `der Rueckgriff prueft die eigenen Formen aus dem urspruenglichen Auftrag`() {
        val world = ProcessValidationKernelWorld(Kind.OBJECT, secretCheck, protectedValue = true, setSecret = true)
        world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
        world.order("erlaubt", changed = "vorteil")
        assertEquals(done, world.advance())
        assertEquals("erlaubt", world.effect())
        assertEquals(listOf(Reason.OWN_ADVANTAGE_FALLBACK to Candidate.O), world.selections())
        assertEquals(1, world.views)
        assertEquals(2, world.lookups)
    }

    /**
     * @spec SPEC-238 Nr. 1 e), f) Tatsächlicher Vergleich im Objekt- und Relationsbefehl
     * @spec SPEC-401 Nr. 4 d) Vorteil führt bei nicht entscheidbarem Vergleich zur Prüfung von O, bei Ausfall nie
     */
    @Test
    fun `nur der Ausfall verhindert die Vorteilspruefung und den Versuch`() {
        for (kind in Kind.entries) for (benefit in listOf(false, true)) for (outage in listOf(false, true)) {
            val world = ProcessValidationKernelWorld(kind, secretCheck, protectedValue = true)
            val checked = mutableListOf<String?>()
            world.judge = { name, _ ->
                checked += name
                ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { benefit && name == "vorteil" }
            }
            world.noKey = !outage
            world.offline = outage
            world.order("erlaubt", changed = "vorteil")
            val hint = "$kind benefit=$benefit outage=$outage"
            assertEquals(tried(if (outage) 0 else 1), world.advance(), hint)
            assertEquals(null, world.effect(), hint)
            assertEquals(emptyList<Any>(), world.selections(), hint)
            assertEquals(1, world.views, hint)
            assertEquals(when {
                outage -> emptyList()
                benefit -> listOf("vorteil", "erlaubt")
                else -> listOf("vorteil")
            }, checked, hint)
        }
    }

    /** Der Inhalt der Validierung passt danach nicht mehr zu ihrem Digest. */
    private fun ProcessValidationKernelWorld.corrupt() {
        val active = catalog.active.getValue(TENANT)
        active[1] = active[1].copy(canonical = active[1].canonical.replace("Denied", "Passed"))
    }

    private fun ProcessValidationKernelWorld.assertNoEffect(state: State, code: ErrorCode, what: Any) {
        assertEquals(state, advance(), "$what")
        assertEquals(null, effect(), "$what")
        assertEquals(emptyList<Any>(), selections(), "$what")
        assertEquals(code.name, events().last().reasonCode, "$what")
        assertEquals(0, ended, "$what")
    }

    /**
     * N schreibt `verboten`, das die Validierung abweist und das der auslösenden Person nützt; O schreibt `erlaubt`.
     *
     * @spec SPEC-401 Nr. 3 b) Rückgriff auf O
     * @spec SPEC-401 Nr. 4 d) der eigene Vorteil geht der Validierung vor
     * @spec SPEC-123 Ausgewertete Regeln des gewählten Kandidaten
     */
    @Test
    fun `der eigene Vorteil von N fuehrt trotz verletzter Validierung zu O und der Entzug folgt`() {
        for (kind in Kind.entries) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"))
            world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "verboten" } }
            world.order("erlaubt", changed = "verboten")

            assertEquals(done, world.advance(), "$kind")
            assertEquals("erlaubt", world.effect(), "$kind")
            assertEquals(listOf(Reason.OWN_ADVANTAGE_FALLBACK to Candidate.O), world.selections(), "$kind")
            val event = world.events().single()
            assertEquals("EXECUTED" to evaluated(), event.outcome to event.evaluations?.first(), "$kind")
            world.advance()
            assertEquals(1, world.ended, "$kind")
        }
    }

    private fun ProcessValidationKernelWorld.assertOmitted(kind: Kind, code: ErrorCode) {
        assertEquals(done, advance(), "$kind")
        assertEquals(null, effect(), "$kind")
        assertEquals(listOf(Reason.REJECTED_FALLBACK to Candidate.O), selections(), "$kind")
        assertEquals(code.name, choice().rejectedCode, "$kind")
        assertEquals(true, choice().omitted, "$kind")
        val rejections = if (code == ErrorCode.OWN_ADVANTAGE_REJECTED) listOf(code.name) else emptyList()
        assertEquals(rejections, events().map { it.reasonCode }, "$kind")
        assertEquals(0, ended)
        assertEquals("COMPLETED", advance().status)
        assertEquals(1, ended)
    }

    /**
     * Dieselbe Verletzung ohne Vorteil.
     *
     * @spec SPEC-401 Nr. 3 e) (3)
     * @spec SPEC-401 Nr. 4 k) (2)
     */
    @Test
    fun `die Verletzung auf N lässt allein mit ausstehendem Entzug aus`() {
        for (kind in Kind.entries) for (ending in listOf(false, true)) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"), ending = ending)
            world.order("erlaubt", changed = "verboten")
            if (ending) world.assertOmitted(kind, ErrorCode.VALIDATION_RULE_REJECTED) else {
                world.assertNoEffect(tried(1), ErrorCode.VALIDATION_RULE_REJECTED, kind)
                assertEquals(evaluated("r0"), world.events().single().evaluations?.first(), "$kind")
            }
        }
    }

    /**
     * Die Prüfung auf eigene Vorteile fällt an einem Befehl aus, der die Validierung verletzt.
     *
     * @spec SPEC-401 Nr. 4 d) der Ausfall der Prüfung geht der Validierung vor
     * @spec SPEC-401 Nr. 3 e) (3) kein gezählter Versuch
     */
    @Test
    fun `der Ausfall der Vorteilspruefung geht der Validierung vor und zaehlt nicht als Versuch`() {
        for (kind in Kind.entries) for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"))
            world.judge = { _, _ -> code }
            world.order("erlaubt", changed = "verboten")
            world.assertNoEffect(tried(0), code, "$kind $code")
        }
    }

    /**
     * Die Validierung liest die Abteilung; die Lesung von N scheitert, und N nützt der auslösenden Person.
     *
     * @spec SPEC-401 Nr. 4 d) der eigene Vorteil geht jedem Fehler der Auswertung vor
     */
    @Test
    fun `der eigene Vorteil von N geht auch einem Auswertungsfehler vor`() {
        for (kind in Kind.entries) {
            for (code in listOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED)) {
                val world = reading(kind)
                world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
                world.failing += code
                world.order("erlaubt", changed = "vorteil")
                assertEquals(done, world.advance(), "$kind $code")
                assertEquals(0, world.failing.size, "$kind $code")
                assertEquals("erlaubt", world.effect(), "$kind $code")
            }
        }
    }

    /**
     * Nach dem Rückgriff verletzt auch O die Validierung.
     *
     * @spec SPEC-401 Nr. 3 b) O ist vollständig geprüft
     */
    @Test
    fun `die Verletzung auf O nach dem Rückgriff lässt allein mit ausstehendem Entzug aus`() {
        for (kind in Kind.entries) for (ending in listOf(false, true)) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"), ending = ending)
            world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
            world.order("verboten", changed = "vorteil")
            if (ending) world.assertOmitted(kind, ErrorCode.VALIDATION_RULE_REJECTED)
            else world.assertNoEffect(tried(1), ErrorCode.VALIDATION_RULE_REJECTED, kind)
        }
    }

    /**
     * Die Lesung der Validierung endet an N mit dem Ausfall der Pseudonymisierung, und N nützt der auslösenden Person.
     *
     * @spec SPEC-401 Nr. 4 d) der Ausfall der Pseudonymisierung geht dem eigenen Vorteil vor
     */
    @Test
    fun `der Ausfall der Pseudonymisierung an N fuehrt nicht zu O`() {
        for (kind in Kind.entries) {
            val world = reading(kind)
            world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
            world.failing += ErrorCode.PSEUDONYMIZATION_UNAVAILABLE
            world.order("erlaubt", changed = "vorteil")
            assertEquals("setzen", world.advance().step, "$kind")
            assertEquals(null, world.effect(), "$kind")
            assertEquals(emptyList<Any>(), world.selections(), "$kind")
        }
    }

    /**
     * Ein Auslöser ohne Standwahl führt den Befehl über `execute` aus.
     *
     * @spec SPEC-461 Nr. 3 a) gleich auf welchem Weg der Befehl läuft
     */
    @Test
    fun `ohne Standwahl gilt dieselbe Validierung`() {
        for (kind in Kind.entries) for (value in listOf("erlaubt", "verboten")) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"), trigger = Trigger.RELATION)
            world.order(value)
            if (value == "erlaubt") {
                assertEquals(done, world.advance(), "$kind")
                assertEquals("erlaubt", world.effect(), "$kind")
            } else world.assertNoEffect(tried(1), ErrorCode.VALIDATION_RULE_REJECTED, kind)
        }
    }

    /**
     * Die Abteilung heißt `gesperrt`. Ohne Änderung endet der Schritt nach dem zweiten von zwei Versuchen; heißt sie
     * vor dem zweiten anders, wirkt dieser genau einmal. Erst die Wirkung zeichnet den Befehl auf.
     *
     * @spec SPEC-401 Nr. 3 e) Wiederholung nach `retryPolicy`, keine Aufzeichnung der Abweisung
     */
    @Test
    fun `eine Verletzung ueber alle Versuche endet FAILED und eine behobene wirkt einmal`() {
        for (kind in Kind.entries) for (repaired in listOf(false, true)) {
            val world = reading(kind, maxAttempts = 2)
            world.rename("gesperrt")
            world.order("erlaubt")
            world.assertNoEffect(tried(1), ErrorCode.VALIDATION_RULE_REJECTED, kind)
            if (repaired) world.rename("frei")
            val recorded = world.recorded()
            if (repaired) {
                assertEquals(done, world.advance(), "$kind")
                assertEquals("erlaubt" to recorded + 1, world.effect() to world.recorded(), "$kind")
                assertEquals(listOf("REJECTED", "EXECUTED"), world.events().map { it.outcome }, "$kind")
            } else {
                assertEquals("FAILED", world.advance().status, "$kind")
                assertEquals(null to recorded, world.effect() to world.recorded(), "$kind")
                assertEquals(listOf("REJECTED", "REJECTED"), world.events().map { it.outcome }, "$kind")
            }
        }
    }

    /**
     * Das Paket der Validierung lädt nicht, und N nützt der auslösenden Person.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-401 Nr. 4 d) allein `OWN_ADVANTAGE_REJECTED` führt zu O
     */
    @Test
    fun `ein nicht ladbarer Regelstand erfasst seine Abweisung und fuehrt nicht zu O`() {
        for (kind in Kind.entries) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"))
            world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
            world.order("erlaubt", changed = "vorteil")
            world.corrupt()
            assertEquals("setzen", world.advance().step, "$kind")
            assertEquals(null, world.effect(), "$kind")
            assertEquals(emptyList<Any>(), world.selections(), "$kind")
            assertEquals(listOf(CHECK), world.loadRejections(), "$kind")
        }
    }

    /**
     * Wie zuvor, aber O führt über `BRANCH` am Befehl vorbei und lädt den Regelstand der Validierung nicht.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-401 Nr. 4 d) allein `OWN_ADVANTAGE_REJECTED` führt zu O
     */
    @Test
    fun `ein nicht ladbarer Regelstand fuehrt auch nicht zu einem O, dessen Weg den Befehl auslaesst`() {
        for (kind in Kind.entries) {
            val world = ProcessValidationKernelWorld(kind, kind.writes("verboten"), only = "vorteil")
            world.judge = { name, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { name == "vorteil" } }
            world.order("erlaubt", changed = "vorteil")
            assertEquals(tried(0), world.advance(), "$kind")
            world.corrupt()
            assertEquals(tried(1), world.advance(), "$kind")
            assertEquals(null, world.effect(), "$kind")
            assertEquals(emptyList<Any>(), world.selections(), "$kind")
            assertEquals(listOf(CHECK), world.loadRejections(), "$kind")
        }
    }

    /**
     * Die fremde Person gab der Abteilung einen Namen, mit dem die Validierung N und O zulässt, und jede Änderung nützt
     * ihr: Beide Kandidaten enden an ihrem Vorteil.
     *
     * @spec SPEC-402 Nr. 7 f) die Validierungen
     * @spec SPEC-401 Nr. 3 e) (3) `OWN_ADVANTAGE_REJECTED` ist endgültig
     */
    @Test
    fun `die eigene Begünstigung auf beiden Ständen endet ohne Entzug endgültig`() {
        for (kind in Kind.entries) for (ending in listOf(false, true)) {
            val world = reading(kind, ending = ending)
            world.judge = { _, actors ->
                ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { actors.any { it.principalId == "abteilung" } }
            }
            world.rename("gesperrt")
            world.order("erlaubt", changed = "anders")
            world.rename("frei", by = "abteilung")
            if (ending) world.assertOmitted(kind, ErrorCode.OWN_ADVANTAGE_REJECTED)
            else world.assertNoEffect(broken, ErrorCode.OWN_ADVANTAGE_REJECTED, kind)
        }
    }

    /** Die Validierung weist ab, solange die Abteilung `gesperrt` heißt. */
    private fun reading(kind: Kind, maxAttempts: Int = 3, ending: Boolean = true) = ProcessValidationKernelWorld(kind,
        """{"op":"eq","args":[${attribute("name", DEPARTMENT)},${text("gesperrt")}]}""",
        maxAttempts = maxAttempts, ending = ending)
}
