package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Urheber der eigenen Einträge, die über ein berechnetes Attribut in O eingehen, und wann der Kern danach fragt. */
internal class CalculatedInputCausesTest : CalculationInputsFixture() {
    private val p4 = actor("p4", UUID(0, 4))
    private val revoke = assign("entzug", identity, roleId, END_ASSIGNMENT, "halt")

    /** Antworten der Abfrage zu `berechnet`: einstufig, zweistufig und über ein Attribut eines anderen Typs. */
    private val stages = listOf<(Set<String>) -> Set<String>>(
        entering,
        { if ("berechnet" in it) it + "zwischen" + "angabe" else it },
        { if ("berechnet" in it) it + "marke" + "angabe" else it },
    )

    private val openAndCalculated =
        Expr.Call("and", listOf(equal("label", "3"), equal("berechnet", "$role")))

    /** Stellt die Auswertung je Regelschritt; für [openAndCalculated] trägt auch die Regel im Paket die Bedingung. */
    private fun read(conditions: Map<String, Expr>) {
        this.conditions = conditions
        ruleCondition = call("and", call("eq", attr("label"), lit("3")), call("eq", attr("berechnet"), lit("$role")))
            .takeIf { openAndCalculated in conditions.values }
        redefine()
    }

    private fun granted(id: UUID) {
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals(1, applied.size)
        assertFalse(p2 in authors())
    }

