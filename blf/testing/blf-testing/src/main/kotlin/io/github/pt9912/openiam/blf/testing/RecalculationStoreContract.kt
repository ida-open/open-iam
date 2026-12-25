package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `RecalculationStore`: die `UnitOfWork` und der Speicher. Den Zustand stellt jeder Fall über die
 * Operationen des Ports her und liest ihn über `find`, `findByCause`, `due`, `list`, `openCauses`, `openActivations`
 * und `findBlock` sowie `completedSequences`; der Aufrufer legt die Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 */
class RecalculationStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: RecalculationStore,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `RecalculationStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object RecalculationStoreContract {
    const val PORT_ID = "recalculation-store"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RecalculationStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-06", ::causesAreUnitedAndStaleLeaseIsRefused),
        ContractCase("PERS-CT-12", ::pendingWork),
        ContractCase("PERS-CT-18", RecalculationStoreScope::scopeIsChecked),
        ContractCase("PERS-CT-24", RecalculationStoreKeyCases::countsAndCompletion),
        ContractCase("PERS-CT-25", ::keysAndPutBlock),
        ContractCase("PERS-CT-26", RecalculationStoreKeyCases::eraseCounts),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-02", ::selectionStaysInTheTenant),
        ContractCase("ISO-03", ::changesStayInTheTenant),
        ContractCase("ISO-06", ::workersStayInTheTenant),
        ContractCase("PERS-CT-28", AbortedTransactions::recalculationAfterConflict)
            .partial(AbortedTransactions.PARTIAL_RECALCULATION),
    )

    /** `PERS-CT-25`: Schlüssel, Ordnung, Vermerke und Berechnungsstände. */
    private fun keysAndPutBlock(subject: RecalculationStoreSubject) {
        RecalculationStoreBlockCases.removalComparesVersion(subject)
        RecalculationStoreKeyCases.openEntryKeys(subject)
        RecalculationStoreKeyCases.blockKeys(subject)
        RecalculationStorePortableCases.portableBaselines(subject)
        RecalculationStandCases.completedSequences(subject)
    }

    private fun RecalculationStoreSubject.find(tenantId: TenantId, id: UUID) =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, id, false) }

    private fun RecalculationStoreSubject.insert(vararg jobs: RecalculationJob) =
        jobs.groupBy { it.tenantId }.forEach { (tenantId, own) ->
            unitOfWork.inTenant(tenantId) { tx -> own.forEach { store.insert(tx, tenantId, it) } }
        }

    private fun RecalculationStoreSubject.due(tenantId: TenantId, limit: Int = 100) =
        unitOfWork.read(tenantId) { tx -> store.due(tx, tenantId, RECALC_NOW, limit) }

    /** Abbruch nach `insert` und nach `update` lässt den Zustand vor der Transaktion. */
    private fun abortKeepsNothing(subject: RecalculationStoreSubject) = with(subject) {
        val created = recalcJob(A, 1)
        val changed = created.copy(status = RecalculationStatus.IN_PROGRESS, leaseVersion = 2, attempts = 3)
        abortAfterEachWrite(
            unitOfWork,
            TransactionScope.Tenant(A),
            listOf(
                { tx -> store.insert(tx, A, created) },
                { tx -> oracle(store.update(tx, A, changed, 1)) { "update mit gültiger leaseVersion ist false" } },
            ),
            PORT_ID,
        ) { find(A, created.jobId) == null }
        insert(created)
        oracle(find(A, created.jobId) == created) { "der festgeschriebene Auftrag ist nicht unverändert sichtbar" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.update(tx, A, changed, 1)) { "update mit gültiger leaseVersion ist false" }
        }
        oracle(find(A, created.jobId) == created) { "abgebrochenes update blieb sichtbar" }
        RecalculationStoreScope.abortedWrites(subject)
    }

    private fun causesAreUnitedAndStaleLeaseIsRefused(subject: RecalculationStoreSubject) {
        staleLeaseIsRefused(subject)
        causesAreUnited(subject)
    }

    /** Zwei Transaktionen vereinigen die Urheber desselben Auftrags; die zweite liest ihn mit `forUpdate` danach. */
    private fun causesAreUnited(subject: RecalculationStoreSubject) = with(subject) {
        val created = recalcJob(A, 3)
        insert(created)
        val firstActor = ActorRecord("https://idp", "contract-first", contractId(78))
        val secondActor = ActorRecord("https://idp", "contract-second", contractId(79))
        fun united(stored: RecalculationJob, origin: CauseOrigin, actor: ActorRecord) = stored.copy(
            causes = CauseSet.of(stored.causes.origins + origin, stored.causes.actors + actor, stored.causes.unknown),
        )
        val read = Signal(timing)
        val finish = Signal(timing)
        val first = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                val stored = store.find(tx, A, created.jobId, true)
                oracle(stored == created) { "find mit forUpdate liefert den Auftrag nicht unverändert" }
                read.release()
                finish.await()
                val merged = united(created, CauseOrigin.DRIFT, firstActor)
                oracle(store.update(tx, A, merged, created.leaseVersion)) {
                    "update mit passender leaseVersion ist false"
                }
            }
        }
        try {
            read.await()
            val second = Background(timing) { arrival ->
                unitOfWork.inTenant(A) { tx ->
                    arrival.reached()
                    val stored = store.find(tx, A, created.jobId, true)
                    oracle(stored != null) { "find mit forUpdate liefert den Auftrag nicht" }
                    val merged = united(stored!!, CauseOrigin.OPERATION, secondActor)
                    oracle(store.update(tx, A, merged, stored.leaseVersion)) {
                        "update mit gelesener leaseVersion ist false"
                    }
                }
            }
            val waits = second.stillWaiting()
            oracle(waits || second.isConflict()) {
                "find mit forUpdate wartet nicht auf die Transaktion, die den Auftrag hält"
            }
            finish.release()
            first.result()
            if (waits) second.result()
            val secondOrigins = if (waits) setOf(CauseOrigin.OPERATION) else emptySet()
            val secondActors = if (waits) setOf(secondActor) else emptySet()
            val origins = created.causes.origins + CauseOrigin.DRIFT + secondOrigins
            val actors = created.causes.actors + firstActor + secondActors
            val expected = created.copy(causes = CauseSet.of(origins, actors, created.causes.unknown))
            oracle(find(A, created.jobId) == expected) {
                "die Urheber beider Transaktionen sind nicht vereinigt erhalten"
            }
        } finally {
            finish.release()
        }
    }

    /** `update` mit veralteter `leaseVersion` ist `false` ohne Wirkung. */
    private fun staleLeaseIsRefused(subject: RecalculationStoreSubject) = with(subject) {
        val created = recalcJob(A, 2, leaseVersion = 4)
        insert(created)
        val taken = created.copy(status = RecalculationStatus.IN_PROGRESS, leaseVersion = 5)
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.update(tx, A, taken, 3)) { "update mit veralteter leaseVersion ist true" }
        }
        oracle(find(A, created.jobId) == created) { "update mit veralteter leaseVersion änderte den Auftrag" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.update(tx, A, taken, 4)) { "update mit passender leaseVersion ist false" }
        }
        oracle(find(A, created.jobId) == taken) { "update mit passender leaseVersion schrieb den Auftrag nicht" }
    }

    /**
     * `PERS-CT-12`: die Abfragen und Zählungen, die offenen Urheber, die Aktivierungsaufträge und die Vermerke
     * (`RecalculationStoreJobCases` und die Fälle darunter), die Auswahl von `due` und wiederholte Einfügungen.
     */
    private fun pendingWork(subject: RecalculationStoreSubject) {
        RecalculationStoreJobCases.listsAndCounts(subject)
        RecalculationStoreInputCases.openCauseLifecycle(subject)
        RecalculationStoreInputCases.activations(subject)
        RecalculationStoreBlockCases.blocksCompareAndSet(subject)
        dueSelectsTheDueJobs(subject)
        jobIdentity(subject)
    }

    /**
     * Gleiche Schreibweise der Ursachen erlaubt zwei Aufträge. Wiederholungen und belegte Jobkennungen ändern nichts.
     */
    private fun jobIdentity(subject: RecalculationStoreSubject) = with(subject) {
        val initial = recalcJob(A, 901)
        val packageId = initial.causeId.toString()
        val change = initial.copy(ruleVersion = initial.ruleVersion.copy(packageId = packageId))
        val activation = change.copy(jobId = contractId(902), cause = RecalculationCause.Activation(packageId))
        val replay = activation.copy(jobId = contractId(903))
        insert(change, activation, replay)
        oracle(find(A, replay.jobId) == null) { "die wiederholte Aktivierungsursache erhielt eine zweite Jobkennung" }
        val failure = runCatching { insert(activation.copy(jobId = change.jobId)) }.exceptionOrNull()
        oracle(failure is TransactionFailed && failure.kind == TransactionFailed.Kind.CONFLICT) {
            "die belegte Jobkennung führte nicht zu CONFLICT: $failure"
        }
        oracle(find(A, change.jobId) == change) { "der Änderungsauftrag ist nicht unverändert sichtbar" }
        oracle(find(A, activation.jobId) == activation) { "der Aktivierungsauftrag ist nicht unverändert sichtbar" }
    }

    /**
     * Fällig sind `PENDING` bis `nextRunAt` jetzt und `IN_PROGRESS` mit `leaseUntil` bis jetzt (Teil von
     * `PERS-CT-12`).
     */
    private fun dueSelectsTheDueJobs(subject: RecalculationStoreSubject) = with(subject) {
        val early = recalcJob(A, 10, nextRunAt = RECALC_NOW.minusSeconds(300))
        val onTheDot = recalcJob(A, 11, nextRunAt = RECALC_NOW)
        val expired = recalcJob(
            A, 12, RecalculationStatus.IN_PROGRESS, RECALC_NOW.minusSeconds(120), RECALC_NOW.minusSeconds(1),
        )
        val expiring = recalcJob(A, 18, RecalculationStatus.IN_PROGRESS, RECALC_NOW.minusSeconds(60), RECALC_NOW)
        val future = recalcJob(A, 13, nextRunAt = RECALC_NOW.plusSeconds(1))
        val leased = recalcJob(
            A, 14, RecalculationStatus.IN_PROGRESS, RECALC_NOW.minusSeconds(200), RECALC_NOW.plusSeconds(1),
        )
        val done = recalcJob(A, 15, RecalculationStatus.COMPLETED, RECALC_NOW.minusSeconds(400))
        val quarantined = recalcJob(A, 16, RecalculationStatus.QUARANTINED, RECALC_NOW.minusSeconds(400))
        val inB = recalcJob(B, 17, nextRunAt = RECALC_NOW.minusSeconds(500))
        insert(early, onTheDot, expired, expiring, future, leased, done, quarantined, inB)
        oracle(due(A) == listOf(early, expired, expiring, onTheDot)) {
            "due nennt nicht genau die fälligen Aufträge in der Ordnung nach nextRunAt"
        }
        oracle(due(A, 2) == listOf(early, expired)) { "due mit limit 2 nennt nicht die ersten beiden" }
        oracle(find(A, future.jobId) == future) { "ein Auftrag blieb nach due nicht unverändert" }
        dueOrdersTiesByJobId(subject)
        heldJobsAreMissing(subject)
        dueSkipsOwnChanges(subject)
    }

    /**
     * Eine Transaktion liest die ersten drei fälligen Aufträge, übernimmt den ersten mit Lease nach `now`, setzt den
     * zweiten nach `QUARANTINED` und lässt den dritten unverändert. Ein zweites `due` derselben Transaktion nennt den
     * dritten wieder, dahinter den vierten und fünften, keinen der beiden geänderten (SPEC-441 Nr. 6).
     */
    private fun dueSkipsOwnChanges(subject: RecalculationStoreSubject) = with(subject) {
        val order = due(A, 5)
        oracle(order.size == 5) { "due nennt keine fünf fälligen Aufträge: $order" }
        val (taken, quarantined, kept, fourth, fifth) = order
        var first = emptyList<RecalculationJob>()
        var changed = false
        var second = emptyList<RecalculationJob>()
        unitOfWork.inTenant(A) { tx ->
            first = store.due(tx, A, RECALC_NOW, 3)
            val lease = taken.copy(
                status = RecalculationStatus.IN_PROGRESS,
                attempts = taken.attempts + 1,
                leaseVersion = taken.leaseVersion + 1,
                leaseUntil = RECALC_NOW.plusSeconds(30),
            )
            val held = quarantined.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null)
            changed = store.update(tx, A, lease, taken.leaseVersion) &&
                store.update(tx, A, held, quarantined.leaseVersion)
            second = store.due(tx, A, RECALC_NOW, 3)
        }
        oracle(first == listOf(taken, quarantined, kept)) { "das erste due nennt nicht die ersten drei: $first" }
        oracle(changed) { "update übernahm oder quarantänierte einen gelieferten Auftrag nicht" }
        oracle(second.none { it.jobId == taken.jobId || it.jobId == quarantined.jobId }) {
            "das zweite due derselben Transaktion nennt einen eigenen geänderten Auftrag: $second"
        }
        oracle(second == listOf(kept, fourth, fifth)) {
            "das zweite due derselben Transaktion liefert den unverändert gelassenen nicht wieder vorn: $second"
        }
    }

    /**
     * Die frühesten Aufträge von A haben gleichen `nextRunAt`: `due` ordnet nach der Kennung als vorzeichenlose Folge
     * ihrer 16 Bytes (SPEC-441 Nr. 6, Nr. 4 e)), und `limit` nennt die ersten dieser Ordnung. Die zweite Kennung hat
     * das höchste Bit gesetzt und ist als vorzeichenbehaftete Zahl die kleinere.
     */
    private fun dueOrdersTiesByJobId(subject: RecalculationStoreSubject) = with(subject) {
        val at = RECALC_NOW.minusSeconds(1000)
        val high = recalcJob(A, 40, nextRunAt = at, jobId = UUID(Long.MIN_VALUE, 2))
        val low = recalcJob(A, 41, nextRunAt = at, jobId = UUID(0L, 3))
        val later = recalcJob(A, 42, nextRunAt = at.plusSeconds(1), jobId = UUID(0L, 1))
        insert(high, later, low)
        oracle(due(A, 3) == listOf(low, high, later)) {
            "due ordnet bei Gleichstand nicht nach der vorzeichenlosen Kennung"
        }
        oracle(due(A, 2) == listOf(low, high)) { "due mit limit 2 nennt nicht die ersten beiden der Ordnung" }
    }

    /** Die von `due` gelieferten Aufträge sind gesperrt, ein von einer anderen Transaktion gesperrter fehlt. */
    private fun heldJobsAreMissing(subject: RecalculationStoreSubject) = with(subject) {
        val first = Signal(timing)
        val finish = Signal(timing)
        var delivered = emptyList<RecalculationJob>()
        val holder = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                delivered = store.due(tx, A, RECALC_NOW, 2)
                first.release()
                finish.await()
            }
        }
        try {
            first.await()
            val other = Background(timing) { arrival ->
                unitOfWork.read(A) { tx ->
                    arrival.reached()
                    store.due(tx, A, RECALC_NOW, 100)
                }
            }
            val seen = if (other.stillWaiting()) null else other.outcome().getOrNull()
            oracle(seen != null) { "due wartet auf Aufträge, die eine andere Transaktion hält" }
            oracle(seen.orEmpty().none { held -> delivered.any { it.jobId == held.jobId } }) {
                "due nennt einen Auftrag, den eine andere Transaktion hält"
            }
            oracle(delivered.size == 2) { "die haltende Transaktion erhielt nicht zwei Aufträge" }
        } finally {
            finish.release()
        }
        holder.result()
    }

    /** Dieselbe Kennung in A und B: `find` unter A liefert den Auftrag von A, eine Kennung nur in B nicht. */
    private fun readsStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        RecalculationStoreIsolation.readsStayInTheTenant(subject)
        val inA = recalcJob(A, 20)
        val inB = recalcJob(B, 20, nextRunAt = RECALC_NOW.minusSeconds(5)).copy(attempts = 9)
        val onlyB = recalcJob(B, 21)
        insert(inA, inB, onlyB)
        oracle(find(A, inA.jobId) == inA) { "unter A erscheint nicht der Auftrag von A" }
        oracle(find(A, onlyB.jobId) == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        val forUpdate = unitOfWork.read(A) { tx -> store.find(tx, A, onlyB.jobId, true) }
        oracle(forUpdate == null) { "find mit forUpdate unter A liefert die Kennung nur in B" }
    }

    /** Dieselbe Ursache am selben Objekt in A und B: `findByCause` unter A liefert allein den Auftrag von A. */
    private fun selectionStaysInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        RecalculationStoreIsolation.queriesStayInTheTenant(subject)
        val inA = recalcJob(A, 22, objectId = 800)
        val inB = recalcJob(B, 23, objectId = 800).copy(causeId = inA.causeId, causeVersion = inA.causeVersion)
        insert(inA, inB)
        val found = unitOfWork.read(A) { tx ->
            store.findByCause(tx, A, inA.objectId, RECALC_RULES, inA.causeId, inA.causeVersion, false)
        }
        oracle(found == inA) { "findByCause unter A liefert nicht allein den Auftrag von A" }
        val alone = recalcJob(B, 24, objectId = 801)
        insert(alone)
        val missing = unitOfWork.read(A) { tx ->
            store.findByCause(tx, A, alone.objectId, RECALC_RULES, alone.causeId, alone.causeVersion, false)
        }
        oracle(missing == null) { "findByCause unter A liefert einen Auftrag, den nur B trägt" }
    }

    /** `update` unter A mit einer Kennung, die nur B trägt, ist `false`, und B bleibt unverändert. */
    private fun changesStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        RecalculationStoreIsolation.changesStayInTheTenant(subject)
        val onlyB = recalcJob(B, 25)
        insert(onlyB)
        unitOfWork.inTenant(A) { tx ->
            val changed = onlyB.copy(tenantId = A, status = RecalculationStatus.IN_PROGRESS, leaseVersion = 2)
            oracle(!store.update(tx, A, changed, onlyB.leaseVersion)) { "update unter A änderte einen Auftrag aus B" }
        }
        oracle(find(B, onlyB.jobId) == onlyB) { "B ist nach dem update unter A verändert" }
        oracle(find(A, onlyB.jobId) == null) { "unter A entstand ein Auftrag mit der Kennung aus B" }
    }

    /** Ein Worker im Kontext von A übernimmt und liest allein Aufträge und Datensätze von A. */
    private fun workersStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        RecalculationStoreIsolation.scansStayInTheTenant(subject)
        val inA = recalcJob(A, 30)
        val inB = recalcJob(B, 31, nextRunAt = RECALC_NOW.minusSeconds(900))
        insert(inA, inB)
        oracle(due(A) == listOf(inA)) { "due unter A nennt nicht allein die Aufträge von A" }
        oracle(due(B) == listOf(inB)) { "due unter B nennt nicht allein die Aufträge von B" }
    }
}
