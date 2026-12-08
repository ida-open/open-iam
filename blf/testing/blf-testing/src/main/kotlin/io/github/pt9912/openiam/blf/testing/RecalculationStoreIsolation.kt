package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant

/**
 * Die Isolationsfälle `ISO-01` bis `ISO-03` und `ISO-06` von `RecalculationStore` für die Abfragen, Zählungen, offenen
 * Urheber, Aktivierungsaufträge und Vermerke (SPEC-304 Nr. 1). Beide Mandanten führen dieselben Kennungen und
 * Schlüssel, sodass allein der Mandant sie trennt.
 */
internal object RecalculationStoreIsolation {
    private val O1 = recalcObject(1)
    private val O2 = recalcObject(2)
    private val LATER: Instant = RECALC_NOW.plusSeconds(3600)

    /** Der Bestand der Fälle: je Mandant Aufträge, offene Urheber, ein Aktivierungsauftrag und Vermerke. */
    private class Seed(
        val pendingA: RecalculationJob,
        val quarantinedA: RecalculationJob,
        val quarantinedB: RecalculationJob,
        val causeA: OpenInputCause,
        val causeB: OpenInputCause,
        val activationA: ActivationJob,
        val activationB: ActivationJob,
        val blockA: RecalculationBlock,
        val blockB: RecalculationBlock,
    )

    private fun job(tenantId: TenantId, id: Long, status: RecalculationStatus) =
        recalcJob(tenantId, id, status, LATER, null, 1, 501)

    private fun RecalculationStoreSubject.seed(): Seed {
        val seed = Seed(
            pendingA = job(A, 201, RecalculationStatus.PENDING),
            quarantinedA = job(A, 202, RecalculationStatus.QUARANTINED),
            quarantinedB = job(B, 201, RecalculationStatus.QUARANTINED),
            causeA = openCause(A, 41, O1, "name"),
            causeB = openCause(B, 41, O1, "name"),
            activationA = activation(A, OBJECT_TYPE, 41),
            activationB = activation(B, OBJECT_TYPE, 41, cursor = contractId(5)),
            blockA = recalcBlock(A, O1, "name", baseline = "a"),
            blockB = recalcBlock(B, O1, "name", baseline = "b"),
        )
        insertAll(
            jobs = listOf(seed.quarantinedB, seed.pendingA, seed.quarantinedA),
            causes = listOf(seed.causeB, seed.causeA),
            activations = listOf(seed.activationB, seed.activationA),
            blocks = listOf(seed.blockB, seed.blockA),
        )
        return seed
    }

