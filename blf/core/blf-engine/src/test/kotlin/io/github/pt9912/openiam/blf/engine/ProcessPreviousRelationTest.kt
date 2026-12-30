package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** @spec SPEC-401 Nr. 4 k) (2) Bisherige Beziehung bei REPLACE_RELATION */
internal class ProcessPreviousRelationTest : RelationCommandsFixture() {
    @Test
    fun `die Vorbereitung meldet die Beziehung zum bisherigen Ziel unabhängig vom Ergebnis APPLIED`() {
        val handler = component().processCommands.relations.handlers(persons)
            .single { it.commandType == REPLACE } as ProcessCandidateCommandHandler
        for (exists in listOf(false, true)) {
            if (exists) relation(LINK, n.id, p.id, UUID(0, 7))
            val before = relationRows.toMap()
            unitOfWork.execute(scope) { tx ->
                val prepared = handler.prepare(tx, context(), fields(LINK, n.id, q.id, p.id), emptyList())
                assertEquals(CommandResult.Outcome.APPLIED, prepared.outcome)
                assertEquals(exists, prepared.previousRelationPresent)
            }
            assertEquals(before, relationRows)
        }
    }
}
