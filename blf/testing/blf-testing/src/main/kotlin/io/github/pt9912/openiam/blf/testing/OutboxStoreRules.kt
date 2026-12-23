package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.UUID

/** Die Fälle `PERS-CT-05`, `PERS-CT-13` und `PERS-CT-18` von `OutboxStore` (SPEC-441 Nr. 5 und Nr. 9). */
internal object OutboxStoreRules {
    private val SENT_FIRST: Instant = OUTBOX_AT.plusSeconds(100)
    private val SENT_SECOND: Instant = OUTBOX_AT.plusSeconds(200)

    /**
     * `PERS-CT-05`: `markSent` zweimal ist `true`, dann `false`, `sentAt` bleibt der erste; von der versandten Zeile
     * bleiben `eventId`, `occurredAt`, `causes`, `sentAt` und `messageDigest`, der Nutzinhalt entfällt, eine andere
     * Zeile bleibt unberührt. Eine Zeile ohne gültiges `CauseSet` liefert `trace` ohne `causes`. `purgeSent` entfernt
     * versandte Zeilen vor der Grenze, höchstens `limit`.
     */
    internal fun sentOnce(subject: OutboxStoreSubject) = with(subject) {
        val sentId = contractId(40)
        val otherId = contractId(41)
        val sent = outboxEntry(sentId, "versandt", OUTBOX_AT.plusSeconds(5))
        val other = outboxEntry(otherId, "bleibt", OUTBOX_AT.plusSeconds(1))
        append(A, sent, other)
        oracle(markSent(A, sentId, SENT_FIRST)) { "markSent einer Zeile ohne sentAt ist false" }
        oracle(!markSent(A, sentId, SENT_SECOND)) { "markSent einer versandten Zeile ist true" }
        val expected = OutboxTrace(sentId, sent.occurredAt, sent.causes, SENT_FIRST, sent.messageDigest)
        oracle(traceOf(A, sentId) == expected) { "trace nach markSent nennt ${traceOf(A, sentId)}, erwartet $expected" }
        oracle(!rows.carriesContent(A, sentId)) { "markSent ließ den Nutzinhalt der Zeile stehen" }
        oracle(rows.carriesContent(A, otherId) && traceOf(A, otherId)?.sentAt == null) {
            "markSent wirkte auf eine andere Zeile"
        }
        oracle(unsent(A).views() == listOf(other.view())) { "unsent nennt eine versandte Zeile" }
        oracle(traceOf(A, contractId(49)) == null) { "trace nennt eine Zeile, die es nicht gibt" }
        withoutCauses()
        purgeRemovesExpiredRows()
    }

    private fun OutboxStoreSubject.withoutCauses() {
        val brokenId = contractId(42)
        val broken = outboxEntry(brokenId, "kaputt", OUTBOX_AT.plusSeconds(2))
        rows.plantWithoutCauses(A, broken)
        val before = OutboxTrace(brokenId, broken.occurredAt, null, null, broken.messageDigest)
        oracle(traceOf(A, brokenId) == before) {
            "trace einer Zeile ohne gültiges CauseSet nennt ${traceOf(A, brokenId)}, erwartet $before"
        }
        oracle(markSent(A, brokenId, SENT_FIRST)) { "markSent einer Zeile ohne gültiges CauseSet ist false" }
        oracle(traceOf(A, brokenId) == before.copy(sentAt = SENT_FIRST)) {
            "trace einer versandten Zeile ohne gültiges CauseSet nennt ${traceOf(A, brokenId)}"
        }
    }

