package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.APPROVE
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.Actors
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.REQUEST
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.millisecond
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.plain
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.purpose
import java.util.UUID

/**
 * Die Szenarien von `ReidentificationPort` zu `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING`,
 * `PSEUDONYMIZATION_UNAVAILABLE` und zur `commandId` (SPEC-428 Nr. 2, SPEC-348 Nr. 2, SPEC-236 Nr. 5, SPEC-443).
 */
internal object ReidentificationCodeScenarios {
    private val attributes = listOf("email")
    private val unknownGrant = UUID(0L, 99L)

    internal const val NO_RESOLUTION_OBSERVATION = "Aufrufe von Provider und Tresor vor der Zustandsprüfung"

    fun cases(seen: String) = listOf(
        ContractCase("PSEUDO-E2E-006.14", seen, ::refusesBeforeReady),
        ContractCase("PSEUDO-E2E-006.15", seen, ::approvalNeedsAnIdentity),
        ContractCase(
            "PSEUDO-E2E-006.16",
            partialWhen = { subject ->
                val remark = "$seen; PSEUDONYMIZATION_UNAVAILABLE ohne Rückführung (kein aktiver Schlüssel, " +
                    "Siegelungsgrenze, fehlender Schlüssel im Bestand) an diesem Port nicht herstellbar"
                if (subject.fixture is ReidentificationResolutionObservations) remark
                else "$remark; $NO_RESOLUTION_OBSERVATION"
            },
            body = ::reportsAnUnavailableResolution,
        ),
        ContractCase("PSEUDO-E2E-006.17", seen, ::checksTheFormOfTheCommandId),
        ContractCase("PSEUDO-E2E-006.18", seen, ::repeatsWithTheStateOfTheRepetition),
    )

    private fun Actors.requestAs(context: SecurityContext, commandId: String, attributeIds: List<String> = attributes) =
        subject.port.request(context, objectRef.typeId, objectRef.id, attributeIds, purpose, commandId)

    private fun Actors.decideAs(
        context: SecurityContext,
        grantId: UUID,
        commandId: String,
        decision: GrantDecision = GrantDecision.APPROVE,
    ) = subject.port.decide(context, grantId, decision, commandId)

    private fun Actors.principal(id: String, permissions: Set<String>, issuer: String = "contract-issuer") =
        subject.fixture.principal(tenantId, id, permissions, issuer = issuer)

    /**
     * Vor `READY` ist jede Operation `NOT_INITIALIZED`, als erste Prüfung: für jeden Aufrufer (berechtigt, ohne
     * Berechtigung, ohne Mandanten, aus einem anderen Mandanten), für eine unbekannte und eine fremde `grantId` und mit
     * leerer `commandId` (SPEC-428 Nr. 2 a)); die Aufrufe ändern nichts, nach `READY` wirkt die Freigabe.
     */
    private fun refusesBeforeReady(subject: ReidentificationSubject) = with(Actors(subject)) {
        val requested = request()
        val approved = request().also { decide(approver, it) }
        val callers = mapOf(
            "berechtigt" to requester,
            "Freigebender" to approver,
            "ohne Berechtigung" to principal("outsider", emptySet()),
            "ohne Mandanten" to requester.copy(tenantId = null),
            "aus Mandant B" to subject.fixture.principal(B, "requester", setOf(REQUEST, APPROVE)),
        )
        subject.fixture.setReady(false)
        for ((who, context) in callers) {
            val port = subject.port
            expectCode(ErrorCode.NOT_INITIALIZED, "request, $who") { requestAs(context, "ni-1") }
            expectCode(ErrorCode.NOT_INITIALIZED, "request mit leerer commandId, $who") { requestAs(context, "") }
            expectCode(ErrorCode.NOT_INITIALIZED, "read, $who") { port.read(context, requested) }
            expectCode(ErrorCode.NOT_INITIALIZED, "read einer unbekannten grantId, $who") {
                port.read(context, unknownGrant)
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "decide, $who") { decideAs(context, requested, "ni-2") }
            expectCode(ErrorCode.NOT_INITIALIZED, "decide einer unbekannten grantId, $who") {
                decideAs(context, unknownGrant, "ni-3")
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "decide mit leerer commandId, $who") {
                decideAs(context, requested, "")
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "execute, $who") { port.execute(context, approved) }
            expectCode(ErrorCode.NOT_INITIALIZED, "execute einer unbekannten grantId, $who") {
                port.execute(context, unknownGrant)
            }
        }
        subject.fixture.setReady(true)
        oracle(status(requested) == GrantStatus.REQUESTED && status(approved) == GrantStatus.APPROVED) {
            "ein Aufruf vor READY ändert eine Freigabe"
        }
        decide(approver, requested)
        oracle(execute(requester, approved).values.isNotEmpty()) { "execute nach READY liefert nichts" }
    }

