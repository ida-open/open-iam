package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/**
 * Wegfall eines Namens, den ein Verbot nennt, beim Beenden einer Zuweisung (SPEC-386 Nr. 7 b)).
 *
 * @spec SPEC-386 Nr. 7 b) Wegfall eines Verbotsnamens im Zeitraum ab dem Prüfzeitpunkt
 */
class AssignmentEndComparisonTest {
    private val identity = UUID.fromString("00000000-0000-0000-0000-0000000000a1")
    private val now = Instant.parse("2026-12-10T10:00:00Z")

    private fun assignment(id: String, permissions: Set<String>, from: Instant = now.minusSeconds(60), to: Instant? = null) =
        RoleAssignmentCandidate.Assignment(id, "role-$id", permissions, from, to)

    private fun ended(of: RoleAssignmentCandidate.Assignment) =
        mapOf(of.assignmentId to AssignmentState(identity, of.roleId, of.validFrom, of.validTo, ended = true))

    @Test
    fun `entfaellt ein vom Verbot genannter Name, wirkt das Beenden zu Gunsten`() {
        val limited = assignment("a", setOf("reports.limited"))

        assertTrue(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited), ended(limited)))
    }

    @Test
    fun `ohne Verbot auf den Namen oder bei verbleibender Zuweisung mit dem Namen wirkt es nicht zu Gunsten`() {
        val limited = assignment("a", setOf("reports.limited", "reports.read"))
        val other = assignment("b", setOf("reports.limited"))

        assertFalse(AssignmentEndComparison.favours(now, setOf("reports.read.all"), listOf(limited), ended(limited)))
        assertFalse(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited, other), ended(limited)))
        assertFalse(AssignmentEndComparison.favours(now, emptySet(), listOf(limited), ended(limited)))
    }

    @Test
    fun `eine Luecke im Zeitraum der verbleibenden Zuweisung ist ein Wegfall`() {
        val limited = assignment("a", setOf("reports.limited"))
        val later = assignment("b", setOf("reports.limited"), from = now.plusSeconds(3600))
        val until = assignment("c", setOf("reports.limited"), to = now.plusSeconds(3600))

        assertTrue(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited, later), ended(limited)))
        assertTrue(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited, until), ended(limited)))
    }

    @Test
    fun `eine noch nicht begonnene Zuweisung verleiht ihren Namen fuer ihren Zeitraum`() {
        val scheduled = assignment("a", setOf("reports.limited"), from = now.plusSeconds(3600))

        assertTrue(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(scheduled), ended(scheduled)))
    }

    @Test
    fun `eine Zuweisung, die die Aenderung nicht nennt, bleibt nachher`() {
        val limited = assignment("a", setOf("reports.limited"))
        val other = assignment("b", setOf("reports.read"))

        assertFalse(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited, other), ended(other)))
    }

    @Test
    fun `eine Luecke allein vor dem Zeitpunkt der Aenderung ist kein Wegfall`() {
        val limited = assignment("a", setOf("reports.limited"), from = now.minusSeconds(120))
        val since = assignment("b", setOf("reports.limited"), from = now.minusSeconds(60))

        assertFalse(AssignmentEndComparison.favours(now, setOf("reports.limited"), listOf(limited, since), ended(limited)))
    }
}
