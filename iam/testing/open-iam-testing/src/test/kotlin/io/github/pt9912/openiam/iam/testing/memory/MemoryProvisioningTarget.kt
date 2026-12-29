package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.WriteDecision
import io.github.pt9912.openiam.iam.testing.TargetAction
import io.github.pt9912.openiam.iam.testing.TargetFixture
import io.github.pt9912.openiam.iam.testing.TargetObjectSeed
import io.github.pt9912.openiam.iam.testing.TargetWrite
import java.text.Normalizer
import java.util.Locale

/** Eingespielte Verletzung des Vertrags von `ProvisioningTarget`; ohne sie erfüllt das Double ihn. */
enum class TargetDefect {
    /** `readState` sucht nicht über das Abgleichsmerkmal. */
    READ_IGNORES_MATCH_VALUE,

    /** `readState` ohne Treffer meldet einen Fehler des Ziels. */
    READ_EMPTY_IS_FAILURE,

    /** `readState` liefert bei mehreren Treffern den ersten. */
    READ_FIRST_HIT_ONLY,

    /** `readState` meldet bei mehr als einem Treffer zusätzlich `failure` der Klasse `AMBIGUOUS`. */
    READ_AMBIGUOUS_WITH_FAILURE,

    /** `readState` nennt bei einem Fehler zugleich Treffer. */
    READ_ERROR_WITH_MATCHES,

    /** `readState` meldet einen Seitenfehler als leeren Treffer ohne `failure`. */
    READ_ERROR_SWALLOWED,

    /** `readState` schreibt. */
    READ_WRITES,

    /** `foundBy` ist immer `EXTERNAL_ID`. */
    FOUND_BY_ALWAYS_EXTERNAL_ID,

    /** `differences` bleibt leer. */
    NO_DIFFERENCES,

    /** `apply` schreibt auch ohne Differenz. */
    WRITES_WITHOUT_DIFFERENCE,

    /** Eine Zielvorgabe ohne `state` setzt `ACTIVE`. */
    NULL_STATE_ACTIVATES,

    /** Eine Zielvorgabe ohne `assignments` entzieht jede Zuordnung. */
    NULL_ASSIGNMENTS_REVOKE_ALL,

    /** `apply` entzieht auch Zuordnungen außerhalb der Positivliste. */
    REVOKES_OUTSIDE_POSITIVE_LIST,

    /** `apply` beachtet `STOP` nicht. */
    IGNORES_STOP,

    /** `apply` beachtet `STOP` allein beim ersten Aufruf. */
    IGNORES_STOP_AFTER_FIRST,

    /** Die Anlage übernimmt ein vorhandenes Objekt. */
    CREATION_TAKES_OVER,

    /** Die Anlage trifft auf ein vorhandenes Objekt und meldet `ACCEPTED`, ohne es zu ändern. */
    CREATION_REPORTS_ACCEPTED,

    /** `recordCreation` kommt nach dem schreibenden Aufruf. */
    PROOF_AFTER_SEND,

    /** Die Wiederholung wählt einen neuen Nachweis und legt ein zweites Objekt an. */
    RETRY_NEW_PROOF,

    /** Die Wiederholung der Anlage mit festgehaltenem Nachweis meldet `ACCEPTED`, ohne ein zweites Objekt anzulegen. */
    RETRY_REPORTS_ACCEPTED,

    /** Die Anlage schreibt das Kennzeichen nicht ins Ziel. */
    MARKER_NOT_WRITTEN,

    /** Eine verlorene Antwort ist `RETRYABLE`. */
    LOST_RESPONSE_AS_RETRYABLE,

    /** Neue Zuordnungen gehen vor den Entzügen. */
    ASSIGNS_BEFORE_REVOKES,

    /** Ein Fehler eines Entzugs bricht die übrigen Entzüge ab. */
    STOPS_AT_FAILED_REVOKE,

    /** Nach einem Fehler eines Entzugs gehen neue Zuordnungen dennoch hinaus. */
    ASSIGNS_AFTER_FAILED_REVOKE,

    /** Jede Zuordnung geht doppelt hinaus. */
    ASSIGNS_TWICE,

