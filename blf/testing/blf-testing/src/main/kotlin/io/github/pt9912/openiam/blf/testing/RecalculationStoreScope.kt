package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Die Fälle `PERS-CT-01` (Schreibvorgänge der Aktivierung, der offenen Urheber und der Vermerke) und `PERS-CT-18`. */
internal object RecalculationStoreScope {
    private const val PORT = "RecalculationStore"
    private const val OPERATIONS = 26
    private val EMPTY = RecalculationStand(emptyList(), emptySet(), emptySet(), emptySet())

    /**
     * `PERS-CT-01`: Abbruch nach jedem Schreibvorgang der Aktivierungsaufträge, offenen Urheber und Vermerke und nach
     * `eraseTenant` lässt den Zustand wie vor der Transaktion; festgeschrieben wirken alle.
     */
    internal fun abortedWrites(subject: RecalculationStoreSubject) = with(subject) {
        val job = recalcJob(A, 320)
        val open = openCause(A, 32, recalcObject(32))
        val linked = openCause(A, 33, recalcObject(33), jobs = listOf(job.jobId))
        val activation = activation(A, OBJECT_TYPE, 32)
        val block = recalcBlock(A, recalcObject(32), "name")
        insertAll(listOf(job), listOf(open, linked), listOf(activation), listOf(block))
        val committed = stand(A)
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> store.insertActivation(tx, A, activation(A, OTHER_OBJECT_TYPE, 32)) },
            { tx ->
                oracle(store.updateActivation(tx, A, activation.copy(version = 2, completed = true), 1)) {
                    "updateActivation mit passender version ist false"
                }
            },
            { tx -> store.addOpenCause(tx, A, openCause(A, 34, recalcObject(34))) },
            { tx -> store.attachJobs(tx, A, open.changeId, listOf(job.jobId)) },
            { tx -> store.completeJob(tx, A, job.jobId) },
            { tx ->
                oracle(store.putBlock(tx, A, recalcBlock(A, recalcObject(33), "x"), null)) { "putBlock ist false" }
            },
            { tx ->
                oracle(store.removeBlock(tx, A, block.objectId, block.attributeId, block.version)) {
                    "removeBlock mit passender version ist false"
                }
            },
            { tx -> store.removeOpenCauses(tx, A, recalcObject(34)) },
            { tx -> oracle(store.eraseTenant(tx, A, RECALC_LIMIT) > 0) { "eraseTenant entfernte nichts" } },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, PORT) { stand(A) == committed }
        unitOfWork.inTenant(A) { tx -> writes.forEach { it(tx) } }
        oracle(stand(A) == EMPTY) { "festgeschriebene Schreibvorgänge ließen Datensätze stehen" }
    }

    /** Alle Operationen des Ports mit dem Mandanten [t], in einer Folge, die in jeder Geltung von [t] gelingt. */
    private fun RecalculationStoreSubject.operations(
        t: TenantId,
        n: Long,
        objectNumber: Long,
    ): List<Pair<String, (Transaction) -> Unit>> {
        val job = recalcJob(t, n)
        val activation = activation(t, OBJECT_TYPE, n)
        val cause = openCause(t, n, recalcObject(objectNumber))
        val block = recalcBlock(t, recalcObject(objectNumber), "name")
        return listOf(
            "find" to { tx -> store.find(tx, t, job.jobId, false) },
            "findByCause" to { tx ->
                store.findByCause(tx, t, job.objectId, RECALC_RULES, job.causeId, job.causeVersion, false)
            },
            "insert" to { tx -> store.insert(tx, t, job) },
            "update" to { tx -> store.update(tx, t, job.copy(leaseVersion = 2), job.leaseVersion) },
            "due" to { tx -> store.due(tx, t, RECALC_NOW, 1) },
            "countPending" to { tx -> store.countPending(tx, t) },
            "countQuarantined" to { tx -> store.countQuarantined(tx, t) },
            "unfinished" to { tx -> store.unfinished(tx, t, listOf(job.objectId)) },
            "list" to { tx -> store.list(tx, t, null, null, null, 1) },
            "completeJob" to { tx -> store.completeJob(tx, t, job.jobId) },
            "insertActivation" to { tx -> store.insertActivation(tx, t, activation) },
            "openActivations" to { tx -> store.openActivations(tx, t) },
            "updateActivation" to { tx -> store.updateActivation(tx, t, activation.copy(version = 2), 1) },
            "addOpenCause" to { tx -> store.addOpenCause(tx, t, cause) },
            "openCauses" to { tx -> store.openCauses(tx, t, listOf(cause.objectId)) },
            "removeOpenCauses" to { tx -> store.removeOpenCauses(tx, t, cause.objectId) },
            "attachJobs" to { tx -> store.attachJobs(tx, t, cause.changeId, listOf(job.jobId)) },
            "unattachedCauses" to { tx -> store.unattachedCauses(tx, t, null, 1) },
            "putBlock" to { tx -> store.putBlock(tx, t, block, null) },
            "findBlock" to { tx -> store.findBlock(tx, t, block.objectId, block.attributeId) },
            "blocksOf" to { tx -> store.blocksOf(tx, t, block.objectId) },
            "blocks" to { tx -> store.blocks(tx, t, null, 1) },
            "removeBlock" to { tx -> store.removeBlock(tx, t, block.objectId, block.attributeId, block.version) },
            "completedSequences" to { tx -> store.completedSequences(tx, t, job.objectId, RECALC_RULES.packageId) },
            "recordCompletedSequence" to { tx ->
                store.recordCompletedSequence(tx, t, job.objectId, RECALC_RULES.packageId, emptySet(), 1)
            },
            "eraseTenant" to { tx -> store.eraseTenant(tx, t, RECALC_LIMIT) },
        )
    }

    /** Datensätze, die den Mandanten B selbst tragen, in Aufrufen mit `tenantId` A (SPEC-441 Nr. 2 g) (3)). */
    private fun RecalculationStoreSubject.foreignRecords(): List<Pair<String, (Transaction) -> Unit>> = listOf(
        "insert" to { tx -> store.insert(tx, A, recalcJob(B, 310)) },
        "update" to { tx -> store.update(tx, A, recalcJob(B, 310), 1) },
        "insertActivation" to { tx -> store.insertActivation(tx, A, activation(B, OBJECT_TYPE, 310)) },
        "updateActivation" to { tx -> store.updateActivation(tx, A, activation(B, OBJECT_TYPE, 310), 1) },
        "addOpenCause" to { tx -> store.addOpenCause(tx, A, openCause(B, 310, recalcObject(31))) },
        "putBlock" to { tx -> store.putBlock(tx, A, recalcBlock(B, recalcObject(31), "name"), null) },
    )

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung
     * in der Meldung, ohne Wirkung auf B und ohne Spur in A; ebenso ein Datensatz mit dem Mandanten B in einem Aufruf
     * mit A, auch in der Installation. In der Installation gelingt jede Operation mit B, in `TENANT(A)` jede mit A.
     */
    internal fun scopeIsChecked(subject: RecalculationStoreSubject) = with(subject) {
        insertAll(
            jobs = listOf(recalcJob(A, 300), recalcJob(B, 301)),
            causes = listOf(openCause(B, 31, recalcObject(31))),
            activations = listOf(activation(B, OBJECT_TYPE, 31)),
            blocks = listOf(recalcBlock(B, recalcObject(31), "name")),
        )
        val beforeA = stand(A)
        val beforeB = stand(B)
        val operations = operations(B, 302, 35)
        oracle(operations.size == OPERATIONS) { "der Port hat ${operations.size} Operationen statt $OPERATIONS" }
        for ((name, call) in operations) {
            expectScopeViolation("$name mit B in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.insert(tx, A, recalcJob(A, 399))
                    call(tx)
                }
            }
            oracle(stand(A) == beforeA) { "$name mit B in TENANT(A) rollte die Transaktion nicht zurück" }
            oracle(stand(B) == beforeB) { "$name mit B in TENANT(A) änderte B" }
        }
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            for ((name, call) in foreignRecords()) {
                expectScopeViolation("$name mit dem Datensatz von B und tenantId A in $scope", listOf(B.value)) {
                    unitOfWork.execute(scope) { tx -> call(tx) }
                }
            }
        }
        oracle(stand(A) == beforeA && stand(B) == beforeB) { "ein Datensatz mit fremdem Mandanten wirkte" }
        unitOfWork.execute(TransactionScope.Installation) { tx -> operations(B, 302, 35).forEach { it.second(tx) } }
        unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> operations(A, 303, 36).forEach { it.second(tx) } }
        oracle(stand(A) == EMPTY && stand(B) == EMPTY) {
            "eraseTenant in der Installation und in TENANT(A) entfernte nicht alle Datensätze"
        }
    }
}
