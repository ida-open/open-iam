package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant

/** Lesemittel des Aufrufers: die festgeschriebenen Zeilen der Outbox eines Mandanten. */
fun interface OutboxReader {
    fun entries(tenantId: TenantId): List<OutboxEntry>
}

/**
 * Aufbau der Fälle von `OutboxStore`: Der Port schreibt allein (`append`), der Aufrufer liest über [reader]; er
 * legt die Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 */
class OutboxStoreSubject(val unitOfWork: UnitOfWork, val store: OutboxStore, val reader: OutboxReader)

/** Fälle des Ports `OutboxStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object OutboxStoreContract {
    const val PORT_ID = "outbox-store"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> OutboxStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("ISO-01", ::readsStayInTheTenant),
    )

    private val causes =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "contract-principal")))

    private fun entry(eventId: Long, body: String) = OutboxEntry(
        eventId = contractId(eventId),
        aggregateId = contractId(900 + eventId),
        occurredAt = Instant.parse("2030-01-02T03:04:05.123456Z"),
        type = "contract.event.v1",
        key = "key-$eventId",
        headers = mapOf("h1" to "v1", "h2" to "v2"),
        body = body.toByteArray(),
        messageDigest = "digest-$body",
        causes = causes,
    )

    private fun same(left: OutboxEntry, right: OutboxEntry) = left.eventId == right.eventId &&
        left.aggregateId == right.aggregateId && left.occurredAt == right.occurredAt && left.type == right.type &&
        left.key == right.key && left.headers == right.headers && left.body.contentEquals(right.body) &&
        left.messageDigest == right.messageDigest && left.causes == right.causes

    private fun OutboxStoreSubject.single(tenantId: TenantId) = reader.entries(tenantId).singleOrNull()

    /** Abbruch nach `append` lässt keine Zeile; festgeschrieben gibt der Speicher jeden Wert unverändert zurück. */
    private fun abortKeepsNothing(subject: OutboxStoreSubject) = with(subject) {
        val written = entry(1, "Inhalt")
        val append: (Transaction) -> Unit = { tx -> store.append(tx, A, written) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), listOf(append), PORT_ID) {
            reader.entries(A).isEmpty()
        }
        unitOfWork.inTenant(A) { tx -> store.append(tx, A, written) }
        val read = single(A)
        oracle(read != null && same(read, written)) {
            "die festgeschriebene Zeile ist nicht sichtbar oder nicht unverändert"
        }
    }

    /** Dieselbe `eventId` in A und B: Jeder Mandant liest allein seine Zeile. */
    private fun readsStayInTheTenant(subject: OutboxStoreSubject) = with(subject) {
        val inA = entry(2, "aus A")
        val inB = entry(2, "aus B")
        unitOfWork.inTenant(A) { tx -> store.append(tx, A, inA) }
        unitOfWork.inTenant(B) { tx -> store.append(tx, B, inB) }
        val readA = single(A)
        val readB = single(B)
        oracle(readA != null && same(readA, inA)) { "unter A erscheint nicht allein die Zeile von A" }
        oracle(readB != null && same(readB, inB)) { "unter B erscheint nicht allein die Zeile von B" }
    }
}
