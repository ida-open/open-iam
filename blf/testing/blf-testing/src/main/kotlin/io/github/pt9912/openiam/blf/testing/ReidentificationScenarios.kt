package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Duration
import java.util.UUID

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Objekte mit pseudonymisierten Attributen,
 * Principals mit Berechtigungen und die gesteuerte Uhr (SPEC-242: Port `Clock` ohne reale Wartezeit).
 */
interface ReidentificationFixture {
    /** `REIDENTIFICATION_GRANT_TTL` der Konfiguration (SPEC-247). */
    val grantTtl: Duration

    /** Ein Objekt des Mandanten, dessen Attribute `TOKENIZED` sind, mit den Klartexten [plain] je Attribut. */
    fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>): GrantObject

    /** Ein Objekt des Mandanten mit einem `DETERMINISTIC`-Attribut [attributeId]. */
    fun stableObject(tenantId: TenantId, attributeId: String, plain: String): GrantObject

    /**
     * Ein Principal des Mandanten mit den Berechtigungen [permissions] (SPEC-239 Nr. 1); das Lesen der Attribute der
     * Objekte der Fixture ist erlaubt.
     */
    fun principal(tenantId: TenantId, principalId: String, permissions: Set<String>): SecurityContext

    /** Stellt die Uhr um [by] vor. */
    fun advance(by: Duration)
}

/** Aufbau der Szenarien von `ReidentificationPort`: der Driving Port und die Fixture dahinter. */
class ReidentificationSubject(val port: ReidentificationPort, val fixture: ReidentificationFixture)

/**
 * Szenarien des Driving Ports `ReidentificationPort` (SPEC-484 Nr. 1, Nr. 2, Nr. 5) nach `PSEUDO-E2E-006` (SPEC-242),
 * soweit sie am Port sichtbar sind; `portId` [PORT_ID]. Jede Abweichung des Ergebnisses färbt das Szenario rot.
 */
