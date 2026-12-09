package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/** Paketkennungen von Aktivierungsursachen und ihre Bindung an den Regelstand. */
class RecalculationJobTest {
    @Test
    fun `Aktivierungsursache weist ungueltige Paketkennungen ab`() {
        for (invalid in listOf("", "rules/active", "a".repeat(65))) {
            assertThrows(IllegalArgumentException::class.java, "Paketkennung $invalid") {
                RecalculationCause.Activation(invalid)
            }
        }
    }

    @Test
    fun `Aktivierungsursache gehoert zum Paket des Regelstands`() {
        assertThrows(IllegalArgumentException::class.java) {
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
