package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class IssuerRejectionPersistenceTest {
    private val w = IssuerRejectionWorld()
    private val work = BackgroundWork.ISSUER_REJECTION_SUMMARY

    /**
     * @spec SPEC-441 Nr. 1 a)
     * @spec SPEC-446 Nr. 3 b)
     */
    @Test
    fun `fremde Zählerzeile unter der Sperre beendet Erfassung und Sammlung ohne Wirkung`() {
        w.record()
        repeat(4) { w.record("J") }
        val store = object : RecordStore by w.db.records {
            override fun get(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
            ): Record? {
                val wrong = if (key.single() == TypedValue.Text("I")) "J" else "I"
                return w.db.records.get(tx, tenantId, table, listOf(TypedValue.Text(wrong)), lock)
            }
        }
        val port = w.core(store = store)
        unavailable { w.record(target = port) }
        w.setNow(w.now.plusSeconds(3600))
        unavailable { port.runDue(work, WorkScope.Installation) }
        assertEquals(WorkResult(1, false), w.run())
        assertEquals(listOf("J"), w.processedIssuerSummaries())
    }

    /**
     * @spec SPEC-441 Nr. 1 a)
     * @spec SPEC-446 Nr. 3 f)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `die ganze Seite wird vor der ersten Verarbeitung auf Grenze Ordnung und Cursor geprüft`() {
        w.makeIssuerSummariesDue(2)
        badPage(1) { it }
        badPage(2) { listOf(it.first(), it.first()) }
        badPage(2) { it.reversed() }
        badPage(2, RecordCursor(emptyList())) { it }
        badPage(2) { listOf(it.first(), changed(it.last(), "summary_due_at", null)) }
        val past = TypedValue.Text(w.now.minusSeconds(1).toString())
        val future = TypedValue.Text(w.now.plusSeconds(1).toString())
        badPage(2) { listOf(it.first(), dueAt(it.last(), future)) }
        badPage(2) { listOf(it.first(), dueAt(it.last(), past)) }
        badPage(2) { listOf(dueAt(it.first(), past), it.first()) }
        badPage(2) { listOf(it.first(), changed(it.last(), "window_end", future)) }
        badPage(2) { listOf(it.first(), changed(it.last(), "over_count", TypedValue.Integer(2))) }
        badPage(2) { listOf(it.first(), changed(it.last(), "over_count", TypedValue.Integer(0))) }
        assertEquals(WorkResult(2, false), w.run())
    }

    private fun changed(row: Record, field: String, value: RecordValue?) = Record(row.fields + (field to value))

    private fun dueAt(row: Record, time: TypedValue.Text) =
        changed(changed(row, "summary_due_at", time), "window_end", time)

    private fun badPage(limit: Int, next: RecordCursor? = null, change: (List<Record>) -> List<Record>) {
        val store = object : RecordStore by w.db.records {
            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                val rows = w.db.records.find(tx, tenantId, table, query.copy(limit = 2)).records
                return RecordPage(change(rows), next)
            }
        }
        unavailable { w.core(store = store, groupSize = limit).runDue(work, WorkScope.Installation) }
    }

    private fun unavailable(action: () -> Unit) {
        val before = w.counters()
        val audit = w.events()
        val counts = w.counts()
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { action() }.code)
        assertEquals(before, w.counters())
        assertEquals(audit, w.events())
        assertEquals(counts, w.counts())
        val logs = w.metrics.received().filterIsInstance<ReceivedSignal.Log>()
        assertEquals(mapOf("scope" to "installation", "code" to "PERSISTENCE_UNAVAILABLE"), logs.last().fields)
    }

    /**
     * @spec SPEC-486 Nr. 3
     * @spec SPEC-486 Nr. 4 BGW-SC-05 und BGW-SC-08 am Kern
     */
    @Test
    fun `eine isolierte Änderung an total oder over_count bei gleichem Fehler färbt beide Szenarien rot`() {
        for (field in listOf("total", "over_count")) {
            val report = BackgroundWorkScenarios.run("issuer-counter-$field") {
                val fixture = IssuerRejectionWorld()
                fixture.backgroundSubject(damaged(fixture, field))
            }
            val failures = report.cases.filter { it.verdict != Verdict.PASS }
            assertEquals(listOf("BGW-SC-05", "BGW-SC-08"), failures.map { it.fixtureId })
            assertTrue(failures.all { it.verdict == Verdict.FAIL && "Zählerzeile" in it.detail.orEmpty() })
        }
    }

    private fun damaged(fixture: IssuerRejectionWorld, field: String) = BackgroundWorkPort { job, scope ->
        try {
            fixture.port.runDue(job, scope)
        } catch (failure: BlfException) {
            val row = fixture.counters().singleOrNull()
            if (row != null) {
                val number = (row.getValue(field) as TypedValue.Integer).value
                fixture.db.unit.execute(TransactionScope.Installation) { tx ->
                    check(fixture.db.records.update(
                        tx, null, IssuerRejectionWorld.TABLE, listOf(checkNotNull(row["issuer"])),
                        Record(emptyMap()), Record(mapOf(field to TypedValue.Integer(number + 1))),
                    ))
                }
            }
            throw failure
        }
    }

    /**
     * @spec SPEC-352 Nr. 7 e), g)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `der Kettenkopf folgt auf Sperre und Schreiben der Zeile und bleibt beim Überhang frei`() {
        val trace = mutableListOf<String>()
        val store = object : RecordStore by w.db.records {
            override fun get(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
            ) = w.db.records.get(tx, tenantId, table, key, lock).also { trace += lock.name }

            override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) =
                w.db.records.insert(tx, tenantId, table, record).also { trace += "insert" }

            override fun update(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>,
                expected: Record, changes: Record,
            ) = w.db.records.update(tx, tenantId, table, key, expected, changes).also { trace += "update" }
        }
        val port = w.core(store = store, beforeAppend = { trace += "append" })
        repeat(4) { w.record(target = port) }
        w.setNow(w.now.plusSeconds(3600))
        assertEquals(WorkResult(1, false), port.runDue(work, WorkScope.Installation))
        assertEquals(listOf(
            "EXCLUSIVE", "insert", "append",
            "EXCLUSIVE", "update", "append",
            "EXCLUSIVE", "update", "append",
            "EXCLUSIVE", "update",
            "EXCLUSIVE", "update", "append",
        ), trace)
    }
}
