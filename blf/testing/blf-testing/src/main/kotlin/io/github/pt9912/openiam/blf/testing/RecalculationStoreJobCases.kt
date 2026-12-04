package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.UUID

/** Der Teil von `PERS-CT-12` (SPEC-441 Nr. 9) für Aufträge: `list`, die Zählungen und `unfinished`. */
internal object RecalculationStoreJobCases {
    private val R1 = RECALC_RULES
    private val R2 = RECALC_OTHER_RULES
    private val R3 = RuleVersion(RECALC_PACKAGE, "3")
    private val LATER: Instant = RECALC_NOW.plusSeconds(3600)
    private val O1 = recalcObject(1)
    private val O2 = recalcObject(2)
    private val O3 = recalcObject(3)
    private val O4 = recalcObject(4)

    /** Ein Auftrag, den `due` nicht nennt (`nextRunAt` liegt nach dem Zeitpunkt der Fälle von `due`). */
    private fun job(
        tenantId: TenantId,
        id: Long,
        status: RecalculationStatus,
        objectNumber: Long,
        rules: RuleVersion,
        jobId: UUID = contractId(id),
    ) = recalcJob(tenantId, id, status, LATER, null, 1, 500 + objectNumber, jobId, rules)

    /**
     * `list` ordnet aufsteigend nach `jobId` (vorzeichenlos), filtert nach `status` und `objectId` zugleich und nennt
     * jeden Auftrag in Seiten genau einmal; `countPending` und `countQuarantined` zählen je Stand der Regeln und
     * gleichen
     * der Liste, `IN_PROGRESS` zählt nicht mit (Stand R3, der Fall liest ihn nicht); `unfinished` nennt `PENDING`,
     * `IN_PROGRESS` und `QUARANTINED` der genannten Objekte, nicht `COMPLETED`.
     */
    internal fun listsAndCounts(subject: RecalculationStoreSubject) {
        val pending = job(A, 101, RecalculationStatus.PENDING, 1, R1)
        val high = job(A, 102, RecalculationStatus.QUARANTINED, 1, R1, highId(102))
        val quarantined = job(A, 103, RecalculationStatus.QUARANTINED, 2, R2)
        val completed = job(A, 104, RecalculationStatus.COMPLETED, 2, R1)
        val pendingOther = job(A, 105, RecalculationStatus.PENDING, 3, R2)
        val pendingLast = job(A, 106, RecalculationStatus.PENDING, 3, R2)
        val running = recalcJob(
            A, 108, RecalculationStatus.IN_PROGRESS, LATER, LATER.plusSeconds(60), 1, 504, ruleVersion = R3,
        )
        val inB = job(B, 101, RecalculationStatus.QUARANTINED, 1, R1)
        val pendingB = job(B, 107, RecalculationStatus.PENDING, 1, R1)
        subject.insertAll(
            jobs = listOf(pendingLast, high, running, inB, pending, completed, pendingB, quarantined, pendingOther),
        )
        val all = listOf(pending, quarantined, completed, pendingOther, pendingLast, running, high)
        subject.order(all)
        subject.filters(pending, quarantined, high, pendingOther, pendingLast)
        oracle(subject.list(B) == listOf(inB, pendingB)) { "list unter B nennt nicht allein die Aufträge von B" }
        subject.counts(all)
        subject.unfinishedJobs(listOf(pending, high, quarantined, pendingOther, pendingLast), running, inB, pendingB)
    }

    private fun RecalculationStoreSubject.order(all: List<RecalculationJob>) {
        oracle(list(A) == all) { "list nennt nicht jeden Auftrag aufsteigend nach der vorzeichenlosen jobId" }
        oracle(list(A, limit = 7) == all && list(A, limit = 8) == all) { "list mit limit an der Grenze weicht ab" }
        oracle(list(A, limit = 2) == all.take(2)) { "list mit limit 2 nennt nicht die ersten beiden" }
        oracle(list(A, after = all[3].jobId) == all.drop(4)) { "list mit after nennt nicht die Aufträge dahinter" }
        for (size in listOf(2, 4)) {
            val pages = collectPages<RecalculationJob>("list", size) { after, n ->
                list(A, after = after?.jobId, limit = n)
            }
            oracle(pages == all) {
                "list in Seiten zu $size nennt nicht jeden Auftrag genau einmal"
            }
        }
    }

    private fun RecalculationStoreSubject.filters(
        pending: RecalculationJob,
        quarantined: RecalculationJob,
        high: RecalculationJob,
        pendingOther: RecalculationJob,
        pendingLast: RecalculationJob,
    ) {
        oracle(list(A, status = RecalculationStatus.QUARANTINED) == listOf(quarantined, high)) {
            "list mit status nennt nicht allein die Aufträge in diesem Zustand"
        }
        oracle(list(A, objectId = O1) == listOf(pending, high)) { "list mit objectId nennt nicht allein dieses Objekt" }
        oracle(list(A, RecalculationStatus.QUARANTINED, O1) == listOf(high)) {
            "list mit status und objectId weicht ab"
        }
        oracle(list(A, RecalculationStatus.PENDING, O3) == listOf(pendingOther, pendingLast)) {
            "list mit status PENDING und objectId O3 weicht ab"
        }
    }

    private fun RecalculationStoreSubject.counts(all: List<RecalculationJob>) {
        fun fromList(status: RecalculationStatus) = all.filter { it.status == status }.groupingBy { it.ruleVersion }
            .eachCount().mapValues { it.value.toLong() }
        val pending = pendingCount(A).filterKeys { it != R3 }
        val quarantined = quarantinedCount(A)
        oracle(pending == mapOf(R1 to 1L, R2 to 2L)) {
            "countPending nennt nicht die Zahl je Stand der Regeln: $pending"
        }
        oracle(pending == fromList(RecalculationStatus.PENDING)) { "countPending weicht von der Liste ab" }
        oracle(quarantined == mapOf(R1 to 1L, R2 to 1L)) { "countQuarantined weicht ab: $quarantined" }
        oracle(quarantined == fromList(RecalculationStatus.QUARANTINED)) { "countQuarantined weicht von der Liste ab" }
        oracle(pendingCount(B) == mapOf(R1 to 1L)) { "countPending unter B nennt nicht allein B" }
        oracle(quarantinedCount(B) == mapOf(R1 to 1L)) { "countQuarantined unter B nennt nicht allein B" }
    }

    private fun RecalculationStoreSubject.unfinishedJobs(
        open: List<RecalculationJob>,
        running: RecalculationJob,
        inB: RecalculationJob,
        pendingB: RecalculationJob,
    ) {
        val (pending, high, quarantined, pendingOther, pendingLast) = open
        val both = unfinished(A, O1, O3)
        oracle(both.size == 4 && both.toSet() == setOf(pending, high, pendingOther, pendingLast)) {
            "unfinished nennt nicht genau die nicht abgeschlossenen Aufträge der Objekte"
        }
        oracle(unfinished(A, O2) == listOf(quarantined)) {
            "unfinished nennt einen abgeschlossenen oder übergeht QUARANTINED"
        }
        oracle(unfinished(A, O1).toSet() == setOf(pending, high)) {
            "unfinished nennt nicht allein die Aufträge des Objekts"
        }
        oracle(unfinished(A, O4) == listOf(running)) { "unfinished übergeht einen Auftrag in IN_PROGRESS" }
        oracle(unfinished(A).isEmpty()) { "unfinished ohne Objekte nennt Aufträge" }
        oracle(unfinished(B, O1).toSet() == setOf(inB, pendingB)) { "unfinished unter B nennt nicht allein B" }
    }
}
