package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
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

/** Optionale Lesesicht der Rückführungs-Fixture auf SPEC-300 Nr. 3 a) bis d). */
interface ReidentificationIdentityObservations {
    /**
     * Anzahl der Zugriffe auf Principal-Zuordnungen seit Aufbau der Fixture, einschließlich erfolgloser Zugriffe.
     * Das Lesen des Zählers greift auf keine Zuordnung zu.
     */
    fun identityLookupCount(): Long
}

/** Optionale Aufrufzähler der Rückführungs-Fixture zur Prüfreihenfolge nach SPEC-239 Nr. 4 b). */
interface ReidentificationResolutionObservations {
    /** Anzahl aller Versuche am [backend], einschließlich abgewiesener Aufrufe des Backends. */
    fun resolutionCallCount(backend: ResolutionOutage): Long
}

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Objekte mit pseudonymisierten Attributen,
 * Principals mit Berechtigungen und die gesteuerte Uhr (SPEC-242: Port `Clock` ohne reale Wartezeit).
 */
interface ReidentificationFixture : TenantStateFixture {
    /** `REIDENTIFICATION_GRANT_TTL` der Konfiguration (SPEC-247). */
    val grantTtl: Duration

    /** `COMMAND_ID_RETENTION` der Konfiguration (SPEC-444): Dauer der Aufzeichnung einer `commandId`. */
    val commandIdRetention: Duration

    /** Ein Objekt des Mandanten, dessen Attribute `TOKENIZED` sind, mit den Klartexten [plain] je Attribut. */
    fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>): GrantObject

    /** Ein Objekt des Mandanten mit einem `DETERMINISTIC`-Attribut [attributeId]. */
    fun stableObject(tenantId: TenantId, attributeId: String, plain: String): GrantObject

    /** Ein Objekt des Mandanten mit `TOKENIZED`-Attributen [tokenized] und `DETERMINISTIC`-Attributen [stable]. */
    fun mixedObject(tenantId: TenantId, tokenized: Map<String, String>, stable: Map<String, String>): GrantObject

    /**
     * Macht das `TOKENIZED`-Attribut [attributeId] des Objekts [objectRef] nicht rückführbar: Der Tresoreintrag fehlt
     * oder der Schlüssel ist vernichtet (SPEC-239 Nr. 4 a)).
     */
    fun makeNotReidentifiable(objectRef: GrantObject, attributeId: String)

    /**
     * Ein Principal `(issuer, principalId)` des Mandanten mit den Berechtigungen [permissions] (SPEC-239 Nr. 1); mit
     * [canRead] hat er uneingeschränktes Leserecht für die Typen und Attribute der Fixture (SPEC-126, SPEC-484 Nr. 1).
     */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        permissions: Set<String>,
        canRead: Boolean = true,
        issuer: String = "contract-issuer",
    ): SecurityContext

    /**
     * Löscht das Objekt [objectRef]: Ein `request` darauf findet es nicht mehr. Freigaben des Objekts bestehen weiter;
     * was `execute` einer solchen Freigabe liefert, legt die Fixture nicht fest.
     */
    fun deleteObject(objectRef: GrantObject)

    /** Verschiebt die Uhr um [by]. Eine negative Dauer stellt sie zurück. */
    fun advance(by: Duration)

    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch); ein frischer Aufbau ist `READY`. */
    fun setReady(ready: Boolean)

    /**
     * Bindet die Identitätsverwaltung ein (SPEC-348 Nr. 3): Von da an verlangt die Freigabe die Bedingung
     * entscheidender Handlungen. Ein frischer Aufbau hat sie nicht eingebunden, und kein Principal trägt eine
     * Zuordnung.
     */
    fun bindIdentityManagement()

    /**
     * Ordnet dem Principal `(issuer, principalId)` von [principal] im Mandanten die Zuordnung [assignment] mit der
     * Identität [identity] zu; ohne Angabe hat jeder Principal seine eigene Identität und Person. Eine Identität hat
     * eine Person: Wer eine bekannte Kennung mit anderer Person zuordnet, wechselt die Verantwortliche dieser
     * Dienstidentität für alle ihre Principals; eine `PERSON` ist ihre eigene Person, jede andere Angabe weist die
     * Fixture ab. [IdentityAssignment.NONE] löst die Zuordnung und ignoriert [identity].
     */
    fun assign(
        principal: SecurityContext,
        assignment: IdentityAssignment,
        identity: AssignedIdentity = AssignedIdentity.of(principal),
    )

    /**
     * Lässt die Auflösung beim Rückführen am Ausfall [outage] scheitern (SPEC-236 Nr. 5); `null` stellt sie wieder her.
     */
    fun failResolution(outage: ResolutionOutage?)
}

