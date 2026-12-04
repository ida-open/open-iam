package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.Governance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant

class AuditJsonTest {
    @Test
    fun `Zeitpunkt nach SPEC-268, drei Stellen Millisekunden, abgeschnitten, nie gerundet`() {
        assertEquals("1970-01-01T00:00:00.000Z", AuditJson.timestamp(Instant.EPOCH))
        assertEquals("2026-12-03T10:00:00.120Z", AuditJson.timestamp(Instant.parse("2026-12-03T10:00:00.12Z")))
        assertEquals("2026-12-03T10:00:00.999Z", AuditJson.timestamp(Instant.parse("2026-12-03T10:00:00.999999999Z")))
    }

    @Test
    fun `ein Feld ohne Wert fehlt samt Schluessel, ein leeres before und after ebenso`() {
        val governance = AuditJson.governance(Governance("START", before = emptyMap(), after = emptyMap()))
        assertEquals(mapOf("transition" to "START"), governance)
        assertEquals(mapOf("targetId" to "kc", "finding" to "ACCOUNT_MISSING"), AuditJson.drift(Drift("kc", "ACCOUNT_MISSING")))
        assertNull(AuditJson.governanceText(null))
        assertNull(AuditJson.driftText(null))
    }

    @Test
    fun `ein leeres optionales Objekt und eine leere optionale Liste fehlen auch verschachtelt`() {
        val after = mapOf(
            "approvalStages" to listOf(mapOf("stage" to 1L, "approvers" to emptyList<String>(), "limits" to emptyMap<String, Any>())),
            "owners" to emptyList<String>(),
            "nested" to mapOf("inner" to mapOf("empty" to emptyList<String>())),
            "keep" to mapOf("flag" to false),
        )

        val governance = AuditJson.governance(Governance("EXTEND", after = after))

        assertEquals(
            mapOf("approvalStages" to listOf(mapOf("stage" to 1L)), "keep" to mapOf("flag" to false)),
            governance["after"],
        )
        assertEquals(
            """{"after":{"approvalStages":[{"stage":1}],"keep":{"flag":false}},"transition":"EXTEND"}""",
            AuditJson.governanceText(Governance("EXTEND", after = after)),
        )
    }

    @Test
    fun `Lesen gibt zurueck, was die Spalte schrieb`() {
        val governance = Governance("EXTEND", stage = 3, requestId = "r", validTo = Instant.parse("2026-12-03T10:00:00.001Z"))
        val drift = Drift("kc", "OUTSIDE_MAPPING", count = 7, found = true, foundAccountRef = "f")
        assertEquals(governance, AuditJson.readGovernance(AuditJson.governanceText(governance)))
        assertEquals(drift, AuditJson.readDrift(AuditJson.driftText(drift)))
        assertNull(AuditJson.readGovernance(null))
        assertNull(AuditJson.readDrift(null))
    }
}
