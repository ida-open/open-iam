package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.StandReadContribution.Causes
import io.github.pt9912.openiam.blf.api.StandReadContribution.KnownEmpty
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Urheber der gelesenen Stände unter der Standwahl: Jeder Kandidat trägt die Mengen seiner eigenen Lesungen.
 *
 * @spec SPEC-402 Nr. 7 e)
 */
class ProcessStandwahlCausesTest : StandwahlFixture() {
    /**
     * Zu den Urhebern der Instanz kommen die des Resultats am `BRANCH` und der Felder; das neue Regelergebnis trägt
     * seine Menge.
     *
     * @spec SPEC-124
     */
    @Test
    fun `O wirkt mit Instanz, Branch-Resultat und Feldern`() {
        candidateReads = { ref, _ -> reads(ref, "o") }
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(union(p1Causes(), reader("o-subject", "o-check", "o-identityId", "o-roleId"))), prepared)
        assertEquals(ResultCauses.Known(reader("o-subject", "o-check")), instance(id).results.single().causes)
    }

    /**
     * Ein Regelschritt hinter dem `BRANCH`, über den nichts entscheidet, trägt seine Menge im Resultat und nicht in der
     * Wirkung.
     */
    @Test
    fun `Resultat ohne BRANCH geht nicht in die Wirkung ein`() {
        steps = WEGE_REGELN
        candidateReads = { ref, _ -> reads(ref, "o") }
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(union(p1Causes(), reader("o-subject", "o-check", "o-identityId", "o-roleId"))), prepared)
        assertEquals(
            mapOf(
                "check" to ResultCauses.Known(reader("o-subject", "o-check")),
                "t_rule" to ResultCauses.Known(reader("o-subject", "o-t_rule")),
            ),
            instance(id).results.associate { it.stepId to it.causes },
        )
    }

    /**
     * N wirkt mit den Mengen seiner eigenen Lesungen und den Urhebern der relevanten Fremdänderung; die Mengen von O
     * gehen nicht ein.
     *
     * @spec SPEC-401 Nr. 4 b)
     */
    @Test
    fun `N wirkt mit den Mengen seiner eigenen Lesungen`() {
        candidateReads = { ref, version -> reads(ref, candidate(version)) }
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(
            listOf(union(causes(p1, p3), reader("n-subject", "n-check", "n-identityId", "n-roleId"))), prepared,
        )
        assertEquals(ProcessDecisionBasis.Candidate.N, instance(id).results.single().processBasis?.candidate)
        assertEquals(ResultCauses.Known(reader("n-subject", "n-check")), instance(id).results.single().causes)
    }

    /**
     * Die Identität des Befehls steht allein in einer gelesenen Menge von N: Sie zählt nicht als hinzugekommen, N
     * wird vorbereitet und mit `OWN_ADVANTAGE_REJECTED` abgewiesen, danach wirkt O.
     *
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `gelesene Menge bestimmt keine hinzugekommene Identität`() {
        val beneficiary = CauseSet.of(NO_ACTOR.origins, setOf(p2))
        candidateReads = { ref, version ->
            if (ref.stepId == "assign" && candidate(version) == "n") StepReadCauses(KnownEmpty, fields = mapOf(
                "identityId" to ExpressionReadCauses(Causes(beneficiary)), "roleId" to ExpressionReadCauses(KnownEmpty),
            )) else subjectReads(read.content.stepOf(ref))
        }
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3, p2), causes(p1)), prepared)
        assertEquals(role.toString(), applied.single().getValue("roleId").let {
            (it as TypedValue.Text).value
        })
        assertEquals(ProcessDecisionBasis.Candidate.O, instance(id).results.single().processBasis?.candidate)
    }

    /**
     * Nach dem Wegwechsel tragen die gespeicherten Resultate die Mengen des gewählten Kandidaten.
     *
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `Wegwechsel hält die Mengen der Resultate`() {
        steps = WEGE
        candidateReads = { ref, version -> reads(ref, candidate(version)) }
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(1L, instance(id).pathChanges)
        assertEquals(ResultCauses.Known(reader("n-subject", "n-check")), instance(id).results.single().causes)
    }

    /** O liest die Ereignisversion 1, N eine spätere. */
    private fun candidate(version: Long): String = if (version == 1L) "o" else "n"

    private fun reads(ref: StepRef, prefix: String): StepReadCauses {
        fun read(name: String) = ExpressionReadCauses(Causes(reader("$prefix-$name")))
        return if (ref.stepId == "check" || ref.stepId in ZUSATZREGELN) {
            StepReadCauses(Causes(reader("$prefix-subject")), read(ref.stepId))
        } else StepReadCauses(KnownEmpty, fields = listOf("identityId", "roleId").associateWith(::read))
    }

    private fun p1Causes() = causes(p1)

    private fun reader(vararg names: String): CauseSet = CauseSet.of(
        NO_ACTOR.origins, names.map { actor(it, UUID(9, 9)) }.toSet(),
    )

    private fun union(first: CauseSet, second: CauseSet): CauseSet =
        CauseSet.of(first.origins + second.origins, first.actors + second.actors)
}
