package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant

/** Die Isolationsfälle `ISO-03` und `ISO-06` von `OutboxStore` (SPEC-304 Nr. 1). */
internal object OutboxStoreIsolation {
    private val AT: Instant = OUTBOX_AT.plusSeconds(500)

    /**
     * `ISO-03`: Ändern, Versandvermerk, Entfernen versandter Zeilen und `eraseTenant` unter A mit einer Kennung, die
     * nur B trägt, und mit einer Kennung in A und B: wie nicht vorhanden bzw. allein die Zeile von A; B bleibt
     * unverändert. `eraseTenant` nennt die Zahl der Zeilen, höchstens `limit`, und 0 heißt, dass keine mehr besteht.
     */
    internal fun changesStayInTheTenant(subject: OutboxStoreSubject) = with(subject) {
        val shared = contractId(65)
        val onlyB = outboxEntry(contractId(63), "nur B")
        val sentB = outboxEntry(contractId(64), "versandt in B", OUTBOX_AT.plusSeconds(1))
        val sharedB = outboxEntry(shared, "gleich in B", OUTBOX_AT.plusSeconds(2))
        append(B, onlyB, sentB, sharedB)
        oracle(markSent(B, sentB.eventId, OUTBOX_AT.plusSeconds(3))) { "markSent in B ist false" }
        val ids = listOf(onlyB.eventId, sentB.eventId, shared)
        val before = stand(B, ids)
        val ownIds = listOf(contractId(60), contractId(61), shared)
        append(A, outboxEntry(ownIds[0], "a1"), outboxEntry(ownIds[1], "a2"), outboxEntry(shared, "gleich in A"))

        oracle(!markHandled(A, onlyB.eventId, AT)) { "markHandled unter A änderte eine Zeile nur in B" }
        oracle(!markSent(A, onlyB.eventId, AT)) { "markSent unter A änderte eine Zeile nur in B" }
        oracle(purgeSent(A, OUTBOX_FUTURE, OUTBOX_LIMIT) == 0) { "purgeSent unter A entfernte eine Zeile von B" }
        oracle(stand(B, ids) == before) { "B ist nach den Aufrufen unter A verändert" }
        oracle(markHandled(A, shared, AT)) { "markHandled unter A ändert die Zeile von A nicht" }
        oracle(stand(B, ids) == before) { "markHandled unter A änderte die Zeile gleicher Kennung in B" }
        oracle(traceOf(A, onlyB.eventId) == null) { "unter A entstand eine Zeile mit der Kennung aus B" }

        oracle(drain(A, 2) == listOf(2, 1, 0)) { "eraseTenant mit limit 2 nannte nicht 2, 1, 0" }
        oracle(rows.entries(A).isEmpty() && ownIds.all { traceOf(A, it) == null }) { "eraseTenant ließ Zeilen" }
        oracle(stand(B, ids) == before) { "eraseTenant unter A änderte B" }
    }

    /**
     * `ISO-06`: Ein Worker im Kontext von A liest mit `unsent` und `unhandled` allein Zeilen von A, auch wenn Zeilen
     * von B älter sind oder gleich entstanden; die Stelle einer Zeile von B als `after` unter A nennt die folgenden
     * Zeilen von A.
     */
    internal fun workersStayInTheTenant(subject: OutboxStoreSubject) = with(subject) {
        val oldB = outboxEntry(contractId(80), "alt in B", OUTBOX_AT.minusSeconds(60))
        val sameB = outboxEntry(contractId(81), "gleich in B")
        val ownA = outboxEntry(contractId(82), "eigen in A", OUTBOX_AT.plusSeconds(1))
        val laterA = outboxEntry(contractId(83), "später in A", OUTBOX_AT.plusSeconds(2))
        append(B, sameB, oldB)
        append(A, laterA, ownA)
        oracle(unsent(A).views() == listOf(ownA.view(), laterA.view())) { "unsent unter A nennt nicht allein A" }
        oracle(unhandled(A, 1).views() == listOf(ownA.view())) { "unhandled unter A nennt nicht die älteste von A" }
        oracle(unsent(A, sameB.position(), OUTBOX_LIMIT).views() == listOf(ownA.view(), laterA.view())) {
            "unsent unter A mit der Stelle einer Zeile von B nennt nicht die folgenden von A"
        }
        oracle(unsent(B).views() == listOf(oldB.view(), sameB.view())) { "unsent unter B nennt nicht allein B" }
        oracle(collectUnsent(A, 1).views() == listOf(ownA.view(), laterA.view())) {
            "unsent in Seiten unter A nennt nicht allein A"
        }
    }
}
