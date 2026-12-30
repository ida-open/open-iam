package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Form von `processSelection` am Audit-Ereignis (SPEC-123, „Auswahl eines Prozessschritts“): allein bei
 * `PROCESS_STEP_SELECTION` einer Prozessinstanz, `EXECUTED` mit beiden Versionen und Kandidat, `REJECTED` mit
 * `EVALUATION_ERROR`, `PROVENANCE_MISSING` und ohne Kandidat.
 *
 * @spec SPEC-123 Auswahl eines Prozessschritts
 */
class AuditProcessSelectionTest {
    private val instance = ObjectRef("PROCESS_INSTANCE", null, UUID(0, 7).toString(), null)
    private val executed = AuditProcessSelection(
        "apply", AuditProcessSelection.Reason.FOREIGN_CHANGE, 3, 4, ProcessDecisionBasis.Candidate.N,
    )
    private val missing = AuditProcessSelection("apply", AuditProcessSelection.Reason.PROVENANCE_MISSING, 3)

    private fun draft(
        selection: AuditProcessSelection?,
        outcome: String = "EXECUTED",
        reasonCode: String? = null,
        action: String = "PROCESS_STEP_SELECTION",
        ref: ObjectRef = instance,
    ) = AuditEventDraft(
        TenantId("t"), UUID(0, 1), Actor("system", "process"), action, ref, Instant.EPOCH, "corr", outcome,
        reasonCode, processSelection = selection,
    )

    @Test
    fun `der Rückgriff trägt den Fehlercode und die folgende Sperre darf den Befehl auslassen`() {
        val fallback = executed.copy(basisReason = AuditProcessSelection.Reason.REJECTED_FALLBACK,
            candidate = ProcessDecisionBasis.Candidate.O, omitted = true, rejectedCode = "RELATION_INVALID")
        val limited = fallback.copy(basisReason = AuditProcessSelection.Reason.RETURN_LIMIT, rejectedCode = null)
        assertEquals(fallback, draft(fallback).processSelection)
        assertEquals(limited, draft(limited).processSelection)
        assertThrows<IllegalArgumentException> { draft(fallback.copy(candidate = ProcessDecisionBasis.Candidate.N)) }
        assertThrows<IllegalArgumentException> { draft(limited.copy(candidate = ProcessDecisionBasis.Candidate.N)) }
        assertThrows<IllegalArgumentException> { draft(limited.copy(rejectedCode = fallback.rejectedCode)) }
        assertThrows<IllegalArgumentException> { draft(executed.copy(omitted = true)) }
    }

    @Test
    fun `eine bestaetigte Auswahl und eine fehlende Herkunft sind gueltig`() {
        assertEquals(executed, draft(executed).processSelection)
        assertEquals(missing, draft(missing, "REJECTED", "EVALUATION_ERROR").processSelection)
    }

    @Test
    fun `processSelection steht allein bei PROCESS_STEP_SELECTION einer Prozessinstanz`() {
        assertThrows<IllegalArgumentException> { draft(executed, action = "OBJECT_UPDATE") }
        assertThrows<IllegalArgumentException> { draft(executed, ref = ObjectRef("OBJECT", "identity", "o", 1)) }
    }

    @Test
    fun `EXECUTED nennt beide Versionen und den Kandidaten`() {
        assertThrows<IllegalArgumentException> { draft(executed.copy(eventObjectVersion = null)) }
        assertThrows<IllegalArgumentException> { draft(executed.copy(lockedObjectVersion = null)) }
        assertThrows<IllegalArgumentException> { draft(executed.copy(candidate = null)) }
        assertThrows<IllegalArgumentException> {
            draft(executed.copy(basisReason = AuditProcessSelection.Reason.PROVENANCE_MISSING))
        }
    }

    @Test
    fun `UNDETERMINED_ATTRIBUTE nennt allein eine Wahl von O`() {
        val undetermined = executed.copy(basisReason = AuditProcessSelection.Reason.UNDETERMINED_ATTRIBUTE)
        assertThrows<IllegalArgumentException> { draft(undetermined) }
        val chosen = undetermined.copy(candidate = ProcessDecisionBasis.Candidate.O)
        assertEquals(chosen, draft(chosen).processSelection)
    }

    @Test
    fun `REVOKED_IN_DOUBT nennt allein eine Wahl von O`() {
        val revoked = executed.copy(basisReason = AuditProcessSelection.Reason.REVOKED_IN_DOUBT)
        assertThrows<IllegalArgumentException> { draft(revoked) }
        val original = revoked.copy(candidate = ProcessDecisionBasis.Candidate.O)
        assertEquals(original, draft(original).processSelection)
    }

    @Test
    fun `REJECTED nennt EVALUATION_ERROR und PROVENANCE_MISSING ohne Kandidaten`() {
        assertThrows<IllegalArgumentException> { draft(missing, "REJECTED", "OBJECT_NOT_FOUND") }
        assertThrows<IllegalArgumentException> {
            draft(missing.copy(candidate = ProcessDecisionBasis.Candidate.O), "REJECTED", "EVALUATION_ERROR")
        }
        assertThrows<IllegalArgumentException> {
            draft(missing.copy(basisReason = AuditProcessSelection.Reason.FOREIGN_CHANGE), "REJECTED", "EVALUATION_ERROR")
        }
        assertThrows<IllegalArgumentException> { draft(missing, "DISCARDED", "EVALUATION_ERROR") }
    }
}
