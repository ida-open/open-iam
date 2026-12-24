package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Urheber jedes Stands, den eine Validierung am Prozessbefehl liest, gehen in den Rechtevergleich und in die
 * Wirkung ein. P löst aus, U und V sind weitere Personen. Der Artikel gehört zur Abteilung Z, deren `blank` die Regel
 * liest.
 */
internal class ProcessValidationCausesTest : ProcessValidationFixture() {
    private val stored = seed("article", 1, "blank" to no())
    private val z = seed("unit", 2, "blank" to no())
    private val other = seed("unit", 3, "blank" to no())
    private val department = link("department", stored, z, 1)
    private val reviewer = link("reviewers", stored, z, 2)
    private val open = call("exists", attr("blank", "department"))
    private val score = "score" to TypedValue.Integer(1)

    /** Je Handler ein Befehl, der keinen Stand der Regeln schreibt; `DELETE_RELATION` dazu. */
    private fun commands() = listOf(update(stored, score), relate("reviewers", stored, other),
        unrelate("reviewers", stored, z))

    /** Jeder Befehl aus [commands] endet am Vorteil von U, der als Handelnder zählt. */
    private fun advantageOfU(commands: List<Command> = commands()) {
        beneficiary = U
        for (command in commands) {
            rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED)
            assertEquals(setOf(P, U), judged.last().toSet(), "$command")
        }
    }

    /**
     * U schrieb den Wert von Z, mit dem die Validierung nicht abweist.
     *
     * @spec SPEC-402 Nr. 7 f) die Validierungen
     * @spec SPEC-401 Nr. 2
     */
    @Test
    fun `der Urheber eines ueber einen Pfad gelesenen Werts zaehlt beim eigenen Vorteil`() {
        wrote(z.position("blank"), U)
        activate("check", "1", attr("blank", "department"))
        advantageOfU()
    }

    /**
     * Wie zuvor, begünstigt ist V: Der Befehl wirkt, und Ereignis, geschriebener Stand und Kantenmenge führen U.
     *
     * @spec SPEC-402 Nr. 7 c) (3) und e)
     */
    @Test
    fun `die Urheber der gelesenen Werte stehen an Ereignis und geschriebenem Stand`() {
        wrote(z.position("blank"), U)
        activate("check", "1", attr("blank", "department"))
        beneficiary = V
        for (command in commands()) {
            applied(command)
            assertEquals(setOf(P, U), state.outbox.last().second.causes.actors.map { it.copy(checked = false) }.toSet())
        }
        assertEquals(setOf(P, U), causesOf(stored.position("score")).actors)
        assertEquals(setOf(P, U), causesOf(stored.edges("reviewers")).actors)
    }

    /**
     * Der Artikel hat keine Abteilung, weil U sie entfernte; die Regel verbietet eine und trifft nicht zu.
     *
     * @spec SPEC-402 Nr. 7 f) auch eine leere Kantenmenge, gleich ob die Validierung zutrifft
     */
    @Test
    fun `der Urheber einer leeren Kantenmenge zaehlt`() {
        rows.remove(department.relationId)
        wrote(stored.edges("department"), U)
        activate("check", "1", open)
        advantageOfU()
    }

    /**
     * Die Urheber des Werts von Z sind unbekannt. Allein das Entfernen wirkt und trägt `unknown` weiter.
     *
     * @spec SPEC-402 Nr. 8
     */
    @Test
    fun `mit unbekannten Urhebern eines gelesenen Stands wirkt allein DELETE_RELATION`() {
        wrote(z.position("blank"), unknown = true)
        activate("check", "1", attr("blank", "department"))
        for (command in listOf(update(stored, score), relate("reviewers", stored, other),
            replace("reviewers", stored, z, other))) rejected(command, ErrorCode.CAUSES_MISSING)

        applied(unrelate("reviewers", stored, z))
        assertTrue(state.outbox.single().second.causes.unknown)
        assertTrue(causesOf(stored.edges("reviewers")).unknown)
    }

    /**
     * U schrieb früher `blank`; der Befehl überschreibt es, und die Regeln lesen nur dieses, am Objekt und über den
     * Pfad `department.head` zurück zum Objekt.
     *
     * @spec SPEC-402 Nr. 7 f) eine Position, die der Befehl selbst schreibt
     */
    @Test
    fun `der fruehere Urheber der geschriebenen Position zaehlt nicht`() {
        link("head", z, stored, 3)
        wrote(stored.position("blank"), U)
        activate("check", "1", call("isNull", attr("blank")), call("isNull", attr("blank", "department", "head")))
        beneficiary = U
        applied(update(stored, "blank" to yes()))
        assertEquals(setOf(P), judged.single().toSet())
    }

    /**
     * U schrieb Z; der Aufrufer am Objektport ändert zugunsten von U.
     *
     * @spec SPEC-402 Nr. 7 f) allein bei Befehlen eines Prozesses
     */
    @Test
    fun `am Objektport zaehlt allein der Aufrufer`() {
        wrote(z.position("blank"), U)
        activate("check", "1", attr("blank", "department"))
        beneficiary = U
        process.update(context, ObjectUpdate("direkt", "article", stored.id, 1, mapOf(score)))
        assertEquals(listOf(context.principalId), judged.single().map { it.principalId })
        val actors = state.outbox.single().second.causes.actors
        assertEquals(setOf(context.principalId), actors.map { it.principalId }.toSet())
    }

    /**
     * Die Abteilung ruht; die Regel trifft in keiner Sicht zu.
     *
     * @spec SPEC-402 Nr. 7 f) in beiden Sichten nach SPEC-340 Nr. 3 d)
     */
    @Test
    fun `ein Wert hinter einer ruhenden Beziehung bringt seinen Urheber ein`() {
        dormant += RelationRef("department", stored.id, z.id)
        wrote(z.position("blank"), U)
        activate("check", "1", call("and", open, call("not", open)))
        advantageOfU()
    }

    /**
     * U gibt Z einen Wert, mit dem die Validierung nicht mehr abweist, erst während der Vorbereitung: nach der Lesung
     * der Urheber von Z sieht sie den alten Wert ohne U, zwischen Wert und Urhebern den alten Wert mit U.
     *
     * @spec SPEC-402 Nr. 7 d) die Menge folgt dem Wert
     */
    @Test
    fun `eine Aenderung waehrend der Vorbereitung oeffnet die Validierung nicht`() {
        seed("unit", 2, "blank" to yes())
        activate("check", "1", attr("blank", "department"))
        beneficiary = U
        fun opened(z: ObjectInstance) {
            seed("unit", 2, "blank" to no())
            wrote(z.position("blank"), U)
        }
        for (command in commands()) {
            afterCauses = { if (it == z.position("blank")) opened(z) }
            rejected(command, ErrorCode.VALIDATION_RULE_REJECTED)
            assertEquals(setOf(P), judged.last().toSet(), "$command")
            afterCauses = {}
            afterFind = { if (it.id == z.id) opened(z) }
            rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED)
            afterFind = {}
        }
    }

    /**
     * U schrieb früher `blank` am Artikel; die Befehle schreiben es nicht.
     *
     * @spec SPEC-402 Nr. 7 e) und f) jede Position eines `attr`-Knotens
     */
    @Test
    fun `der Urheber eines am Objekt selbst gelesenen Werts zaehlt`() {
        wrote(stored.position("blank"), U)
        activate("check", "1", attr("blank"))
        advantageOfU()
    }
}
