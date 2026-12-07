package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEntry
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditLifecycleReason
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.AuditQueryPort
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.LocalDate
import java.util.UUID

/** Die am Lesen des Audit-Ereignisses beteiligten Policy-Antworten (SPEC-481 Nr. 4). */
enum class AuditFieldAccess { ALLOW, HIDE, DENY, FAILED_UNAVAILABLE, FAILED_LIMIT_EXCEEDED }

/** Aufbau der Lesefälle; die Policy wird am Principal und beim Feldschutz an der Identität eingerichtet. */
interface AuditQueryFixture : AuditRecordFixture {
    fun allowAuditRead(context: SecurityContext)

    /** Anzahl der Lesezugriffe des Ports auf die Kette; der Aufbau und die Fixture-Lesemittel zählen dabei nicht. */
    fun queryReadCount(scope: TransactionScope): Int

    /** Richtet den Leseentscheid für [attribute] an [identityId] ein; `reason` schützt beide Gründe. */
    fun fieldAccess(context: SecurityContext, identityId: UUID, attribute: String, access: AuditFieldAccess)

    /** Entfernt einen archivierten Anfang bis [auditId]; der Zustand danach ist der Leseaufbau. */
    fun removeArchivedPrefix(scope: TransactionScope, auditId: UUID)
}

class AuditQuerySubject(val port: AuditQueryPort, val fixture: AuditQueryFixture)

/** Audit lesen, blättern und geschützte Felder projizieren (SPEC-481). */
object AuditQueryContract {
    const val PORT_ID = "audit-query"
    private const val DEFAULT_LIMIT = 100
    private const val MAX_LIMIT = 1_000

    fun run(adapterId: String, factory: () -> AuditQuerySubject): ContractReport = runCases(PORT_ID, adapterId, factory,
        listOf(ContractCase("AUQ-SC-01", ::pages), ContractCase("AUQ-SC-02", ::cursors),
            ContractCase("AUQ-SC-03", ::fields)))

    private fun context(tenantId: TenantId, principal: String = "audit-reader") = SecurityContext(
        principal, "PERSON", "https://idp.example", tenantId.value, null, emptySet(), auditTime,
        contractId(10_000).toString(),
    )

    private fun AuditQueryFixture.reader(tenantId: TenantId) = context(tenantId).also(::allowAuditRead)

    private fun pages(subject: AuditQuerySubject) = with(subject) {
        fixture.activeTenants()
        val a = fixture.reader(ContractTenants.A)
        val b = fixture.reader(ContractTenants.B)
        val archived = fixture.append(auditDraft(2_000, auditA, auditArchiveTime), auditArchiveTime, archived = true)
        val online = (0 until DEFAULT_LIMIT).map { index ->
            val draft = auditDraft(1_000L - index, auditA, auditTime.minusSeconds(index.toLong()))
            fixture.append(draft, auditTime)
        }
        val records = listOf(archived) + online
        val other = fixture.append(auditDraft(300, auditB), auditTime)
        val installed = fixture.append(auditDraft(301, auditInstallation), auditTime)
        val first = port.list(a, null, 2)
        oracle(first.items == records.take(2).map { AuditEntry(it.event, false) } &&
            first.nextCursor == records[1].event.draft.auditId) { "die erste Seite überschreitet die Archivgrenze" }
        val rest = port.list(a, first.nextCursor, MAX_LIMIT)
        oracle(rest.items == records.drop(2).map { AuditEntry(it.event, false) } && rest.nextCursor == null) {
            "der Cursor führt zur restlichen Kette, ohne Nachfolger am Ende"
        }
        val end = port.list(a, records.last().event.draft.auditId, 1)
        oracle(end.items.isEmpty() && end.nextCursor == null) { "nach dem letzten Ereignis ist die Seite leer" }
        val default = port.list(a, null, null)
        oracle(default.items.size == DEFAULT_LIMIT &&
            default.nextCursor == records[DEFAULT_LIMIT - 1].event.draft.auditId) { "Voreinstellung der Seitengröße" }
        expectInvalid("Seitengröße Null") { port.list(a, null, 0) }
        expectInvalid("Seitengröße über der Grenze") { port.list(a, null, MAX_LIMIT + 1) }
        oracle(port.list(b, null, 1).items == listOf(AuditEntry(other.event, false))) { "Mandant B liest seine Kette" }
        oracle(fixture.chain(auditA) == records && fixture.chain(auditB) == listOf(other) &&
            fixture.chain(auditInstallation) == listOf(installed)) { "Lesen lässt die Ketten unverändert" }
    }

    private fun cursors(subject: AuditQuerySubject) = with(subject) {
        fixture.activeTenants()
        val a = fixture.reader(ContractTenants.A)
        val denied = context(ContractTenants.A, "no-audit-reader")
        val archived = fixture.append(auditDraft(1, auditA, auditArchiveTime), auditArchiveTime, archived = true)
        val removed = archived.event.draft.auditId
        val retained = fixture.append(auditDraft(2, auditA), auditTime).event.draft.auditId
        val foreign = fixture.append(auditDraft(3, auditB), auditTime).event.draft.auditId
        fixture.removeArchivedPrefix(auditA, removed)
        val installed = fixture.append(auditDraft(5, auditInstallation), auditTime).event.draft.auditId
        val invalid = listOf(removed, foreign, installed, contractId(4))
        val scopes = listOf(auditA, auditB, auditInstallation)
        val priorReads = scopes.associateWith(fixture::queryReadCount)
        (invalid + retained).forEach { cursor ->
            expectDenied("kein audit.read vor der Cursorprüfung") { port.list(denied, cursor, 1) }
        }
        oracle(scopes.associateWith(fixture::queryReadCount) == priorReads) { "die Abweisung liest keine Kette" }
        invalid.forEach { cursor -> expectInvalid("Cursor fehlt in der Kette") { port.list(a, cursor, 1) } }
        oracle(port.list(a, retained, 1).items.isEmpty()) { "vorhandener Cursor am Ende ist zulässig" }
        oracle(fixture.queryReadCount(auditA) > priorReads.getValue(auditA)) {
            "die zugelassene Abfrage liest die Kette"
        }
    }