    /** Jedes Deaktivieren geht doppelt hinaus. */
    DEACTIVATES_TWICE,

    /** Jedes `apply` sendet alle Entzüge der Zielvorgabe erneut, auch die wirksamen. */
    RESENDS_EFFECTIVE_REVOKES,

    /** Ein Fehler des Ziels steht nicht im Ergebnis: `ACCEPTED` ohne `failure`. */
    FAILURE_SWALLOWED,

    /** Der vorübergehende Fehler eines Entzugs gilt als dauerhaft. */
    RETRYABLE_AS_PERMANENT,

    /** Der erste vorübergehende Fehler geht einem späteren unbekannten Ausgang vor. */
    TRANSIENT_HIDES_UNKNOWN,

    /** `STOPPED` nennt einen früheren unbekannten Ausgang nicht. */
    STOPPED_HIDES_UNKNOWN,

    /** `STOPPED` nennt auch einen früheren vorübergehenden Fehler. */
    STOPPED_NAMES_ANY_FAILURE,

    /** Ein `apply` ohne Abweisung liefert `null` statt der leeren Liste. */
    REJECTED_NULL_WITHOUT_REJECTION,

    /** `rejectedRevocations` nennt auch angenommene Entzüge. */
    REJECTED_INCLUDES_ACCEPTED,

    /** `rejectedRevocations` steht in umgekehrter Reihenfolge der Entzüge. */
    REJECTED_REVERSED,

    /** Ein Eintrag von `rejectedRevocations` trägt keinen `reasonCode` des Ziels. */
    REJECTED_WITHOUT_REASON,

    /** Ein Eintrag zu `REVOKE` trägt kein `grant`. */
    REJECTED_WITHOUT_GRANT,

    /** `matchKey` übernimmt den Wert ohne die Vergleichsregel des Ziels. */
    MATCH_KEY_RAW,

    /** `matchKey` hält verschiedene Werte für gleich. */
    MATCH_KEY_COLLAPSES,

    /** Die Vergleichskennung nennt die Regel nicht. */
    MATCH_KEY_ID_WITHOUT_RULE,

    /** Die Vergleichskennung wechselt je Aufruf. */
    MATCH_KEY_ID_UNSTABLE,

    /** `matchKey` prüft nicht, ob die Abbildung zum Ziel gehört. */
    MATCH_KEY_ACCEPTS_FOREIGN_MAPPING,

    /** `matchKey` nennt für ein Merkmal ohne belegte Regel eine Form. */
    MATCH_KEY_GUESSES_RULE,

    /** `matchKey` nimmt einen unzulässigen Wert an. */
    MATCH_KEY_ACCEPTS_INVALID,

    /** `matchKey` liest das Ziel. */
    MATCH_KEY_CALLS_TARGET,

    /** Ein nicht bestimmbarer Abgleichswert gilt als nachweislich fehlend. */
    UNDETERMINED_AS_ABSENT,

    /** Ein nachweislich fehlender optionaler Abgleichswert gilt als nicht bestimmbar. */
    ABSENT_AS_UNDETERMINED,

    /** Ein nicht bestimmbarer Abgleichswert ist ein Lesefehler. */
    UNDETERMINED_AS_FAILURE,
}

/** Zielsystem im Speicher mit Journal und Störungen. */
class MemoryTargetFixture : TargetFixture, ContractEnvironment {
    private var stored = LinkedHashMap<String, TargetObjectSeed>()
    private val journal = mutableListOf<TargetWrite>()
    private var readsFail = false
    private val failures = mutableMapOf<TargetAction, ArrayDeque<ConnectorFailure>>()
    private val rejections = mutableMapOf<TargetGrant, String>()
    private var loseNext = false
    private var counter = 0

    override fun seed(objects: List<TargetObjectSeed>) {
        stored = LinkedHashMap(objects.associateBy { it.externalId })
        journal.clear()
        readsFail = false
        failures.clear()
        rejections.clear()
        loseNext = false
        unreadable.clear()
    }