/** Zuordnung eines Principals zu einer Identität nach SPEC-348 Nr. 2 und SPEC-346 Nr. 3. */
enum class IdentityAssignment {
    /** Keine Zuordnung. */
    NONE,

    /** Eine Identität der Art `PERSON`, `ACTIVE`, ohne fälligen Austritt, im Mandanten geführt: erfüllt sie. */
    ACTIVE_PERSON,

    /** Eine Identität der Art `PERSON`, nicht `ACTIVE`. */
    INACTIVE_PERSON,

    /** Eine Identität der Art `PERSON`, `ACTIVE`, mit fälligem Austritt. */
    LEAVING_PERSON,

    /** Eine Identität einer anderen Art als `PERSON`, `ACTIVE`. */
    ACTIVE_SERVICE,

    /** Eine Zuordnung zu einer Identität, die der Mandant nicht führt. */
    ABSENT_IN_TENANT,
}

/** Der Teil, der bei der Auflösung des Klartexts ausfällt: ein Aufruf des Tresors oder des Providers. */
enum class ResolutionOutage { VAULT, KEY_PROVIDER }

/** Aufbau der Szenarien von `ReidentificationPort`: der Driving Port und die Fixture dahinter. */
class ReidentificationSubject(val port: ReidentificationPort, val fixture: ReidentificationFixture)

/**
 * Szenarien des Driving Ports `ReidentificationPort` (SPEC-484 Nr. 1, Nr. 2, Nr. 5) nach `PSEUDO-E2E-006` (SPEC-242),
 * soweit sie am Port sichtbar sind; `portId` [PORT_ID]. Jede Abweichung des Ergebnisses färbt das Szenario rot.
 */
