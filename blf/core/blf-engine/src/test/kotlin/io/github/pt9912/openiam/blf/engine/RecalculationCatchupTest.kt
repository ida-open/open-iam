package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class RecalculationCatchupTest : RecalculationFixture() {
    private val retention = Duration.ofDays(1)
    private val transactionLimit = 5
    private val source = ObjectInstance(a, UUID(0, 1), "identity", "", 2, names("Ada", "Lovelace"))
    private val firstActor = ActorRecord("https://idp.example", "ada")
    private val secondActor = ActorRecord("https://idp.example", "grace")
    private val firstCause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(firstActor))
    private val secondCause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(secondActor))
    private val traces = mutableMapOf<Pair<TenantId, UUID>, OutboxTrace>()
    private val rows = mutableListOf<OpenInputCause>()
    private val scopedJobs = object : RecalculationStore by jobs {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
            requireOwnTenant(tx, tenantId)
            return rows.filter { it.tenantId == tenantId && it.objectId in objectIds }
        }

        override fun unattachedCauses(
            tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int,
        ): List<OpenInputCause> {
            requireOwnTenant(tx, tenantId)
            val index = if (after == null) 0 else rows.indexOf(after) + 1
            return rows.drop(index).filter { it.tenantId == tenantId && it.jobs == null }.take(limit)
        }

        override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
            requireOwnTenant(tx, tenantId)
            rows.replaceAll {
                if (it.tenantId == tenantId && it.changeId == changeId) it.copy(jobs = jobIds) else it
            }
        }
    }
    private val outbox = object : OutboxStore by UnusedOutbox {
        override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? {
            requireOwnTenant(tx, tenantId)
            return traces[tenantId to eventId]
        }
    }

    private fun worker(
        initialized: Boolean = true, transactions: UnitOfWork = unitOfWork, read: ObjectStoreReads = objects,
        store: RecalculationStore = scopedJobs, groupSize: Int = 1,
    ) = RecalculationCatchup(
        transactions, InMemoryTenants(tenantStates), SharedCounter, store, outbox, read,
        RecalculationScheduler(stands, store, clock), clock, { initialized }, retention, groupSize = groupSize,
        objectType = { tx, tenant, id ->
            requireOwnTenant(tx, tenant)
            state.objects[Triple(tenant, source.typeId, id)]?.typeId
        },
    )

    private fun seedChange(
        event: Long, version: Long, sentAt: Instant?, inOutbox: Boolean, changedObject: ObjectInstance = source,
    ): OpenInputCause {
        val eventId = UUID(0, event)
        val tenant = changedObject.tenantId
        if (inOutbox) {
            val occurredAt = now.minus(retention).minusSeconds(1)
            traces[tenant to eventId] =
                OutboxTrace(eventId, occurredAt, firstCause, sentAt, sentAt?.let { "0".repeat(64) })
        }
        return OpenInputCause(
            tenant, eventId, changedObject.id, "given_name", null, null, changedObject.id, version, eventId, firstCause, null,
        ).also(rows::add)
    }

    /** @spec SPEC-486 Nr. 1 b) Die offene Eingabe des gestörten Mandanten bleibt, die anderen sind gebunden. */
    @Test
    fun `Abweisung und falscher Digest halten nur den betroffenen Auftrag auf`() {
        val all = listOf(a, b, TenantId("c"))
        tenantStates[all.last()] = TenantState.ACTIVE
        for (tenantId in all) catalog.activate(tenantId, anzeige)
        val digest = "sha256:" + "1".repeat(64)
        val rejected = RejectedRulePackageLoad(RejectedStand("regeln", "1", digest),
            ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        for (broken in all) {
            for (fault in listOf(rejected, BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE))) {
                val group = all.map { tenant ->
                    val event = state.objects.size.toLong() + 100
                    val obj = source.copy(tenantId = tenant, id = UUID(0, event))
                    state.objects[Triple(tenant, obj.typeId, obj.id)] = obj
                    seedChange(event, obj.version, null, inOutbox = false, changedObject = obj)
                }
                val disrupted = object : RecalculationStore by scopedJobs {
                    override fun unattachedCauses(
                        tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int,
                    ): List<OpenInputCause> {
                        if (tenantId == broken) throw fault
                        return scopedJobs.unattachedCauses(tx, tenantId, after, limit)
                    }
                }
                val error = assertThrows(BlfException::class.java) {
                    worker(store = disrupted).runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.AllTenants)
                }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
                val updated = rows.takeLast(group.size)
                assertEquals(listOf(broken), updated.filter { it.jobs == null }.map { it.tenantId })
                assertEquals(all.filter { it != broken }, updated.filter { it.jobs != null }.map { it.tenantId })
                rows.clear()
            }
        }
    }

    /**
     * Nach dem Wiederanlauf zählt eine Änderung über mehrere Seiten als eine Einheit. Die Frist gilt ab ihrem Ende.
     *
     * @spec LH-FA-03.a Nr. 5 a) und b)
     * @spec SPEC-402 Nr. 3 c)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Nachholen bindet fällige Änderungen einmal und lässt übrige Zeilen offen`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source.copy(version = 5)
        val fresh = seedChange(10, 2, now.minus(retention).plusSeconds(1), inOutbox = true)
        val unsent = seedChange(11, 3, null, inOutbox = true)
        val missing = seedChange(12, 4, null, inOutbox = false)
        rows.add(rows.lastIndex, missing.copy(attributeId = "family_name", causes = secondCause))
        val expired = seedChange(13, 5, now.minus(retention), inOutbox = true)

        val beforeRestart = worker()
        assertEquals(WorkResult(1, true), beforeRestart.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        val firstJob = jobsOf(a).single()
        val restarted = worker()
        assertEquals(WorkResult(1, false), restarted.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        assertEquals(WorkResult(0, false), restarted.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))

        val recovered = jobsOf(a).associateBy { it.causeVersion }
        assertEquals(2, jobsOf(a).size)
        assertEquals(setOf(missing.causeVersion, expired.causeVersion), recovered.keys)
        assertEquals(firstJob, recovered.getValue(firstJob.causeVersion))
        val recoveredMissing = recovered.getValue(missing.causeVersion)
        assertEquals(setOf(firstActor, secondActor), recoveredMissing.causes.actors)
        assertEquals(List(2) { listOf(recoveredMissing.jobId) },
            rows.filter { it.changeId == missing.changeId }.map { it.jobs })
        assertEquals(listOf(recovered.getValue(expired.causeVersion).jobId),
            rows.single { it.changeId == expired.changeId }.jobs)
        assertNull(rows.single { it.changeId == fresh.changeId }.jobs)
        assertNull(rows.single { it.changeId == unsent.changeId }.jobs)
    }

    /**
     * @spec LH-FA-03.a Nr. 5 b)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Mehrere Eingaben derselben Änderung zählen auch über eine Seitengrenze als eine Einheit`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source
        val change = seedChange(10, source.version, null, inOutbox = false)
        rows.add(0, change.copy(attributeId = "family_name"))

        assertEquals(WorkResult(1, false), worker().runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        assertEquals(List(2) { listOf(jobsOf(a).single().jobId) }, rows.map { it.jobs })
    }

    /**
     * R12: Liefert der Speicher zur geänderten Kennung die Zeile eines anderen Mandanten, gilt das Objekt als fehlend:
     * Die Eingabe ist ohne Auftrag gebunden.
     *
     * @spec SPEC-300 Nr. 5 fremde Zeile beim Nachholen
     */
    @Test
    fun `Nachholen legt über die Zeile eines anderen Mandanten keinen Auftrag an`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source
        seedChange(10, source.version, null, inOutbox = false)
        val foreign = object : ObjectStoreReads by objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ) = source.copy(tenantId = b)
        }
        assertEquals(WorkResult(1, false),
            worker(read = foreign).runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        assertEquals(emptyList<Any>(), jobsOf(a))
        assertEquals(emptyList<UUID>(), rows.single().jobs)
    }

    /** @spec SPEC-486 Nr. 1 a) und Nr. 3 */
    @Test
    fun `Nachholen ruht für gesperrte Mandanten und weist unbekannte Mandanten ab`() {
        tenantStates[a] = TenantState.SUSPENDED
        tenantStates[b] = TenantState.DELETED
        seedChange(10, 2, null, inOutbox = false)
        val catchup = worker()

        assertEquals(WorkResult(0, false), catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        assertEquals(WorkResult(0, false), catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.AllTenants))
        for (absent in listOf(b, TenantId("unbekannt"))) {
            assertEquals(ErrorCode.TENANT_UNKNOWN, assertThrows(BlfException::class.java) {
                catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(absent))
            }.code)
        }
        assertNull(rows.single().jobs)
    }

    /**
     * Der Gesamtaufruf zählt je Mandant eine Gruppe und meldet jede im Geltungsraum verbleibende fällige Einheit.
     *
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `Ein fälliger Rest im ersten Mandanten bleibt im Gesamtaufruf sichtbar`() {
        catalog.activate(a, anzeige)
        catalog.activate(b, anzeige)
        val other = source.copy(tenantId = b, id = UUID(0, 2))
        state.objects[Triple(a, source.typeId, source.id)] = source.copy(version = 3)
        state.objects[Triple(b, other.typeId, other.id)] = other
        seedChange(10, 2, null, inOutbox = false)
        seedChange(11, 3, null, inOutbox = false)
        seedChange(12, 2, null, inOutbox = false, changedObject = other)
        val catchup = worker()

        assertEquals(WorkResult(2, true), catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.AllTenants))
        assertEquals(listOf(1, 1), listOf(jobsOf(a).size, jobsOf(b).size))
        assertEquals(WorkResult(1, false), catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.AllTenants))
        assertEquals(listOf(2, 1), listOf(jobsOf(a).size, jobsOf(b).size))
    }

    /** @spec SPEC-486 Nr. 1 a) und b) */
    @Test
    fun `Ausfall eines Mandanten lässt den nächsten Mandanten nachholen`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source
        seedChange(10, source.version, null, inOutbox = false)
        catalog.activate(b, anzeige)
        val other = source.copy(tenantId = b, id = UUID(0, 2))
        state.objects[Triple(b, other.typeId, other.id)] = other
        seedChange(11, other.version, null, inOutbox = false, changedObject = other)
        val seen = mutableListOf<TenantId>()
        val transactions = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant) {
                    seen += scope.tenantId
                    if (scope.tenantId == a) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return unitOfWork.execute(scope, work)
            }
        }
        val catchup = worker(transactions = transactions)

        val failure = assertThrows(BlfException::class.java) {
            catchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(a, b), seen)
        assertNull(rows.single { it.tenantId == a }.jobs)
        assertEquals(listOf(jobsOf(b).single().jobId), rows.single { it.tenantId == b }.jobs)
    }

    /**
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-445
     */
    @Test
    fun `Fällige Änderung wird im letzten zulässigen Transaktionsversuch nachgeholt`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source
        seedChange(10, source.version, null, inOutbox = false)
        unitOfWork.conflictsBeforeSuccess = transactionLimit - 1

        assertEquals(WorkResult(1, false), worker().runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        assertEquals(listOf(jobsOf(a).single().jobId), rows.single().jobs)
    }

    /**
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-445
     */
    @Test
    fun `Erschöpfte Transaktionsversuche lassen die Änderung offen`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source
        seedChange(10, source.version, null, inOutbox = false)
        unitOfWork.conflictsBeforeSuccess = transactionLimit

        val failure = assertThrows(BlfException::class.java) {
            worker().runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a))
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(emptyList<Any>(), jobsOf(a))
        assertNull(rows.single().jobs)
    }

    /** @spec SPEC-486 Nr. 3 */
    @Test
    fun `Nachholen setzt Initialisierung und passenden Geltungsraum voraus`() {
        val work = BackgroundWork.RECALCULATION_CATCHUP
        val scope = WorkScope.Tenant(a)
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows(BlfException::class.java) {
            worker(initialized = false).runDue(work, scope)
        }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows(BlfException::class.java) {
            worker().runDue(BackgroundWork.RECALCULATION, scope)
        }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows(BlfException::class.java) {
            worker().runDue(work, WorkScope.Installation)
        }.code)
    }

    /** Zeilen beider Mandanten in ihrer Folge; hält jede gelieferte Zeile fest und weist fremde Cursor ab. */
    private inner class MixedCauses(private val delivered: MutableList<OpenInputCause>) :
        RecalculationStore by scopedJobs {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
            rows.filter { it.objectId in objectIds }

        override fun unattachedCauses(
            tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int,
        ): List<OpenInputCause> {
            if (after != null && after.tenantId != tenantId) throw ScopeViolation()
            val index = rows.indexOfFirst { it.changeId == after?.changeId && it.attributeId == after.attributeId }
            return rows.drop(index + 1).filter { it.jobs == null }.take(limit).also { delivered += it }
        }
    }

    /**
     * Q3, Q4: Fremde offene Urheber füllen die erste Seite, stehen am Ende einer vollen Seite und liegen an der
     * Änderung des eigenen Eintrags. Ein Aufruf holt beide eigenen nach und liest jede Zeile einmal; kein Auftrag trägt
     * den fremden Urheber.
     *
     * @spec SPEC-300 Nr. 5 fremde offene Urheber
     * @spec SPEC-441 Nr. 6 e) Cursor hinter einer fremden Zeile
     */
    @Test
    fun `fremde offene Urheber gehen in keinen Auftrag ein und halten die eigenen nicht auf`() {
        catalog.activate(a, anzeige)
        state.objects[Triple(a, source.typeId, source.id)] = source.copy(version = 3)
        val foreign = source.copy(tenantId = b)
        repeat(2) { seedChange(5L + it, 2, null, inOutbox = false, changedObject = foreign) }
        val first = seedChange(10, 2, null, inOutbox = false)
        rows += first.copy(tenantId = b, attributeId = "x", causes = secondCause)
        val second = seedChange(11, 3, null, inOutbox = false)
        seedChange(12, 3, null, inOutbox = false, changedObject = foreign)
        val before = rows.toList()
        val delivered = mutableListOf<OpenInputCause>()

        val log = storeLog {
            assertEquals(WorkResult(2, false), worker(store = MixedCauses(delivered), groupSize = 2)
                .runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)))
        }

        assertEquals(before, delivered)
        val scheduled = jobsOf(a)
        assertEquals(setOf(first.causeVersion, second.causeVersion), scheduled.map { it.causeVersion }.toSet())
        assertEquals(setOf(firstActor), scheduled.flatMap { it.causes.actors }.toSet())
        assertEquals(before.filter { it.tenantId == b }, rows.filter { it.tenantId == b })
        assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
    }

    /**
     * Q7: Zwei eigene, noch nicht abgelaufene Eingaben kehren im Kreis wieder. Der Lauf endet mit
     * `PERSISTENCE_UNAVAILABLE` und ohne Auftrag, sobald ein Cursor zum zweiten Mal entsteht.
     *
     * @spec SPEC-441 Nr. 1 a) Seite, die zu einem Cursor zurückkehrt
     */
    @Test
    fun `ein Kreis eigener Zeilen beendet das Nachholen`() {
        val circle = listOf(10L, 11L).map { seedChange(it, 2, null, inOutbox = true) }
        var reads = 0
        val store = object : RecalculationStore by scopedJobs {
            override fun unattachedCauses(tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int) =
                listOf(circle[reads++ % 2]).also { check(reads < 10) { "Kreis" } }
        }
        val failure = assertThrows(BlfException::class.java) {
            storeLog { worker(store = store).runDue(BackgroundWork.RECALCULATION_CATCHUP, WorkScope.Tenant(a)) }
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(3, reads)
        assertEquals(emptyList<Any>(), jobsOf(a))
    }
}
