package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Paketkennungen von Aktivierungsursachen und ihre Bindung an den Regelstand. */
class RecalculationJobTest {
    /**
     * Dass die Aktivierungsursache die Form der Paketkennung prüft, gilt so im Code; die Stelle nennt die Form von
     * `packageId`.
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

    @Test
    fun `Aktivierungsursache gehoert zum Paket des Regelstands`() {
        assertThrows<IllegalArgumentException> {
            RecalculationJob(
                tenantId = TenantId("test"),
                jobId = UUID(0, 1),
                objectId = UUID(0, 2),
                typeId = "person",
                ruleVersion = RuleVersion("rules.b", "1"),
                cause = RecalculationCause.Activation("rules.a"),
                causeVersion = 1,
                causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
                status = RecalculationStatus.PENDING,
                attempts = 0,
                nextRunAt = Instant.EPOCH,
                leaseVersion = 0,
                leaseUntil = null,
            )
        }
    }
}
