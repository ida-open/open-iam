package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ProcessBranchProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import java.sql.SQLException
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ObjectVersionProvenanceJsonTest {
    private val causes = CauseSet.of(
        setOf(CauseOrigin.COMMAND, CauseOrigin.PROCESS),
        setOf(ActorRecord("https://idp.example", "team\n\u0000")),
    )

    /** @spec SPEC-441 Nr. 4 f) (3) · Ereigniszeit, Entscheidungs- und Wegbezüge sowie Fachpositionen */
    @Test
    fun `Codec erhält Urheber Ereignis und alle Felder des Prozessbelegs`() {
        val decided = UUID(0, 3)
        val first = ProcessFieldProvenance(
            "name",
            listOf(ProcessPositionRead("person", UUID(0, 1), 2L, "vorname")),
            listOf(
                ProcessDecisionProvenance("entscheiden", ProvenanceRuleState.MATCHED, decided),
                ProcessDecisionProvenance("ausgelassen", ProvenanceRuleState.NOT_EVALUATED, null),
            ),
            listOf(
                ProcessBranchProvenance("zweig", 2L, "schreiben", ProvenanceRuleState.MATCHED, decided),
                ProcessBranchProvenance("alternativ", 0L, "weiter", ProvenanceRuleState.NOT_EVALUATED, null),
            ),
        )
        val second = ProcessFieldProvenance("ort", emptyList(), emptyList(), emptyList())
        val proof = ObjectVersionProvenance(
            causes,
            ObjectVersionEvent(UUID(0, 4), Instant.parse("2026-03-05T07:00:00.123456Z"), "corr"),
            ProcessWriteProvenance(UUID(0, 5), "schreiben", "auftrag", listOf(first, second)),
        )

        assertEquals(proof, roundTrip(proof))
    }

    /** @spec SPEC-441 Nr. 4 f) (3) · optionale Ereignis- und Prozessbezüge bleiben abwesend */
    @Test
    fun `Abwesende Ereignis- und Prozessbezüge bleiben abwesend`() {
        val proof = ObjectVersionProvenance(causes)

        assertEquals(proof, roundTrip(proof))
    }

    /** Technische Bestandsprobe zur Einordnung einer unlesbaren gespeicherten Herkunft. */
    @Test
    fun `Unlesbare Herkunft ergibt einen Speicherfehler`() {
        assertThrows<SQLException> { ObjectVersionProvenanceJson.decode("""{"causes":[]}""") }
    }

    private fun roundTrip(proof: ObjectVersionProvenance) =
        ObjectVersionProvenanceJson.decode(ObjectVersionProvenanceJson.encode(proof))
}