    private fun OutboxStoreSubject.purgeRemovesExpiredRows() {
        val start = Instant.parse("2029-02-01T00:00:00Z")
        val sentAt = listOf(50L to 0L, 51L to 60L, 52L to 120L, 54L to 180L).map { (id, minutes) ->
            contractId(id) to start.plusSeconds(minutes * 60)
        }
        val unsentId = contractId(53)
        append(A, *sentAt.map { (id, _) -> outboxEntry(id, "p${id.leastSignificantBits}") }.toTypedArray())
        append(A, outboxEntry(unsentId, "offen"))
        sentAt.forEach { (id, at) -> oracle(markSent(A, id, at)) { "markSent einer Zeile ohne sentAt ist false" } }
        val until = start.plusSeconds(90 * 60)
        val expired = sentAt.take(2).map { it.first }
        val kept = sentAt.drop(2).map { it.first } + unsentId
        oracle(purgeSent(A, until, 1) == 1) { "purgeSent mit limit 1 nannte nicht genau eine Zeile" }
        oracle(expired.count { traceOf(A, it) != null } == 1) { "purgeSent mit limit 1 entfernte nicht eine Zeile" }
        oracle(purgeSent(A, until, 5) == 1) { "purgeSent nannte nicht die Zahl der entfernten Zeilen" }
        oracle(expired.all { traceOf(A, it) == null }) { "purgeSent ließ eine versandte Zeile vor der Grenze stehen" }
        oracle(purgeSent(A, until, 5) == 0) { "purgeSent ohne abgelaufene Zeile nannte Zeilen" }
        oracle(kept.all { traceOf(A, it) != null }) { "purgeSent entfernte eine Zeile ohne abgelaufene Frist" }
        oracle(traceOf(A, unsentId)?.sentAt == null && rows.carriesContent(A, unsentId)) {
            "purgeSent entfernte oder änderte eine Zeile ohne sentAt"
        }
        val onTheLimit = listOf(55L to 10L, 56L to 20L)
            .map { (id, minutes) -> contractId(id) to start.plusSeconds(minutes * 60) }
        append(A, *onTheLimit.map { (id, _) -> outboxEntry(id, "q${id.leastSignificantBits}") }.toTypedArray())
        onTheLimit.forEach { (id, at) -> oracle(markSent(A, id, at)) { "markSent einer Zeile ohne sentAt ist false" } }
        oracle(purgeSent(A, until, 2) == 2) { "purgeSent mit limit gleich der Zahl abgelaufener Zeilen nannte nicht 2" }
        oracle(purgeSent(A, until, 2) == 0) { "purgeSent nannte nach dem Entfernen weiter Zeilen" }
    }

    /**
     * `PERS-CT-13`: `markHandled` zweimal ist `true`, dann `false`, `handledAt` bleibt das erste; `unhandled` führt
     * allein Zeilen ohne `handledAt` und `sentAt`, älteste zuerst; `unsent` führt jede unversandte Zeile des Mandanten
     * genau einmal in der Ordnung `occurredAt`, dann `eventId` (vorzeichenlos), mit `handledAt`, auch in Seiten. Jeder
     * Zeitpunkt kommt auf die Nanosekunde zurück.
     */
    internal fun handledAndListed(subject: OutboxStoreSubject) = with(subject) {
        val handledFirst = OUTBOX_AT.plusSeconds(10)
        val handledSecond = OUTBOX_AT.plusSeconds(20)
        val first = outboxEntry(contractId(1), "r1")
        val tie = outboxEntry(highId(2), "r2")
        val handled = outboxEntry(contractId(3), "r3", OUTBOX_AT.plusSeconds(1))
        val sent = outboxEntry(contractId(4), "r4", OUTBOX_AT.plusSeconds(2))
        val both = outboxEntry(contractId(5), "r5", OUTBOX_AT.plusSeconds(3))
        val inB = outboxEntry(contractId(6), "b1")
        append(A, both, handled, first, sent, tie)
        append(B, inB)
        oracle(markHandled(A, handled.eventId, handledFirst)) { "markHandled einer Zeile ohne handledAt ist false" }
        oracle(!markHandled(A, handled.eventId, handledSecond)) { "markHandled einer behandelten Zeile ist true" }
        oracle(markSent(A, sent.eventId, SENT_FIRST)) { "markSent einer Zeile ohne sentAt ist false" }
        oracle(markHandled(A, both.eventId, handledFirst) && markSent(A, both.eventId, SENT_FIRST)) {
            "markHandled und markSent einer Zeile ohne beide sind nicht true"
        }
        oracle(!markHandled(A, contractId(77), handledFirst)) { "markHandled einer unbekannten Zeile ist true" }
        val shown = outboxEntry(contractId(3), "r3", OUTBOX_AT.plusSeconds(1), handledFirst)
        val expected = listOf(first.view(), tie.view(), shown.view())
        oracle(unhandled(A).views() == listOf(first.view(), tie.view())) {
            "unhandled nennt nicht allein Zeilen ohne handledAt und sentAt: ${unhandled(A).views().map { it.eventId }}"
        }
        oracle(unhandled(A, 1).views() == listOf(first.view())) { "unhandled mit limit 1 nennt nicht die älteste" }
        oracle(unsent(A).views() == expected) { "unsent nennt nicht jede unversandte Zeile in fester Ordnung" }
        oracle(unsent(A, null, 3).views() == expected && unsent(A, null, 4).views() == expected) {
            "unsent mit limit gleich und über der Zahl der Zeilen weicht ab"
        }
        oracle(unsent(A, null, 2).views() == expected.take(2)) { "unsent mit limit 2 nennt nicht die ersten beiden" }
        oracle(unsent(A, first.position(), 10).views() == expected.drop(1)) {
            "unsent mit after nennt nicht die Zeilen, die in der Ordnung folgen"
        }
        oracle(unsent(A, tie.position(), 10).views() == expected.drop(2)) { "unsent hinter der zweiten weicht ab" }
        oracle(collectUnsent(A, 1).views() == expected && collectUnsent(A, 2).views() == expected) {
            "unsent in Seiten nennt nicht jede Zeile genau einmal"
        }
        oracle(unsent(B).views() == listOf(inB.view()) && unhandled(B).views() == listOf(inB.view())) {
            "unsent oder unhandled unter B nennt nicht allein die Zeile von B"
        }
        timesKeepNanoseconds(contractId(20), 1)
        timesKeepNanoseconds(contractId(21), 999_999_999)
    }

