package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.StandReadContribution.KnownEmpty
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class ProcessResultContributionsTest {
    /** @spec SPEC-457 Nr. 6 c) und e) Die Reihenfolge folgt dem ersten Vorkommen im Feld. */
    @Test
    fun `die Reihenfolge der Regeln im Prozess ersetzt nicht die Reihenfolge der Bezuege`() {
        val args = listOf("zweite", "erste", "zweite").map { Expr.Result(it) }
        val step = Step.ApplyCommand("merken", null, "NOTE", mapOf("bereit" to Expr.Call("if", args)))
        val rules = listOf("erste", "zweite").map { Step.EvaluateRule(it, null, "test") }
        val definition = ProcessDefinition("plan", Trigger("ObjectChanged.v2", "note", null), rules + step, null, null)
        fun bind(vararg ids: String): ReadBinding {
            val fields = mapOf("bereit" to ExpressionReadCauses(KnownEmpty, ids.toList()))
            return ReadBinding(definition, step, StepReadCauses(KnownEmpty, fields = fields))
        }
        assertEquals(emptyList<CauseSet>(), bind("zweite", "erste").contributions(emptyList()))
        assertEquals(ErrorCode.CAUSES_MISSING, assertThrows<BlfException> { bind("erste", "zweite") }.code)
        assertEquals(ErrorCode.CAUSES_MISSING, assertThrows<BlfException> { bind("zweite", "erste", "zweite") }.code)
    }

    /**
     * @spec SPEC-402 Nr. 7 e) und Nr. 8
     * @spec SPEC-457 Nr. 6 d)
     */
    @Test
    fun `zwei Felder mit demselben Bezug liefern genau einen Beitrag bei ausgefuehrter Regel`() {
        val fields = listOf("bereit", "gesehen").associateWith { Expr.Result("frage") }
        val step = Step.ApplyCommand("merken", null, "NOTE", fields)
        val definition = ProcessDefinition("plan", Trigger("ObjectChanged.v2", "note", null),
            listOf(Step.EvaluateRule("frage", null, "test"), step), null, null)
        val reads = fields.mapValues { ExpressionReadCauses(KnownEmpty, listOf("frage")) }
        val binding = ReadBinding(definition, step, StepReadCauses(KnownEmpty, fields = reads))
        assertEquals(emptyList<CauseSet>(), binding.contributions(emptyList()))
        val known = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("issuer", "person")))
        val empty = CauseSet.of(setOf(CauseOrigin.DRIFT), emptySet())
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        for (causes in listOf(known, empty, unknown)) {
            val result = ProcessInstance.StepResult("frage", false, UUID(0, 1), causes = ResultCauses.Known(causes))
            assertEquals(listOf(causes), binding.contributions(listOf(result)))
        }
    }
}
