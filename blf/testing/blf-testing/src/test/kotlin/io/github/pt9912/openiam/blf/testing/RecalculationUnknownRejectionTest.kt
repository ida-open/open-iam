package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.TYPE
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.causes
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Der Guard weist die Änderung von `alt` auf `neu` zweimal ab, jeweils mit oder ohne gemeldeten Modellstand.
 * [BlockBaselineWorld.calculate] setzt denselben Auftrag vor jedem Durchlauf erneut fällig.
 *
 * @spec SPEC-388 Nr. 1 a) ACCESS_DENIED wie POLICY_UNAVAILABLE beim Rückschreiben
 * @spec SPEC-386 Nr. 9 a) (3) keine fachliche Wirkung bei Ausfall
 * @spec SPEC-382 Nr. 7 Wiederholung ohne Verbrauch eines Versuchs
 * @spec SPEC-004 d) und h) PENDING mit späterem Termin und wiederhergestelltem Versuchszähler
 */
internal class RecalculationUnknownRejectionTest {
    private val old = TypedValue.Text("alt")
    private val new = TypedValue.Text("neu")
    private val jobId = UUID(0, 103)
    private val author = causes("dritte")
    private val creator = causes("anleger")
    private val model = AuditEvaluation("modell", "1", matchedRuleIds = emptyList())

    /** Der bestimmte Wert bleibt ohne Vermerk, bis der Guard das Rückschreiben erlaubt. */
    @Test
    fun `ohne Vermerk bleibt der alte Wert bis zur Freigabe`() {
        exercise(rewritten = null)
    }

    /** Der Wert bleibt unbestimmt, der Vermerk behält beide Aufträge samt ihren jeweiligen Urhebern. */
    @Test
    fun `bei unveraenderter Eingabe bleibt der ganze Vermerk bestehen`() {
        exercise(rewritten = false)
    }

    /**
     * Auch bei neu geschriebener Eingabe bleibt der Vermerk während des Ausfalls vollständig erhalten.
     * Die anschließende Freigabe beendet ihn. Beiträge mit revision und rejected gehören zu slice-625 und slice-628.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Ende mit bestimmtem Ergebnis nach bestandener Prüfung gegen baseline
     */
    @Test
    fun `nach neu geschriebener Eingabe beendet erst die Freigabe den Vermerk`() {
        exercise(rewritten = true)
    }

    /** Bei [rewritten] gleich null hat das Attribut keinen Vermerk. */
    private fun exercise(rewritten: Boolean?) {
        for (code in listOf(ErrorCode.ACCESS_DENIED, ErrorCode.POLICY_UNAVAILABLE)) {
            for (evaluations in listOf(emptyList(), listOf(model))) {
                for (attempts in listOf(0, RecalculationRunner.MAX_RECALC_ATTEMPTS - 1)) {
                    val test = BlockBaselineWorld(DataType.TEXT, null)
                    test.rejectTwice(rewritten, RightsCheck.Reject(code, evaluations), attempts)
                    if (rewritten != false) test.allow(evaluations)
                }
            }
        }
    }

    private fun BlockBaselineWorld.rejectTwice(rewritten: Boolean?, rejection: RightsCheck.Reject, attempts: Int) {
        val before = if (rewritten == null) old else UndeterminedValue
        seed(before, new, creator)
        val expected = rewritten?.let {
            val first = RecalculationBlockJob(UUID(0, 101), causes("erste"))
            val second = RecalculationBlockJob(UUID(0, 102), causes("zweite"))
            seedBlock(old, causes("erste", "zweite"), listOf(first, second), rewritten = it)
        }
        assertEquals(expected, block())
        val history = world.versions(TENANT, objectId)
        if (attempts > 0) seedJob(attempts)
        repeat(2) {
            val step = "$rejection, attempts=$attempts, Durchlauf ${it + 1}"
            verdict = rejection
            val outcome = calculate(jobId, author)
            val change = checked.single()
            checked.clear()
            assertEquals(JobOutcome.RETRY, outcome, step)
            val pending = storedJob()
            assertEquals(RecalculationStatus.PENDING, pending.status, step)
            assertEquals(attempts, pending.attempts, step)
            assertEquals(author, pending.causes, step)
            assertNull(pending.leaseUntil, step)
            assertTrue(pending.nextRunAt > change.at, step)
            assertEquals(before, value(), step)
            assertEquals(expected, block(), step)
            assertEquals(1L, version(), step)
            assertEquals(history, world.versions(TENANT, objectId), step)
            assertEquals(creator, position(), step)
            assertTrue(completed().isEmpty(), step)
            assertTrue(world.state.audit.isEmpty(), step)
            assertTrue(world.state.outbox.isEmpty(), step)
        }
    }

    private fun BlockBaselineWorld.allow(evaluations: List<AuditEvaluation>) {
        verdict = RightsCheck.Allow(emptySet(), evaluations)
        assertEquals(JobOutcome.COMPLETED, calculate(jobId, author))
        val delta = checked.single().planned.objects.single()
        assertEquals(old, delta.before?.properties?.get("calc"))
        assertEquals(new, delta.after?.properties?.get("calc"))
        assertEquals(RecalculationStatus.COMPLETED, storedJob().status)
        assertEquals(new, value())
        assertNull(block())
    }

    private fun BlockBaselineWorld.seedJob(attempts: Int) {
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.jobs.insert(tx, TENANT, RecalculationJob(
                TENANT, jobId, objectId, TYPE, RuleVersion("vermerk", "1"), RecalculationCause.Change(jobId), 1,
                author, RecalculationStatus.PENDING, attempts, Instant.EPOCH, 1, null,
            ))
        }
    }

    private fun BlockBaselineWorld.storedJob() = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
        checkNotNull(world.jobs.find(tx, TENANT, jobId, forUpdate = false))
    }
}
