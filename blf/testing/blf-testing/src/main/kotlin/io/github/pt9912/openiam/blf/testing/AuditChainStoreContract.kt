package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.UUID

/**
 * Aufbau der Fälle von `AuditChainStore`: Ereignisse schreibt [log], gelesen und aufbewahrt wird über [chain]. Der
 * Aufrufer legt die Mandanten [ContractTenants.A] und [ContractTenants.B] in seiner Datenhaltung an.
 */
class AuditChainStoreSubject(
    val unitOfWork: UnitOfWork,
    val log: AuditLog,
    val chain: AuditChainStore,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `AuditChainStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 7 und Nr. 9 und SPEC-304 Nr. 1. */
object AuditChainStoreContract {
    const val PORT_ID = "audit-chain-store"
    private val tenantA = TransactionScope.Tenant(A)
    private val tenantB = TransactionScope.Tenant(B)
    private val installation = TransactionScope.Installation
    private const val ALL = 100

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AuditChainStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-07", ::headLockOrdersAppends),
        ContractCase("ISO-01", ::readsNeverCrossChains),
        ContractCase("ISO-03", ::changesNeverCrossChains),
        ContractCase("ISO-06", ::chainsAreSeparate),
    )

    private fun owner(scope: TransactionScope) = (scope as? TransactionScope.Tenant)?.tenantId

    private fun checkpoint(scope: TransactionScope, sequence: Long, head: Long, gap: AuditGap? = null) =
        AuditCheckpoint(
        tenantId = owner(scope),
        sequence = sequence,
        headAuditId = contractId(head),
        headHash = "head-$head",
        anchorHash = "anchor-$sequence",
        signedAt = Instant.parse("2030-01-02T03:04:07Z"),
        keyId = "contract-key",
        gap = gap,
        signature = "c2lnbmF0dXJl",
    )

    private fun AuditChainStoreSubject.append(scope: TransactionScope, tx: Transaction, number: Long): AuditHead {
        val seen = mutableListOf<AuditHead>()
        log.append(tx, scope, AuditLogContract.seal(number, owner(scope) ?: AuditLogContract.INSTALLATION, seen))
        return seen.single()
    }

    private fun AuditChainStoreSubject.appendAll(scope: TransactionScope, vararg numbers: Long) =
        unitOfWork.execute(scope) { tx -> numbers.forEach { append(scope, tx, it) } }

    private fun AuditChainStoreSubject.records(scope: TransactionScope, after: Long? = null, limit: Int = ALL) =
        unitOfWork.execute(scope) { tx -> chain.records(tx, scope, after?.let(::contractId), limit) }

    private fun AuditChainStoreSubject.ids(scope: TransactionScope) = records(scope).map { it.event.draft.auditId }

    private fun AuditChainStoreSubject.checkpoints(scope: TransactionScope) =
        unitOfWork.execute(scope) { tx -> chain.checkpoints(tx, scope) }.sortedBy { it.sequence }

    private fun AuditChainStoreSubject.head(scope: TransactionScope) =
        unitOfWork.execute(scope) { tx -> chain.lockHead(tx, scope) }

    private fun linear(chain: List<AuditRecord>): Boolean = chain.indices.all {
        chain[it].event.previousHash == (if (it == 0) AuditLogContract.ROOT else chain[it - 1].event.eventHash)
    }

    private fun ids(vararg numbers: Long) = numbers.map(::contractId)

    /**
     * Abbruch nach `append` und `saveCheckpoint` lässt Kette und Prüfpunkte leer, Abbruch nach `archive`, `remove` und
     * `removeCheckpoints` den Bestand unverändert (`PERS-CT-01`); festgeschrieben wirken `records` mit `after` und
     * `limit`, `archive` (die Ereignisse bleiben lesbar), `remove` (der Anfang entfällt, der Kopf bleibt) und
     * `removeCheckpoints`.
     */
    private fun abortKeepsNothing(subject: AuditChainStoreSubject) = with(subject) {
        val first = checkpoint(tenantA, 1, 2)
        val gap = AuditGap(2, 5, Instant.parse("2030-01-01T00:00:00Z"), Instant.parse("2030-01-02T00:00:00Z"))
        val second = checkpoint(tenantA, 2, 3, gap)
        val fill = listOf<(Transaction) -> Unit>(
            { tx -> append(tenantA, tx, 1) },
            { tx -> append(tenantA, tx, 2) },
            { tx -> chain.saveCheckpoint(tx, tenantA, first) },
        )
        abortAfterEachWrite(unitOfWork, tenantA, fill, PORT_ID) {
            ids(tenantA).isEmpty() && checkpoints(tenantA).isEmpty()
        }
        unitOfWork.execute(tenantA) { tx ->
            fill.forEach { it(tx) }
            append(tenantA, tx, 3)
            chain.saveCheckpoint(tx, tenantA, second)
        }
        oracle(ids(tenantA) == ids(1, 2, 3)) { "die festgeschriebene Kette ist nicht [1, 2, 3]: ${ids(tenantA)}" }
        oracle(checkpoints(tenantA) == listOf(first, second)) { "die Prüfpunkte kamen nicht unverändert zurück" }

        val before = records(tenantA)
        val retention = listOf<(Transaction) -> Unit>(
            { tx -> chain.archive(tx, tenantA, contractId(1)) },
            { tx -> chain.remove(tx, tenantA, contractId(2)) },
            { tx -> chain.removeCheckpoints(tx, tenantA) },
        )
        abortAfterEachWrite(unitOfWork, tenantA, retention, PORT_ID) {
            records(tenantA) == before && checkpoints(tenantA) == listOf(first, second)
        }
        reads(subject)
        retained(subject, before)
    }

    private fun reads(subject: AuditChainStoreSubject) = with(subject) {
        oracle(records(tenantA, limit = 2).map { it.event.draft.auditId } == ids(1, 2)) {
            "records mit limit 2 liefert nicht [1, 2]"
        }
        oracle(records(tenantA, limit = 3).size == 3 && records(tenantA, limit = 4).size == 3) {
            "records mit limit gleich und über der Länge der Kette liefert nicht alle"
        }
        oracle(records(tenantA, after = 1).map { it.event.draft.auditId } == ids(2, 3)) {
            "records nach dem ersten Ereignis liefert nicht [2, 3]"
        }
        oracle(records(tenantA, after = 3).isEmpty()) { "records nach dem letzten Ereignis ist nicht leer" }
        oracle(records(tenantA, after = 1, limit = 1).map { it.event.draft.auditId } == ids(2)) {
            "records mit after und limit liefert nicht [2]"
        }
    }

    private fun retained(subject: AuditChainStoreSubject, before: List<AuditRecord>) = with(subject) {
        val head = head(tenantA)
        unitOfWork.execute(tenantA) { tx -> chain.archive(tx, tenantA, contractId(1)) }
        oracle(records(tenantA) == before) { "archive änderte, was records liefert: ${ids(tenantA)}" }
        unitOfWork.execute(tenantA) { tx -> chain.remove(tx, tenantA, contractId(2)) }
        oracle(ids(tenantA) == ids(3)) { "remove bis zum zweiten Ereignis ließ ${ids(tenantA)} statt [3]" }
        oracle(head(tenantA) == head) { "remove änderte den Kettenkopf" }
        unitOfWork.execute(tenantA) { tx -> chain.removeCheckpoints(tx, tenantA) }
        oracle(checkpoints(tenantA).isEmpty()) { "removeCheckpoints ließ Prüfpunkte stehen" }
        oracle(ids(tenantA) == ids(3)) { "removeCheckpoints änderte die Kette" }
    }

    /**
     * `PERS-CT-07`: `lockHead` sperrt den Kopf bis zum Ende der Transaktion und hält ein `append` an; ein `lockHead`
     * hinter einem noch nicht festgeschriebenen `append` liefert dessen Ereignis als Kopf; die Kette bleibt ohne
     * Verzweigung.
     */
    private fun headLockOrdersAppends(subject: AuditChainStoreSubject) = with(subject) {
        lockHeadWaitsForAppend()
        appendWaitsForLockHead()
        oracle(linear(records(tenantA))) { "die Kette hat eine Verzweigung" }
        val before = head(tenantA)
        unitOfWork.abortAfter(tenantA) { tx -> append(tenantA, tx, 9) }
        oracle(head(tenantA) == before) { "ein abgebrochenes append änderte den Kopf der Kette" }
    }

    private fun AuditChainStoreSubject.lockHeadWaitsForAppend() {
        val appended = Signal(timing)
        val finish = Signal(timing)
        val writer = Background(timing) {
            unitOfWork.execute(tenantA) { tx ->
                append(tenantA, tx, 1)
                appended.release()
                finish.await()
            }
        }
        try {
            appended.await()
            val reader = Background(timing) { arrival ->
                unitOfWork.execute(tenantA) { tx ->
                    arrival.reached()
                    chain.lockHead(tx, tenantA)
                }
            }
            val waits = reader.stillWaiting()
            oracle(waits || reader.isConflict()) { "lockHead erhielt den Kopf, den ein append noch sperrt" }
            finish.release()
            writer.result()
            if (waits) {
                oracle(reader.result().auditId == contractId(1)) {
                    "lockHead lieferte nach dem Commit nicht den neuen Kopf"
                }
            }
        } finally {
            finish.release()
        }
    }

    private fun AuditChainStoreSubject.appendWaitsForLockHead() {
        val locked = Signal(timing)
        val finish = Signal(timing)
        val holder = Background(timing) {
            unitOfWork.execute(tenantA) { tx ->
                chain.lockHead(tx, tenantA)
                locked.release()
                finish.await()
            }
        }
        try {
            locked.await()
            val writer = Background(timing) { arrival ->
                unitOfWork.execute(tenantA) { tx ->
                    arrival.reached()
                    append(tenantA, tx, 2)
                }
            }
            val waits = writer.stillWaiting()
            oracle(waits || writer.isConflict()) { "append erhielt den Kopf, den lockHead noch sperrt" }
            finish.release()
            holder.result()
            if (waits) {
                oracle(writer.result().auditId == contractId(1)) {
                    "seal des append erhielt nach lockHead nicht den Kopf"
                }
            }
        } finally {
            finish.release()
        }
    }

    /** `ISO-01`: Ketten mit gleichen Kennungen in A und B und eine in der Installation; Lesen unter A. */
    private fun readsNeverCrossChains(subject: AuditChainStoreSubject) = with(subject) {
        appendAll(tenantA, 1, 2)
        appendAll(tenantB, 1)
        appendAll(installation, 3)
        unitOfWork.execute(tenantA) { tx -> chain.saveCheckpoint(tx, tenantA, checkpoint(tenantA, 1, 2)) }
        unitOfWork.execute(tenantB) { tx -> chain.saveCheckpoint(tx, tenantB, checkpoint(tenantB, 1, 1)) }
        oracle(ids(tenantA) == ids(1, 2)) { "records unter A liefert nicht allein die Kette von A: ${ids(tenantA)}" }
        oracle(ids(tenantB) == ids(1)) { "records unter B liefert nicht allein die Kette von B: ${ids(tenantB)}" }
        oracle(ids(installation) == ids(3)) { "records der Installation liefert nicht allein deren Kette" }
        oracle(records(tenantA).all { it.event.draft.tenantId == A }) { "records unter A liefert ein Ereignis von B" }
        oracle(checkpoints(tenantA) == listOf(checkpoint(tenantA, 1, 2))) {
            "checkpoints unter A liefert nicht allein die von A"
        }
        oracle(checkpoints(tenantB) == listOf(checkpoint(tenantB, 1, 1))) {
            "checkpoints unter B liefert nicht allein die von B"
        }
    }

    /** `ISO-03`: `remove`, `archive`, `saveCheckpoint` und `removeCheckpoints` unter A mit Kennungen, die B trägt. */
    private fun changesNeverCrossChains(subject: AuditChainStoreSubject) = with(subject) {
        appendAll(tenantA, 1, 2, 3)
        appendAll(tenantB, 1, 2, 3)
        unitOfWork.execute(tenantB) { tx -> chain.saveCheckpoint(tx, tenantB, checkpoint(tenantB, 1, 3)) }
        val keptB = records(tenantB)
        unitOfWork.execute(tenantA) { tx ->
            chain.archive(tx, tenantA, contractId(1))
            chain.saveCheckpoint(tx, tenantA, checkpoint(tenantA, 1, 3))
            chain.remove(tx, tenantA, contractId(2))
        }
        oracle(ids(tenantA) == ids(3)) { "remove unter A ließ ${ids(tenantA)} statt [3]" }
        oracle(records(tenantB) == keptB) { "archive, remove oder saveCheckpoint unter A änderte die Kette von B" }
        oracle(checkpoints(tenantB) == listOf(checkpoint(tenantB, 1, 3))) {
            "saveCheckpoint unter A änderte die Prüfpunkte von B"
        }
        unitOfWork.execute(tenantA) { tx -> chain.removeCheckpoints(tx, tenantA) }
        oracle(checkpoints(tenantA).isEmpty()) { "removeCheckpoints unter A ließ Prüfpunkte von A stehen" }
        oracle(checkpoints(tenantB) == listOf(checkpoint(tenantB, 1, 3))) {
            "removeCheckpoints unter A entfernte Prüfpunkte von B"
        }
    }

    /**
     * `ISO-06`: Jede Kette hat Kopf, Wurzel und `sequence` für sich; `lockHead` in B und in der Installation
     * wartet nicht auf den gesperrten Kopf von A.
     */
    private fun chainsAreSeparate(subject: AuditChainStoreSubject) = with(subject) {
        appendAll(tenantA, 1)
        val locked = Signal(timing)
        val finish = Signal(timing)
        val holder = Background(timing) {
            unitOfWork.execute(tenantA) { tx ->
                chain.lockHead(tx, tenantA)
                locked.release()
                finish.await()
            }
        }
        try {
            locked.await()
            val inB = Background(timing) { unitOfWork.execute(tenantB) { tx -> chain.lockHead(tx, tenantB) } }
            val heldB = inB.outcomeWhileHeld("lockHead in B wartet auf den gesperrten Kopf von A")
            oracle(heldB.isSuccess) { "lockHead in B endete mit einem Fehler" }
            oracle(heldB.getOrThrow().eventHash == null) { "die Kette von B beginnt nicht mit leerem Kopf" }
            val inInstallation = Background(timing) {
                unitOfWork.execute(installation) { tx -> chain.lockHead(tx, installation) }
            }
            val heldInstallation = inInstallation.outcomeWhileHeld("lockHead der Installation wartet auf A")
            oracle(heldInstallation.isSuccess && heldInstallation.getOrThrow().eventHash == null) {
                "die Kette der Installation beginnt nicht mit leerem Kopf"
            }
        } finally {
            finish.release()
        }
        holder.result()
        for (scope in listOf(tenantA, tenantB, installation)) {
            unitOfWork.execute(scope) { tx -> chain.saveCheckpoint(tx, scope, checkpoint(scope, 1, 1)) }
        }
        oracle(listOf(tenantA, tenantB, installation).all { checkpoints(it).map { cp -> cp.sequence } == listOf(1L) }) {
            "jede Kette führt ihre sequence ab 1 für sich"
        }
    }
}
