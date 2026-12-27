package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.TenantId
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
        ContractCase("PERS-CT-16", ::cursorOrderAndRetention),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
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
        log.append(tx, scope, AuditLogContract.seal(number, scope, seen))
        return seen.single()
    }

    private fun AuditChainStoreSubject.appendAll(scope: TransactionScope, vararg numbers: Long) =
        unitOfWork.execute(scope) { tx -> numbers.forEach { append(scope, tx, it) } }

    private fun AuditChainStoreSubject.records(scope: TransactionScope, after: Long? = null, limit: Int = ALL) =
        unitOfWork.execute(scope) { tx -> chain.records(tx, scope, after?.let(::contractId), limit) }

    private fun AuditChainStoreSubject.ids(scope: TransactionScope) = records(scope).map { it.event.draft.auditId }

    private fun AuditChainStoreSubject.checkpoints(scope: TransactionScope) =
        unitOfWork.execute(scope) { tx -> chain.checkpoints(tx, scope) }

    private fun AuditChainStoreSubject.head(scope: TransactionScope) =
        unitOfWork.execute(scope) { tx -> chain.lockHead(tx, scope) }

    private fun linear(chain: List<AuditRecord>): Boolean = chain.indices.all {
        chain[it].event.previousHash == (if (it == 0) AuditLogContract.ROOT else chain[it - 1].event.eventHash)
    }

    private fun ids(vararg numbers: Long) = numbers.map(::contractId)

    /**
     * Abbruch nach `append` und `saveCheckpoint` lässt Kette und Prüfpunkte leer, Abbruch nach `archive`, `remove` und
     * `removeCheckpoints` den Bestand unverändert (`PERS-CT-01`).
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
        oracle(records(tenantA) == before) { "die festgeschriebene Kette änderte sich" }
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
        val installed = records(installation).singleOrNull()?.event?.draft
        oracle(installed?.auditId == contractId(3) && installed.tenantId == null &&
            installed.installationId == AuditLogContract.INSTALLATION) {
            "records der Installation liefert kein eigenständiges Installationsereignis"
        }
        oracle(records(tenantA).all { it.event.draft.tenantId == A }) { "records unter A liefert ein Ereignis von B" }
        expectScopeViolation("records mit dem Geltungsraum von B in TENANT(A)", listOf(B.value)) {
            unitOfWork.execute(tenantA) { tx -> chain.records(tx, tenantB, null, ALL) }
        }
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
        expectScopeViolation("remove mit dem Geltungsraum von B in TENANT(A)", listOf(B.value)) {
            unitOfWork.execute(tenantA) { tx -> chain.remove(tx, tenantB, contractId(3)) }
        }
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

    private fun AuditChainStoreSubject.attempt(scope: TransactionScope, work: (Transaction) -> Unit) =
        unitOfWork.execute(scope) { tx -> work(tx) }

    private fun AuditChainStoreSubject.numbers(scope: TransactionScope) =
        ids(scope).map { it.leastSignificantBits }

    /**
     * `PERS-CT-16`: `records` mit `after` und `limit` über Archiv und Online-Speicher, `checkpoints` aufsteigend nach
     * `sequence` als Zahl, `saveCheckpoint` mit unpassendem `tenantId`, `archive` und `remove` mit bekannter und
     * unbekannter `throughAuditId`, Kettenkopf nach `remove`.
     */
    private fun cursorOrderAndRetention(subject: AuditChainStoreSubject) = with(subject) {
        appendAll(tenantA, 1, 2, 3, 4, 5)
        appendAll(tenantB, 9)
        attempt(tenantA) { tx -> chain.archive(tx, tenantA, contractId(2)) }
        head(TransactionScope.Tenant(TenantId("contract-c")))
        for (id in listOf("contract-d", "contract-E")) {
            val scope = TransactionScope.Tenant(TenantId(id))
            attempt(scope) { tx -> chain.saveCheckpoint(tx, scope, checkpoint(scope, 1, 8)) }
        }
        checkTenantIds(subject)
        oracle(records(tenantA, limit = 3).map { it.event.draft.auditId } == ids(1, 2, 3)) {
            "records ohne after mit limit 3 liefert nicht [e1, e2, e3]"
        }
        oracle(records(tenantA, after = 2, limit = 2).map { it.event.draft.auditId } == ids(3, 4)) {
            "records nach e2 mit limit 2 liefert nicht [e3, e4]"
        }
        oracle(records(tenantA, after = 4).map { it.event.draft.auditId } == ids(5)) {
            "records nach e4 liefert nicht [e5]"
        }
        oracle(records(tenantA, after = 5).isEmpty()) { "records nach e5 ist nicht leer" }
        checkpointOrder(subject)
        retention(subject)
    }

    /** Die Kettenkennung bleibt auch bei allein stehendem Kopf erhalten. */
    private fun checkTenantIds(subject: AuditChainStoreSubject) = with(subject) {
        val expected = listOf(A.value, B.value, "contract-E", "contract-d").sorted()
        val actual = unitOfWork.execute(installation) { tx -> chain.chainTenantIds(tx) }
        oracle(actual == expected) { "chainTenantIds liefert $actual statt $expected" }
    }

    private fun checkpointOrder(subject: AuditChainStoreSubject) = with(subject) {
        for (sequence in listOf(10L, 2L, 3L)) {
            attempt(tenantA) { tx -> chain.saveCheckpoint(tx, tenantA, checkpoint(tenantA, sequence, 5)) }
        }
        val installed = checkpoint(installation, 1, 7)
        attempt(installation) { tx -> chain.saveCheckpoint(tx, installation, installed) }
        oracle(checkpoints(tenantA).map { it.sequence } == listOf(2L, 3L, 10L)) {
            "checkpoints ordnet nicht aufsteigend nach sequence als Zahl: ${checkpoints(tenantA).map { it.sequence }}"
        }
        oracle(checkpoints(installation) == listOf(installed) && installed.tenantId == null) {
            "checkpoints der Installation liefert nicht den einen Prüfpunkt ohne tenantId"
        }
        expectScopeViolation("saveCheckpoint mit tenantId B in TENANT(A)", listOf(B.value)) {
            attempt(tenantA) { tx -> chain.saveCheckpoint(tx, tenantA, checkpoint(tenantA, 4, 5).copy(tenantId = B)) }
        }
        expectScopeViolation("saveCheckpoint mit tenantId A in INSTALLATION", listOf(A.value)) {
            attempt(installation) { tx -> chain.saveCheckpoint(tx, installation, checkpoint(tenantA, 4, 5)) }
        }
        oracle(checkpoints(tenantA).size == 3 && checkpoints(installation).size == 1) {
            "ein abgewiesenes saveCheckpoint wirkte"
        }
    }

    private fun retention(subject: AuditChainStoreSubject) = with(subject) {
        val all = records(tenantA)
        repeat(2) { attempt(tenantA) { tx -> chain.archive(tx, tenantA, contractId(5)) } }
        oracle(records(tenantA) == all) { "archive bis e5 änderte, was records liefert" }
        attempt(tenantA) { tx -> chain.remove(tx, tenantA, contractId(3)) }
        oracle(numbers(tenantA) == listOf(4L, 5L)) { "remove bis e3 ließ ${numbers(tenantA)} statt [e4, e5]" }
        expectProgramError("remove bis zu einem schon entfernten Ereignis") {
            attempt(tenantA) { tx -> chain.remove(tx, tenantA, contractId(3)) }
        }
        expectProgramError("remove bis zu einem Ereignis von B") {
            attempt(tenantA) { tx -> chain.remove(tx, tenantA, contractId(9)) }
        }
        checkMissingCursors()
        expectProgramError("archive bis zu einem Ereignis von B") {
            attempt(tenantA) { tx -> chain.archive(tx, tenantA, contractId(9)) }
        }
        oracle(numbers(tenantA) == listOf(4L, 5L) && numbers(tenantB) == listOf(9L)) {
            "ein abgewiesenes remove oder archive wirkte"
        }
        val headOfE5 = head(tenantA)
        attempt(tenantA) { tx -> chain.remove(tx, tenantA, contractId(5)) }
        oracle(records(tenantA).isEmpty()) { "remove bis e5 ließ Ereignisse stehen" }
        oracle(head(tenantA) == headOfE5 && headOfE5.auditId == contractId(5)) { "remove änderte den Kettenkopf" }
        attempt(tenantA) { tx -> chain.removeCheckpoints(tx, tenantA) }
        checkTenantIds(subject)
        val sealed = unitOfWork.execute(tenantA) { tx -> append(tenantA, tx, 6) }
        oracle(sealed == headOfE5) { "seal des append nach remove erhielt nicht den Kopf von e5" }
    }

    private fun AuditChainStoreSubject.checkMissingCursors() {
        val missing = listOf(3L, 99L, 9L)
        val messages = missing.map { cursor ->
            val failure = runCatching { records(tenantA, after = cursor) }.exceptionOrNull()
            oracle(failure is AuditCursorNotFound && failure.cause == null && failure.suppressed.isEmpty()) {
                "ein entfernter, unbekannter oder fremder Cursor wird neutral abgewiesen"
            }
            failure?.message
        }
        oracle(messages.all { it == AuditCursorNotFound().message }) {
            "die Abweisung nennt die Ursache eines fehlenden Cursors"
        }
    }

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Geltungsraum von B oder der Installation eine
     * `ScopeViolation` ohne Kennung in der Meldung, und die Transaktion rollt zurück; in der Installation gelingt jede,
     * ebenso die Aufrufe mit A. Das Ereignis aus `seal` muss auch die eigene Installation nennen, wenn der
     * Geltungsraum die Installation ist. Jeder der vier Fehlfälle lässt beide Mandanten und die Installation unberührt.
     */
    private fun scopeIsChecked(subject: AuditChainStoreSubject) = with(subject) {
        appendAll(tenantB, 1, 2)
        val inB = records(tenantB)
        expectScopeViolation("chainTenantIds in TENANT(A)", listOf(A.value)) {
            attempt(tenantA) { tx -> chain.chainTenantIds(tx) }
        }
        for (foreign in listOf(tenantB, installation)) {
            val calls: Map<String, (Transaction) -> Unit> = linkedMapOf(
                "lockHead" to { tx -> chain.lockHead(tx, foreign) },
                "records" to { tx -> chain.records(tx, foreign, null, 10) },
                "checkpoints" to { tx -> chain.checkpoints(tx, foreign) },
                "saveCheckpoint" to { tx -> chain.saveCheckpoint(tx, foreign, checkpoint(foreign, 1, 2)) },
                "removeCheckpoints" to { tx -> chain.removeCheckpoints(tx, foreign) },
                "archive" to { tx -> chain.archive(tx, foreign, contractId(1)) },
                "remove" to { tx -> chain.remove(tx, foreign, contractId(1)) },
                "append" to { tx -> append(foreign, tx, 7) },
            )
            for ((name, call) in calls) {
                expectScopeViolation("$name mit $foreign in TENANT(A)", listOf(B.value)) {
                    unitOfWork.execute(tenantA) { tx ->
                        append(tenantA, tx, 3)
                        call(tx)
                    }
                }
                oracle(ids(tenantA).isEmpty()) { "$name mit $foreign in TENANT(A) rollte die Transaktion nicht zurück" }
                oracle(records(tenantB) == inB && checkpoints(tenantB).isEmpty()) { "$name mit $foreign änderte B" }
            }
        }
        unitOfWork.execute(installation) { tx ->
            oracle(chain.records(tx, tenantB, null, 10) == inB) { "records von B in der Installation" }
            chain.lockHead(tx, tenantB)
            chain.saveCheckpoint(tx, tenantB, checkpoint(tenantB, 1, 2))
        }
        oracle(checkpoints(tenantB).size == 1) { "saveCheckpoint von B in der Installation fehlt" }
        appendAll(tenantA, 3)
        oracle(ids(tenantA) == ids(3)) { "der Aufruf mit A in TENANT(A) gelang nicht" }
        foreignEventsAreRejected()
    }

    /** `append` ruft `seal` genau einmal und schreibt weder Ereignis noch Kopf, wenn das Ereignis nicht passt. */
    private fun AuditChainStoreSubject.foreignEventsAreRejected() {
        val foreignId = "foreign-installation"
        val chains = listOf(tenantA, tenantB, installation)
        val pairs = listOf(
            tenantA to tenantB, tenantA to installation, installation to tenantA, installation to installation,
        )
        for ((scope, owner) in pairs) {
            val id = if (scope == installation && owner == installation) foreignId else AuditLogContract.INSTALLATION
            val before = chains.map { records(it) to head(it) }
            val seen = mutableListOf<AuditHead>()
            expectScopeViolation(
                "append in $scope mit einem Ereignis von $owner",
                listOf(A.value, B.value, AuditLogContract.INSTALLATION, foreignId),
            ) {
                unitOfWork.execute(scope) { tx -> log.append(tx, scope, AuditLogContract.seal(8, owner, seen, id)) }
            }
            oracle(seen.size == 1) { "append in $scope rief seal ${seen.size}-mal" }
            oracle(chains.map { records(it) to head(it) } == before) {
                "append in $scope mit einem Ereignis von $owner änderte eine Kette"
            }
        }
    }
}
