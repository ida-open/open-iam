package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.Event
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.Event.LOOKUP
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.Event.PLAIN
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.Event.SEAL
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.Event.TOKEN
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.State
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymWorld.Companion.form
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

/** Neue Werte pseudonymisierter Attribute im Prozessschritt: Wahl, Wiederholung, Versuch und Rückgriff. */
class ProcessPseudonymStepTest {
    /** Der Auftrag nennt „erster“, eine fremde Änderung danach „zweiter“; damit wirkt der spätere Stand. */
    private fun changed(
        attribute: String = "pin", maxAttempts: Int = 8, transactionAttempts: Int = 5, checking: Boolean = true,
        ending: Boolean = true,
        before: ProcessPseudonymKernelWorld.() -> Unit = {},
    ) = ProcessPseudonymKernelWorld(attribute, maxAttempts, transactionAttempts, checking, ending = ending).apply {
        before()
        order("erster")
        foreign("zweiter")
    }

    /** Der Schritt endete als gescheiterter Versuch [attempts] ohne Zustand am Ziel und im Tresor. */
    private fun ProcessPseudonymKernelWorld.assertNoEffect(
        attempts: Long, state: State, what: String, deferrals: Long = 0,
    ) {
        assertEquals(State("setzen", "RUNNING", attempts, deferrals), state, what)
        assertEquals(1L to "vorher", world.current(target).version to written(), what)
        val clear = world.pseudonyms.entries(TENANT).filter { it.context.attributeId == "pin" }.map(world::opened)
        assertFalse(clear.any { it in setOf("erster", "zweiter", "dritter") }, "$what $clear")
        assertEquals(emptyList<Any>(), selections(), what)
    }

    /**
     * Ein Konflikt an Siegelzeile, Suchschlüssel oder Token wiederholt den ganzen Schritt einmal. Ändert eine andere
     * Transaktion nach dem ersten Durchlauf den Auftrag, wählt die Wiederholung diesen Stand und schreibt seinen Wert.
     *
     * @spec SPEC-401 Nr. 3 b) · Wiederholung des ganzen Schritts samt Wahl
     * @spec SPEC-237 Nr. 4
     */
    @Test
    fun `ein Konflikt der Pseudonymisierung wiederholt den Schritt samt Wahl`() {
        for (cause in listOf(SEAL, LOOKUP, TOKEN)) {
            val world = changed()
            world.script += cause
            world.afterRollback = { world.foreign("dritter") }

            assertEquals(State("beenden", "RUNNING", 0), world.advance(), "$cause")

            assertEquals(listOf("zweiter", "dritter"), world.prepared, "$cause")
            assertEquals(2L to "dritter", world.world.current(world.target).version to world.written(), "$cause")
            assertEquals(1L, world.world.entry(world.target, "pin").refCount, "$cause")
            assertEquals(listOf(Reason.FOREIGN_CHANGE to Candidate.N), world.selections(), "$cause")
        }
    }

    /**
     * Alle Ursachen teilen sich die eine Wiederholung: Nach dem zweiten Konflikt, gleich welcher Ursache, endet der
     * Schritt nach zwei Durchläufen ohne Teilzustand und ohne gezählten Versuch; der nächste Aufruf wirkt.
     *
     * @spec SPEC-237 Nr. 4 · gemeinsame Wiederholung
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-124
     */
    @Test
    fun `der zweite Konflikt gleich welcher Ursache wiederholt ohne Versuch`() {
        for (first in listOf(SEAL, LOOKUP, TOKEN)) for (second in listOf(SEAL, LOOKUP, TOKEN)) {
            val world = changed()
            world.script += listOf(first, second)
            world.assertNoEffect(0, world.advance(), "$first $second", deferrals = 1)
            assertEquals(listOf("zweiter", "zweiter"), world.prepared, "$first $second")

            assertEquals(State("beenden", "RUNNING", 0), world.advance(), "$first $second")
            assertEquals("zweiter", world.written(), "$first $second")
        }
    }