    private fun denied(id: UUID) {
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyList<Any>(), applied)
        assertTrue(p2 in authors())
        assertEquals(ProcessKernel.FAILED, instance(id).status)
    }

    /**
     * Die Auswertung der Frage scheitert; ohne Frage endet der Schritt wie ohne diese Abfrage.
     *
     * @spec SPEC-457 Nr. 6 i) (1) ohne Frage
     */
    @Test
    fun `ohne entscheidenden Eintrag an einer ungelesenen Position fragt der Kern nicht`() {
        answer = { error("gefragt: $it") }
        val fixed = assign("vergeben", identity, uuid(role), next = "halt")
        steps = process(grant)
        val fresh = first("berechnet" to "$role")
        granted(fresh)
        clear()
        val cases = listOf<() -> UUID>(
            { own(grant).also { store(it, "original_state" to null) } },
            { own(fixed) },
            { own(assign("vergeben", identity, call("coalesce", attr("berechnet"), attr("angabe")), next = "halt"),
                author = causes(p1, p3)) },
            { own(grant, author = causes(p1)) },
            { own(assign("vergeben", identity, call("coalesce", attr("berechnet"), attr("marke")), next = "halt"),
                author = causes(p1, p4)).also { id ->
                storeEntries(id, entries(id) + entries(id).single().copy(attributeId = "marke"))
            } },
        )
        for (case in cases) {
            reset()
            granted(case())
            assertEquals(emptyList<Set<String>>(), asked)
        }
    }

    /** @spec SPEC-457 Nr. 6 i) (1) Frage bei einer weiteren Person und bei unbekannter Herkunft */
    @Test
    fun `aendert der ungelesene Eintrag die Urheber, fragt der Kern`() {
        for (author in listOf(causes(p1, p4), unknown)) {
            reset()
            val id = own(grant, author = author)
            assertEquals(StepOutcome.STEPPED, stepAssign(id))
            assertEquals(listOf(setOf("berechnet")), asked)
            assertEquals(author.actors, authors())
            assertEquals(author.unknown, contexts.single().causes.unknown)
        }
    }

    /** @spec SPEC-457 Nr. 6 i) jeder andere Fehler behält seine Folge */
    @Test
    fun `ein anderer Fehler der Frage zaehlt als Versuch`() {
        val id = own(grant)
        answer = { throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
        val before = instance(id)
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1 to 0L, instance(id).stepAttempts.toInt() to instance(id).stepDeferrals)
        assertEquals(before.originalState, instance(id).originalState)
        assertEquals(0, applied.size + counted.size)
    }

    /**
     * Die Neuberechnung nach dem eigenen Schreiben ist offen oder mit den Urhebern des Eintrags fertig.
     *
     * @spec SPEC-401 Nr. 4 a) (3) Urheber über berechnete Attribute am Befehlsfeld
     * @spec SPEC-401 Nr. 4 h) erstens über ein berechnetes Attribut
     */
    @Test
    fun `ein Befehlsfeld mit dem berechneten Attribut zaehlt den Urheber der Angabe`() {
        for (done in listOf(false, true)) {
            for (stage in stages) {
                reset()
                val id = own(grant)
                if (done) recalculated("$otherRole", p1, p2)
                answer = stage
                denied(id)
            }
            reset()
            val id = own(grant)
            if (done) recalculated("$otherRole", p1, p2)
            answer = unrelated
            granted(id)
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (3) Urheber über berechnete Attribute an der Regel eines BRANCH */
    @Test
    fun `die Regel einer Verzweigung mit dem berechneten Attribut zaehlt den Urheber der Angabe`() {
        conditions = mapOf("frage" to equal("berechnet", "$role"))
        val fixed = assign("vergeben", identity, uuid(role), next = "halt")
        val route = arrayOf(rule("frage"), branch("frage", "vergeben", "behalten"), fixed, keep)
        for (stage in stages) {
            reset()
            val id = own(*route)
            steps(id)
            answer = stage
            denied(id)
        }
        reset()
        val id = own(*route)
        steps(id)
        answer = unrelated
        granted(id)
    }

    /** @spec SPEC-401 Nr. 4 a) (3) der Eintrag eines daraus geschriebenen Felds trägt den Urheber weiter */
    @Test
    fun `ein Feld aus dem berechneten Attribut gibt den Urheber im naechsten Eintrag weiter`() {
        val route = arrayOf(update("merken", "notiz" to roleId),
            assign("vergeben", identity, attr("notiz"), next = "halt"))
        for (stage in stages) {
            reset()
            val id = own(*route)
            answer = stage
            steps(id)
            assertTrue(p2 in entries(id).last().causes.actors)
            applied.clear()
            denied(id)
        }
        reset()
        val id = own(*route)
        answer = unrelated
        steps(id)
        assertFalse(p2 in entries(id).last().causes.actors)
        applied.clear()
        granted(id)
    }

    /**
     * `label` ist auf O offen. Den Entzug liest das berechnete Attribut als Feld, als weitere Regel oder in der
     * offenen Regel selbst.
     *
     * @spec SPEC-401 Nr. 4 a) (3) und (5) Urheber über berechnete Attribute am möglichen Entzug
     */
    @Test
    fun `bei offener Position zaehlt der moegliche Entzug den Urheber der Angabe`() {
        rejected += "p4"
        val open = equal("label", "3")
        val known = equal("berechnet", "$role")
        val fixed = assign("entzug", identity, uuid(role), END_ASSIGNMENT, "halt")
        val single = arrayOf(rule("frage"), branch("frage", "entzug", "behalten"))
        val double = arrayOf(rule("frage"), rule("zweite"), branch("frage", "weiter", "behalten"),
            branch("zweite", "entzug", "behalten", "weiter"))
        for ((conditions, route) in listOf(
            mapOf("frage" to open) to arrayOf(*single, revoke, keep),
            mapOf("frage" to openAndCalculated) to arrayOf(*single, fixed, keep),
            mapOf("frage" to open, "zweite" to known) to arrayOf(*double, fixed, keep),
        )) for (stage in stages + unrelated) {
            reset()
            read(conditions)
            val id = ownOpen(*route, author = causes(p1, p4), changedBy = p2)
            steps(id, conditions.size)
            clear()
            answer = stage
            if (stage === unrelated) {
                steps(id)
                assertEquals(Candidate.O to Reason.REVOKED_IN_DOUBT,
                    selections().last().processSelection?.let { it.candidate to it.basisReason })
                assertFalse(p4 in authors())
            } else {
                assertEquals(StepOutcome.FAILED, stepAssign(id))
                assertEquals("entzug", contexts.single().stepId)
                assertTrue(p4 in authors())
                assertEquals(emptyList<Any>(), applied)
            }
        }
    }

    /**
     * `label` ist auf O offen, und N wählt den Befehl. Das berechnete Attribut liest die offene Regel selbst, eine
     * weitere Regel oder ein Feld des Befehls.
     *
     * @spec SPEC-401 Nr. 4 a) (3) Satz 1 Urheber über berechnete Attribute am Eintrag bei offenem Weg
     */
    @Test
    fun `bei offener Position traegt der Eintrag den Urheber der Angabe weiter`() {
        val open = equal("label", "3")
        val known = equal("berechnet", "$role")
        val single = arrayOf(rule("frage"), branch("frage", "behalten", "merken"))
        val double = arrayOf(rule("frage"), rule("zweite"), branch("frage", "behalten", "weiter"),
            branch("zweite", "merken", "behalten", "weiter"))
        val fixed = update("merken", "notiz" to lit("x"), next = "halt")
        for ((conditions, route) in listOf(
            mapOf("frage" to openAndCalculated) to arrayOf(*single, fixed, keep),
            mapOf("frage" to open, "zweite" to known) to arrayOf(*double, fixed, keep),
            mapOf("frage" to open) to arrayOf(*single, update("merken", "notiz" to roleId, next = "halt"), keep),
        )) for (stage in stages + unrelated) {
            reset()
            read(conditions)
            val id = ownOpen(*route)
            steps(id, conditions.size)
            answer = stage
            steps(id)
            val entry = entries(id).last()
            assertEquals("notiz", entry.attributeId)
            assertEquals(stage !== unrelated, p2 in entry.causes.actors)
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (3) Satz 3 N zählt keine Einträge, auch nicht nach Durchläufen ohne Antwort */
    @Test
    fun `der gesperrte Stand zaehlt den Eintrag nicht`() {
        for (waited in listOf(false, true)) {
            reset()
            val id = own(grant)
            recalculated("$otherRole", p3)
            if (waited) {
                answer = { throw unloaded() }
                repeat(3) { retry(id) }
                due(id)
                clear()
            }
            answer = entering
            steps(id)
            assertEquals(Candidate.N, selections().single().processSelection?.candidate)
            assertEquals(causes(p1, p3), contexts.single().causes)
            assertEquals(TypedValue.Text("$otherRole"), applied.single()["roleId"])
        }
        reset()
        conditions = mapOf("frage" to equal("berechnet", "$role"))
        val id = own(rule("frage"), branch("frage", "vergeben", "behalten"), grant, keep)
        steps(id)
        assertFalse(p2 in instance(id).results.single().causeSet().actors)
    }
}