    private fun lifecycle(number: Long, change: LifecycleChange) = auditDraft(number, auditA).copy(
        action = "LIFECYCLE_CHANGE",
        objectRef = ObjectRef("IDENTITY_LIFECYCLE", null, contractId(number).toString(), 2),
        lifecycle = change,
    )

    private val returnDate = LocalDate.parse("2033-04-04")
    private val changeReason = LifecycleChange(AuditLifecycleTransition.CHANGE_REASON, AuditLifecycleState.DISABLED,
        AuditLifecycleTrigger.PRINCIPAL, AuditLifecycleState.DISABLED, AuditLifecycleReason.TEMPORARY_ABSENCE,
        AuditLifecycleReason.SECURITY_HOLD)

    private val setReturnDate = LifecycleChange(AuditLifecycleTransition.SET_RETURN_DATE, AuditLifecycleState.DISABLED,
        AuditLifecycleTrigger.PRINCIPAL, AuditLifecycleState.DISABLED, AuditLifecycleReason.TEMPORARY_ABSENCE,
        AuditLifecycleReason.TEMPORARY_ABSENCE, returnDate = returnDate)

    private fun dateChanges(): List<Pair<String, LifecycleChange>> = listOf(
        "entryDate" to LifecycleChange(AuditLifecycleTransition.SET_ENTRY_DATE, AuditLifecycleState.PLANNED,
            AuditLifecycleTrigger.PRINCIPAL, AuditLifecycleState.PLANNED, entryDate = returnDate.plusDays(2)),
        "exitDate" to LifecycleChange(AuditLifecycleTransition.SET_EXIT_DATE, AuditLifecycleState.PLANNED,
            AuditLifecycleTrigger.PRINCIPAL, AuditLifecycleState.PLANNED,
            entryDate = returnDate.plusDays(2), exitDate = returnDate.plusDays(3)),
        "rejoinDate" to LifecycleChange(AuditLifecycleTransition.SET_REJOIN_DATE, AuditLifecycleState.DISABLED,
            AuditLifecycleTrigger.PRINCIPAL, AuditLifecycleState.DISABLED, AuditLifecycleReason.LEFT,
            AuditLifecycleReason.LEFT, rejoinDate = returnDate.plusDays(4)),
    )

    private fun fields(subject: AuditQuerySubject) = with(subject) {
        fixture.activeTenants()
        val actor = fixture.reader(ContractTenants.A)
        val changes = listOf(changeReason, setReturnDate) + dateChanges().map { it.second }
        val events = changes.mapIndexed { index, change ->
            fixture.append(lifecycle(index + 1L, change), auditTime).event
        }
        val attributes = listOf("reason", "returnDate") + dateChanges().map { it.first }
        events.forEach { event ->
            val identityId = UUID.fromString(event.draft.objectRef.id)
            attributes.forEach { fixture.fieldAccess(actor, identityId, it, AuditFieldAccess.ALLOW) }
        }
        oracle(port.list(actor, null, null).items == events.map { AuditEntry(it, false) }) {
            "ein erlaubtes Feld bleibt vollständig und unverändert"
        }
        attributes.forEachIndexed { index, attribute -> checkField(actor, events, index, attribute) }
        oracle(fixture.chain(auditA).map { it.event } == events) { "Feldschutz ändert die gespeicherten Werte nicht" }
    }

    private fun AuditQuerySubject.checkField(
        actor: SecurityContext, events: List<AuditEvent>, index: Int, attribute: String,
    ) {
        val event = events[index]
        val identityId = UUID.fromString(event.draft.objectRef.id)
        val change = requireNotNull(event.draft.lifecycle)
        val projected = event.copy(draft = event.draft.copy(lifecycle = withoutField(change, attribute)))
        val expected = events.map { if (it == event) AuditEntry(projected, true) else AuditEntry(it, false) }
        listOf(AuditFieldAccess.HIDE, AuditFieldAccess.DENY).forEach { access ->
            fixture.fieldAccess(actor, identityId, attribute, access)
            oracle(port.list(actor, null, null).items == expected) { "$access kürzt allein $attribute" }
        }
        val failures = mapOf(AuditFieldAccess.FAILED_UNAVAILABLE to ErrorCode.POLICY_UNAVAILABLE,
            AuditFieldAccess.FAILED_LIMIT_EXCEEDED to ErrorCode.POLICY_LIMIT_EXCEEDED)
        failures.forEach { (access, code) ->
            fixture.fieldAccess(actor, identityId, attribute, access)
            expectCode(code, "Policy-Ausfall für $attribute") { port.list(actor, null, null) }
        }
        fixture.fieldAccess(actor, identityId, attribute, AuditFieldAccess.ALLOW)
    }

    private fun withoutField(change: LifecycleChange, attribute: String) = when (attribute) {
        "reason" -> change.copy(fromReason = null, toReason = null)
        "returnDate" -> change.copy(returnDate = null)
        "entryDate" -> change.copy(entryDate = null)
        "exitDate" -> change.copy(exitDate = null)
        "rejoinDate" -> change.copy(rejoinDate = null)
        else -> error("unbekanntes Audit-Feld")
    }
}