    /** Die Zuordnungen, die die Bedingung nach SPEC-348 Nr. 2 nicht erfüllen, obwohl eine Zuordnung besteht. */
    private val unqualified = listOf(
        IdentityAssignment.INACTIVE_PERSON, IdentityAssignment.LEAVING_PERSON,
        IdentityAssignment.ACTIVE_SERVICE, IdentityAssignment.ABSENT_IN_TENANT,
    )

    /**
     * Die Freigabe (`APPROVE`) verlangt bei eingebundener Identitätsverwaltung eine zugeordnete Identität (SPEC-348
     * Nr. 2, SPEC-239 Nr. 3 c)): ohne Zuordnung `IDENTITY_CONTEXT_MISSING`, mit einer, die die Bedingung nicht erfüllt,
     * `ACCESS_DENIED`; ohne Einbindung gilt sie nicht; `REJECT`, `request` und `execute` tragen sie nicht. Nach
     * Berechtigung und Zustand, vor der Vier-Augen-Regel; die Abweisung lässt die Freigabe `REQUESTED`.
     */
    private fun approvalNeedsAnIdentity(subject: ReidentificationSubject) = with(Actors(subject)) {
        val fixture = subject.fixture
        val unbound = request().also { decide(approver, it) }
        oracle(status(unbound) == GrantStatus.APPROVED) { "APPROVE ohne eingebundene Identitätsverwaltung weist ab" }
        fixture.bindIdentityManagement()
        val first = request()
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "APPROVE ohne Zuordnung") { decide(approver, first) }
        oracle(status(first) == GrantStatus.REQUESTED) { "die Abweisung ohne Zuordnung ändert die Freigabe" }
        val toReject = request()
        decide(approver, toReject, GrantDecision.REJECT)
        oracle(status(toReject) == GrantStatus.REJECTED) { "REJECT ohne Zuordnung weist ab" }
        for (assignment in unqualified) {
            fixture.assign(approver, assignment)
            expectCode(ErrorCode.ACCESS_DENIED, "APPROVE mit der Zuordnung $assignment") { decide(approver, first) }
            oracle(status(first) == GrantStatus.REQUESTED) { "die Abweisung mit $assignment ändert die Freigabe" }
        }
        fixture.assign(approver, IdentityAssignment.ACTIVE_PERSON)
        decide(approver, first)
        oracle(status(first) == GrantStatus.APPROVED) { "APPROVE mit zugeordneter Identität gelingt nicht" }
        oracle(execute(requester, first).values.isNotEmpty()) { "execute ohne Zuordnung weist ab" }
        fixture.assign(approver, IdentityAssignment.NONE)
        val outsider = principal("outsider", emptySet())
        val pending = request()
        expectCode(ErrorCode.ACCESS_DENIED, "APPROVE ohne Berechtigung und ohne Zuordnung") {
            decide(outsider, pending)
        }
        expectCode(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "APPROVE im Zustand REJECTED ohne Zuordnung") {
            decide(approver, toReject)
        }
        val both = principal("requester", setOf(REQUEST, APPROVE))
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "Selbstfreigabe ohne Zuordnung") { decide(both, pending) }
        fixture.assign(both, IdentityAssignment.ACTIVE_PERSON)
        expectCode(ErrorCode.REIDENTIFICATION_DENIED, "Selbstfreigabe mit Zuordnung") { decide(both, pending) }
        oracle(status(pending) == GrantStatus.REQUESTED) { "eine abgewiesene Freigabe ändert den Zustand" }
        fixture.advance(fixture.grantTtl.plus(millisecond))
        expectCode(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "APPROVE nach expiresAt ohne Zuordnung") {
            decide(approver, pending)
        }
    }

    /**
     * Ist der Tresor oder der Provider nicht verfügbar, endet `execute` des Anfordernden bei `APPROVED` mit
     * `PSEUDONYMIZATION_UNAVAILABLE` (SPEC-236 Nr. 5), ohne Klartext und ohne Wirkung: die Freigabe bleibt `APPROVED`,
     * nach der Wiederherstellung führt dieselbe Freigabe aus. Ein anderer Principal bleibt `ACCESS_DENIED`.
     * `USED` und `REQUESTED` scheitern mit `REIDENTIFICATION_GRANT_INVALID` (SPEC-239 Nr. 4 b)). Die
     * optionale Beobachtung belegt, dass bei diesen Abweisungen weder Provider noch Tresor aufgerufen werden.
     */
    private fun reportsAnUnavailableResolution(subject: ReidentificationSubject) = with(Actors(subject)) {
        val expected = plain.mapValues { ClearValue(it.value) }
        val observations = subject.fixture as? ReidentificationResolutionObservations
        for (outage in ResolutionOutage.entries) {
            val grantId = request().also { decide(approver, it) }
            val used = request().also {
                decide(approver, it)
                execute(requester, it)
            }
            val unapproved = request()
            subject.fixture.failResolution(outage)
            val before = observations?.callCounts()
            expectCode(ErrorCode.ACCESS_DENIED, "execute durch anderen Principal bei Ausfall $outage") {
                execute(principal("other", setOf(REQUEST)), grantId)
            }
            for ((what, grant) in listOf("zweites execute" to used, "execute in REQUESTED" to unapproved)) {
                expectCode(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "$what bei Ausfall $outage") {
                    execute(requester, grant)
                }
            }
            oracle(observations?.callCounts() == before) {
                "abgewiesene Ausführungen rufen Provider oder Tresor bei Ausfall $outage auf"
            }
            oracle(status(used) == GrantStatus.USED && status(unapproved) == GrantStatus.REQUESTED) {
                "ein abgewiesenes execute bei Ausfall $outage ändert den Zustand"
            }
            val callsBeforeExecute = observations?.resolutionCallCount(outage)
            expectCode(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, "execute bei Ausfall $outage") {
                execute(requester, grantId)
            }
            if (observations != null && callsBeforeExecute != null) {
                oracle(observations.resolutionCallCount(outage) > callsBeforeExecute) {
                    "die gültige Freigabe erreicht die ausfallende Auflösung $outage nicht"
                }
            }
            oracle(status(grantId) == GrantStatus.APPROVED) { "der Ausfall $outage ändert die Freigabe" }
            subject.fixture.failResolution(null)
            oracle(execute(requester, grantId).values == expected) { "execute nach dem Ausfall $outage ohne Klartext" }
            oracle(status(grantId) == GrantStatus.USED) { "execute nach dem Ausfall $outage setzt nicht USED" }
        }
    }

    private fun ReidentificationResolutionObservations.callCounts() =
        ResolutionOutage.entries.associateWith(::resolutionCallCount)

    /**
     * `commandId` hat 1 bis 128 Zeichen aus `[A-Za-z0-9_.:-]`, sonst `SCHEMA_VALIDATION_FAILED` ohne Wirkung (SPEC-443
     * Nr. 1): an `request` und `decide` gelingt jede Kennung auf den Rändern der Länge und jeder Zeichenart, jede
     * Kennung daneben wird abgewiesen. Der Doppelverstoß zeigt die Formprüfung vor der Erlaubnis (SPEC-484 Nr. 8).
     */
    private fun checksTheFormOfTheCommandId(subject: ReidentificationSubject) = with(Actors(subject)) {
        CommandIdForm.check(
            "request",
            accept = { requestAs(requester, it) },
            refuse = { requestAs(requester, it) },
        )
        val pending = CommandIdForm.valid.map { request() }
        val untouched = request()
        val outsider = principal("outsider", emptySet())
        CommandIdForm.checkBeforePermission("request", { requestAs(requester, it) }, { requestAs(outsider, it) })
        CommandIdForm.checkBeforePermission(
            "decide",
            { decideAs(approver, untouched, it) },
            { decideAs(outsider, untouched, it) },
        )
        var next = 0
        CommandIdForm.check(
            "decide",
            accept = { decideAs(approver, pending[next++], it) },
            refuse = { decideAs(approver, untouched, it) },
        )
        oracle(status(untouched) == GrantStatus.REQUESTED) { "decide mit falscher commandId ändert die Freigabe" }
        oracle(pending.all { status(it) == GrantStatus.APPROVED }) { "decide mit gültiger commandId gelingt nicht" }
    }

    /**
     * Die Wiederholung einer `commandId` (SPEC-443 Nr. 2, 4, 5): Ergebnis der Aufzeichnung für denselben Principal; die
     * Berechtigung der Wiederholung (Aktion und Leserecht) gilt mit ihrem Stand, nach dem Vergleich des Inhalts; der
     * Zustand wird nicht erneut geprüft; ein anderer Principal, Aussteller oder Mandant ist unabhängig; ein Fehler
     * zeichnet nichts auf.
     */
    private fun repeatsWithTheStateOfTheRepetition(subject: ReidentificationSubject) = with(Actors(subject)) {
        repeatsRequest()
        repeatsDecide()
        repeatsAcrossOperations()
        repeatsWithinTheRetention()
        repeatsAfterErrors()
        repeatsWithTheIdentityOfTheRepetition()
    }

    private fun Actors.repeatsRequest() {
        val first = requestAs(requester, "rep.id")
        oracle(requestAs(requester, "rep.id") == first) { "die Wiederholung von request legt eine zweite Freigabe an" }
        val noPermission = principal("requester", emptySet())
        val noReadRight = subject.fixture.principal(tenantId, "requester", setOf(REQUEST), canRead = false)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von request ohne Berechtigung") {
            requestAs(noPermission, "rep.id")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von request ohne Leserecht") {
            requestAs(noReadRight, "rep.id")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "Wiederholung von request mit anderem Inhalt ohne Berechtigung") {
            requestAs(noPermission, "rep.id", listOf("phone"))
        }
        oracle(requestAs(requester, "rep.id") == first) { "eine abgewiesene Wiederholung ändert die Aufzeichnung" }
        val foreign = subject.fixture.tokenizedObject(B, plain)
        val results = listOf(
            first,
            requestAs(principal("other", setOf(REQUEST)), "rep.id"),
            requestAs(principal("requester", setOf(REQUEST), "other-issuer"), "rep.id"),
            subject.port.request(
                subject.fixture.principal(B, "requester", setOf(REQUEST)), foreign.typeId, foreign.id, attributes,
                purpose, "rep.id",
            ),
        )
        oracle(results.toSet().size == results.size) {
            "dieselbe commandId eines anderen Principals, Ausstellers oder Mandanten liefert das Ergebnis des ersten"
        }
        oracle(requestAs(requester, "rep.id") == first) { "ein anderer Principal ändert die Aufzeichnung des ersten" }
    }

    private fun Actors.repeatsDecide() {
        val granted = request()
        decideAs(approver, granted, "rep.d")
        decideAs(approver, granted, "rep.d")
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von decide ohne Berechtigung") {
            decideAs(principal("approver", emptySet()), granted, "rep.d")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "Wiederholung von decide mit anderem Inhalt ohne Berechtigung") {
            decideAs(principal("approver", emptySet()), granted, "rep.d", GrantDecision.REJECT)
        }
        execute(requester, granted)
        decideAs(approver, granted, "rep.d")
        oracle(status(granted) == GrantStatus.USED) { "die Wiederholung von decide ändert den Zustand USED" }
        val others = listOf(
            principal("approver-2", setOf(APPROVE)),
            principal("approver", setOf(APPROVE), "other-issuer"),
        )
        for (other in others) {
            val grantId = request()
            decideAs(other, grantId, "rep.d")
            oracle(status(grantId) == GrantStatus.APPROVED) {
                "dieselbe commandId eines anderen Principals oder Ausstellers ist für decide nicht unabhängig"
            }
        }
        val foreign = subject.fixture.tokenizedObject(B, plain)
        val inB = subject.fixture.principal(B, "requester", setOf(REQUEST))
        val grantInB = subject.port.request(inB, foreign.typeId, foreign.id, attributes, purpose, "rep.b")
        decideAs(subject.fixture.principal(B, "approver", setOf(APPROVE)), grantInB, "rep.d")
        oracle(subject.port.read(inB, grantInB).status == GrantStatus.APPROVED) {
            "dieselbe commandId in einem anderen Mandanten ist für decide nicht unabhängig"
        }
    }

    /** Dieselbe `commandId` desselben Principals an `request` und `decide` ist unabhängig (SPEC-443 Nr. 2). */
    private fun Actors.repeatsAcrossOperations() {
        val dual = principal("dual", setOf(REQUEST, APPROVE))
        val own = requestAs(dual, "op.id")
        val foreign = request()
        decideAs(dual, foreign, "op.id")
        oracle(status(foreign) == GrantStatus.APPROVED && requestAs(dual, "op.id") == own) {
            "dieselbe commandId an request und decide ist nicht unabhängig"
        }
    }

    /** Die Aufzeichnung gilt bis einschließlich `createdAt + COMMAND_ID_RETENTION` (SPEC-443 Nr. 7). */
    private fun Actors.repeatsWithinTheRetention() {
        val first = requestAs(requester, "ret.id")
        val rejected = request()
        decideAs(approver, rejected, "ret.d", GrantDecision.REJECT)
        subject.fixture.advance(subject.fixture.commandIdRetention.minus(millisecond))
        oracle(requestAs(requester, "ret.id") == first) { "die Aufzeichnung gilt vor COMMAND_ID_RETENTION nicht mehr" }
        decideAs(approver, rejected, "ret.d", GrantDecision.REJECT)
        subject.fixture.advance(millisecond)
        checkRetentionBoundary(first, rejected)
        subject.fixture.advance(millisecond)
        expectCode(ErrorCode.REIDENTIFICATION_GRANT_INVALID, "decide nach dem Ablauf der Aufzeichnung") {
            decideAs(approver, rejected, "ret.d", GrantDecision.REJECT)
        }
        val later = requestAs(requester, "ret.id", listOf("phone"))
        oracle(later != first) { "die Kennung nach COMMAND_ID_RETENTION gilt nicht als neu" }
        decideAs(approver, later, "ret.d", GrantDecision.REJECT)
        oracle(status(later) == GrantStatus.REJECTED) { "decide wirkt nach dem Ablauf mit derselben Kennung nicht" }
    }

    private fun Actors.checkRetentionBoundary(first: UUID, rejected: UUID) {
        oracle(requestAs(requester, "ret.id") == first) { "request verliert die Aufzeichnung genau am Rand" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "request mit geändertem Inhalt genau am Aufbewahrungsrand") {
            requestAs(requester, "ret.id", listOf("phone"))
        }
        val previous = subject.port.read(requester, rejected)
        oracle(previous.status == GrantStatus.REJECTED) { "der Grant ist vor der Wiederholung nicht abgelehnt" }
        decideAs(approver, rejected, "ret.d", GrantDecision.REJECT)
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "decide mit geändertem Inhalt genau am Aufbewahrungsrand") {
            decideAs(approver, rejected, "ret.d")
        }
        oracle(subject.port.read(requester, rejected) == previous) { "decide ändert den abgelehnten Grant am Rand" }
    }

    private fun Actors.repeatsAfterErrors() {
        expectCode(ErrorCode.ACCESS_DENIED, "request ohne Berechtigung") {
            requestAs(principal("late", emptySet()), "late.id")
        }
        val late = principal("late", setOf(REQUEST))
        requestAs(late, "late.id", listOf("phone"))
        val pending = request()
        expectCode(ErrorCode.ACCESS_DENIED, "decide ohne Berechtigung") {
            decideAs(principal("late-approver", emptySet()), pending, "late.d")
        }
        val other = request()
        decideAs(principal("late-approver", setOf(APPROVE)), other, "late.d")
        oracle(status(other) == GrantStatus.APPROVED && status(pending) == GrantStatus.REQUESTED) {
            "die commandId eines abgewiesenen decide ist für den Principal mit Berechtigung nicht verwendbar"
        }
    }

    /** Bei eingebundener Identitätsverwaltung gilt die Bedingung nach SPEC-348 Nr. 2 auch für die Wiederholung. */
    private fun Actors.repeatsWithTheIdentityOfTheRepetition() {
        subject.fixture.bindIdentityManagement()
        subject.fixture.assign(approver, IdentityAssignment.ACTIVE_PERSON)
        val approved = request()
        decideAs(approver, approved, "rep.i")
        val rejected = request()
        decideAs(approver, rejected, "rep.j", GrantDecision.REJECT)
        subject.fixture.assign(approver, IdentityAssignment.NONE)
        decideAs(approver, rejected, "rep.j", GrantDecision.REJECT)
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "Wiederholung von APPROVE ohne Zuordnung") {
            decideAs(approver, approved, "rep.i")
        }
        oracle(status(approved) == GrantStatus.APPROVED && status(rejected) == GrantStatus.REJECTED) {
            "die Wiederholung ändert den Zustand"
        }
    }
}