    /**
     * `ISO-01` (Rest): Lesen nach Kennung und Auflisten unter A: der Vermerk gleichen Schlüssels in A und B liefert den
     * von A, der Vermerk nur in B ist wie nicht vorhanden; `list`, `countPending` und `countQuarantined` verraten B
     * nicht.
     */
    internal fun readsStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        val seed = seed()
        val onlyB = recalcBlock(B, O2, "nur-b")
        insertAll(blocks = listOf(onlyB))
        oracle(blockOf(A, O1, "name") == seed.blockA) { "findBlock unter A liefert nicht den Vermerk von A" }
        oracle(blockOf(B, O1, "name") == seed.blockB) { "findBlock unter B liefert nicht den Vermerk von B" }
        oracle(blockOf(A, O2, "nur-b") == null) { "findBlock unter A liefert den Vermerk nur in B" }
        oracle(list(A) == listOf(seed.pendingA, seed.quarantinedA)) {
            "list unter A nennt nicht allein die Aufträge von A"
        }
        oracle(pendingCount(A) == mapOf(RECALC_RULES to 1L)) { "countPending unter A verrät B" }
        oracle(quarantinedCount(A) == mapOf(RECALC_RULES to 1L)) { "countQuarantined unter A verrät B" }
        oracle(blocks(A) == listOf(seed.blockA)) { "blocks unter A nennt nicht allein die Vermerke von A" }
    }

    /** `ISO-02` (Rest): Abfragen mit demselben Wert in A und B nennen unter A allein Treffer aus A. */
    internal fun queriesStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        val seed = seed()
        oracle(list(A, RecalculationStatus.QUARANTINED, O1) == listOf(seed.quarantinedA)) {
            "list mit status und objectId nennt unter A nicht allein Treffer aus A"
        }
        oracle(unfinished(A, O1).toSet() == setOf(seed.pendingA, seed.quarantinedA) && unfinished(A, O1).size == 2) {
            "unfinished unter A nennt nicht allein Aufträge von A"
        }
        oracle(openCausesOf(A, O1) == listOf(seed.causeA) && unattached(A) == listOf(seed.causeA)) {
            "openCauses oder unattachedCauses unter A nennt nicht allein Einträge von A"
        }
        oracle(blocksOf(A, O1) == listOf(seed.blockA)) { "blocksOf unter A nennt nicht allein Vermerke von A" }
        oracle(activationsOf(A) == listOf(seed.activationA)) {
            "openActivations unter A nennt nicht allein Aufträge von A"
        }
        oracle(quarantinedCount(B) == mapOf(RECALC_RULES to 1L)) { "countQuarantined unter B nennt nicht allein B" }
    }

    /**
     * `ISO-03` (Rest): Ändern unter A mit Schlüsseln, die nur B trägt: wie nicht vorhanden, B unverändert;
     * `eraseTenant` unter A entfernt allein die Datensätze von A, höchstens `limit`, und nennt 0, wenn keiner mehr
     * besteht.
     */
    internal fun changesStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        val seed = seed()
        val jobOnlyB = job(B, 203, RecalculationStatus.PENDING)
        val causeOnlyB = openCause(B, 42, recalcObject(2), "v")
        val causeWithJob = openCause(B, 43, recalcObject(3), "w", jobs = listOf(jobOnlyB.jobId))
        val activationOnlyB = activation(B, OBJECT_TYPE, 42)
        val blockOnlyB = recalcBlock(B, O2, "nur-b")
        insertAll(listOf(jobOnlyB), listOf(causeOnlyB, causeWithJob), listOf(activationOnlyB), listOf(blockOnlyB))
        val before = stand(B)
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.updateActivation(tx, A, activationOnlyB.copy(tenantId = A, version = 2), 1)) {
                "updateActivation unter A änderte einen Auftrag nur in B"
            }
            store.attachJobs(tx, A, causeOnlyB.changeId, listOf(jobOnlyB.jobId))
            store.completeJob(tx, A, jobOnlyB.jobId)
            store.removeOpenCauses(tx, A, causeOnlyB.objectId)
            oracle(!store.putBlock(tx, A, blockOnlyB.copy(tenantId = A, version = 2), blockOnlyB.version)) {
                "putBlock unter A änderte einen Vermerk nur in B"
            }
            oracle(!store.removeBlock(tx, A, O2, "nur-b", blockOnlyB.version)) {
                "removeBlock unter A entfernte einen Vermerk von B"
            }
        }
        oracle(stand(B) == before) { "B ist nach den Aufrufen unter A verändert" }
        oracle(blockOf(A, O2, "nur-b") == null && activationsOf(A) == listOf(seed.activationA)) {
            "unter A entstand ein Datensatz mit dem Schlüssel aus B"
        }
        erase(before)
    }

    private fun RecalculationStoreSubject.erase(beforeB: RecalculationStand) {
        val counts = drain(A, 2)
        oracle(counts.sum() > 0 && counts.last() == 0) {
            "eraseTenant nannte keine Datensätze oder nicht 0 am Ende: $counts"
        }
        oracle(stand(A) == RecalculationStand(emptyList(), emptySet(), emptySet(), emptySet())) {
            "eraseTenant ließ Datensätze von A stehen"
        }
        oracle(stand(B) == beforeB) { "eraseTenant unter A änderte B" }
    }

    /**
     * `ISO-06` (Rest): Die Hintergrundabfragen im Kontext von A (`unattachedCauses`, `openActivations`, `blocks`)
     * nennen allein Datensätze von A. Ein eigener Seitenanker setzt die Seite fort, ein fremder wird abgewiesen.
     */
    internal fun scansStayInTheTenant(subject: RecalculationStoreSubject) = with(subject) {
        val seed = seed()
        oracle(unattached(A) == listOf(seed.causeA)) { "unattachedCauses unter A nennt nicht allein Einträge von A" }
        oracle(activationsOf(A) == listOf(seed.activationA)) {
            "openActivations unter A nennt nicht allein Aufträge von A"
        }
        oracle(blocks(A) == listOf(seed.blockA)) { "blocks unter A nennt nicht allein Vermerke von A" }
        oracle(unattached(B) == listOf(seed.causeB) && blocks(B) == listOf(seed.blockB)) {
            "unattachedCauses oder blocks unter B nennt nicht allein B"
        }
        checkCursorTenants(seed)
    }

    private fun RecalculationStoreSubject.checkCursorTenants(seed: Seed) {
        val nextCause = seed.causeA.copy(changeId = contractId(42))
        val nextBlock = seed.blockA.copy(objectId = O2)
        insertAll(causes = listOf(nextCause), blocks = listOf(nextBlock))
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            unitOfWork.execute(scope) { tx ->
                oracle(store.unattachedCauses(tx, A, seed.causeA, 1) == listOf(nextCause)) {
                    "unattachedCauses hinter dem eigenen Anker liefert nicht den nächsten Eintrag von A"
                }
                oracle(store.blocks(tx, A, seed.blockA, 1) == listOf(nextBlock)) {
                    "blocks hinter dem eigenen Anker liefert nicht den nächsten Vermerk von A"
                }
            }
            expectScopeViolation("unattachedCauses mit Seitenanker von B", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.unattachedCauses(tx, A, seed.causeB, 1) }
            }
            expectScopeViolation("blocks mit Seitenanker von B", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.blocks(tx, A, seed.blockB, 1) }
            }
        }
    }
}
