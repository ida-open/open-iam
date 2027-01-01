package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant

/** Lesemittel des Aufrufers: die festgeschriebene Kette eines Geltungsraums in der Reihenfolge der Kette. */
fun interface AuditReader {
    fun chain(scope: TransactionScope): List<AuditRecord>
}

/**
 * Aufbau der Fälle von `AuditLog`: Der Port schreibt allein (`append`), der Aufrufer liest über [reader]; er legt die
 * Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 */
class AuditLogSubject(
    val unitOfWork: UnitOfWork,
    val log: AuditLog,
    val reader: AuditReader,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `AuditLog` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object AuditLogContract {
    const val PORT_ID = "audit-log"
    internal const val ROOT = "root"
    private val tenantA = TransactionScope.Tenant(A)
    private val tenantB = TransactionScope.Tenant(B)

    /** Die Kennung der Kette für Installationsereignisse (SPEC-352 Nr. 1). */
    internal const val INSTALLATION = "contract-installation"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AuditLogSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-07", ::chainHasNoFork),
        ContractCase("ISO-06", ::chainsAreSeparate),
    )

    internal fun draft(
        number: Long,
        scope: TransactionScope,
        installationId: String = INSTALLATION,
    ): AuditEventDraft {
        val installed = scope == TransactionScope.Installation
        val reference = if (installed) ObjectRef("AUDIT_CHAIN", null, INSTALLATION, number)
        else ObjectRef("object", "contract-object", contractId(number).toString(), 1)
        return AuditEventDraft(
            tenantId = (scope as? TransactionScope.Tenant)?.tenantId,
            auditId = contractId(number),
            actor = if (installed) Actor("system", "audit-checkpoint") else Actor("https://idp", "contract-principal"),
            action = if (installed) "AUDIT_CHECKPOINT" else "contract.action",
            objectRef = reference,
            occurredAt = Instant.parse("2030-01-02T03:04:05Z"),
            correlationId = "corr-$number",
            outcome = if (installed) "EXECUTED" else "SUCCESS",
            installationId = installationId.takeIf { installed },
        )
    }

    /** Der Kern bildet den Hash; der Fall bildet ihn so, dass jede Verzweigung der Kette sichtbar wird. */
    internal fun seal(
        number: Long,
        scope: TransactionScope,
        seen: MutableList<AuditHead>,
        installationId: String = INSTALLATION,
    ): (AuditHead) -> AuditRecord = { head ->
        seen += head
        val previous = head.eventHash ?: ROOT
        AuditRecord(
            AuditEvent(draft(number, scope, installationId), previous, "e$number>$previous"),
            Instant.parse("2030-01-02T03:04:06Z"),
        )
    }

    private fun AuditLogSubject.append(scope: TransactionScope, tx: Transaction, number: Long): AuditHead {
        val seen = mutableListOf<AuditHead>()
        val record = log.append(tx, scope, seal(number, scope, seen))
        oracle(record.event.eventHash == "e$number>${seen.single().eventHash ?: ROOT}") {
            "append gab nicht das Ergebnis von seal zurück"
        }
        return seen.single()
    }

    private fun AuditLogSubject.headOf(scope: TransactionScope): AuditHead {
        val last = reader.chain(scope).lastOrNull()?.event
        return AuditHead(last?.draft?.auditId, last?.eventHash)
    }

    private fun linear(chain: List<AuditRecord>): Boolean =
        chain.indices.all { chain[it].event.previousHash == (if (it == 0) ROOT else chain[it - 1].event.eventHash) }

    /** Abbruch nach `append` und nach dem zweiten lässt die Kette unverändert; festgeschrieben bleibt sie sichtbar. */
    private fun abortKeepsNothing(subject: AuditLogSubject) = with(subject) {
        val appends = listOf<(Transaction) -> Unit>({ tx -> append(tenantA, tx, 1) }, { tx -> append(tenantA, tx, 2) })
        abortAfterEachWrite(unitOfWork, tenantA, appends, PORT_ID) { reader.chain(tenantA).isEmpty() }
        unitOfWork.execute(tenantA) { tx -> appends.forEach { it(tx) } }
        val chain = reader.chain(tenantA)
        oracle(chain.map { it.event.draft.auditId } == listOf(contractId(1), contractId(2)) && linear(chain)) {
            "die festgeschriebene Kette ist nicht die der beiden append in ihrer Reihenfolge"
        }
    }

    /**
     * Zwei gleichzeitige `append` ergeben eine Kette ohne Verzweigung; ein Abbruch lässt den Kopf unverändert. Den
     * Kettenkopf sperrt auch `AuditChainStore.lockHead`; diesen Teil von `PERS-CT-07` führt [AuditChainStoreContract].
     */
    private fun chainHasNoFork(subject: AuditLogSubject) = with(subject) {
        concurrentAppends()
        val before = headOf(tenantA)
        unitOfWork.abortAfter(tenantA) { tx -> append(tenantA, tx, 9) }
        oracle(headOf(tenantA) == before) { "ein abgebrochenes append änderte den Kopf der Kette" }
        val seen = mutableListOf<AuditHead>()
        unitOfWork.execute(tenantA) { tx -> log.append(tx, tenantA, seal(10, tenantA, seen)) }
        oracle(seen.single() == before) { "seal erhielt nach dem Abbruch nicht den Kopf vor dem abgebrochenen append" }
        selectionChain()
    }

    private const val OLD_HASH = "69f91700c4b73a4d8f0ee76e342717a7d1cf79a1b539c46a89c773e0ca21a0ab"

    /** PERS-CT-07, SPEC-123. Auf die bisherige Auswahl folgt die ausgelassene, ohne Wert oder Attribut im Inhalt. */
    private fun AuditLogSubject.selectionChain() {
        val old = draft(11, tenantB).copy(
            action = "PROCESS_STEP_SELECTION", actor = Actor("system", "process"), outcome = "EXECUTED",
            objectRef = ObjectRef("PROCESS_INSTANCE", null, contractId(100).toString(), null),
            processSelection = AuditProcessSelection("apply", AuditProcessSelection.Reason.FOREIGN_CHANGE,
                3, 5, ProcessDecisionBasis.Candidate.N),
        )
        val next = old.copy(auditId = contractId(12), correlationId = "corr-12",
            processSelection = AuditProcessSelection("apply", AuditProcessSelection.Reason.REJECTED_FALLBACK,
                3, 5, ProcessDecisionBasis.Candidate.O, rejectedCode = "UNIQUENESS_VIOLATED", omitted = true))
        val root = Sha256.hex(B.value)
        val drafts = listOf(old, next)
        drafts.forEach { draft ->
            unitOfWork.execute(tenantB) { tx ->
                log.append(tx, tenantB) { head ->
                    val previous = head.eventHash ?: root
                    val hash = Sha256.hex(CanonicalJson.bytes(AuditJson.eventContent(draft, previous)))
                    AuditRecord(AuditEvent(draft, previous, hash), draft.occurredAt)
                }
            }
        }
        val events = reader.chain(tenantB).map { it.event }
        oracle(events.map { it.draft } == drafts) { "die beiden Prozessauswahlen fehlen oder weichen ab" }
        oracle(events.first() == AuditEvent(old, root, OLD_HASH)) { "die Prüfsumme der bisherigen Auswahl weicht ab" }
        val last = events.last()
        val bytes = CanonicalJson.bytes(AuditJson.eventContent(last.draft, last.previousHash))
        oracle(last.previousHash == OLD_HASH && last.eventHash == Sha256.hex(bytes)) {
            "die ausgelassene Auswahl schließt nicht an die bisherige an"
        }
        oracle(bytes.contentEquals(OMITTED_CONTENT.toByteArray())) {
            "der kanonische Inhalt der ausgelassenen Auswahl weicht ab"
        }
    }

    private const val OMITTED_CONTENT =
        """{"action":"PROCESS_STEP_SELECTION","actor":{"issuer":"system","principalId":"process"},""" +
            """"auditId":"00000000-0000-0000-0000-00000000000c","correlationId":"corr-12",""" +
            """"objectRef":{"id":"00000000-0000-0000-0000-000000000064","kind":"PROCESS_INSTANCE"},""" +
            """"occurredAt":"2030-01-02T03:04:05.000Z","outcome":"EXECUTED","previousHash":"$OLD_HASH",""" +
            """"processSelection":{"basisReason":"REJECTED_FALLBACK","candidate":"O","eventObjectVersion":3,""" +
            """"lockedObjectVersion":5,"omitted":true,"rejectedCode":"UNIQUENESS_VIOLATED","stepId":"apply"},""" +
            """"tenantId":"contract-b"}"""

    private fun AuditLogSubject.concurrentAppends() {
        val appended = Signal(timing)
        val finish = Signal(timing)
        val first = Background(timing) {
            unitOfWork.execute(tenantA) { tx ->
                append(tenantA, tx, 3)
                appended.release()
                finish.await()
            }
        }
        try {
            appended.await()
            val second = Background(timing) { arrival ->
                unitOfWork.execute(tenantA) { tx ->
                    arrival.reached()
                    append(tenantA, tx, 4)
                }
            }
            val waits = second.stillWaiting()
            oracle(waits || second.isConflict()) {
                "ein zweites append erhielt den Kettenkopf, den das erste noch sperrt"
            }
            finish.release()
            first.result()
            if (waits) {
                val head = second.result()
                oracle(head.eventHash == "e3>$ROOT") { "seal des zweiten append erhielt nicht den Kopf des ersten" }
            }
        } finally {
            finish.release()
        }
        oracle(linear(reader.chain(tenantA))) { "die Kette hat eine Verzweigung" }
    }

    /** Ketten von A, B und der Installation sind getrennt; ein Append in B wartet nicht auf den Kopf von A. */
    private fun chainsAreSeparate(subject: AuditLogSubject) = with(subject) {
        val appended = Signal(timing)
        val finish = Signal(timing)
        val inA = Background(timing) {
            unitOfWork.execute(tenantA) { tx ->
                append(tenantA, tx, 5)
                appended.release()
                finish.await()
            }
        }
        try {
            appended.await()
            val inB = Background(timing) { unitOfWork.execute(tenantB) { tx -> append(tenantB, tx, 6) } }
            oracle(inB.outcomeWhileHeld("ein append in B wartet auf den gesperrten Kettenkopf von A").isSuccess) {
                "ein append in B endete mit einem Fehler"
            }
            val installation = Background(timing) {
                unitOfWork.execute(TransactionScope.Installation) { tx -> append(TransactionScope.Installation, tx, 7) }
            }
            val installed = installation.outcomeWhileHeld("ein append in der Installation wartet auf den Kopf von A")
            oracle(installed.isSuccess) { "ein append in der Installation endete mit einem Fehler" }
            oracle(inB.result().eventHash == null) { "die Kette von B beginnt nicht mit leerem Kopf" }
            oracle(installation.result().eventHash == null) {
                "die Kette der Installation beginnt nicht mit leerem Kopf"
            }
        } finally {
            finish.release()
        }
        inA.result()
        val chains = listOf(tenantA, tenantB, TransactionScope.Installation)
            .map { scope -> reader.chain(scope).map { it.event.draft.auditId } }
        oracle(chains == listOf(listOf(contractId(5)), listOf(contractId(6)), listOf(contractId(7)))) {
            "die Ketten sind nicht getrennt: $chains"
        }
    }
}