    /** `occurredAt`, `handledAt` und `sentAt` mit dem Anteil [nanos], je Operation, die den Zeitpunkt führt. */
    private fun OutboxStoreSubject.timesKeepNanoseconds(id: UUID, nanos: Long) {
        val occurredAt = Instant.parse("2031-01-02T03:04:05Z").plusNanos(nanos)
        val handledAt = occurredAt.plusSeconds(1)
        val sentAt = occurredAt.plusSeconds(2)
        append(A, outboxEntry(id, "zeit", occurredAt))
        val open = unhandled(A).firstOrNull { it.eventId == id }
        oracle(open?.occurredAt == occurredAt) { "unhandled nennt occurredAt ${open?.occurredAt} statt $occurredAt" }
        markHandled(A, id, handledAt)
        val listed = unsent(A).firstOrNull { it.eventId == id }
        oracle(listed?.occurredAt == occurredAt && listed.handledAt == handledAt) {
            "unsent nennt ${listed?.occurredAt} und ${listed?.handledAt} statt $occurredAt und $handledAt"
        }
        markSent(A, id, sentAt)
        val trace = traceOf(A, id)
        oracle(trace?.occurredAt == occurredAt && trace.sentAt == sentAt) {
            "trace nennt ${trace?.occurredAt} und ${trace?.sentAt} statt $occurredAt und $sentAt"
        }
    }

    /**
     * `PERS-CT-23`: `purgeSent` entfernt höchstens `limit` Zeilen mit `sentAt` nicht nach `sentUntil` (auch die mit
     * `sentAt` gleich `sentUntil`), nie eine ohne `sentAt`, und nennt ihre Zahl; B ändert sich nicht. `markHandled` und
     * `markSent` mit einer unbekannten `eventId` und mit der einer Zeile von B sind `false` ohne Wirkung und ohne
     * Ausnahme.
     */
    internal fun purgeBoundaryAndUnknownMarks(subject: OutboxStoreSubject) = with(subject) {
        val until = Instant.parse("2029-06-01T12:00:00Z")
        val before = outboxEntry(contractId(90), "vor")
        val onTheLimit = outboxEntry(contractId(91), "gleich", OUTBOX_AT.plusSeconds(1))
        val after = outboxEntry(contractId(92), "nach", OUTBOX_AT.plusSeconds(2))
        val unsent = outboxEntry(contractId(93), "ohne", OUTBOX_AT.plusSeconds(3))
        val sentB = outboxEntry(contractId(94), "B vor")
        val openB = outboxEntry(contractId(95), "B offen", OUTBOX_AT.plusSeconds(1))
        append(A, after, onTheLimit, unsent, before)
        append(B, sentB, openB)
        oracle(markSent(A, before.eventId, until.minusSeconds(3600)) && markSent(A, onTheLimit.eventId, until)) {
            "markSent einer Zeile ohne sentAt ist false"
        }
        val sentAfter = markSent(A, after.eventId, until.plusSeconds(3600))
        oracle(sentAfter && markSent(B, sentB.eventId, until.minusSeconds(60))) {
            "markSent einer Zeile ohne sentAt ist false"
        }
        val beforeB = stand(B, listOf(sentB.eventId, openB.eventId))
        val counts = listOf(purgeSent(A, until, 1), purgeSent(A, until, 10), purgeSent(A, until, 10))
        oracle(counts == listOf(1, 1, 0)) { "purgeSent mit limit 1, 10, 10 nannte $counts statt [1, 1, 0]" }
        oracle(traceOf(A, before.eventId) == null && traceOf(A, onTheLimit.eventId) == null) {
            "purgeSent ließ eine Zeile mit sentAt nicht nach sentUntil stehen (auch gleich sentUntil)"
        }
        oracle(traceOf(A, after.eventId)?.sentAt == until.plusSeconds(3600)) { "purgeSent entfernte eine Zeile danach" }
        oracle(traceOf(A, unsent.eventId)?.sentAt == null && rows.carriesContent(A, unsent.eventId)) {
            "purgeSent entfernte oder änderte eine Zeile ohne sentAt"
        }
        oracle(stand(B, listOf(sentB.eventId, openB.eventId)) == beforeB) { "purgeSent unter A änderte B" }
        unknownMarks(openB, unsent)
    }

