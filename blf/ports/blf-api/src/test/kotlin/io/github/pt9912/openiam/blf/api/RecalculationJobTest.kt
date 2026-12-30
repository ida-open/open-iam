package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Paketkennungen von Aktivierungsursachen und ihre Bindung an den Regelstand. */
class RecalculationJobTest {
    /**
     * Der Konstruktor prüft die Paketkennung der Ursache beim Anlegen.
     *
     * @spec SPEC-463 Nr. 1 a)
     */
    @Test
    fun `Aktivierungsursache weist ungueltige Paketkennungen ab`() {
        for (invalid in listOf("", "rules/active", "a".repeat(65))) {
            assertThrows<IllegalArgumentException>("Paketkennung $invalid") {
                RecalculationCause.Activation(invalid)
            }
        }
    }

    /** @spec SPEC-004 i) Übereinstimmung des Pakets der Aktivierung mit dem des Auftrags */
    @Test
    fun `Aktivierungsursache gehoert zum Paket des Regelstands`() {
        fun job(packageId: String) = RecalculationJob(
            tenantId = TenantId("test"),
            jobId = UUID(0, 1),
            objectId = UUID(0, 2),
            typeId = "person",
            ruleVersion = RuleVersion(packageId, "1"),
            cause = RecalculationCause.Activation("rules.a"),
            causeVersion = 1,
            causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
            status = RecalculationStatus.PENDING,
            attempts = 0,
            nextRunAt = Instant.EPOCH,
            leaseVersion = 0,
            leaseUntil = null,
        )
        assertEquals(RuleVersion("rules.a", "1"), job("rules.a").ruleVersion)
        assertThrows<IllegalArgumentException> { job("rules.b") }
    }
}
