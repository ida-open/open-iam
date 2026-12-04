package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** Lesemittel des Aufrufers: die festgeschriebenen Zeilen der Outbox eines Mandanten, soweit sie Inhalt tragen. */
fun interface OutboxReader {
    fun entries(tenantId: TenantId): List<OutboxEntry>
}

/**
 * Die Mittel des Aufrufers nach SPEC-299 Nr. 2 d): Lesen der festgeschriebenen Zeilen mit Inhalt (`entries`: eine
 * versandte Zeile und eine ohne gültiges `CauseSet` tragen keinen), die Auskunft, ob eine Zeile ihren Nutzinhalt noch
 * führt, und das Herstellen einer Zeile, deren `causes` kein gültiges `CauseSet` sind (SPEC-441 Nr. 5, `PERS-CT-05`).
 */
interface OutboxRows : OutboxReader {
    /** Wahr, wenn die Zeile besteht und eines der Felder `type`, `key`, `headers`, `traceContext` und `body` führt. */
    fun carriesContent(tenantId: TenantId, eventId: UUID): Boolean

    /**
     * Schreibt eine Zeile ohne gültiges `CauseSet` und ohne Inhalt; `eventId`, `occurredAt` und `messageDigest`
     * gleichen
     * denen von [entry], der Mandant ist angelegt.
     */
    fun plantWithoutCauses(tenantId: TenantId, entry: OutboxEntry)
}

/**
 * Aufbau der Fälle von `OutboxStore`: die `UnitOfWork`, der Speicher und die Mittel [rows] des Aufrufers; er legt die
 * Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 */
class OutboxStoreSubject(val unitOfWork: UnitOfWork, val store: OutboxStore, val rows: OutboxRows)

/** Fälle des Ports `OutboxStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 5 und Nr. 9 und SPEC-304 Nr. 1. */
object OutboxStoreContract {
    const val PORT_ID = "outbox-store"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> OutboxStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-05", OutboxStoreRules::sentOnce),
        ContractCase("PERS-CT-13", OutboxStoreRules::handledAndListed),
        ContractCase("PERS-CT-18", OutboxStoreRules::scopeIsChecked),
        ContractCase("PERS-CT-23", OutboxStoreRules::purgeBoundaryAndUnknownMarks),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", OutboxStoreIsolation::changesStayInTheTenant),
        ContractCase("ISO-06", OutboxStoreIsolation::workersStayInTheTenant),
    )

    private val baseline = listOf(contractId(30), contractId(31))

    /**
     * `PERS-CT-01`: Abbruch nach `append` lässt keine Zeile; festgeschrieben gibt der Speicher jeden Wert unverändert
     * zurück. Auf einem festgeschriebenen Bestand lässt der Abbruch nach `markHandled`, `markSent`, `purgeSent` und
     * `eraseTenant` den Zustand wie vor der Transaktion.
     */
    private fun abortKeepsNothing(subject: OutboxStoreSubject) = with(subject) {
        val written = outboxEntry(contractId(1), "Inhalt")
        val append: (Transaction) -> Unit = { tx -> store.append(tx, A, written) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), listOf(append), PORT_ID) {
            rows.entries(A).isEmpty()
        }
        unitOfWork.inTenant(A) { tx -> store.append(tx, A, written) }
        val read = rows.entries(A).singleOrNull()
        oracle(read != null && read.view() == written.view()) {
            "die festgeschriebene Zeile ist nicht sichtbar oder nicht unverändert"
        }
        abortedMarks()
    }

    private fun OutboxStoreSubject.abortedMarks() {
        val (open, old) = baseline
        append(A, outboxEntry(open, "offen"), outboxEntry(old, "alt"))
        oracle(markSent(A, old, OUTBOX_AT.plusSeconds(1))) { "markSent mit gültiger Zeile ist false" }
        val committed = stand(A, baseline)
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> oracle(store.markHandled(tx, A, open, OUTBOX_AT)) { "markHandled der offenen Zeile ist false" } },
            { tx -> oracle(store.markSent(tx, A, open, OUTBOX_AT)) { "markSent der offenen Zeile ist false" } },
            { tx -> oracle(store.purgeSent(tx, A, OUTBOX_FUTURE, OUTBOX_LIMIT) == 2) { "purgeSent nannte nicht 2" } },
            { tx -> oracle(store.eraseTenant(tx, A, OUTBOX_LIMIT) == 1) { "eraseTenant nannte nicht die eine Zeile" } },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, PORT_ID) { stand(A, baseline) == committed }
        unitOfWork.inTenant(A) { tx -> writes.forEach { it(tx) } }
        oracle(rows.entries(A).isEmpty() && baseline.all { traceOf(A, it) == null }) {
            "festgeschriebene Schreibvorgänge ließen Zeilen stehen"
        }
    }

    /** Dieselbe `eventId` in A und B: Jeder Mandant liest allein seine Zeilen, `trace`, `unsent` und `unhandled`. */
    private fun readsStayInTheTenant(subject: OutboxStoreSubject) = with(subject) {
        val shared = contractId(2)
        val onlyB = contractId(8)
        val inA = outboxEntry(shared, "aus A")
        val inB = outboxEntry(shared, "aus B")
        val ownA = outboxEntry(contractId(7), "eigen A", OUTBOX_AT.plusSeconds(5))
        val ownB = outboxEntry(onlyB, "nur B", OUTBOX_AT.plusSeconds(6))
        append(A, ownA, inA)
        append(B, ownB, inB)
        val readA = rows.entries(A).views().sortedBy { it.occurredAt }
        val readB = rows.entries(B).views().sortedBy { it.occurredAt }
        oracle(readA == listOf(inA.view(), ownA.view())) { "unter A erscheinen nicht allein die Zeilen von A" }
        oracle(readB == listOf(inB.view(), ownB.view())) { "unter B erscheinen nicht allein die Zeilen von B" }
        oracle(unsent(A).views() == listOf(inA.view(), ownA.view())) { "unsent unter A nennt nicht allein A" }
        oracle(unsent(B).views() == listOf(inB.view(), ownB.view())) { "unsent unter B nennt nicht allein B" }
        oracle(unhandled(A).views() == listOf(inA.view(), ownA.view())) {
            "unhandled unter A nennt nicht allein Zeilen von A"
        }
        oracle(traceOf(A, onlyB) == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        oracle(traceOf(B, onlyB)?.messageDigest == ownB.messageDigest) { "trace unter B kennt die Zeile von B nicht" }
        oracle(traceOf(A, shared)?.messageDigest == inA.messageDigest) { "trace unter A nennt nicht die Zeile von A" }
        oracle(traceOf(B, shared)?.messageDigest == inB.messageDigest) { "trace unter B nennt nicht die Zeile von B" }
    }
}