    /**
     * Ein gewöhnlicher Konflikt nach oder vor dem der Pseudonymisierung folgt der allgemeinen Regel: Der dritte
     * Durchlauf wirkt. Alle Durchläufe zählen gegen dieselbe Höchstzahl.
     *
     * @spec SPEC-237 Nr. 4 · jeder andere Fehler
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `ein gewöhnlicher Konflikt neben dem der Pseudonymisierung wiederholt weiter`() {
        for (order in listOf(listOf(SEAL, PLAIN), listOf(PLAIN, SEAL))) {
            val world = changed()
            world.script += order
            assertEquals(State("beenden", "RUNNING", 0), world.advance(), "$order")
            assertEquals(3 to "zweiter", world.prepared.size to world.written(), "$order")

            val limited = changed(transactionAttempts = 2)
            limited.script += order
            limited.assertNoEffect(1, limited.advance(), "$order begrenzt")
            assertEquals(2, limited.prepared.size, "$order begrenzt")
        }
    }

    /**
     * Fällt der erste Konflikt der Pseudonymisierung in den letzten erlaubten Durchlauf, folgt kein weiterer.
     *
     * @spec SPEC-237 Nr. 4 · erster Konflikt im letzten Durchlauf
     */
    @Test
    fun `der erste Konflikt im letzten erlaubten Durchlauf wiederholt nicht`() {
        for (cause in listOf(SEAL, LOOKUP, TOKEN)) for (runs in listOf(1, 5)) {
            val world = changed(transactionAttempts = runs)
            world.script += List<Event>(runs - 1) { PLAIN } + cause
            world.assertNoEffect(1, world.advance(), "$cause $runs")
            assertEquals(runs, world.prepared.size, "$cause $runs")
        }
    }

    /**
     * Ein beim Ziehen vergebenes Token ersetzt der Schritt im selben Durchlauf; wird es erst nach der Vorbereitung
     * vergeben, läuft er einmal neu und zieht ein neues.
     *
     * @spec SPEC-237 Nr. 4 · Kollision in `propose` und in `record`
     */
    @Test
    fun `ein vergebenes Token ersetzt der Durchlauf oder die Wiederholung`() {
        val random = ProcessPseudonymKernelWorld::token
        val drawn = changed()
        drawn.world.pseudonyms.keys.random += random(8)
        drawn.world.create("pin" to "belegt")
        drawn.world.pseudonyms.keys.random += listOf(random(8), random(9))
        drawn.advance()
        assertEquals(1 to ProcessPseudonymKernelWorld.encoded(9),
            drawn.prepared.size to drawn.world.form(drawn.target, "pin"))

        val taken = changed()
        taken.script += TOKEN
        taken.afterRollback = { taken.world.pseudonyms.keys.random += random(9) }
        taken.advance()
        assertEquals(2 to ProcessPseudonymKernelWorld.encoded(9),
            taken.prepared.size to taken.world.form(taken.target, "pin"))
    }

    /**
     * Schreibt eine andere Transaktion zwischen Vorbereitung und Anwenden denselben Klartext an ein anderes Objekt,
     * prüft der Schritt neu, mit der Form des fremden Eintrags; der Wächter, der Verschiedenheit verlangt, weist ab.
     *
     * @spec SPEC-401 Nr. 3 b) · neue Prüfung in der Wiederholung
     * @spec SPEC-236 Nr. 1
     */
    @Test
    fun `die erneute Prüfung mit fremder Form lässt allein mit ausstehendem Entzug aus`() {
        for (ending in listOf(false, true)) checkRejection(ending)
    }

    private fun checkRejection(ending: Boolean) {
        val world = changed(ending = ending)
        val peer = world.world.create("title" to "verbunden")
        fun form() = (world.world.current(peer).properties["pin"] as? PseudonymizedValue)?.form
        world.steps.verdict = { change ->
            val planned = change.objects.single().form("pin")
            MutationVerdict.Reject(ErrorCode.VALIDATION_RULE_REJECTED)
                .takeIf { planned != null && planned == form() }
        }
        world.beforeApply = {
            world.beforeApply = {}
            world.world.update(peer, "pin" to "zweiter")
        }
        val expected = if (ending) State("beenden", "RUNNING", 0) else State("setzen", "RUNNING", 1)
        assertEquals(expected, world.advance())
        assertEquals(listOf("zweiter", "zweiter"), world.prepared)
        assertEquals(1L to "vorher", world.world.current(world.target).version to world.written())
        assertEquals(1L to "zweiter", world.world.entry(peer, "pin").let { it.refCount to world.world.opened(it) })
        assertNotNull(form())
        assertEquals(form(), world.steps.guarded.last().objects.single().form("pin"))
        if (ending) {
            assertEquals(listOf(Reason.REJECTED_FALLBACK to Candidate.O), world.selections())
            assertEquals("COMPLETED", world.advance().status)
            assertEquals(1, world.ended)
        } else assertEquals(emptyList<Any>(), world.selections())
    }