    override fun loseMatchValue(externalId: String, readable: Boolean) {
        stored[externalId] = stored.getValue(externalId).copy(matchValue = null)
        if (!readable) unreadable += externalId
    }

    private var accessCount = 0

    override fun accesses(): Int = accessCount

    internal fun access() {
        accessCount++
    }

    /** Die Kennungen, deren Abgleichswert das Lesen nicht bestimmen kann. */
    internal val unreadable = mutableSetOf<String>()

    override fun objects(): List<TargetObjectSeed> = stored.values.toList()

    override fun writes(): List<TargetWrite> = journal.toList()

    override fun reachable() = !readsFail

    override fun failReads() {
        readsFail = true
    }

    override fun failWrite(action: TargetAction, failure: ConnectorFailure) {
        failures.getOrPut(action) { ArrayDeque() } += failure
    }

    override fun rejectRevocation(grant: TargetGrant, reasonCode: String) {
        rejections[grant] = reasonCode
    }

    override fun loseNextCreationResponse() {
        loseNext = true
    }

    internal val readFails get() = readsFail

    internal fun nextId() = "ext-new-${++counter}"

    internal fun put(seed: TargetObjectSeed) {
        stored[seed.externalId] = seed
    }

    internal fun byId(id: String) = stored[id]

    internal fun byMatch(value: TypedValue?) = stored.values.filter { value != null && it.matchValue == value }

    /** Ein Versuch; liefert den Fehler des Ziels oder `null`, wenn der Versuch wirkt. */
    internal fun attempt(action: TargetAction, grant: TargetGrant?, effect: () -> Unit): ConnectorFailure? {
        val rejected = if (action == TargetAction.REVOKE) rejections[grant] else null
        val failure = rejected?.let { ConnectorFailure(ErrorClass.PERMANENT, it) } ?:
            failures[action]?.removeFirstOrNull()
        journal += TargetWrite(action, grant, failure == null)
        if (failure == null) effect()
        return failure
    }

    internal fun consumeLostResponse(): Boolean = loseNext.also { loseNext = false }
}

/** Die Vergleichsregeln des Abgleichsmerkmals [MATCH_FIELD] im Speicher, je über der NFC-Form. */
enum class MemoryMatchRule {
    EXACT,
    IGNORES_CASE,
    ;

    fun canonical(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFC)
        .let { if (this == IGNORES_CASE) it.lowercase(Locale.ROOT) else it }
}

/** Das Feld des Abgleichsmerkmals, für das das Ziel im Speicher seine Regel kennt. */
const val MATCH_FIELD = "mail"

/**
 * `ProvisioningTarget` über dem Zielsystem im Speicher; mit [deactivatesLast] folgt das Deaktivieren den Entzügen der
 * Zuordnungen.
 */
