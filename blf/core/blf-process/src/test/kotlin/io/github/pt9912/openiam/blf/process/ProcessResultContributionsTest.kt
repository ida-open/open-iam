package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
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

internal class ProcessResultContributionsTest {
    /**
     * @spec SPEC-402 Nr. 7 e) und i)
     * @spec SPEC-457 Nr. 6 e)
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