object ReidentificationScenarios {
    const val PORT_ID = "reidentification"
    private const val REQUEST = "pseudonym.reidentify.request"
    private const val APPROVE = "pseudonym.reidentify.approve"
    private val millisecond = Duration.ofMillis(1)
    private val plain = mapOf("email" to "klartext-1@example.invalid", "phone" to "klartext-2")
    private val purpose = ReidentificationPurpose.DATA_SUBJECT_REQUEST
    private const val SEEN = "ohne die Ereignisse REIDENTIFICATION, den Scanner und SEC-24 (am Port nicht sichtbar)"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ReidentificationSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("PSEUDO-E2E-006.1", SEEN, ::requestApproveExecute),
        ContractCase("PSEUDO-E2E-006.2", SEEN, ::selfApprovalIsDenied),
        ContractCase("PSEUDO-E2E-006.3", SEEN, ::grantsExpire),
        ContractCase("PSEUDO-E2E-006.4", SEEN, ::executesOnce),
        ContractCase("PSEUDO-E2E-006.5", SEEN, ::needsThePermission),
        ContractCase("PSEUDO-E2E-006.6", SEEN, ::stableAttributeIsNotPossible),
        ContractCase("PSEUDO-E2E-006.7", SEEN, ::rejectedGrantIsFinal),
        ContractCase("PSEUDO-E2E-006.8", SEEN, ::unknownAndForeignGrantsAreDenied),
    )

    private class Actors(val subject: ReidentificationSubject, val tenantId: TenantId = A) {
        val requester = subject.fixture.principal(tenantId, "requester", setOf(REQUEST))
        val approver = subject.fixture.principal(tenantId, "approver", setOf(APPROVE))
        val objectRef = subject.fixture.tokenizedObject(tenantId, plain)
        var commands = 0

        fun request(attributes: List<String> = plain.keys.toList()): UUID =
            subject.port.request(requester, objectRef.typeId, objectRef.id, attributes, purpose, "cmd-${commands++}")

        fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision = GrantDecision.APPROVE) =
            subject.port.decide(context, grantId, decision, "cmd-${commands++}")

        fun status(grantId: UUID) = subject.port.read(requester, grantId).status
    }

    private fun expectDenied(code: ErrorCode, what: String, call: () -> Any?) = expectCode(code, what, call)

    /** A fordert an, B gibt frei, A führt aus: der Klartext erscheint in der Antwort der Ausführung. */
    private fun requestApproveExecute(subject: ReidentificationSubject) = with(Actors(subject)) {
        val grantId = request()
        val requested = subject.port.read(requester, grantId)
        oracle(requested.status == GrantStatus.REQUESTED && requested.requestedBy.principalId == "requester") {
            "die Freigabe nach request ist ${requested.status} von ${requested.requestedBy.principalId}"
        }
        oracle(requested.approvedBy == null && requested.usedAt == null) {
            "die Freigabe trägt vor der Entscheidung approvedBy oder usedAt"
        }
        oracle(requested.expiresAt == requested.requestedAt.plus(subject.fixture.grantTtl)) {
            "expiresAt ist requestedAt plus REIDENTIFICATION_GRANT_TTL nicht"
        }
        decide(approver, grantId)
        val approved = subject.port.read(approver, grantId)
        oracle(approved.status == GrantStatus.APPROVED && approved.approvedBy?.principalId == "approver") {
            "die Freigabe nach decide ist ${approved.status}, approvedBy ${approved.approvedBy?.principalId}"
        }
        val result = subject.port.execute(requester, grantId)
        val expected = plain.mapValues { ClearValue(it.value) }
        oracle(result.values == expected) { "execute liefert nicht den Klartext der Attribute der Freigabe" }
        val used = subject.port.read(requester, grantId)
        oracle(used.status == GrantStatus.USED && used.usedAt != null) {
            "die Freigabe nach execute ist ${used.status}"
        }
    }

    /** Selbstfreigabe durch A: `REIDENTIFICATION_DENIED`, die Freigabe bleibt `REQUESTED`. */
    private fun selfApprovalIsDenied(subject: ReidentificationSubject) = with(Actors(subject)) {
        val both = subject.fixture.principal(A, "requester", setOf(REQUEST, APPROVE))
        val grantId = request()
        expectDenied(ErrorCode.REIDENTIFICATION_DENIED, "decide durch den Anfordernden") { decide(both, grantId) }
        oracle(status(grantId) == GrantStatus.REQUESTED) { "die abgewiesene Selbstfreigabe ändert den Zustand" }
        expectFailure("execute einer nicht freigegebenen Anforderung") { subject.port.execute(requester, grantId) }
    }

    /** Ausführung nach `expiresAt`: `REIDENTIFICATION_GRANT_INVALID`; die Frist läuft ab der Freigabe neu. */
    private fun grantsExpire(subject: ReidentificationSubject) = with(Actors(subject)) {
        val ttl = subject.fixture.grantTtl
        val unapproved = request()
        subject.fixture.advance(ttl.plus(millisecond))
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "decide nach expiresAt") { decide(approver, unapproved) }
        oracle(status(unapproved) == GrantStatus.EXPIRED) {
            "die abgelaufene Anforderung ist ${status(unapproved)}, erwartet EXPIRED"
        }
        val late = request()
        subject.fixture.advance(ttl.minus(millisecond))
        decide(approver, late)
        subject.fixture.advance(ttl.minus(millisecond))
        oracle(subject.port.execute(requester, late).values.isNotEmpty()) {
            "execute vor expiresAt ab der Freigabe liefert nichts"
        }
        val approvedOnly = request()
        decide(approver, approvedOnly)
        subject.fixture.advance(ttl.plus(millisecond))
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute nach expiresAt") {
            subject.port.execute(requester, approvedOnly)
        }
        oracle(status(approvedOnly) == GrantStatus.EXPIRED) {
            "die abgelaufene Freigabe ist ${status(approvedOnly)}, erwartet EXPIRED"
        }
    }

    /** Zweite Ausführung: `REIDENTIFICATION_GRANT_INVALID`; die Freigabe bleibt `USED`. */
    private fun executesOnce(subject: ReidentificationSubject) = with(Actors(subject)) {
        val grantId = request()
        decide(approver, grantId)
        subject.port.execute(requester, grantId)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "zweites execute") {
            subject.port.execute(requester, grantId)
        }
        oracle(status(grantId) == GrantStatus.USED) { "die Freigabe nach dem zweiten execute ist ${status(grantId)}" }
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "decide einer benutzten Freigabe") {
            decide(approver, grantId)
        }
    }

    /** Principal ohne Berechtigung: `ACCESS_DENIED`; die Freigabe bleibt; nur der Anfordernde führt aus. */
    private fun needsThePermission(subject: ReidentificationSubject) = with(Actors(subject)) {
        val outsider = subject.fixture.principal(A, "outsider", emptySet())
        expectDenied(ErrorCode.ACCESS_DENIED, "request ohne Berechtigung") {
            subject.port.request(outsider, objectRef.typeId, objectRef.id, plain.keys.toList(), purpose, "cmd-x")
        }
        val grantId = request()
        expectDenied(ErrorCode.ACCESS_DENIED, "decide ohne Berechtigung") { decide(outsider, grantId) }
        expectDenied(ErrorCode.ACCESS_DENIED, "decide mit der Berechtigung zum Anfordern") {
            decide(requester, grantId)
        }
        oracle(status(grantId) == GrantStatus.REQUESTED) { "eine abgewiesene Entscheidung ändert den Zustand" }
        decide(approver, grantId)
        val otherRequester = subject.fixture.principal(A, "other", setOf(REQUEST))
        expectFailure("execute durch einen anderen Principal als den Anfordernden") {
            subject.port.execute(otherRequester, grantId)
        }
        expectFailure("execute ohne Berechtigung") { subject.port.execute(outsider, grantId) }
        oracle(status(grantId) == GrantStatus.APPROVED) { "ein abgewiesenes execute ändert den Zustand" }
    }

    /** Stabiles Attribut: `REIDENTIFICATION_NOT_POSSIBLE` am ersten Aufruf, der abweist; nie ein Klartext. */
    private fun stableAttributeIsNotPossible(subject: ReidentificationSubject) = with(Actors(subject)) {
        val stable = subject.fixture.stableObject(A, "national-id", "klartext-stabil")
        val outcome = runCatching {
            val attributes = listOf("national-id")
            val grantId = subject.port.request(requester, stable.typeId, stable.id, attributes, purpose, "cmd-s")
            decide(approver, grantId)
            subject.port.execute(requester, grantId)
        }
        val failure = outcome.exceptionOrNull()
        oracle(failure is BlfException && failure.code == ErrorCode.REIDENTIFICATION_NOT_POSSIBLE) {
            "die Rückführung eines stabilen Attributs endet mit ${failure ?: outcome.getOrNull()}"
        }
    }

    /**
     * `REJECT` im Zustand `REQUESTED`: die Freigabe ist `REJECTED`, jede weitere Entscheidung und Ausführung ist
     * ungültig.
     */
    private fun rejectedGrantIsFinal(subject: ReidentificationSubject) = with(Actors(subject)) {
        val grantId = request()
        decide(approver, grantId, GrantDecision.REJECT)
        oracle(status(grantId) == GrantStatus.REJECTED) { "die Freigabe nach REJECT ist ${status(grantId)}" }
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "APPROVE nach REJECT") { decide(approver, grantId) }
        expectFailure("execute nach REJECT") { subject.port.execute(requester, grantId) }
        oracle(status(grantId) == GrantStatus.REJECTED) { "eine abgewiesene Entscheidung ändert den Zustand REJECTED" }
        val approved = request()
        decide(approver, approved)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "REJECT einer freigegebenen Freigabe") {
            decide(approver, approved, GrantDecision.REJECT)
        }
    }

    /**
     * Unbekannte `grantId` und Kennung eines anderen Mandanten: `ACCESS_DENIED`; `read` erlaubt Anfordernden und
     * Freigebende.
     */
    private fun unknownAndForeignGrantsAreDenied(subject: ReidentificationSubject) = with(Actors(subject)) {
        val grantId = request()
        val unknown = UUID(0L, 99L)
        expectDenied(ErrorCode.ACCESS_DENIED, "read einer unbekannten grantId") {
            subject.port.read(requester, unknown)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "decide einer unbekannten grantId") { decide(approver, unknown) }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute einer unbekannten grantId") {
            subject.port.execute(requester, unknown)
        }
        oracle(subject.port.read(approver, grantId).grantId == grantId) {
            "read durch den Freigebenden liefert die Freigabe nicht"
        }
        val outsider = subject.fixture.principal(A, "outsider", emptySet())
        expectDenied(ErrorCode.ACCESS_DENIED, "read ohne Berechtigung") { subject.port.read(outsider, grantId) }
        val inB = subject.fixture.principal(B, "requester", setOf(REQUEST, APPROVE))
        expectDenied(ErrorCode.ACCESS_DENIED, "read der Kennung von A unter B") { subject.port.read(inB, grantId) }
        expectDenied(ErrorCode.ACCESS_DENIED, "decide der Kennung von A unter B") {
            subject.port.decide(inB, grantId, GrantDecision.APPROVE, "cmd-b")
        }
        oracle(status(grantId) == GrantStatus.REQUESTED) { "ein Aufruf unter B ändert die Freigabe von A" }
    }
}
