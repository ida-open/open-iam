package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * `processSelection` in Kette und Speicher (SPEC-123, „Auswahl eines Prozessschritts“): Die Kette nimmt das Feld allein
 * bei vorhandenem Feld auf und nennt nur die belegten Teilfelder; gespeichert und zurückgelesen ergibt es dasselbe
 * Ereignis und denselben kanonischen Inhalt.
 *
 * @spec SPEC-123 Auswahl eines Prozessschritts
 * @spec SPEC-123 Manipulationserkennung a) (4) Rekonstruktion aus gespeicherten Mandantengruppen
 */
class AuditProcessSelectionSupplementTest {
    private val base = AuditEventDraft(
        tenantId = TenantId("audit"), auditId = UUID(0, 1), actor = Actor("system", "process"),
        action = "PROCESS_STEP_SELECTION", objectRef = ObjectRef("PROCESS_INSTANCE", null, UUID(0, 9).toString(), null),
        occurredAt = Instant.EPOCH, correlationId = "corr", outcome = "EXECUTED",
        processSelection = AuditProcessSelection(
            "apply", AuditProcessSelection.Reason.ADDED_IDENTITY, 3, 5, ProcessDecisionBasis.Candidate.O,
            followUpInstanceId = UUID(0, 0xf),
        ),
    )
    private val rejected = base.copy(
        outcome = "REJECTED", reasonCode = "EVALUATION_ERROR",
        processSelection = AuditProcessSelection("apply", AuditProcessSelection.Reason.PROVENANCE_MISSING, 3),
    )

    private fun read(event: AuditEventDraft) = AuditJson.readTenantDraft(
        AuditJson.StoredHeader(
            event.tenantId, event.installationId, event.auditId, event.action, event.occurredAt, event.correlationId,
            event.outcome,
        ),
        AuditJson.InstallationPayload(
            event.actor, event.objectRef, event.reasonCode, event.rulePackageId, event.rulePackageVersion,
            event.governance, event.drift, event.policyChange,
        ),
        AuditJson.storedTenantSupplement(event),
    )

    @Test
    fun `das Auslassen nennt Fehler und Grund und erhält die Prüfsumme älterer Ereignisse`() {
        val event = base.copy(processSelection = base.processSelection!!.copy(
            basisReason = AuditProcessSelection.Reason.REJECTED_FALLBACK, followUpInstanceId = null,
            rejectedCode = "UNIQUENESS_VIOLATED", omitted = true,
        ))
        assertEquals(mapOf(
            "stepId" to "apply", "eventObjectVersion" to 3L, "lockedObjectVersion" to 5L, "candidate" to "O",
            "basisReason" to "REJECTED_FALLBACK", "rejectedCode" to "UNIQUENESS_VIOLATED", "omitted" to true,
        ), AuditJson.eventContent(event, "p")["processSelection"])
        assertEquals(event, read(event))
        assertEquals("5d2286b75f17672f5d810602225c713fdee50bdc6ef48a980c10be2c5fc38693",
            Sha256.hex(CanonicalJson.write(AuditJson.eventContent(base, "p"))))
    }

    @Test
    fun `eine bestaetigte Auswahl nennt ihre belegten Felder und liest zurueck`() {
        assertEquals(
            mapOf(
                "stepId" to "apply", "eventObjectVersion" to 3L, "lockedObjectVersion" to 5L, "candidate" to "O",
                "followUpInstanceId" to UUID(0, 0xf).toString(), "basisReason" to "ADDED_IDENTITY",
            ),
            AuditJson.eventContent(base, "p")["processSelection"],
        )
        assertEquals(base, read(base))
        assertEquals(AuditJson.eventContent(base, "p"), AuditJson.eventContent(read(base), "p"))
    }

    @Test
    fun `der Entzug im Zweifel nennt nur Auswahldaten und die bisherige Auswahl behaelt ihren Hash`() {
        val event = base.copy(processSelection = base.processSelection!!.copy(
            basisReason = AuditProcessSelection.Reason.REVOKED_IN_DOUBT, branchStepId = "weg",
        ))
        assertEquals(mapOf(
            "stepId" to "apply", "eventObjectVersion" to 3L, "lockedObjectVersion" to 5L, "candidate" to "O",
            "followUpInstanceId" to UUID(0, 0xf).toString(), "branchStepId" to "weg", "basisReason" to "REVOKED_IN_DOUBT",
        ), AuditJson.eventContent(event, "p")["processSelection"])
        assertEquals(event, read(event))
        assertEquals("5d2286b75f17672f5d810602225c713fdee50bdc6ef48a980c10be2c5fc38693",
            Sha256.hex(CanonicalJson.write(AuditJson.eventContent(base, "p"))))
    }

    @Test
    fun `die Wahl wegen eines unbestimmten Attributs liest mit ihrem Grund zurueck`() {
        val event = base.copy(processSelection = base.processSelection!!.copy(
            basisReason = AuditProcessSelection.Reason.UNDETERMINED_ATTRIBUTE, followUpInstanceId = null,
        ))
        assertEquals("UNDETERMINED_ATTRIBUTE",
            (AuditJson.eventContent(event, "p")["processSelection"] as Map<*, *>)["basisReason"])
        assertEquals(event, read(event))
    }

    @Test
    fun `die fehlende Herkunft nennt weder Kandidaten noch gesperrte Version und liest zurueck`() {
        assertEquals(
            mapOf("stepId" to "apply", "eventObjectVersion" to 3L, "basisReason" to "PROVENANCE_MISSING"),
            AuditJson.eventContent(rejected, "p")["processSelection"],
        )
        assertEquals(rejected, read(rejected))
    }

    @Test
    fun `ein Ereignis ohne processSelection fuehrt den Schluessel nicht`() {
        val other = base.copy(action = "OBJECT_UPDATE", objectRef = ObjectRef("OBJECT", "identity", "o", 1),
            processSelection = null)
        assertFalse("processSelection" in AuditJson.eventContent(other, "p"))
        assertFalse("processSelection" in AuditJson.storedTenantSupplement(other))
    }
}