class MemoryProvisioningTarget(
    private val fixture: MemoryTargetFixture,
    private val defect: TargetDefect?,
    private val reportsRejected: Boolean = true,
    private val rule: MemoryMatchRule = MemoryMatchRule.IGNORES_CASE,
    private val deactivatesLast: Boolean = false,
) : ProvisioningTarget {
    override val targetType = "memory"

    override fun matchKey(target: TargetRef, objectMapping: ObjectMapping, matchValue: TypedValue?): MatchKeyResult {
        if (defect == TargetDefect.MATCH_KEY_CALLS_TARGET) fixture.access()
        val foreign = objectMapping !in target.mapping.objects && defect != TargetDefect.MATCH_KEY_ACCEPTS_FOREIGN_MAPPING
        val guessed = objectMapping.correlation.target != MATCH_FIELD && defect != TargetDefect.MATCH_KEY_GUESSES_RULE
        val invalid = matchValue != null && matchValue !is TypedValue.Text &&
            defect != TargetDefect.MATCH_KEY_ACCEPTS_INVALID
        return when {
            foreign || invalid -> MatchKeyResult.Unavailable(ConnectorFailure(ErrorClass.PERMANENT, "MAPPING_VIOLATION"))
            guessed -> MatchKeyResult.Unavailable(ConnectorFailure(ErrorClass.PERMANENT, "OPERATION_UNSUPPORTED"))
            else -> MatchKeyResult.Known(comparisonId(target, objectMapping), matchValue?.let(::canonical))
        }
    }

    private var comparisons = 0

    private fun comparisonId(target: TargetRef, mapping: ObjectMapping): String = Sha256.hex(CanonicalJson.write(mapOf(
        "targetType" to targetType, "objectClass" to mapping.objectClass, "field" to mapping.correlation.target,
        "rule" to if (defect == TargetDefect.MATCH_KEY_ID_WITHOUT_RULE) target.targetId else rule.name, "ruleVersion" to 1L,
        "run" to if (defect == TargetDefect.MATCH_KEY_ID_UNSTABLE) (++comparisons).toLong() else 0L,
    )))

    private fun canonical(value: TypedValue): TypedValue = when {
        value !is TypedValue.Text || defect == TargetDefect.MATCH_KEY_RAW -> value
        defect == TargetDefect.MATCH_KEY_COLLAPSES -> TypedValue.Text("")
        else -> TypedValue.Text(rule.canonical(value.value))
    }

    private fun positive(ref: TargetRef) = ref.mapping.positiveList.toSet()

    override fun readState(target: TargetRef, obj: TargetObject): TargetState {
        fixture.access()
        if (defect == TargetDefect.READ_WRITES) fixture.attempt(TargetAction.ASSIGN, null) {}
        if (fixture.readFails) return failedRead(target, obj)
        if (defect == TargetDefect.UNDETERMINED_AS_FAILURE && fixture.unreadable.isNotEmpty()) {
            return TargetState(emptyList(), ConnectorFailure(ErrorClass.PERMANENT, "MATCH_VALUE_UNDETERMINED"))
        }
        val byId = obj.externalId?.let(fixture::byId)
        val hits = when {
            byId != null -> listOf(byId to FoundBy.EXTERNAL_ID)
            defect == TargetDefect.READ_IGNORES_MATCH_VALUE -> emptyList()
            else -> fixture.byMatch(obj.matchValue).map { it to FoundBy.MATCH_VALUE }
        }
        if (hits.isEmpty() && defect == TargetDefect.READ_EMPTY_IS_FAILURE) {
            return TargetState(emptyList(), ConnectorFailure(ErrorClass.RETRYABLE, "NO_HIT"))
        }
        val kept = if (defect == TargetDefect.READ_FIRST_HIT_ONLY) hits.take(1) else hits
        val ambiguous = defect == TargetDefect.READ_AMBIGUOUS_WITH_FAILURE && kept.size > 1
        return TargetState(
            kept.map { (seed, by) ->
                observe(target, obj, seed,
                    if (defect == TargetDefect.FOUND_BY_ALWAYS_EXTERNAL_ID) FoundBy.EXTERNAL_ID else by)
            },
            if (ambiguous) ConnectorFailure(ErrorClass.AMBIGUOUS, "MATCH_AMBIGUOUS") else null,
        )
    }

    private fun failedRead(target: TargetRef, obj: TargetObject): TargetState {
        val failure = ConnectorFailure(ErrorClass.RETRYABLE, "PAGE_ERROR")
        return when (defect) {
            TargetDefect.READ_ERROR_WITH_MATCHES -> TargetState(
                fixture.objects().map { observe(target, obj, it, FoundBy.MATCH_VALUE) },
                failure,
            )
            TargetDefect.READ_ERROR_SWALLOWED -> TargetState(emptyList())
            else -> TargetState(emptyList(), failure)
        }
    }

    private fun observe(ref: TargetRef, obj: TargetObject, seed: TargetObjectSeed, by: FoundBy) = ObservedObject(
        externalId = seed.externalId,
        matchValue = seed.matchValue,
        foundBy = by,
        state = seed.state,
        assignments = seed.assignments.toList(),
        differences = if (defect == TargetDefect.NO_DIFFERENCES) emptyList() else differences(ref, obj, seed).map {
            it.second },
        marker = seed.marker,
        matchValueUndetermined = seed.matchValue == null && when (defect) {
            TargetDefect.UNDETERMINED_AS_ABSENT -> false
            TargetDefect.ABSENT_AS_UNDETERMINED -> true
            else -> seed.externalId in fixture.unreadable
        },
    )

    /** Die Abweichungen als (Art des Schreibens, Differenz): Entzüge zuerst. */
    private fun differences(ref: TargetRef, obj: TargetObject, seed: TargetObjectSeed): List<Pair<TargetAction,
        Difference>> {
        val list = mutableListOf<Pair<TargetAction, Difference>>()
        val revokeFrom = if (obj.assignments == null && defect == TargetDefect.NULL_ASSIGNMENTS_REVOKE_ALL) emptyList()
        else obj.assignments
        val wanted = revokeFrom?.toSet()
        val state = obj.state ?: if (defect == TargetDefect.NULL_STATE_ACTIVATES) TargetObjectState.ACTIVE else null
        when {
            state == TargetObjectState.DISABLED && seed.state != state ->
                list += TargetAction.DEACTIVATE to Difference(DifferenceKind.DEACTIVATE, "state")
            state == TargetObjectState.DELETED && seed.state != state ->
                list += TargetAction.DELETE to Difference(DifferenceKind.DELETE, "state")
        }
        if (wanted != null) {
            val scope = if (defect == TargetDefect.REVOKES_OUTSIDE_POSITIVE_LIST) seed.assignments
            else seed.assignments.intersect(positive(ref))
            val revokes = (scope - wanted).sortedBy { it.name }.map { it }
            val assigns = (wanted.intersect(positive(ref)) - seed.assignments).sortedBy { it.name }
            val revokeDiffs = revokes.map { TargetAction.REVOKE to Difference(DifferenceKind.REVOKE, it.name, it) }
            val assignDiffs = assigns.map { TargetAction.ASSIGN to Difference(DifferenceKind.ASSIGN, it.name, it) }
            if (defect == TargetDefect.ASSIGNS_BEFORE_REVOKES) list.addAll(0, assignDiffs + revokeDiffs)
            else { list += revokeDiffs; list += assignDiffs }
        }
        if (state == TargetObjectState.ACTIVE && seed.state != state) {
            list += TargetAction.ACTIVATE to Difference(DifferenceKind.ACTIVATE, "state")
        }
        return list
    }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult = fixture.access().let {
        if (command.obj.externalId == null) create(command.obj, session) else change(command, session)
    }

    private fun create(obj: TargetObject, session: ApplySession): ProvisioningResult {
        val present = fixture.byMatch(obj.matchValue).firstOrNull()
        if (present != null && defect != TargetDefect.RETRY_NEW_PROOF) return onPresent(obj, present)
        if (stopped(session, 0)) return ProvisioningResult(Outcome.STOPPED)
        return createNew(obj, session)
    }

    private fun onPresent(obj: TargetObject, present: TargetObjectSeed): ProvisioningResult {
        if (defect == TargetDefect.CREATION_TAKES_OVER) {
            val assignments = obj.assignments.orEmpty().toSet()
            fixture.put(present.copy(state = obj.state ?: present.state, assignments = assignments))
            return ProvisioningResult(Outcome.ACCEPTED, present.externalId)
        }
        val ours = obj.creation.firstOrNull()?.marker
        val accepted = defect == TargetDefect.CREATION_REPORTS_ACCEPTED ||
            defect == TargetDefect.RETRY_REPORTS_ACCEPTED && obj.creation.isNotEmpty()
        val outcome = if (accepted) Outcome.ACCEPTED else Outcome.ALREADY_PRESENT
        return ProvisioningResult(outcome, present.externalId.takeIf { present.marker == ours || ours == null })
    }

    private fun createNew(obj: TargetObject, session: ApplySession): ProvisioningResult {
        val reused = obj.creation.firstOrNull().takeIf { defect != TargetDefect.RETRY_NEW_PROOF }
        val proof = reused ?: CreationProof("marker-${fixture.nextId()}")
        val late = reused == null && defect == TargetDefect.PROOF_AFTER_SEND
        if (reused == null && !late) session.recordCreation(proof)
        val id = fixture.nextId()
        val marker = proof.marker.takeIf { defect != TargetDefect.MARKER_NOT_WRITTEN }
        val seed = TargetObjectSeed(
            id, obj.matchValue, obj.state ?: TargetObjectState.ACTIVE, obj.assignments.orEmpty().toSet(), marker,
        )
        val failure = fixture.attempt(TargetAction.CREATE, null) { fixture.put(seed) }
        if (late) session.recordCreation(proof)
        if (failure != null) return ProvisioningResult(Outcome.FAILED, failure = failure)
        if (fixture.consumeLostResponse()) return lostResponse()
        session.recordDelivered(id)
        return ProvisioningResult(Outcome.ACCEPTED, id)
    }

    private fun lostResponse(): ProvisioningResult {
        val errorClass = if (defect == TargetDefect.LOST_RESPONSE_AS_RETRYABLE) ErrorClass.RETRYABLE
            else ErrorClass.OUTCOME_UNKNOWN
        return ProvisioningResult(Outcome.FAILED, failure = ConnectorFailure(errorClass, "RESPONSE_LOST"))
    }

    private fun stopped(session: ApplySession, written: Int): Boolean {
        val decision = session.beforeWrite()
        return when (defect) {
            TargetDefect.IGNORES_STOP -> false
            TargetDefect.IGNORES_STOP_AFTER_FIRST -> decision == WriteDecision.STOP && written == 0
            else -> decision == WriteDecision.STOP
        }
    }

    /** Stand eines `apply` an einem vorhandenen Objekt: Zahl der Versuche, Fehler und abgewiesene Entzüge. */
    private class Run(val session: ApplySession, val id: String, val ref: TargetRef) {
        var written = 0
        val errors = mutableListOf<ConnectorFailure>()
        val rejected = mutableListOf<RejectedRevocation>()
    }

    private fun change(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        val seed = command.obj.externalId?.let(fixture::byId)
            ?: return ProvisioningResult(
                Outcome.FAILED,
                failure = ConnectorFailure(ErrorClass.PERMANENT, "OBJECT_MISSING"),
            )
        val planned = differences(command.target, command.obj, seed)
        if (planned.isEmpty() && defect == TargetDefect.WRITES_WITHOUT_DIFFERENCE && !stopped(session, 0)) {
            fixture.attempt(TargetAction.ASSIGN, null) {}
        }
        val run = Run(session, seed.externalId, command.target)
        val revokes = planned.filter { it.first in REVOCATIONS }
            .sortedBy { deactivatesLast && it.first == TargetAction.DEACTIVATE }
        val others = planned.filterNot { it.first in REVOCATIONS }
        val ordered = if (defect == TargetDefect.ASSIGNS_BEFORE_REVOKES) planned else resentRevokes() + revokes
        if (!send(run, ordered)) return stoppedResult(run)
        val goOn = run.errors.isEmpty() || defect == TargetDefect.ASSIGNS_AFTER_FAILED_REVOKE
        if (goOn && defect != TargetDefect.ASSIGNS_BEFORE_REVOKES && !send(run, others)) {
            return stoppedResult(run)
        }
        return result(run.errors, run.rejected, seed.externalId)
    }

    /** `STOPPED` mit dem ersten unbekannten Ausgang des Versuchs (SPEC-450 Nr. 6 b)). */
    private fun stoppedResult(run: Run) = ProvisioningResult(
        Outcome.STOPPED,
        failure = when (defect) {
            TargetDefect.STOPPED_HIDES_UNKNOWN -> null
            TargetDefect.STOPPED_NAMES_ANY_FAILURE -> run.errors.firstOrNull()
            else -> run.errors.firstOrNull { it.errorClass == ErrorClass.OUTCOME_UNKNOWN }
        },
    )

    private fun resentRevokes(): List<Pair<TargetAction, Difference>> =
        if (defect != TargetDefect.RESENDS_EFFECTIVE_REVOKES) emptyList() else
            fixture.writes().filter { it.action == TargetAction.REVOKE && it.applied }
                .map { TargetAction.REVOKE to Difference(DifferenceKind.REVOKE, it.grant!!.name, it.grant) }

    /** Sendet die Schreibvorgänge in Reihenfolge; falsch, wenn `beforeWrite` `STOP` lieferte. */
    private fun send(run: Run, writes: List<Pair<TargetAction, Difference>>): Boolean {
        for ((action, difference) in writes) {
            if (stopped(run.session, run.written)) return false
            run.written++
            val failure = write(run.ref, run.id, action, difference)
            val twice = defect == TargetDefect.ASSIGNS_TWICE && action == TargetAction.ASSIGN ||
                defect == TargetDefect.DEACTIVATES_TWICE && action == TargetAction.DEACTIVATE
            if (twice && failure == null) write(run.ref, run.id, action, difference)
            note(run, action, difference, failure)
            if (failure != null && defect == TargetDefect.STOPS_AT_FAILED_REVOKE) break
        }
        return true
    }

    private fun note(run: Run, action: TargetAction, difference: Difference, failure: ConnectorFailure?) {
        val revoke = action == TargetAction.REVOKE
        if (failure == null && revoke && defect == TargetDefect.REJECTED_INCLUDES_ACCEPTED) {
            run.rejected += RejectedRevocation(DifferenceKind.REVOKE, difference.name, "ACCEPTED", difference.grant)
        }
        if (failure == null) return
        run.errors += failure
        if (revoke && failure.errorClass == ErrorClass.PERMANENT) {
            run.rejected += RejectedRevocation(
                DifferenceKind.REVOKE, difference.name, failure.reasonCode.orEmpty(), difference.grant,
            )
        }
    }

    private fun write(ref: TargetRef, id: String, action: TargetAction, difference: Difference): ConnectorFailure? =
        fixture.attempt(action, difference.grant) {
            val current = fixture.byId(id) ?: return@attempt
            fixture.put(
                when (action) {
                    TargetAction.REVOKE -> current.copy(assignments = current.assignments - difference.grant!!)
                    TargetAction.ASSIGN -> current.copy(assignments = current.assignments + difference.grant!!)
                    TargetAction.DEACTIVATE -> current.copy(state = TargetObjectState.DISABLED)
                    TargetAction.ACTIVATE -> current.copy(state = TargetObjectState.ACTIVE)
                    TargetAction.DELETE -> current.copy(state = TargetObjectState.DELETED)
                    TargetAction.CREATE -> current
                },
            )
        }

    private fun result(errors: List<ConnectorFailure>, rejected: List<RejectedRevocation>,
        id: String): ProvisioningResult {
        val unknown = errors.firstOrNull { it.errorClass == ErrorClass.OUTCOME_UNKNOWN }
            .takeIf { defect != TargetDefect.TRANSIENT_HIDES_UNKNOWN }
        val first = unknown ?: errors.firstOrNull { it.errorClass != ErrorClass.PERMANENT } ?: errors.firstOrNull()
        if (defect == TargetDefect.FAILURE_SWALLOWED) {
            return ProvisioningResult(Outcome.ACCEPTED, id, null, rejectedList(rejected))
        }
        val failure = if (defect == TargetDefect.RETRYABLE_AS_PERMANENT) first?.copy(errorClass = ErrorClass.PERMANENT)
            else first
        return ProvisioningResult(
            if (failure == null) Outcome.ACCEPTED else Outcome.FAILED,
            id,
            failure,
            rejectedList(rejected),
        )
    }

    private fun rejectedList(rejected: List<RejectedRevocation>): List<RejectedRevocation>? = when {
        !reportsRejected -> null
        defect == TargetDefect.REJECTED_NULL_WITHOUT_REJECTION && rejected.isEmpty() -> null
        else -> rejected.map {
            when (defect) {
                TargetDefect.REJECTED_WITHOUT_REASON -> it.copy(reasonCode = "")
                TargetDefect.REJECTED_WITHOUT_GRANT -> it.copy(grant = null)
                else -> it
            }
        }.let { if (defect == TargetDefect.REJECTED_REVERSED) it.reversed() else it }
    }

    private companion object {
        val REVOCATIONS = setOf(TargetAction.REVOKE, TargetAction.DEACTIVATE, TargetAction.DELETE)
    }
}
