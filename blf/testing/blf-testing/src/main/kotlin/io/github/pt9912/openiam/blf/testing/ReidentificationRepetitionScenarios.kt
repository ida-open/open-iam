package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.Actors
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.REQUEST
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.plain
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.purpose
import java.util.UUID

/** Optionales Leserecht an einem einzelnen Objekt anstelle des uneingeschränkten Leserechts. */
interface ReidentificationObjectRights {
    /** Ersetzt das bisherige Leserecht durch das an [target]. Principal und Aktionsrechte bleiben gleich. */
    fun readOnlyAt(principal: SecurityContext, target: GrantObject): SecurityContext
}

/**
 * Die Szenarien von `ReidentificationPort` zur Wiederholung einer `commandId` bei gesperrtem Mandanten und nach dem
 * Löschen des Objekts (SPEC-443 Nr. 4, Nr. 5, Nr. 7; SPEC-300 Nr. 3 b) und d)); den Mandantenzustand stellt
 * `TenantStateFixture.setTenantState` her, das Löschen `ReidentificationFixture.deleteObject`.
 */
internal object ReidentificationRepetitionScenarios {
    private val attributes = listOf("email")
    private val locked = listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)

    private const val NOT_VISIBLE = "gespeicherte Zeilen eines abgewiesenen request am Port nicht sichtbar"
    internal const val OBJECT_LEVEL = "Leserecht je Objekt vor und nach dem Löschen mit dieser Fixture nicht herstellbar"

    fun cases(seen: String) = listOf(
        ContractCase("PSEUDO-E2E-006.21", "$seen; $NOT_VISIBLE", ::repeatsInALockedTenant),
        ContractCase(
            "PSEUDO-E2E-006.22",
            partialWhen = { if (it.fixture is ReidentificationObjectRights) seen else "$seen; $OBJECT_LEVEL" },
            body = ::repeatsAfterTheObjectIsDeleted,
        ),
    )

    private fun Actors.requestAs(context: SecurityContext, commandId: String, attributeIds: List<String> = attributes) =
        subject.port.request(context, objectRef.typeId, objectRef.id, attributeIds, purpose, commandId)

    private fun Actors.decideAs(
        context: SecurityContext,
        grantId: UUID,
        commandId: String,
        decision: GrantDecision = GrantDecision.APPROVE,
    ) = subject.port.decide(context, grantId, decision, commandId)

    private fun Actors.principal(id: String, permissions: Set<String>) =
        subject.fixture.principal(tenantId, id, permissions)

    /** Die Aufzeichnungen und Freigaben, die der Fall vor jeder Sperre anlegt. */
    private class Standing(
        val first: UUID,
        val approved: UUID,
        val pending: UUID,
        val inB: SecurityContext,
        val foreign: GrantObject,
        val grantInB: UUID,
    )

    private fun Actors.prepare(): Standing {
        val first = requestAs(requester, "rep.s")
        val approved = request()
        decideAs(approver, approved, "dec.s")
        val pending = request()
        val foreign = subject.fixture.tokenizedObject(B, plain)
        val inB = subject.fixture.principal(B, "requester", setOf(REQUEST))
        val grantInB = subject.port.request(inB, foreign.typeId, foreign.id, attributes, purpose, "b.rep")
        return Standing(first, approved, pending, inB, foreign, grantInB)
    }

    /**
     * Die Wiederholung einer `commandId` prüft zuerst den Mandantenzustand, vor dem Vergleich des Inhalts und vor der
     * Berechtigung (SPEC-443 Nr. 4, SPEC-300 Nr. 3 b)): in `SUSPENDED` und `DELETION_PENDING` ist jeder Aufruf
     * `TENANT_SUSPENDED`, in `DELETED` `TENANT_UNKNOWN`; die Abweisung zeichnet nichts auf und ändert weder eine
     * Freigabe noch ihre Benutzung (SPEC-300 Nr. 3 d), SPEC-443 Nr. 5; das Anlegen einer Freigabe durch ein
     * abgewiesenes `request` ist am Port nicht sichtbar); ein anderer Mandant bleibt unberührt, und mit `ACTIVE` gilt
     * die Aufzeichnung wieder.
     */
    private fun repeatsInALockedTenant(subject: ReidentificationSubject) = with(Actors(subject)) {
        val stand = prepare()
        for (state in locked) {
            subject.fixture.setTenantState(tenantId, state)
            refusesEveryCall(ErrorCode.TENANT_SUSPENDED, stand, "im Zustand $state")
            oracle(
                subject.port.request(stand.inB, stand.foreign.typeId, stand.foreign.id, attributes, purpose, "b.rep") ==
                    stand.grantInB,
            ) { "die Sperre von A im Zustand $state ändert die Wiederholung von request in B" }
        }
        subject.fixture.setTenantState(tenantId, TenantState.ACTIVE)
        keepsTheRecordsAfterTheLock(stand)
        subject.fixture.setTenantState(tenantId, TenantState.DELETED)
        refusesEveryCall(ErrorCode.TENANT_UNKNOWN, stand, "im Zustand DELETED")
    }

    private fun Actors.refusesEveryCall(code: ErrorCode, stand: Standing, state: String) {
        val noRequest = principal("requester", emptySet())
        val noApprove = principal("approver", emptySet())
        expectCode(code, "Wiederholung von request $state") { requestAs(requester, "rep.s") }
        expectCode(code, "Wiederholung von request mit anderem Inhalt $state") {
            requestAs(requester, "rep.s", listOf("phone"))
        }
        expectCode(code, "Wiederholung von request ohne Berechtigung $state") { requestAs(noRequest, "rep.s") }
        expectCode(code, "Wiederholung von decide $state") { decideAs(approver, stand.approved, "dec.s") }
        expectCode(code, "Wiederholung von decide mit anderer Entscheidung $state") {
            decideAs(approver, stand.approved, "dec.s", GrantDecision.REJECT)
        }
        expectCode(code, "Wiederholung von decide ohne Berechtigung $state") {
            decideAs(noApprove, stand.approved, "dec.s")
        }
        expectCode(code, "read $state") { subject.port.read(requester, stand.first) }
        expectCode(code, "erstes request $state") { requestAs(requester, "new.s") }
        expectCode(code, "erstes decide $state") { decideAs(approver, stand.pending, "new.d") }
        expectCode(code, "execute $state") { subject.port.execute(requester, stand.approved) }
    }

    /** Nach der Sperre gelten die Aufzeichnungen weiter, und die abgewiesenen Aufrufe haben nichts bewirkt. */
    private fun Actors.keepsTheRecordsAfterTheLock(stand: Standing) {
        oracle(requestAs(requester, "rep.s") == stand.first) {
            "die Wiederholung von request nach der Sperre liefert nicht das Ergebnis der Aufzeichnung"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "request mit anderem Inhalt nach der Sperre") {
            requestAs(requester, "rep.s", listOf("phone"))
        }
        decideAs(approver, stand.approved, "dec.s")
        oracle(status(stand.approved) == GrantStatus.APPROVED) { "die Wiederholung von decide nach der Sperre wirkt" }
        val later = requestAs(requester, "new.s", listOf("phone"))
        oracle(status(later) == GrantStatus.REQUESTED) {
            "request mit der Kennung eines abgewiesenen Aufrufs wirkt nicht"
        }
        decideAs(approver, stand.pending, "new.d", GrantDecision.REJECT)
        oracle(status(stand.pending) == GrantStatus.REJECTED) {
            "decide mit der Kennung eines abgewiesenen Aufrufs endet nicht mit REJECTED, ${status(stand.pending)}"
        }
        oracle(subject.port.execute(requester, stand.approved).values == plain.mapValues { ClearValue(it.value) }) {
            "execute nach der Sperre liefert nicht den Klartext der Freigabe"
        }
    }

    /**
     * Nach dem Löschen des Objekts liefert die Wiederholung von `request` und `decide` das Ergebnis der Aufzeichnung,
     * ohne die Existenz zu prüfen; Berechtigung und Leserecht fragt sie weiter, das Leserecht auf Typebene (SPEC-443
     * Nr. 4); der Inhalt von `request` trägt keine Werte des Objekts, das Löschen lässt Aufzeichnung und Digest
     * stehen (Nr. 7).
     */
    private fun repeatsAfterTheObjectIsDeleted(subject: ReidentificationSubject) = with(Actors(subject)) {
        val first = requestAs(requester, "del.id")
        val approved = request()
        decideAs(approver, approved, "del.d")
        val rights = subject.fixture as? ReidentificationObjectRights
        val restricted = if (rights == null) emptyMap() else switchReadRight(rights, first)
        subject.fixture.deleteObject(objectRef)
        for ((target, limited) in restricted) {
            denyRequestAndRepeat(limited, "deleted-$target")
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "neues request mit Leserecht auf Typebene nach dem Löschen") {
            requestAs(requester, "del.fresh")
        }
        oracle(requestAs(requester, "del.id") == first) {
            "die Wiederholung von request nach dem Löschen des Objekts liefert nicht das Ergebnis der Aufzeichnung"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "request mit anderem Inhalt nach dem Löschen") {
            requestAs(requester, "del.id", listOf("phone"))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von request ohne Berechtigung nach dem Löschen") {
            requestAs(principal("requester", emptySet()), "del.id")
        }
        val noReadRight = subject.fixture.principal(tenantId, "requester", setOf(REQUEST), canRead = false)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von request ohne Leserecht nach dem Löschen") {
            requestAs(noReadRight, "del.id")
        }
        decideAs(approver, approved, "del.d")
        oracle(status(approved) == GrantStatus.APPROVED) { "die Wiederholung von decide nach dem Löschen wirkt" }
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von decide ohne Berechtigung nach dem Löschen") {
            decideAs(principal("approver", emptySet()), approved, "del.d")
        }
    }

    /** Das erste Recht gilt am vorhandenen Objekt. Mit dem Wechsel gilt allein das zweite. */
    private fun Actors.switchReadRight(
        rights: ReidentificationObjectRights,
        first: UUID,
    ): Map<String, SecurityContext> {
        val other = subject.fixture.tokenizedObject(tenantId, plain)
        oracle(other.typeId == objectRef.typeId && other.id != objectRef.id) { "anderes Objekt des Typs fehlt" }
        val original = rights.readOnlyAt(requester, objectRef)
        val switched = rights.readOnlyAt(original, other)
        requestAs(original, "del.limited")
        oracle(requestAs(original, "del.id") == first) { "Wiederholung mit Leserecht am vorhandenen Objekt" }
        subject.port.request(switched, other.typeId, other.id, attributes, purpose, "del.other")
        denyRequestAndRepeat(switched, "switched")
        return mapOf("original" to original, "other" to switched)
    }

    private fun Actors.denyRequestAndRepeat(limited: SecurityContext, label: String) {
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung mit Objektleserecht ($label)") {
            requestAs(limited, "del.id")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "neues request mit Objektleserecht ($label)") {
            requestAs(limited, "del.fresh-$label")
        }
    }
}