object ReidentificationScenarios {
    const val PORT_ID = "reidentification"
    internal const val REQUEST = "pseudonym.reidentify.request"
    internal const val APPROVE = "pseudonym.reidentify.approve"
    internal val millisecond = Duration.ofMillis(1)
    internal val plain = mapOf("email" to "klartext-1@example.invalid", "phone" to "klartext-2")
    internal val purpose = ReidentificationPurpose.DATA_SUBJECT_REQUEST
    private const val MAX_COMMAND_ID = 128
    private const val SEEN = "ohne Audit, Scanner und Schnittstellentest (am Port nicht sichtbar)"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ReidentificationSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("PSEUDO-E2E-006.1", SEEN, ::requestApproveExecute),
        ContractCase("PSEUDO-E2E-006.2", SEEN, ::distinguishesSelfApprovalAndRejection),
        ContractCase("PSEUDO-E2E-006.3", SEEN, ::grantsExpire),
        ContractCase("PSEUDO-E2E-006.4", SEEN, ::executesOnce),
        ContractCase("PSEUDO-E2E-006.5", SEEN, ::needsThePermission),
        ContractCase("PSEUDO-E2E-006.6", SEEN, ::stableAttributeIsNotPossible),
        ContractCase("PSEUDO-E2E-006.7", SEEN, ::rejectedGrantIsFinal),
        ContractCase("PSEUDO-E2E-006.8", SEEN, ::unknownAndForeignGrantsAreDenied),
        ContractCase("PSEUDO-E2E-006.9", "$SEEN; Leserecht nur als Gesamtrecht", ::needsTheReadRight),
        ContractCase("PSEUDO-E2E-006.10", SEEN, ::comparesIssuerAndPrincipal),
        ContractCase("PSEUDO-E2E-006.11", SEEN, ::repeatsByCommandId),
        ContractCase("PSEUDO-E2E-006.12", SEEN, ::executeChecksInTheSpecifiedOrder),
        ContractCase("PSEUDO-E2E-006.13", SEEN, ::notReidentifiableIsFoundByExecute),
    ) + ReidentificationCodeScenarios.cases(SEEN) + ReidentificationPersonScenarios.cases(SEEN) +
        ReidentificationRepetitionScenarios.cases(SEEN) + listOf(
        ContractCase("PSEUDO-E2E-006.23", SEEN, ::denialDoesNotObserveExpiry),
        ContractCase("PSEUDO-E2E-006.24", SEEN, ::observedExpiryStaysFinal),
    )

    internal class Actors(val subject: ReidentificationSubject, val tenantId: TenantId = A) {
        val requester = subject.fixture.principal(tenantId, "requester", setOf(REQUEST))
        val approver = subject.fixture.principal(tenantId, "approver", setOf(APPROVE))
        val objectRef = subject.fixture.tokenizedObject(tenantId, plain)
        var commands = 0

        fun request(attributes: List<String> = plain.keys.toList()): UUID =
            subject.port.request(requester, objectRef.typeId, objectRef.id, attributes, purpose, "cmd-${commands++}")

        fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision = GrantDecision.APPROVE) =
            subject.port.decide(context, grantId, decision, "cmd-${commands++}")

        fun status(grantId: UUID) = subject.port.read(requester, grantId).status

        fun execute(context: SecurityContext, grantId: UUID) = subject.port.execute(context, grantId)
    }

    private fun expectDenied(code: ErrorCode, what: String, call: () -> Any?) = expectCode(code, what, call)

    /** Anforderung und Freigabe führen die Principal-Paare. Die Ausführung liefert die freigegebenen Werte. */
    private fun requestApproveExecute(subject: ReidentificationSubject) = with(Actors(subject)) {
        val otherIssuer = subject.fixture.principal(tenantId, approver.principalId, setOf(APPROVE), issuer = "review-issuer")
        val attributes = listOf("email")
        val grantId = request(attributes)
        val requested = subject.port.read(requester, grantId)
        checkScope(grantId, objectRef, attributes, purpose, GrantStatus.REQUESTED)
        oracle(requested.status == GrantStatus.REQUESTED && requested.requestedBy.principalId == "requester") {
            "die Freigabe nach request ist ${requested.status} von ${requested.requestedBy.principalId}"
        }
        oracle(requested.requestedBy == ActorRecord(requester.issuer, requester.principalId)) {
            "requestedBy enthält ohne Identitätsverwaltung allein Aussteller und Principal-Kennung"
        }
        oracle(requested.approvedBy == null && requested.usedAt == null) {
            "die Freigabe trägt vor der Entscheidung approvedBy oder usedAt"
        }
        oracle(requested.expiresAt == requested.requestedAt.plus(subject.fixture.grantTtl)) {
            "expiresAt ist requestedAt plus REIDENTIFICATION_GRANT_TTL nicht"
        }
        decide(otherIssuer, grantId)
        val approved = subject.port.read(otherIssuer, grantId)
        checkScope(grantId, objectRef, attributes, purpose, GrantStatus.APPROVED)
        oracle(approved.status == GrantStatus.APPROVED && approved.approvedBy?.principalId == "approver") {
            "die Freigabe nach decide ist ${approved.status}, approvedBy ${approved.approvedBy?.principalId}"
        }
        oracle(
            approved.requestedBy == requested.requestedBy &&
                approved.approvedBy == ActorRecord(otherIssuer.issuer, otherIssuer.principalId),
        ) { "die Freigabe behält requestedBy und führt das Principal-Paar von approvedBy" }
        val second = secondApproval()
        val result = subject.port.execute(requester, grantId)
        val expected = mapOf("email" to ClearValue(plain.getValue("email")))
        oracle(result.values == expected) { "execute liefert nicht den Klartext der Attribute der Freigabe" }
        oracle(status(second) == GrantStatus.APPROVED) { "execute verbraucht eine andere Freigabe" }
        val used = subject.port.read(requester, grantId)
        oracle(used.status == GrantStatus.USED && used.usedAt != null) {
            "die Freigabe nach execute ist ${used.status}"
        }
    }

    private fun Actors.secondApproval(): UUID {
        val other = subject.fixture.tokenizedObject(
            tenantId, mapOf("email" to "klartext-3@example.invalid", "phone" to "klartext-4"),
        )
        oracle(other.typeId == objectRef.typeId && other.id != objectRef.id) { "zweites Objekt desselben Typs fehlt" }
        val attributes = plain.keys.toList()
        val reason = ReidentificationPurpose.LEGAL_OBLIGATION
        val id = subject.port.request(requester, other.typeId, other.id, attributes, reason, "second")
        checkScope(id, other, attributes, reason, GrantStatus.REQUESTED)
        decide(approver, id)
        checkScope(id, other, attributes, reason, GrantStatus.APPROVED)
        return id
    }

    private fun Actors.checkScope(
        id: UUID,
        target: GrantObject,
        attributes: List<String>,
        reason: ReidentificationPurpose,
        state: GrantStatus,
    ) {
        val grant = subject.port.read(requester, id)
        oracle(
            grant.grantId == id && grant.status == state && grant.objectRef == target && grant.purpose == reason &&
                grant.attributeIds.sorted() == attributes.sorted(),
        ) { "read liefert nicht die angeforderte Freigabe mit Objekt, Attributen und Zweck in $state" }
    }

    /** Der Anfordernde kann mit dem Entscheidungsrecht fristgerecht ablehnen. Seine Freigabe wird abgewiesen. */
    private fun distinguishesSelfApprovalAndRejection(subject: ReidentificationSubject) = with(Actors(subject)) {
        val both = subject.fixture.principal(A, "requester", setOf(REQUEST, APPROVE))
        val grantId = request()
        expectDenied(ErrorCode.REIDENTIFICATION_DENIED, "decide durch den Anfordernden") { decide(both, grantId) }
        oracle(status(grantId) == GrantStatus.REQUESTED) { "die abgewiesene Selbstfreigabe ändert den Zustand" }
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute einer nicht freigegebenen Anforderung") {
            subject.port.execute(requester, grantId)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "Selbst-REJECT ohne Entscheidungsrecht") {
            decide(requester, grantId, GrantDecision.REJECT)
        }
        oracle(status(grantId) == GrantStatus.REQUESTED) { "die unberechtigte Ablehnung ändert den Zustand" }
        decide(both, grantId, GrantDecision.REJECT)
        val rejected = subject.port.read(requester, grantId)
        oracle(rejected.status == GrantStatus.REJECTED && rejected.approvedBy == null) {
            "die eigene Anfrage muss abgelehnt sein und darf keinen Freigebenden tragen"
        }
        val expiring = request()
        subject.fixture.advance(subject.fixture.grantTtl)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "Selbst-REJECT bei expiresAt") {
            decide(both, expiring, GrantDecision.REJECT)
        }
    }

    /**
     * Frist (SPEC-239 Nr. 3 a), g)): Ausführung, `APPROVE` und `REJECT` gelingen bis eine Millisekunde vor `expiresAt`;
     * zum Zeitpunkt `expiresAt` selbst und danach ist jede dieser Handlungen `REIDENTIFICATION_GRANT_INVALID`, und die
     * Freigabe ist danach `EXPIRED`. Die Frist läuft ab der Freigabe neu.
     */
    private fun grantsExpire(subject: ReidentificationSubject) = with(Actors(subject)) {
        val ttl = subject.fixture.grantTtl
        val unapproved = request()
        subject.fixture.advance(ttl.plus(millisecond))
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "decide nach expiresAt") { decide(approver, unapproved) }
        expiredAfterRejection(unapproved, "die abgelaufene Anforderung")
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
        expiredAfterRejection(approvedOnly, "die abgelaufene Freigabe")
        val atLimit = request()
        decide(approver, atLimit)
        subject.fixture.advance(ttl)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute bei now gleich expiresAt") {
            subject.port.execute(requester, atLimit)
        }
        expiredAfterRejection(atLimit, "die Freigabe zum Zeitpunkt expiresAt")
        val rejectAtLimit = request()
        subject.fixture.advance(ttl)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "REJECT bei now gleich expiresAt") {
            decide(approver, rejectAtLimit, GrantDecision.REJECT)
        }
        expiredAfterRejection(rejectAtLimit, "die Anforderung zum Zeitpunkt expiresAt nach REJECT")
        val approveAtLimit = request()
        subject.fixture.advance(ttl)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "APPROVE bei now gleich expiresAt") {
            decide(approver, approveAtLimit)
        }
        expiredAfterRejection(approveAtLimit, "die Anforderung zum Zeitpunkt expiresAt nach APPROVE")
        val rejectBefore = request()
        subject.fixture.advance(ttl.minus(millisecond))
        decide(approver, rejectBefore, GrantDecision.REJECT)
        oracle(status(rejectBefore) == GrantStatus.REJECTED) {
            "REJECT eine Millisekunde vor expiresAt ist nicht gelungen, die Freigabe ist ${status(rejectBefore)}"
        }
    }

    /** SPEC-239 Nr. 3 g) und Nr. 4: Eine Abweisung vor der Fristprüfung verändert den Datensatz nicht. */
    private fun denialDoesNotObserveExpiry(subject: ReidentificationSubject) = with(Actors(subject)) {
        val requested = request()
        val approved = request().also { decide(approver, it) }
        val outsider = subject.fixture.principal(tenantId, "outsider", emptySet())
        val otherRequester = subject.fixture.principal(tenantId, "other", setOf(REQUEST))
        val blind = subject.fixture.principal(tenantId, requester.principalId, setOf(REQUEST), canRead = false)
        for (grant in listOf(requested, approved)) {
            denialPreservesGrant(grant, "read ohne Berechtigung") { subject.port.read(outsider, grant) }
            denialPreservesGrant(grant, "read durch anderen Principal") { subject.port.read(otherRequester, grant) }
        }
        for (decision in GrantDecision.entries) {
            denialPreservesGrant(requested, "$decision ohne Berechtigung") { decide(outsider, requested, decision) }
        }
        denialPreservesGrant(approved, "execute ohne Berechtigung") { execute(outsider, approved) }
        denialPreservesGrant(approved, "execute ohne Leserecht") { execute(blind, approved) }
        denialPreservesGrant(approved, "execute durch anderen Principal") { execute(otherRequester, approved) }
    }

    private fun Actors.denialPreservesGrant(grant: UUID, what: String, call: () -> Any?) {
        val before = subject.port.read(requester, grant)
        val ttl = subject.fixture.grantTtl
        subject.fixture.advance(ttl)
        expectDenied(ErrorCode.ACCESS_DENIED, "$what bei expiresAt", call)
        subject.fixture.advance(ttl.negated())
        oracle(subject.port.read(requester, grant) == before) { "$what hat den Ablauf vor der Berechtigung ausgelöst" }
    }

    /** SPEC-239 Nr. 3 g): Der berechtigt festgestellte Ablauf bleibt nach Zurückstellen der Uhr endgültig. */
    private fun observedExpiryStaysFinal(subject: ReidentificationSubject) = with(Actors(subject)) {
        val requested = request()
        val approved = request().also { decide(approver, it) }
        val ttl = subject.fixture.grantTtl
        subject.fixture.advance(ttl)
        val expiredRequest = subject.port.read(approver, requested)
        val expiredApproval = subject.port.read(requester, approved)
        oracle(expiredRequest.status == GrantStatus.EXPIRED && expiredApproval.status == GrantStatus.EXPIRED) {
            "berechtigtes read muss beide Übergänge nach EXPIRED auf der Grenze liefern"
        }
        subject.fixture.advance(ttl.negated())
        oracle(subject.port.read(requester, requested) == expiredRequest &&
            subject.port.read(approver, approved) == expiredApproval) { "EXPIRED bleibt beim Zurückstellen bestehen" }
        for (decision in GrantDecision.entries) {
            expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "$decision nach beobachtetem Ablauf") {
                decide(approver, requested, decision)
            }
        }
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute nach beobachtetem Ablauf") {
            execute(requester, approved)
        }
        verifyCommandExpiry()
    }


    private fun Actors.verifyCommandExpiry() {
        for (decision in GrantDecision.entries) {
            val grant = request()
            commandExpiryStaysFinal(grant, decision.name) { decide(approver, grant, decision) }
        }
        val approved = request().also { decide(approver, it) }
        commandExpiryStaysFinal(approved, "execute") { execute(requester, approved) }
    }

    private fun Actors.commandExpiryStaysFinal(grant: UUID, operation: String, call: () -> Any?) {
        val ttl = subject.fixture.grantTtl
        subject.fixture.advance(ttl)
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "$operation bei expiresAt", call)
        subject.fixture.advance(ttl.negated())
        oracle(status(grant) == GrantStatus.EXPIRED) { "$operation muss EXPIRED vor dem ersten Lesen feststellen" }
    }

    private fun Actors.expiredAfterRejection(grantId: UUID, what: String) {
        oracle(status(grantId) == GrantStatus.EXPIRED) { "$what ist ${status(grantId)}, erwartet EXPIRED" }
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
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch einen anderen Principal als den Anfordernden") {
            subject.port.execute(otherRequester, grantId)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute ohne Berechtigung") { subject.port.execute(outsider, grantId) }
        oracle(status(grantId) == GrantStatus.APPROVED) { "ein abgewiesenes execute ändert den Zustand" }
    }

    /**
     * Stabiles Attribut: `request` weist es mit `REIDENTIFICATION_NOT_POSSIBLE` ab (SPEC-239 Nr. 4 a)), auch neben
     * einem rückführbaren; ein Objekt mit stabilem Attribut bleibt für die übrigen Attribute anforderbar.
     */
    private fun stableAttributeIsNotPossible(subject: ReidentificationSubject) = with(Actors(subject)) {
        val stable = subject.fixture.stableObject(A, "nationalId", "klartext-stabil")
        expectDenied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, "request für ein stabiles Attribut") {
            subject.port.request(requester, stable.typeId, stable.id, listOf("nationalId"), purpose, "cmd-s1")
        }
        val mixed = subject.fixture.mixedObject(A, plain, mapOf("nationalId" to "klartext-stabil"))
        expectDenied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, "request mit rückführbarem und stabilem Attribut") {
            subject.port.request(requester, mixed.typeId, mixed.id, listOf("email", "nationalId"), purpose, "cmd-s2")
        }
        val grantId = subject.port.request(requester, mixed.typeId, mixed.id, listOf("email"), purpose, "cmd-s3")
        decide(approver, grantId)
        oracle(execute(requester, grantId).values == mapOf("email" to ClearValue(plain.getValue("email")))) {
            "execute für das rückführbare Attribut eines Objekts mit stabilem Attribut liefert nicht dessen Klartext"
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
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute nach REJECT") {
            subject.port.execute(requester, grantId)
        }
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

    /** Ohne Leserecht `ACCESS_DENIED`; mit Typ-Leserecht sind unbekannte und fremde Objekte `OBJECT_NOT_FOUND`. */
    private fun needsTheReadRight(subject: ReidentificationSubject) = with(Actors(subject)) {
        val blind = subject.fixture.principal(A, "requester", setOf(REQUEST), canRead = false)
        expectDenied(ErrorCode.ACCESS_DENIED, "request ohne Leserecht") {
            subject.port.request(blind, objectRef.typeId, objectRef.id, plain.keys.toList(), purpose, "cmd-b1")
        }
        val grantId = request()
        decide(approver, grantId)
        expectDenied(ErrorCode.ACCESS_DENIED, "execute ohne Leserecht") { subject.port.execute(blind, grantId) }
        oracle(status(grantId) == GrantStatus.APPROVED) { "ein abgewiesenes execute ändert den Zustand" }
        val unknown = UUID(9L, 9L)
        expectDenied(ErrorCode.ACCESS_DENIED, "request für ein unbekanntes Objekt ohne Leserecht") {
            subject.port.request(blind, objectRef.typeId, unknown, plain.keys.toList(), purpose, "cmd-b2")
        }
        expectDenied(ErrorCode.OBJECT_NOT_FOUND, "request für ein unbekanntes Objekt mit Leserecht auf Typebene") {
            subject.port.request(requester, objectRef.typeId, unknown, plain.keys.toList(), purpose, "cmd-b4")
        }
        val foreign = subject.fixture.tokenizedObject(B, plain)
        expectDenied(ErrorCode.OBJECT_NOT_FOUND, "request für ein Objekt eines anderen Mandanten") {
            subject.port.request(requester, foreign.typeId, foreign.id, plain.keys.toList(), purpose, "cmd-b3")
        }
    }

    /** Gleiche `principalId` bei anderem Aussteller ist ein anderer Principal (SPEC-239 Nr. 3 c), d)). */
    private fun comparesIssuerAndPrincipal(subject: ReidentificationSubject) = with(Actors(subject)) {
        val grantId = request()
        val sameIdElsewhere = subject.fixture.principal(A, "requester", setOf(APPROVE), issuer = "other-issuer")
        decide(sameIdElsewhere, grantId)
        oracle(status(grantId) == GrantStatus.APPROVED) { "die Freigabe durch anderen Aussteller ist nicht APPROVED" }
        val executorElsewhere = subject.fixture.principal(A, "requester", setOf(REQUEST), issuer = "other-issuer")
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch gleiche principalId bei anderem Aussteller") {
            subject.port.execute(executorElsewhere, grantId)
        }
        oracle(status(grantId) == GrantStatus.APPROVED) { "ein abgewiesenes execute ändert den Zustand" }
        oracle(subject.port.execute(requester, grantId).values.isNotEmpty()) {
            "execute durch den Anfordernden liefert nichts"
        }
    }

    /** Dieselbe `commandId` mit gleichem Inhalt liefert das Ergebnis, mit anderem `COMMAND_ID_CONFLICT` (SPEC-443). */
    private fun repeatsByCommandId(subject: ReidentificationSubject) = with(Actors(subject)) {
        val attributes = listOf("email")
        val first = subject.port.request(requester, objectRef.typeId, objectRef.id, attributes, purpose, "same.id")
        val again = subject.port.request(requester, objectRef.typeId, objectRef.id, attributes, purpose, "same.id")
        oracle(first == again) { "die Wiederholung von request legt eine zweite Freigabe an" }
        expectDenied(ErrorCode.COMMAND_ID_CONFLICT, "request mit derselben commandId und anderem Inhalt") {
            subject.port.request(requester, objectRef.typeId, objectRef.id, listOf("phone"), purpose, "same.id")
        }
        val other = subject.fixture.principal(A, "other", setOf(REQUEST))
        val independent = subject.port.request(other, objectRef.typeId, objectRef.id, attributes, purpose, "same.id")
        oracle(independent != first) { "dieselbe commandId eines anderen Principals ist nicht unabhängig" }
        subject.port.decide(approver, first, GrantDecision.APPROVE, "decide-1")
        subject.port.decide(approver, first, GrantDecision.APPROVE, "decide-1")
        oracle(status(first) == GrantStatus.APPROVED) { "die Wiederholung von decide ändert den Zustand" }
        expectDenied(ErrorCode.COMMAND_ID_CONFLICT, "decide mit derselben commandId und anderer Entscheidung") {
            subject.port.decide(approver, first, GrantDecision.REJECT, "decide-1")
        }
        val valid = "a".repeat(MAX_COMMAND_ID)
        subject.port.request(requester, objectRef.typeId, objectRef.id, listOf("phone"), purpose, valid)
        for (invalid in listOf("", "a".repeat(MAX_COMMAND_ID + 1), "mit Leerzeichen")) {
            expectDenied(ErrorCode.SCHEMA_VALIDATION_FAILED, "request mit commandId '${invalid.take(8)}'") {
                subject.port.request(requester, objectRef.typeId, objectRef.id, attributes, purpose, invalid)
            }
        }
    }

    /**
     * Prüfreihenfolge von `execute` (SPEC-239 Nr. 4 b)): Berechtigung und Leserecht, der Anfordernde, dann der Zustand;
     * je Zustand der Freigabe weisen mit `ACCESS_DENIED` ab: ein anderer Principal, die gleiche `principalId` bei
     * anderem Aussteller, die gleiche `principalId` und der gleiche Aussteller in einem anderen Mandanten, ein
     * Principal ohne Berechtigung und einer ohne Leserecht. Der Anfordernde endet in jedem Zustand außer `APPROVED` mit
     * `REIDENTIFICATION_GRANT_INVALID`, und die Abweisung lässt den Zustand.
     */
    private fun executeChecksInTheSpecifiedOrder(subject: ReidentificationSubject) = with(Actors(subject)) {
        val requested = request()
        val rejected = request().also { decide(approver, it, GrantDecision.REJECT) }
        val used = request().also {
            decide(approver, it)
            execute(requester, it)
        }
        val approved = request().also { decide(approver, it) }
        rejectCallers(requested, GrantStatus.REQUESTED, ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        rejectCallers(rejected, GrantStatus.REJECTED, ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        rejectCallers(used, GrantStatus.USED, ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        rejectCallers(approved, GrantStatus.APPROVED, null)
        oracle(execute(requester, approved).values.isNotEmpty()) { "execute durch den Anfordernden liefert nichts" }
        val lapsed = request()
        subject.fixture.advance(subject.fixture.grantTtl.plus(millisecond))
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "decide nach expiresAt") { decide(approver, lapsed) }
        rejectCallers(lapsed, GrantStatus.EXPIRED, ErrorCode.REIDENTIFICATION_GRANT_INVALID)
    }

    /** Jeder Aufrufer außer dem Anfordernden im Mandanten der Freigabe endet mit `ACCESS_DENIED`. */
    private fun Actors.rejectCallers(grantId: UUID, expected: GrantStatus, requesterCode: ErrorCode?) {
        val other = subject.fixture.principal(tenantId, "other", setOf(REQUEST))
        val outsider = subject.fixture.principal(tenantId, "outsider", emptySet())
        val blind = subject.fixture.principal(tenantId, "requester", setOf(REQUEST), canRead = false)
        val otherIssuer = subject.fixture.principal(tenantId, "requester", setOf(REQUEST), issuer = "other-issuer")
        val otherTenant = subject.fixture.principal(B, "requester", setOf(REQUEST, APPROVE))
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch einen anderen Principal bei $expected") {
            execute(other, grantId)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch anderen Aussteller bei $expected") {
            execute(otherIssuer, grantId)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch gleichen Principal in anderem Mandanten bei $expected") {
            execute(otherTenant, grantId)
        }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute ohne Berechtigung bei $expected") { execute(outsider, grantId) }
        expectDenied(ErrorCode.ACCESS_DENIED, "execute ohne Leserecht bei $expected") { execute(blind, grantId) }
        if (requesterCode != null) {
            expectDenied(requesterCode, "execute durch den Anfordernden bei $expected") { execute(requester, grantId) }
        }
        oracle(status(grantId) == expected) { "eine abgewiesene Ausführung ändert den Zustand $expected" }
    }

    /**
     * Ein nicht rückführbares Attribut (Tresoreintrag fehlt oder Schlüssel vernichtet) erkennt erst `execute`
     * (SPEC-239 Nr. 4 a)): `request` und `decide` gelingen, `execute` weist mit `REIDENTIFICATION_NOT_POSSIBLE` ab,
     * liefert auch die übrigen Attribute nicht und lässt die Freigabe `APPROVED`; die Rückführbarkeit wird zuletzt
     * geprüft, nach dem Anfordernden und dem Zustand.
     */
    private fun notReidentifiableIsFoundByExecute(subject: ReidentificationSubject) = with(Actors(subject)) {
        val both = request()
        val phoneOnly = request(listOf("phone"))
        decide(approver, both)
        decide(approver, phoneOnly)
        subject.fixture.makeNotReidentifiable(objectRef, "email")
        val afterLoss = request(listOf("email"))
        decide(approver, afterLoss)
        oracle(status(afterLoss) == GrantStatus.APPROVED) { "decide für ein nicht rückführbares Attribut weist ab" }
        for (grantId in listOf(both, afterLoss, both)) {
            expectDenied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, "execute mit nicht rückführbarem Attribut") {
                execute(requester, grantId)
            }
            oracle(status(grantId) == GrantStatus.APPROVED) { "die Abweisung von execute ändert den Zustand" }
        }
        oracle(execute(requester, phoneOnly).values == mapOf("phone" to ClearValue(plain.getValue("phone")))) {
            "execute ohne das nicht rückführbare Attribut liefert nicht dessen Klartext"
        }
        val other = subject.fixture.principal(tenantId, "other", setOf(REQUEST))
        expectDenied(ErrorCode.ACCESS_DENIED, "execute durch anderen Principal bei nicht rückführbarem Attribut") {
            execute(other, afterLoss)
        }
        val unapproved = request(listOf("email"))
        expectDenied(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "execute in REQUESTED, Attribut nicht rückführbar") {
            execute(requester, unapproved)
        }
    }
}
