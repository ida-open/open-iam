package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Grenzen der Auswertung und Erhalt des letzten Schreibstands bei abgebrochener Neuberechnung. */
internal class RecalculationLimitsTest : RecalculationFixture() {
    private val records = mutableListOf<LogEntry>()
    private val observer = object : ObservabilityPort {
        override fun currentTraceContext(): TraceContext? = null
        override fun startSpan(span: SpanStart): Span = error("Span")
        override fun count(name: String, delta: Long, attributes: Map<String, String>) = Unit
        override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
        override fun gauge(name: String, read: () -> List<Sample>): Registration = error("gauge")
        override fun log(entry: LogEntry) { records += entry }
    }

    /**
     * @spec SPEC-460 Nr. 11 Getrenntes Budget je Regel und Objekt
     * @spec SPEC-043 a) Zwei Auswertungen am selben Objekt dürfen zusammen die Einzelgrenze übersteigen
     */
    @Test
    fun `zwei Regeln am selben Objekt haben getrennte Schrittkonten`() {
        val fields = anzeige.substringAfter("\"rules\": [").substringBeforeLast("]}")
        val second = fields.replace("display_name", "search_name")
        catalog.activate(a, anzeige.replace(fields, "$fields,$second"))
        val id = create()
        val limited = RuleStands(catalog, ProcessDeclarations(emptyList()), EngineLimits(maxSteps = 7))
        runner(ruleStands = limited).runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        val values = stored(id).properties
        for (field in listOf("display_name", "search_name")) assertEquals(TypedValue.Text("Ada Lovelace"), values[field])
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
    }

    /**
     * @spec SPEC-043 f) Zeit- und Schrittgrenze verhindern jede Teilwirkung
     * @spec SPEC-173 Ein Timeout verbraucht einen Versuch
     */
    @Test
    fun `die Neuberechnung zählt einen Versuch und schreibt bei Abbruch nichts zurück`() {
        var time = 0L
        catalog.activate(a, anzeige)
        val created = create()
        val events = state.outbox.toList()
        val original = stored(created)
        for ((limits, expected) in listOf(
            EngineLimits(maxSteps = 1) to ErrorCode.EVALUATION_BUDGET_EXCEEDED,
            EngineLimits(maxDuration = 1) { time.also { time += 1_000_001L } } to ErrorCode.EVALUATION_TIMEOUT,
        )) {
            val jobsBefore = jobsOf(a).single().attempts
            val selected = RuleStands(catalog, ProcessDeclarations(emptyList()), limits, observer)
            runner(ruleStands = selected).runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
            val failure = records.single { it.fields["code"] == expected.name }
            assertEquals(if (expected == ErrorCode.EVALUATION_TIMEOUT) null else "maxSteps", failure.fields["limit"])
            assertEquals(jobsBefore + 1, jobsOf(a).single().attempts)
            assertEquals(original, stored(created))
            assertEquals(events, state.outbox)
            assertTrue(writeBacks().isEmpty())
            now = now.plusSeconds(3_600)
        }
    }

    private fun writeBacks() = state.audit.filter { it.rulePackageId != null }

    /** @spec SPEC-043 Bei gesenkter Tiefe erreicht der Auftrag weiterhin die Wurzel. */
    @Test
    fun `das Pfadende loest den Auftrag auch unter der Tiefe des Pfads aus`() {
        val root = UUID(0, 33)
        val leaf = UUID(0, 34)
        val edge = RelationInstance(a, UUID(0, 35), "manager", root, leaf, 1)
        val relations = object : RelationStore by UnusedRelations {
            override fun byTarget(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
            ) = listOf(edge).filter { it.targetId == targetId }

            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ) = listOf(edge).filter { it.sourceId == sourceId }
        }
        val limited = managerStand(EngineLimits(maxDepth = 1), observer)
        val local = RecalculationScheduler(limited, jobs, clock, relations = relations)
        val before = ObjectInstance(a, leaf, "identity", "", 1, names("Ada", "Lovelace"))
        val after = before.copy(version = 2, properties = names("Augusta", "Byron"))
        val source = before.copy(id = root)
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            objects.insertFixture(tx, a, source)
            objects.insertFixture(tx, a, after)
            local.schedule(tx, a, before, after, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()))
        }
        val worker = runner(ruleStands = limited, relations = relations)
        val job = checkNotNull(worker.claim(a)).single()
        assertEquals(root, job.objectId)
        assertEquals(JobOutcome.RETRY, worker.process(job))
        val failure = records.single { it.fields["code"] == ErrorCode.EVALUATION_BUDGET_EXCEEDED.name }
        assertEquals("maxDepth", failure.fields["limit"])
        assertEquals(1, jobsOf(a).single().attempts)
        assertEquals(source, state.objects.getValue(Triple(a, "identity", root)))
        assertTrue(writeBacks().isEmpty())
    }
}
