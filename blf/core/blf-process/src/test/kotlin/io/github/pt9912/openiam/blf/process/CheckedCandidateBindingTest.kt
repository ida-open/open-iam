package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die gegenwartsbezogene technische Bindung nutzt den regulären Fehlerweg der Schrittauswertung. */
internal class CheckedCandidateBindingTest {
    private val tenant = TenantId("note")
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val context = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val event = ObjectInstance(tenant, UUID(0, 1), "note", "1", 1, emptyMap())
    private val current = ProcessInstance(
        tenant, UUID(0, 2), "p", "note", "1", "digest", event.id, context, "RUNNING", "note-correlation",
        "note-step", emptyList(), 0, 1, triggerObjectVersion = 1,
    )
    private val candidate = ProcessStandwahl.Kandidat(
        ProcessDecisionBasis.Candidate.O, ProcessStandwahl.Weg(emptyList(), emptyList(), true, emptyList()),
        emptyMap(), context, 1, emptyList(), emptySet(), emptyMap(),
        CandidatePositionObservation(CandidateObservationStatus.UNAVAILABLE, emptySet()),
    )
    private val row = ObjectVersionWithProvenance(event, ObjectVersionProvenance(context, changedAttributeIds = emptySet()))
    private val history = ProcessVersionHistory(mapOf(1L to row), event, event, current.instanceId, emptySet()) { emptySet() }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `neutrale aktuelle Bindungsabweichung bleibt im Auswertungsfehlerkanal`() {
        val checked = CheckedProcessCandidate.original(tx, current, current.currentStep, candidate, history)
        checked.requireBinding(tx, current, current.currentStep)
        val later = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
        val invocation = assertThrows<StepSourceFailure> {
            stepSource { checked.requireBinding(later, current, current.currentStep) }
        }
        assertEquals(ErrorCode.EVALUATION_ERROR, (invocation.failure as BlfException).code)
        val mismatched = assertThrows<StepSourceFailure> {
            stepSource {
                CheckedProcessCandidate.original(tx, current, current.currentStep,
                    candidate.copy(inputObjectVersion = 2), history)
            }
        }
        assertEquals(ErrorCode.EVALUATION_ERROR, (mismatched.failure as BlfException).code)
    }
}
