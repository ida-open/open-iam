package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Jeder Stand auf den Wegen aller Validierungen bringt am Prozessbefehl seine Urheber in den Rechtevergleich ein. P
 * löst aus, U ist begünstigt und schrieb je Fall genau einen Stand. Der Artikel gehört zur Abteilung Z mit dem
 * Leitartikel `far` (`department.head`) und hat die Prüfenden Z und Y (`reviewers`).
 */
internal class ProcessValidationPathCausesTest : ProcessValidationFixture() {
    private val stored = seed("article", 1, "blank" to no())
    private val far = seed("article", 5, "blank" to no())
    private val z = seed("unit", 2, "blank" to no())
    private val y = seed("unit", 4, "blank" to no())
    private val other = seed("unit", 3, "blank" to no())
    private val change = update(stored, "score" to TypedValue.Integer(1))
    private val addition = relate("reviewers", stored, other)
    private val removal = unrelate("reviewers", stored, z)

    init {
        link("department", stored, z, 1)
        link("reviewers", stored, z, 2)
        link("reviewers", stored, y, 3)
        link("head", z, far, 4)
    }

    /** Mit den Validierungen [rules] endet jeder Befehl am Vorteil von U, der allein [stand] schrieb. */
    private fun advantageOfU(
        stand: StandKey, vararg rules: String, commands: List<Command> = listOf(change, addition, removal),
    ) {
        wrote(stand, U)
        activate("check", "1", *rules)
        beneficiary = U
        for (command in commands) {
            rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED)
            assertEquals(setOf(P, U), judged.last().toSet(), "$command")
        }
    }

    /**
     * U änderte die Beziehung am ersten Schritt eines zweistufigen Pfads.
     *
     * @spec SPEC-402 Nr. 7 f) jede Kantenmenge der Pfade
     */
    @Test
    fun `der Urheber der ersten Kantenmenge eines Pfads zaehlt`() =
        advantageOfU(stored.edges("department"), attr("blank", "department", "head"))

    /**
     * U änderte die Beziehung am zweiten Schritt eines zweistufigen Pfads.
     *
     * @spec SPEC-402 Nr. 7 f) jede Kantenmenge der Pfade
     */
    @Test
    fun `der Urheber der zweiten Kantenmenge eines Pfads zaehlt`() =
        advantageOfU(z.edges("head"), attr("blank", "department", "head"))

    /**
     * U schrieb den Wert am Ende eines zweistufigen Pfads.
     *
     * @spec SPEC-402 Nr. 7 f) jede Position eines `attr`-Knotens
     */
    @Test
    fun `der Urheber des Werts am Ende eines zweistufigen Pfads zaehlt`() =
        advantageOfU(far.position("blank"), attr("blank", "department", "head"))

    /**
     * U schrieb den Wert von Z, den allein die zweite Regel liest.
     *
     * @spec SPEC-402 Nr. 7 f) die Validierungen
     */
    @Test
    fun `der Urheber eines allein von der zweiten Validierung gelesenen Werts zaehlt`() =
        advantageOfU(z.position("blank"), attr("blank"), attr("blank", "department"))

    /**
     * Der Pfad `reviewers` erreicht Z und Y; U schrieb den Wert von Y.
     *
     * @spec SPEC-402 Nr. 7 f) jede Position eines `attr`-Knotens
     */
    @Test
    fun `der Urheber des Werts am zweiten Ziel eines Pfads zaehlt`() =
        advantageOfU(y.position("blank"), call("eq", call("size", attr("blank", "reviewers")), integer(9)))

    /**
     * Die Regel liest `$id` von Z; U legte Z an.
     *
     * @spec SPEC-402 Nr. 7 a) `$id`, das Bestehen des Objekts
     * @spec SPEC-402 Nr. 7 f) jede Position eines `attr`-Knotens
     */
    @Test
    fun `der Urheber der Anlage eines gelesenen Ziels zaehlt`() =
        advantageOfU(StandKey.Position("unit", z.id, null), call("isNull", attr("${'$'}id", "department")))

    /**
     * Die Lesung von Z scheitert, nachdem der Pfad die Kantenmenge `department` gelesen hat; U schrieb diese. Das
     * Entfernen fehlt hier, weil es selbst Z als Ziel liest.
     *
     * @spec SPEC-402 Nr. 7 f) jede Kantenmenge der Pfade
     * @spec SPEC-401 Nr. 4 d) der eigene Vorteil geht dem Fehler der Validierung vor
     */
    @Test
    fun `der Urheber einer Kantenmenge vor dem gescheiterten Schritt zaehlt`() {
        afterFind = { if (it.id == z.id) throw BlfException(ErrorCode.EVALUATION_BUDGET_EXCEEDED) }
        advantageOfU(stored.edges("department"), attr("blank", "department"), commands = listOf(change, addition))
    }
}
