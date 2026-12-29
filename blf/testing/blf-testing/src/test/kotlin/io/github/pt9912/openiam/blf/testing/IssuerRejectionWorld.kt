package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.rejection.IssuerRejections
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import io.github.pt9912.openiam.blf.testing.memory.MemoryBackgroundWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Die Installationsarbeit sieht die Zeilen und die Kette der Erfassung. Mandantenarbeit führt sie keine. */
internal class IssuerRejectionWorld : IssuerRejectionFixture,
    IssuerRejectionSummaryFixture by MemoryBackgroundWork(null, setOf(BackgroundWork.ISSUER_REJECTION_SUMMARY)) {
    val now: Instant get() = current
    private var current: Instant = Instant.parse("2032-03-04T05:06:07.123456789Z")
    private var initialized = true
    val db = SatzWelt(clock = { now })
    val metrics = MemoryObservability(null)
    var rejectEvent: (AuditEventDraft) -> Boolean = { false }
    private var next = 0

    fun core(
        limits: RejectionLimits = RejectionLimits(3), id: String? = db.installation,
        store: RecordStore = db.records, unit: UnitOfWork = db.unit, signals: ObservabilityPort? = metrics,
        groupSize: Int = GROUP_SIZE, beforeAppend: () -> Unit = {},
    ) = IssuerRejections(
        unit, store, object : AuditWriter by db.writer {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                beforeAppend()
                db.writer.append(tx, scope, events)
                check(events.none(rejectEvent))
            }
        }, id, db.clock, { initialized }, limits, groupSize, signals,
    )

    var port = core()
        private set

    fun subject() = IssuerRejectionSubject(object : IssuerRejectionPort by port {
        override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) =
            port.record(issuer, principalId, tenantId, correlationId)
    }, this)

    /** BGW-SC-05 und BGW-SC-08 vergleichen am Kern nach jedem abgewiesenen Aufruf sämtliche Spalten. */
    fun backgroundSubject(target: BackgroundWorkPort = port): BackgroundWorkSubject {
        val observed = BackgroundWorkPort { work, scope ->
            val before = counters()
            try {
                target.runDue(work, scope)
            } catch (failure: BlfException) {
                oracle(counters() == before) { "abgewiesener Aufruf verändert die Zählerzeile" }
                throw failure
            }
        }
        return BackgroundWorkSubject(observed, this)
    }

    fun counters() = db.unit.execute(TransactionScope.Installation) { tx ->
        val page = db.records.find(tx, null, TABLE, RecordQuery(limit = 100))
        check(page.next == null)
        page.records.map { it.fields.toMap() }
    }

    override fun configure(installationId: String?, limit: Int, window: Duration) {
        port = core(RejectionLimits(limit, window), installationId)
    }

    override fun tenant(tenantId: TenantId, state: TenantState) = db.tenant(tenantId, state)
    override fun chain(scope: TransactionScope) = db.records(scope)

    override fun setInstallationAuditWritable(writable: Boolean) {
        rejectEvent = { !writable }
    }

    override fun setReady(ready: Boolean) {
        initialized = ready
    }

    override fun setNow(now: Instant) {
        current = now
    }

    fun record(issuer: String = "I", target: IssuerRejectionPort = port) {
        target.record(issuer, "P", ContractTenants.A, UUID.randomUUID().toString())
    }

    fun row(issuer: String = "I") = db.unit.execute(TransactionScope.Installation) {
        db.records.get(it, null, TABLE, listOf(TypedValue.Text(issuer)), LockMode.NONE)?.fields
    }

    fun events() = chain(TransactionScope.Installation).map { it.event.draft }

    fun counts(): List<ReceivedSignal> {
        metrics.export()
        return metrics.received().filterIsInstance<ReceivedSignal.Counter>()
    }

    fun run() = port.runDue(BackgroundWork.ISSUER_REJECTION_SUMMARY, WorkScope.Installation)

    override fun groupSize(work: BackgroundWork) = GROUP_SIZE

    override fun makeIssuerSummariesDue(count: Int): Set<String> {
        val issuers = List(count) { "issuer-${next++}" }
        for (issuer in issuers) repeat(4) { record(issuer) }
        setNow(now.plusSeconds(3600))
        return issuers.toSet()
    }

    override fun dueIssuerSummaries() = db.unit.execute(TransactionScope.Installation) { tx ->
        db.records.find(tx, null, TABLE, RecordQuery(limit = 100)).records.filter { row ->
            val time = row.fields["summary_due_at"] as? TypedValue.Text
            time != null && Instant.parse(time.value) <= now
        }.map { (it.fields["issuer"] as TypedValue.Text).value }.toSet()
    }

    override fun processedIssuerSummaries() = events().filter { it.action == "ISSUER_REJECTION_SUMMARY" }
        .map { it.objectRef.id }

    companion object {
        const val GROUP_SIZE = 2
        const val TABLE = "blf_installation_issuer_rejection"
    }
}
