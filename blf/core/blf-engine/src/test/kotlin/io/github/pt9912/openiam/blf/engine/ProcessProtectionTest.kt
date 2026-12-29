package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Rechtevergleich des Aufbaus ordnet den Vorteil U oder einer unbeteiligten Person zu. */
internal class ProcessProtectionTest : ProcessValidationFixture("identity") {
    private val score = StandKey.Protection(resourceType, "score")
    private val membership = StandKey.Protection(resourceType, "reviewers")
    private val target = seed("unit", 11)
    private val other = seed("unit", 12)

    /** Mit Schutz lässt ein Wächter die Änderung ausdrücklich zu. Ohne Schutz ist kein Wächter gebunden. */
    private fun exercise(command: Command, guarded: Boolean): CommandResult {
        val seen = mutableListOf<Boolean>()
        val guard = testGuard { _, context, _ ->
            seen += U in context.actors
            MutationVerdict.Allow
        }
        val port = if (guarded) withGuards(listOf(guard)) else process
        beneficiary = U
        val before = remains()
        val failure = assertThrows<CommandRejected> { run(command, port) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, failure.reasonCode)
        assertEquals(before, remains())
        beneficiary = V
        val result = run(command, port)
        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        if (guarded) assertEquals(listOf(true, true), seen)
        return result
    }

    /** @spec SPEC-402 Nr. 7 f) Schutzlage des Attributs bei Anlage und Änderung mit und ohne Wächter */
    @Test
    fun `der Urheber der Schutzlage zählt bei Anlage und Änderung`() {
        wrote(score, U)
        val change = "score" to TypedValue.Integer(9)
        for ((i, guarded) in listOf(false, true).withIndex()) {
            val identity = seed(resourceType, 100L + i, "score" to TypedValue.Integer(1))
            for (command in listOf(create(change), update(identity, change))) {
                val id = checkNotNull(exercise(command, guarded).resourceId)
                assertEquals(setOf(P, U), causesOf(StandKey.Position(resourceType, id, "score")).actors)
            }
        }
    }

    /** @spec SPEC-402 Nr. 7 f) Anlegen, Ersetzen und Entziehen jeweils mit eigener Schutzlage der Relationsart */
    @Test
    fun `alle Relationsbefehle lesen die Schutzlage auch beim erlaubten Entzug`() {
        wrote(membership, U)
        var id = 100L
        for (guarded in listOf(false, true)) {
            val create = seed(resourceType, id++)
            val replacing = seed(resourceType, id++)
            val delete = seed(resourceType, id++)
            link("reviewers", replacing, target, id++)
            link("reviewers", delete, target, id++)
            exercise(relate("reviewers", create, target), guarded)
            exercise(replace("reviewers", replacing, target, other), guarded)
            exercise(unrelate("reviewers", delete, target), guarded)
            for (source in listOf(create, replacing, delete)) {
                assertEquals(setOf(P, U), causesOf(source.edges("reviewers")).actors)
            }
            assertEquals(false, rows.values.any { it.sourceId == delete.id })
        }
    }

    /** @spec SPEC-402 Nr. 7 b) und f) Auch unveränderte Kanten tragen die Urheber der Schutzlage. */
    @Test
    fun `die Schutzlage zählt auch bei Relationsbefehlen ohne Wirkung`() {
        wrote(membership, U)
        val seen = mutableListOf<Boolean>()
        val port = withGuards(listOf(testGuard { _, context, _ ->
            seen += U in context.actors
            MutationVerdict.Allow
        }))
        val existing = seed(resourceType, 100)
        val missing = seed(resourceType, 101)
        val replacing = seed(resourceType, 102)
        link("reviewers", existing, target, 1)
        link("reviewers", replacing, target, 2)
        for ((source, command) in listOf(
            existing to relate("reviewers", existing, target),
            missing to unrelate("reviewers", missing, target),
            replacing to replace("reviewers", replacing, target, target),
        )) {
            assertEquals(CommandResult.Outcome.NO_EFFECT, run(command, port).outcome)
            assertEquals(setOf(P, U), causesOf(source.edges("reviewers")).actors)
        }
        assertEquals(listOf(true, true, true), seen)
    }

    /** @spec SPEC-402 Nr. 7 b) und f) NO_EFFECT vereinigt die zweite Schutzlage an beiden Positionen. */
    @Test
    fun `auch die zweite unveränderte Position zählt vor der ersten Prüfung`() {
        val identity = seed(resourceType, 4, "blank" to no(), "score" to TypedValue.Integer(7))
        wrote(score, U)
        val command = update(identity, "blank" to no(), "score" to TypedValue.Integer(7))
        val seen = mutableListOf<Boolean>()
        val port = withGuards(listOf(testGuard { _, context, _ ->
            seen += U in context.actors
            MutationVerdict.Allow
        }))
        assertEquals(CommandResult.Outcome.NO_EFFECT, run(command, port).outcome)
        assertEquals(listOf(true), seen)
        assertEquals(identity, identity.current())
        for (member in listOf("score", "blank")) assertEquals(setOf(P, U), causesOf(identity.position(member)).actors)
    }

    /** @spec SPEC-402 Nr. 8 Eine unbekannte Schutzlage verhindert den Zugang und begleitet den Entzug. */
    @Test
    fun `unbekannte Urheber sperren die Anlage und bleiben nach dem Entzug`() {
        val identity = seed(resourceType, 4)
        wrote(score, unknown = true)
        wrote(membership, unknown = true)
        rejected(update(identity, "score" to TypedValue.Integer(2)), ErrorCode.CAUSES_MISSING)
        rejected(relate("reviewers", identity, target), ErrorCode.CAUSES_MISSING)
        link("reviewers", identity, target, 1)
        applied(unrelate("reviewers", identity, target))
        assertEquals(0, rows.size)
        assertEquals(true, causesOf(identity.edges("reviewers")).unknown)
    }

    /** @spec SPEC-366 Nr. 1 a) Ein erst beim Wächter hinzugekommener Urheber erzwingt die Wiederholung. */
    @Test
    fun `der zweite Blick auf die Schutzlage verhindert die Wirkung`() {
        val identity = seed(resourceType, 4)
        beneficiary = U
        for ((key, command) in listOf(
            score to update(identity, "score" to TypedValue.Integer(2)),
            membership to relate("reviewers", identity, target),
        )) {
            val before = remains()
            val port = withGuards(listOf(testGuard { _, _, _ ->
                wrote(key, U)
                MutationVerdict.Allow
            }, testGuard { _, _, _ -> MutationVerdict.Allow }))
            assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows<TransactionFailed> { run(command, port) }.kind)
            assertEquals(before, remains())
            wrote(key, U)
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, assertThrows<CommandRejected> { run(command, port) }.reasonCode)
        }
    }
}