    /**
     * R1 und R7. Am anderen Objekt bleibt auch die Änderung von Hand erhalten.
     * @spec SPEC-401 Nr. 4 k) (2) Eindeutigkeit am gewöhnlichen, stabilen und rückführbaren Feld.
     */
    @Test
    fun `ein vergebener Wert lässt das Ziel und den Tresor unverändert`() {
        for (attribute in listOf("slug", "mail", "phone")) for (manual in listOf(false, true)) {
            val world = changed(attribute) { this.world.create(attribute to "zweiter") }
            if (manual) assertEquals(2L, world.world.update(world.target, attribute to "vonhand"))
            val entries = world.world.entries()
            val before = world.world.current(world.target)
            assertEquals(State("beenden", "RUNNING", 0), world.advance(), attribute)
            assertEquals(listOf("zweiter"), world.prepared, attribute)
            assertEquals(listOf(Reason.REJECTED_FALLBACK to Candidate.O), world.selections(), attribute)
            assertEquals(before, world.world.current(world.target), attribute)
            assertEquals(entries, world.world.entries(), attribute)
            assertEquals("COMPLETED", world.advance().status, attribute)
            assertEquals(1, world.ended, attribute)
        }
    }

    /**
     * Meldet der Tresor den Ausfall der Datenhaltung, ist der Durchlauf ein gescheiterter Versuch ohne Rückgriff, ohne
     * Ereignis und ohne Teilzustand. Danach wirkt der Schritt einmal; bis zur Höchstzahl endet die Instanz `FAILED`.
     *
     * @spec SPEC-401 Nr. 3 e) · Ausfall der Datenhaltung
     * @spec SPEC-236 Nr. 8
     */
    @Test
    fun `ein Ausfall der Datenhaltung im Tresor ist ein gescheiterter Versuch`() {
        for (operation in listOf("find", "insert")) {
            val world = changed(maxAttempts = 3)
            val faults = world.world.pseudonyms.vault.faults
            faults.fail(TENANT, operation, 2) { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
            for (attempt in 1L..2L) world.assertNoEffect(attempt, world.advance(), "$operation $attempt")
            assertEquals(State("beenden", "RUNNING", 0), world.advance(), operation)
            assertEquals(List(3) { "zweiter" }, world.prepared, operation)
            assertEquals(2L to "zweiter", world.world.current(world.target).version to world.written(), operation)

            val exhausted = changed(maxAttempts = 2)
            exhausted.world.pseudonyms.vault.faults
                .fail(TENANT, operation, 9) { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
            exhausted.advance()
            assertEquals(State("setzen", "FAILED", 2), exhausted.advance(), operation)
            assertEquals(List(2) { "zweiter" }, exhausted.prepared, operation)
            assertEquals("vorher", exhausted.written(), operation)
            for (each in listOf(world, exhausted)) assertEquals(
                emptyList<Any>(), each.world.fixture.state.audit.filter { it.outcome == "REJECTED" }, operation,
            )
        }
    }

    /**
     * Fällt der Siegelschlüssel oder der Tresor beim Vorbereiten oder beim Anwenden aus, weicht der Schritt nicht auf
     * die Ereignisgrundlage aus und hinterlässt keinen Zustand; danach wirkt der spätere Stand einmal.
     *
     * @spec SPEC-401 Nr. 3 b) · Ausfall ohne Rückgriff
     * @spec SPEC-124
     */
    @Test
    fun `ein Ausfall der Pseudonymisierung führt nicht auf die Ereignisgrundlage`() {
        for (operation in listOf("activeKeyId-VAULT", "find", "seal", "insert")) {
            val world = changed()
            val pseudonyms = world.world.pseudonyms
            val before = world.world.effects()
            val faults = if (operation in listOf("find", "insert")) pseudonyms.vault.faults else pseudonyms.keys.faults
            faults.fail(TENANT, operation) { IllegalStateException("aus") }
            assertEquals(State("setzen", "RUNNING", 0, 1), world.advance(), operation)
            assertEquals(listOf("zweiter"), world.prepared, operation)
            assertEquals(before, world.world.effects(), operation)
            assertEquals(emptyList<Any>(), world.selections(), operation)

            assertEquals(State("beenden", "RUNNING", 0), world.advance(), operation)
            assertEquals(2L to "zweiter", world.world.current(world.target).version to world.written(), operation)
        }
    }

    /**
     * Eine beschädigte gespeicherte Form ist kein eigener Fall: Der Schritt wiederholt über die erlaubten Versuche
     * hinaus ohne Versuch und wirkt nach der Berichtigung einmal.
     *
     * @spec SPEC-124
     */
    @Test
    fun `eine beschädigte gespeicherte Form wiederholt ohne Versuch`() {
        val world = changed(maxAttempts = 2) { this.world.create("pin" to "zweiter") }
        world.world.pseudonyms.vault.bound = {
            VaultEntry(it.context, it.token, emptyList(), it.sealKeyId, it.sealed, it.refCount)
        }
        for (run in 1L..4L) assertEquals(State("setzen", "RUNNING", 0, run), world.advance(), "$run")
        assertEquals("vorher", world.written())
        world.world.pseudonyms.vault.bound = { it }
        assertEquals(State("beenden", "RUNNING", 0), world.advance())
        assertEquals(2L to "zweiter", world.world.current(world.target).version to world.written())
        assertEquals(State("beenden", "COMPLETED", 0), world.advance().copy(step = "beenden"))
        world.advance()
        assertEquals(1, world.ended)
    }

    /**
     * Trägt der spätere Stand einen vergebenen Wert, der der auslösenden Person nützt, wirkt die Ereignisgrundlage
     * wie bei einem freien Wert mit demselben Vorteil, und der nächste Schritt beendet die Rolle.
     *
     * @spec SPEC-401 Nr. 4 d) · Vorrang des eigenen Vorteils vor der Eindeutigkeit
     */
    @Test
    fun `ein vergebener Wert mit eigenem Vorteil hält die Ereignisgrundlage nicht auf`() {
        for (attribute in listOf("slug", "mail", "phone")) for (taken in listOf(true, false)) {
            val what = "$attribute $taken"
            val world = changed(attribute) {
                if (taken) this.world.create(attribute to "zweiter")
                else this.world.create("title" to "unbeteiligt")
            }
            val entries = world.world.entries()
            world.steps.advantage = { world.prepared.last() == "zweiter" }

            assertEquals(State("beenden", "RUNNING", 0), world.advance(), what)

            assertEquals(listOf("zweiter", "erster"), world.prepared, what)
            assertEquals(listOf(Reason.OWN_ADVANTAGE_FALLBACK to Candidate.O), world.selections(), what)
            if (attribute == "mail") {
                val checked = world.steps.checked.last()
                assertEquals(checked.form("mail"), world.world.form(world.target, "mail"), what)
            } else assertEquals("erster", world.written(), what)
            val added = world.world.entries() - entries.toSet()
            assertEquals(if (attribute == "phone") 1 else 0, added.count { "phone" in "${it.first()}" }, what)
            world.advance()
            assertEquals(1 to "COMPLETED", world.ended to world.state().status, what)
        }
    }

    /**
     * Fällt die Prüfung eigener Vorteile bei einem vergebenen Wert aus oder ist sie bei aktivem Modell nicht gebunden,
     * bleibt es bei einer Wiederholung ohne gezählten Versuch und ohne Rückgriff.
     *
     * @spec SPEC-401 Nr. 4 d) · Ausfall der Prüfung vor der Eindeutigkeit
     * @spec SPEC-401 Nr. 3 e) (3)
     */
    @Test
    fun `der Ausfall der Vorteilsprüfung zählt auch bei vergebenem Wert keinen Versuch`() {
        for (attribute in listOf("slug", "mail", "phone")) {
            for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED, null)) {
                val what = "$attribute $code"
                val world = changed(attribute, checking = code != null) { this.world.create(attribute to "zweiter") }
                world.steps.unavailable = code
                if (code == null) {
                    world.world.fixture.model = RuleStandContent(RuleStand("policy", "1", "sha256:policy", 1), "{}")
                }
                val before = world.world.effects()
                assertEquals(State("setzen", "RUNNING", 0, 1), world.advance(), what)
                assertEquals(listOf("zweiter"), world.prepared, what)
                assertEquals(before, world.world.effects(), what)
                assertEquals(emptyList<Any>(), world.selections(), what)
            }
        }
    }
}