    private fun OutboxStoreSubject.unknownMarks(openB: OutboxEntry, own: OutboxEntry) {
        val beforeB = stand(B, listOf(openB.eventId))
        val beforeA = stand(A, listOf(own.eventId))
        for (id in listOf(contractId(99), openB.eventId)) {
            val handled = runCatching { markHandled(A, id, OUTBOX_AT) }
            val sent = runCatching { markSent(A, id, OUTBOX_AT) }
            oracle(handled.getOrNull() == false) { "markHandled einer unbekannten eventId: ${describe(handled)}" }
            oracle(sent.getOrNull() == false) { "markSent einer unbekannten eventId: ${describe(sent)}" }
        }
        oracle(stand(B, listOf(openB.eventId)) == beforeB && stand(A, listOf(own.eventId)) == beforeA) {
            "markHandled oder markSent einer unbekannten eventId wirkte"
        }
    }

    private fun describe(result: Result<Boolean>) = result.fold({ "$it" }, { "Ausnahme ${it::class.java.simpleName}" })

    /** Alle Operationen mit dem Mandanten [t], in einer Folge, die in jedem Geltungsraum von [t] gelingt. */
    private fun OutboxStoreSubject.operations(
        t: TenantId,
        existing: UUID,
        fresh: UUID,
    ): List<Pair<String, (Transaction) -> Unit>> = listOf(
        "append" to { tx -> store.append(tx, t, outboxEntry(fresh, "neu")) },
        "unsent" to { tx -> store.unsent(tx, t, null, 1) },
        "unhandled" to { tx -> store.unhandled(tx, t, 1) },
        "markHandled" to { tx -> store.markHandled(tx, t, existing, OUTBOX_AT) },
        "markSent" to { tx -> store.markSent(tx, t, existing, OUTBOX_AT) },
        "trace" to { tx -> store.trace(tx, t, existing) },
        "purgeSent" to { tx -> store.purgeSent(tx, t, OUTBOX_FUTURE, 1) },
        "eraseTenant" to { tx -> store.eraseTenant(tx, t, 1) },
    )

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung in der
     * Meldung, ohne Wirkung auf B und ohne Spur in A; in der Installation gelingt jede, ebenso die mit A in
     * `TENANT(A)`.
     */
    internal fun scopeIsChecked(subject: OutboxStoreSubject) = with(subject) {
        val ownA = outboxEntry(contractId(70), "a")
        val ownB = outboxEntry(contractId(71), "b")
        append(A, ownA)
        append(B, ownB)
        val ids = listOf(ownB.eventId, contractId(72), contractId(73))
        val beforeB = stand(B, ids)
        val beforeA = stand(A, listOf(ownA.eventId, contractId(73)))
        val marker = outboxEntry(contractId(73), "marker")
        for ((name, call) in operations(B, ownB.eventId, contractId(72))) {
            expectScopeViolation("$name mit B in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.append(tx, A, marker)
                    call(tx)
                }
            }
            oracle(stand(A, listOf(ownA.eventId, contractId(73))) == beforeA) {
                "$name mit B in TENANT(A) rollte die Transaktion nicht zurück"
            }
            oracle(stand(B, ids) == beforeB) { "$name mit B in TENANT(A) änderte B" }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            operations(B, ownB.eventId, contractId(72)).forEach { (_, call) -> call(tx) }
        }
        unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            operations(A, ownA.eventId, contractId(74)).forEach { (_, call) -> call(tx) }
        }
        oracle(rows.entries(A).isEmpty() && rows.entries(B).isEmpty()) {
            "eraseTenant in der Installation und in TENANT(A) entfernte nicht alle Zeilen"
        }
    }
}
