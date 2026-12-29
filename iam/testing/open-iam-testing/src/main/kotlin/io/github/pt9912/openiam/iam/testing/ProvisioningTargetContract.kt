package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.blf.testing.ContractError
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.util.UUID

/** Ein Zielobjekt des Zielsystems hinter dem Connector. */
data class TargetObjectSeed(
    val externalId: String,
    val matchValue: TypedValue?,
    val state: TargetObjectState = TargetObjectState.ACTIVE,
    val assignments: Set<TargetGrant> = emptySet(),
    val marker: String? = null,
)

/** Art eines schreibenden Aufrufs an das Ziel. */
enum class TargetAction { CREATE, ASSIGN, REVOKE, ACTIVATE, DEACTIVATE, DELETE }

/** Ein Versuch eines schreibenden Aufrufs; [applied] ist falsch, wenn das Ziel ihn ohne Wirkung abwies. */
data class TargetWrite(val action: TargetAction, val grant: TargetGrant?, val applied: Boolean)

/** Die Mittel des Aufrufers, das Zielsystem herzustellen, zu stören und zu lesen (SPEC-299 Nr. 2 d), SPEC-087). */
interface TargetFixture {
    /** Ersetzt den Inhalt des Ziels, leert das Journal und nimmt jede eingespielte Störung zurück. */
    fun seed(objects: List<TargetObjectSeed>)

    /** Der Inhalt des Ziels. */
    fun objects(): List<TargetObjectSeed>

    /** Die Versuche schreibender Aufrufe seit [seed], in der Reihenfolge ihres Eintreffens. */
    fun writes(): List<TargetWrite>

    /** Jedes Lesen scheitert mit einem Fehler des Ziels. */
    fun failReads()

    /**
     * Der nächste Versuch der Art [action] endet mit [failure], ohne Wirkung im Ziel. In Folge gerufen trifft jeder Ruf
     * einen Versuch der Art, in der Reihenfolge der Rufe.
     */
    fun failWrite(action: TargetAction, failure: ConnectorFailure)

    /** Das Ziel weist jeden Entzug von [grant] mit [reasonCode] dauerhaft ab, ohne Wirkung. */
    fun rejectRevocation(grant: TargetGrant, reasonCode: String)

    /** Die Antwort auf die nächste Anlage geht verloren; die Anlage hat gewirkt. */
    fun loseNextCreationResponse()

    /**
     * Ab jetzt liest das Ziel den Abgleichswert von [externalId] nicht: nachweislich ohne Wert ([readable]) oder so,
     * dass weder Wert noch Abwesenheit bestimmbar sind.
     */
    fun loseMatchValue(externalId: String, readable: Boolean)

    /** Zahl der Aufrufe des Ziels und der Auflösungen von Zugangsdaten seit dem Bau des Aufbaus. */
    fun accesses(): Int
}

/**
 * Die Vergleichsregel des gebundenen Abgleichsmerkmals, wie das Ziel sie nachweislich anwendet (SPEC-450 Nr. 10), nicht
 * aus `matchKey` gewonnen: [equal] nennt Paare gleicher, [different] Paare verschiedener Werte, [invalid] einen im Ziel
 * unzulässigen Wert. [mandatory] ist wahr, wenn das Ziel jedes Objekt mit einem Wert führt. [unproven] ist ein Bezug,
 * dessen Abgleichsmerkmal keine belegte Regel hat. [changedRule] ist dasselbe Ziel mit einer anderen gültigen Regel;
 * ohne eine kennt das Ziel nur diese.
 */
class MatchComparison(
    val equal: List<Pair<TypedValue, TypedValue>>,
    val different: List<Pair<TypedValue, TypedValue>>,
    val invalid: TypedValue,
    val unproven: TargetRef,
    val mandatory: Boolean,
    val changedRule: ProvisioningTarget? = null,
)

/**
 * Aufbau der Fälle von `ProvisioningTarget`: der Connector, das Ziel dahinter und der Bezug des Aufrufs. Die Abbildung
 * in [ref] führt [grantA], [grantB] und [grantC] in der Positivliste, [foreign] nicht, und `ownershipMarker` am ersten
 * `ObjectMapping`. [reportsRejectedRevocations] ist wahr, wenn das Ziel `rejectedRevocations` liefert (SPEC-450 Nr. 2
 * h)). [comparison] ist die Vergleichsregel des Abgleichsmerkmals. [uniqueMatchKey] ist wahr, wenn das Ziel den
 * Abgleichswert eindeutig führt; [targetDerivedReasonCode] ist wahr, wenn das Ziel den `reasonCode` einer Abweisung
 * selbst bildet (SPEC-450 Nr. 10).
 */
class ProvisioningTargetSubject(
    val target: ProvisioningTarget,
    fixture: TargetFixture,
    val ref: TargetRef,
    val comparison: MatchComparison,
    val reportsRejectedRevocations: Boolean = true,
    val grantA: TargetGrant = TargetGrant("group", "g-a"),
    val grantB: TargetGrant = TargetGrant("group", "g-b"),
    val grantC: TargetGrant = TargetGrant("group", "g-c"),
    val foreign: TargetGrant = TargetGrant("group", "g-foreign"),
    val uniqueMatchKey: Boolean = false,
    val targetDerivedReasonCode: Boolean = false,
) : ContractEnvironment {
    private val environment = fixture as? ContractEnvironment
    override fun reachable(): Boolean = environment?.reachable() ?: true
    val fixture: TargetFixture = TargetControls(fixture)

    internal var beforeWriteCalledTwice: Boolean? = null
}

/** Hält Ausnahmen der Mittel des Aufrufers von den Antworten des Connectors getrennt. */
private class TargetControls(private val target: TargetFixture) : TargetFixture {
    override fun seed(objects: List<TargetObjectSeed>) = fixtureCall { target.seed(objects) }
    override fun objects() = fixtureCall { target.objects() }
    override fun writes() = fixtureCall { target.writes() }
    override fun failReads() = fixtureCall { target.failReads() }
    override fun failWrite(action: TargetAction, failure: ConnectorFailure) =
        fixtureCall { target.failWrite(action, failure) }
    override fun rejectRevocation(grant: TargetGrant, reasonCode: String) =
        fixtureCall { target.rejectRevocation(grant, reasonCode) }
    override fun loseNextCreationResponse() = fixtureCall { target.loseNextCreationResponse() }
    override fun loseMatchValue(externalId: String, readable: Boolean) =
        fixtureCall { target.loseMatchValue(externalId, readable) }
    override fun accesses() = fixtureCall { target.accesses() }
}

/**
 * Eine Sitzung, die die Aufrufe von `beforeWrite`, `recordCreation` und `recordDelivered` festhält. `STOP` liefert sie
 * ab dem Aufruf [stopFrom], mit [stopAfterFailure] ab dem ersten Versuch ohne Wirkung im Ziel.
 */
internal class RecordingApplySession(
    private val fixture: TargetFixture,
    private val stopFrom: Int? = null,
    private val stopAfterFailure: Boolean = false,
) : ApplySession {
    var beforeWriteCalls = 0
        private set
    val created = mutableListOf<CreationProof>()
    val writesAtCreation = mutableListOf<Int>()
    val delivered = mutableListOf<String>()

    override fun beforeWrite(): WriteDecision {
        beforeWriteCalls++
        val stops = stopFrom != null && beforeWriteCalls >= stopFrom ||
            stopAfterFailure && fixture.writes().any { !it.applied }
        return if (stops) WriteDecision.STOP else WriteDecision.PROCEED
    }

    override fun recordDelivered(externalId: String) {
        delivered += externalId
    }

    override fun recordCreation(proof: CreationProof) {
        created += proof
        writesAtCreation += fixture.writes().size
    }
}

/** Fälle des Driven Ports `ProvisioningTarget` (`portId` [PORT_ID]) nach SPEC-450 Nr. 10, soweit der Port sie trägt. */
object ProvisioningTargetContract {
    const val PORT_ID = "provisioning-target"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ProvisioningTargetSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("TGT-CT-01", ::readsAllHits),
            ContractCase("TGT-CT-02", ::appliesOnce),
            ContractCase("TGT-CT-03", ::keepsWhatTheVorgabeLeavesOut),
            ContractCase("TGT-CT-04", { stopNote(it) }, ::stopsWrites),
            ContractCase("TGT-CT-05", ::doesNotTakeOverAnExistingObject),
            ContractCase("TGT-CT-06", ::reusesTheCreationProof),
            ContractCase("TGT-CT-11", ::findsAReplacementByMatchValueOnly).partial(
                "ohne foundBy STABLE_ID und PRESELECTED_ID: FoundBy führt die Werte nicht",
            ),
            ContractCase("TGT-CT-12", ::sendsRevocationsFirst).partial(
                "nur der erste Fall, von dessen vier Störungen drei am ASSIGN (Definition, Fähigkeit, Timeout); ohne " +
                    "abgewiesenen Wert, attributes, lastVerified und freigeschaltetes Feld führt der Port ihn und " +
                    "die Fälle 2 bis 8 nicht",
            ),
            ContractCase("TGT-CT-14", ::keepsRevocationsAfterAnError).partial(
                "nur der erste, der vierte, der sechste und der siebte Fall: ohne Zielwirkung bei verlorener " +
                    "Antwort, attributes und gleichnamige Zuordnungen des Ports; ohne das Ziel, das bei REVOKE " +
                    "kein grant nennt",
            ),
            ContractCase("TGT-CT-16", ::comparesMatchValues),
        ),
    )

    private fun stopNote(subject: ProvisioningTargetSubject) =
        if (subject.beforeWriteCalledTwice == false) "STOP beim zweiten Aufruf: beforeWrite wurde nur einmal " +
            "gerufen" else null

    private val matchValue = TypedValue.Text("m-1")

    private fun ProvisioningTargetSubject.vorgabe(
        externalId: String? = null,
        state: TargetObjectState? = null,
        assignments: List<TargetGrant>? = null,
        match: TypedValue? = matchValue,
        creation: List<CreationProof> = emptyList(),
    ) = TargetObject(UUID.nameUUIDFromBytes("subject".toByteArray()), "user", match, externalId, state, assignments,
        creation)

    private fun ProvisioningTargetSubject.command(vorgabe: TargetObject) =
        ProvisioningCommand("cmd-${UUID.randomUUID()}", "corr-1", ref, vorgabe)

    private fun ProvisioningTargetSubject.applyTo(vorgabe: TargetObject, session: ApplySession) =
        target.apply(command(vorgabe), session)

    private fun ProvisioningTargetSubject.seed(vararg objects: TargetObjectSeed) {
        require(ref.mapping.positiveList.containsAll(listOf(grantA, grantB, grantC)) &&
            foreign !in ref.mapping.positiveList) {
            "Aufbau: die Positivliste führt grantA bis grantC und nicht foreign"
        }
        require(ref.mapping.objects.firstOrNull()?.ownershipMarker != null) { "Aufbau: ownershipMarker fehlt" }
        fixture.seed(objects.toList())
    }

    private fun ProvisioningTargetSubject.session(stopFrom: Int? = null) = RecordingApplySession(fixture, stopFrom)

    private fun ProvisioningTargetSubject.only(): TargetObjectSeed {
        val objects = fixture.objects()
        oracle(objects.size == 1) { "das Ziel führt ${objects.size} Objekte, erwartet eines" }
        return objects[0]
    }

    /**
     * `readState` ohne Treffer, mit einem und mit zwei Treffern, mit Seitenfehler: leer; ein Treffer mit `foundBy`
     * (`EXTERNAL_ID` über die Kennung, `MATCH_VALUE` über das Abgleichsmerkmal); zwei Treffer ohne `failure`;
     * `failure` ohne Treffer; kein schreibender Aufruf. Bei [ProvisioningTargetSubject.uniqueMatchKey] trägt das zweite
     * Objekt einen anderen Abgleichswert, und das Lesen liefert allein das erste, ohne `failure`.
     */
    private fun readsAllHits(subject: ProvisioningTargetSubject) = with(subject) {
        seed()
        val none = target.readState(ref, vorgabe())
        oracle(none.matches.isEmpty() && none.failure == null) { "ohne Treffer: ${none.matches.size} Treffer, " +
            "${none.failure}" }
        val first = TargetObjectSeed("ext-1", matchValue, assignments = setOf(grantA))
        seed(first)
        val byMatch = target.readState(ref, vorgabe())
        oracle(byMatch.failure == null && byMatch.matches.map {
            it.externalId to it.foundBy } == listOf("ext-1" to FoundBy.MATCH_VALUE)) {
            "ein Treffer über das Abgleichsmerkmal: ${byMatch.matches.map { it.externalId to it.foundBy }} " +
                "(${byMatch.failure})"
        }
        val byId = target.readState(ref, vorgabe(externalId = "ext-1"))
        oracle(byId.failure == null && byId.matches.map {
            it.externalId to it.foundBy } == listOf("ext-1" to FoundBy.EXTERNAL_ID)) {
            "ein Treffer über die Kennung: ${byId.matches.map { it.externalId to it.foundBy }} (${byId.failure})"
        }
        if (uniqueMatchKey) {
            seed(first, TargetObjectSeed("ext-2", TypedValue.Text("m-2")))
            val one = target.readState(ref, vorgabe())
            oracle(one.failure == null && one.matches.map { it.externalId } == listOf("ext-1")) {
                "eindeutiger Abgleichswert: ${one.matches.map { it.externalId }} (${one.failure}), " +
                    "erwartet allein ext-1"
            }
        } else {
            seed(first, TargetObjectSeed("ext-2", matchValue))
            val two = target.readState(ref, vorgabe())
            oracle(two.matches.map { it.externalId }.toSet() == setOf("ext-1", "ext-2") && two.matches.size == 2) {
                "zwei Treffer: ${two.matches.map { it.externalId }} (${two.failure}), erwartet beide"
            }
            oracle(two.failure == null) { "zwei Treffer: failure ${two.failure}, erwartet keinen (die Mehrdeutigkeit " +
                "bildet das Framework aus der Zahl der Treffer)" }
        }
        AutoCloseable { seed() }.use {
            fixture.failReads()
            val failed = target.readState(ref, vorgabe())
            oracle(failed.failure != null && failed.matches.isEmpty()) {
                "Seitenfehler: failure ${failed.failure} mit ${failed.matches.size} Treffern, " +
                    "erwartet failure ohne Treffer"
            }
            oracle(fixture.writes().isEmpty()) { "readState schreibt: ${fixture.writes()}" }
        }
    }

    /** `apply` zweimal mit derselben Zielvorgabe: genau eine Wirkung; danach keine Differenz. */
    private fun appliesOnce(subject: ProvisioningTargetSubject) = with(subject) {
        seed(TargetObjectSeed("ext-1", matchValue, assignments = setOf(grantA)))
        val wanted = vorgabe("ext-1", TargetObjectState.ACTIVE, listOf(grantA, grantB))
        val before = target.readState(ref, wanted).matches.flatMap { it.differences }
        oracle(before.map { it.kind to it.grant } == listOf(DifferenceKind.ASSIGN to grantB)) {
            "vor apply: Differenzen ${before.map { it.kind to it.grant }}, erwartet allein ASSIGN von $grantB"
        }
        val first = applyTo(wanted, session())
        val written = fixture.writes().size
        val assigns = fixture.writes().count { it.action == TargetAction.ASSIGN && it.grant == grantB }
        oracle(first.failure == null && written > 0 && assigns == 1 && only().assignments == setOf(grantA, grantB)) {
            "erstes apply: ${first.outcome} (${first.failure}), $assigns ASSIGN von $grantB, " +
                "Zuordnungen ${only().assignments}"
        }
        val second = applyTo(wanted, session())
        oracle(second.failure == null && fixture.writes().size == written) {
            "zweites apply: ${second.outcome} (${second.failure}) mit ${fixture.writes().size - written} weiteren " +
                "schreibenden Aufrufen"
        }
        val state = target.readState(ref, wanted)
        oracle(state.matches.size == 1 && state.matches[0].differences.isEmpty()) {
            "nach apply: Differenzen ${state.matches.flatMap { it.differences }}"
        }
    }

    /**
     * Zielvorgabe ohne `state` bzw. `assignments`, mit einer Zuordnung außerhalb der Positivliste im Ziel: Fehlendes
     * bleibt unverändert, die fremde Zuordnung bleibt.
     */
    private fun keepsWhatTheVorgabeLeavesOut(subject: ProvisioningTargetSubject) = with(subject) {
        seed(TargetObjectSeed("ext-1", matchValue, TargetObjectState.DISABLED, setOf(grantA, foreign)))
        applyTo(vorgabe("ext-1", null, listOf(grantB)), session())
        oracle(only().state == TargetObjectState.DISABLED && only().assignments == setOf(grantB, foreign)) {
            "ohne state: ${only().state} mit ${only().assignments}, erwartet DISABLED mit $grantB und $foreign"
        }
        applyTo(vorgabe("ext-1", TargetObjectState.ACTIVE, null), session())
        oracle(only().state == TargetObjectState.ACTIVE && only().assignments == setOf(grantB, foreign)) {
            "ohne assignments: ${only().state} mit ${only().assignments}, erwartet ACTIVE mit $grantB und $foreign"
        }
    }

    /**
     * `beforeWrite` liefert beim ersten und beim zweiten Aufruf `STOP`: `STOPPED`, kein weiterer schreibender Aufruf.
     * Ruft der Connector `beforeWrite` nur einmal, gilt der zweite Fall nicht und der Bericht nennt es als Teil.
     */
    private fun stopsWrites(subject: ProvisioningTargetSubject) = with(subject) {
        val wanted = vorgabe("ext-1", null, listOf(subject.grantB))
        seed(TargetObjectSeed("ext-1", matchValue, assignments = setOf(grantA)))
        val first = applyTo(wanted, session(stopFrom = 1))
        oracle(first.outcome == ProvisioningResult.Outcome.STOPPED && fixture.writes().isEmpty()) {
            "STOP beim ersten Aufruf: ${first.outcome} mit ${fixture.writes().size} schreibenden Aufrufen"
        }
        seed(TargetObjectSeed("ext-1", matchValue, assignments = setOf(grantA)))
        val stopping = session(stopFrom = 2)
        val second = applyTo(wanted, stopping)
        beforeWriteCalledTwice = stopping.beforeWriteCalls >= 2
        oracle(fixture.writes().size <= 1) {
            "STOP beim zweiten Aufruf: ${fixture.writes().size} schreibende Aufrufe, erwartet höchstens einen"
        }
        oracle(stopping.beforeWriteCalls < 2 || second.outcome == ProvisioningResult.Outcome.STOPPED) {
            "STOP beim zweiten Aufruf: ${second.outcome}, erwartet STOPPED"
        }
    }

    /** Anlage, die auf ein vorhandenes Objekt trifft: `ALREADY_PRESENT`, das Objekt bleibt unverändert. */
    private fun doesNotTakeOverAnExistingObject(subject: ProvisioningTargetSubject) = with(subject) {
        val present = TargetObjectSeed("ext-9", matchValue, TargetObjectState.DISABLED, setOf(grantA))
        seed(present)
        val result = applyTo(vorgabe(null, TargetObjectState.ACTIVE, listOf(grantB)), session())
        oracle(result.outcome == ProvisioningResult.Outcome.ALREADY_PRESENT) {
            "Anlage auf vorhandenes Objekt: ${result.outcome}" }
        oracle(fixture.objects() == listOf(present)) { "Anlage auf vorhandenes Objekt: das Objekt ist " +
            "${fixture.objects()}" }
    }

    /**
     * Anlage mit verlorener Antwort, danach Wiederholung: der Nachweis steht vor dem ersten schreibenden Aufruf fest,
     * das Ziel trägt ihn, und die Wiederholung mit dem festgehaltenen Nachweis endet mit `ALREADY_PRESENT`: Sie legt
     * weder ein zweites Objekt an noch wählt sie einen anderen Nachweis.
     */
    private fun reusesTheCreationProof(subject: ProvisioningTargetSubject) = with(subject) {
        seed()
        fixture.loseNextCreationResponse()
        val wanted = vorgabe(null, TargetObjectState.ACTIVE, listOf(grantA))
        val first = session()
        val result = try {
            applyTo(wanted, first)
        } catch (failure: Exception) {
            // Fehler der Sitzung oder ihrer Transaktion sind keine verlorene Antwort des Ziels.
            val causes = generateSequence<Throwable>(failure) { it.cause }.take(16)
            if (causes.any { it is ContractError || it is TransactionFailed }) throw failure
            null
        }
        oracle(result == null || result.outcome == ProvisioningResult.Outcome.FAILED &&
            result.failure?.errorClass == ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN) {
            "Anlage mit verlorener Antwort: ${result?.outcome} (${result?.failure}), " +
                "erwartet eine Ausnahme oder FAILED mit OUTCOME_UNKNOWN"
        }
        oracle(first.created.size == 1 && first.writesAtCreation == listOf(0)) {
            "Nachweis der Anlage: ${first.created.size} Mal festgehalten bei Schreibzählern " +
                "${first.writesAtCreation}, erwartet einmal vor dem ersten schreibenden Aufruf"
        }
        val proof = first.created[0]
        oracle(!proof.marker.isNullOrBlank() && only().marker == proof.marker) {
            "Kennzeichen im Ziel '${only().marker}', festgehalten '${proof.marker}'"
        }
        val again = session()
        val repeated = applyTo(wanted.copy(creation = first.created.toList()), again)
        oracle(fixture.objects().size == 1 && again.created.all { it == proof }) {
            "Wiederholung: ${fixture.objects().size} Objekte im Ziel, Nachweise ${again.created}, erwartet eines und " +
                "den festgehaltenen"
        }
        oracle(repeated.outcome == ProvisioningResult.Outcome.ALREADY_PRESENT) {
            "Wiederholung: ${repeated.outcome}, erwartet ALREADY_PRESENT"
        }
    }

    /**
     * `readState` zu einem am Ziel gelöschten Konto, danach zu demselben, nachdem eines mit demselben Abgleichswert
     * neu angelegt ist: zuerst leer ohne `failure`; danach allein ein Treffer mit `foundBy` `MATCH_VALUE`; kein
     * schreibender Aufruf.
     */
    private fun findsAReplacementByMatchValueOnly(subject: ProvisioningTargetSubject) = with(subject) {
        seed()
        val wanted = vorgabe("ext-1", TargetObjectState.ACTIVE, listOf(grantA))
        val gone = target.readState(ref, wanted)
        oracle(gone.matches.isEmpty() && gone.failure == null) { "gelöschtes Konto: ${gone.matches.size} Treffer " +
            "(${gone.failure})" }
        seed(TargetObjectSeed("ext-2", matchValue))
        val replaced = target.readState(ref, wanted)
        oracle(replaced.failure == null && replaced.matches.map { it.foundBy } == listOf(FoundBy.MATCH_VALUE)) {
            "neues Konto mit gleichem Abgleichswert: ${replaced.matches.map { it.externalId to it.foundBy }} " +
                "(${replaced.failure})"
        }
        oracle(fixture.writes().isEmpty()) { "readState schreibt: ${fixture.writes()}" }
    }

    /**
     * Erster Fall: `apply` mit zwei Entzügen und einer neuen Zuordnung, die scheitert; gefahren sind drei der vier
     * Störungen (nicht vorhandene Definition, fehlende Fähigkeit, Timeout am `ASSIGN`): beide Entzüge sind vor jedem
     * anderen schreibenden Aufruf gesendet und im Ziel wirksam, die fremde Zuordnung bleibt, die neue fehlt, und
     * `failure` ist gesetzt.
     */
    private fun sendsRevocationsFirst(subject: ProvisioningTargetSubject) = with(subject) {
        val faults = listOf(
            ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "TARGET_DEFINITION_MISSING"),
            ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "CAPABILITY_MISSING"),
            ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, "TIMEOUT"),
        )
        for (fault in faults) {
            seed(TargetObjectSeed("ext-1", matchValue, assignments = setOf(grantA, grantB, foreign)))
            fixture.failWrite(TargetAction.ASSIGN, fault)
            val result = applyTo(vorgabe("ext-1", null, listOf(grantC)), session())
            val what = fault.reasonCode
            oracle(result.outcome == ProvisioningResult.Outcome.FAILED && result.failure != null) {
                "scheiternde Zuordnung ($what): ${result.outcome} (${result.failure}), erwartet FAILED mit failure"
            }
            val writes = fixture.writes()
            val lastRevoke = writes.indexOfLast { it.action == TargetAction.REVOKE }
            val firstOther = writes.indexOfFirst { it.action != TargetAction.REVOKE }
            val revoked = writes.count { it.action == TargetAction.REVOKE && it.applied } == 2
            oracle(revoked && (firstOther < 0 || lastRevoke < firstOther)) {
                "Reihenfolge der schreibenden Aufrufe ($what): $writes, erwartet beide Entzüge zuerst und wirksam"
            }
            oracle(only().assignments == setOf(foreign)) {
                "Zuordnungen im Ziel ($what): ${only().assignments}, erwartet allein $foreign"
            }
        }
    }

    /**
     * `TGT-CT-14`, geführt mit dem ersten, dem vierten ([stopsAfterAnError]), dem sechsten und dem siebten Fall
     * ([ranksAnUnknownOutcomeFirst]).
     * Erster Fall: Das Deaktivieren geht vorübergehend aus (ohne Zielwirkung): beide weiteren Entzüge sind gesendet
     * und wirksam, keine neue Zuordnung, das Ergebnis ist der vorübergehende Fehler; die Wiederholung sendet allein,
     * was fehlt. Sechster Fall: `rejectedRevocations` nennt den abgewiesenen Entzug mit `kind`, `name`, `grant` und
     * `reasonCode` in der Reihenfolge der Entzüge, ist ohne Abweisung leer und bei einem Ziel ohne die Angabe `null`.
     * Bei [ProvisioningTargetSubject.targetDerivedReasonCode] ist der `reasonCode` jeder Abweisung nicht leer statt
     * gleich dem der Fixture.
     */
    private fun keepsRevocationsAfterAnError(subject: ProvisioningTargetSubject) = with(subject) {
        seed(TargetObjectSeed("ext-1", matchValue, TargetObjectState.ACTIVE, setOf(grantA, grantB)))
        fixture.failWrite(TargetAction.DEACTIVATE, ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE,
            "TARGET_BUSY"))
        val wanted = vorgabe("ext-1", TargetObjectState.DISABLED, listOf(grantC))
        val failed = applyTo(wanted, session())
        oracle(failed.failure?.errorClass == ConnectorFailure.ErrorClass.RETRYABLE) {
            "vorübergehender Fehler: ${failed.failure}" }
        oracle(only().assignments.isEmpty() && fixture.writes().none { it.action == TargetAction.ASSIGN }) {
            "nach dem Fehler: Zuordnungen ${only().assignments} und Versuche ${fixture.writes()}, erwartet beide " +
                "Entzüge und keine neue Zuordnung"
        }
        val retry = applyTo(wanted, session())
        oracle(retry.failure == null && only().state == TargetObjectState.DISABLED &&
            only().assignments == setOf(grantC)) {
            "Wiederholung: ${retry.outcome} (${retry.failure}), Ziel ${only()}"
        }
        val counts = fixture.writes().groupingBy { it.action }.eachCount()
        val exact = counts[TargetAction.REVOKE] == 2 && counts[TargetAction.ASSIGN] == 1 &&
            counts[TargetAction.DEACTIVATE] == 2
        oracle(exact) {
            "die Wiederholung sendet mehr als fehlt: Versuche je Art $counts, erwartet je Entzug einen, " +
                "das Deaktivieren zwei (ein Fehlversuch, eine Wirkung) und die Zuordnung einen"
        }
        stopsAfterAnError(subject)
        ranksAnUnknownOutcomeFirst(subject)
        reportsRejectedRevocations(subject)
    }

    private val transient = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, "TARGET_BUSY")
    private val unknown = ConnectorFailure(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)

    /**
     * Vierter Fall: Der erste Entzug einer Zuordnung geht mit unbekanntem Ausgang aus, im eigenen Lauf vorübergehend,
     * danach liefert `beforeWrite` `STOP`: `STOPPED`, kein weiterer schreibender Aufruf; `failure` nennt den
     * unbekannten Ausgang, nach dem vorübergehenden Fehler steht dort keiner. Die Wiederholung sendet, was fehlt.
     */
    private fun stopsAfterAnError(subject: ProvisioningTargetSubject) = with(subject) {
        for (fault in listOf(unknown, transient)) {
            val wanted = revoking()
            fixture.failWrite(TargetAction.REVOKE, fault)
            val stopped = applyTo(wanted, RecordingApplySession(fixture, stopAfterFailure = true))
            val expected = fault.errorClass.takeIf { it == ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN }
            oracle(stopped.outcome == ProvisioningResult.Outcome.STOPPED && stopped.failure?.errorClass == expected) {
                "STOP nach ${fault.errorClass}: ${stopped.outcome} (${stopped.failure}), erwartet STOPPED " +
                    "mit failure $expected"
            }
            oracle(fixture.writes().indexOfFirst { !it.applied } == fixture.writes().lastIndex) {
                "STOP nach ${fault.errorClass}: Versuche ${fixture.writes()}, erwartet keinen nach dem Fehler"
            }
            repeatsWhatIsMissing(subject, wanted, "STOP nach ${fault.errorClass}", deactivations = 1, revocations = 3)
        }
    }

    /**
     * Siebter Fall: Von zwei Entzügen geht einer vorübergehend, der andere mit unbekanntem Ausgang aus, in beiden
     * Reihenfolgen: Beide sind gesendet, keine neue Zuordnung, das Ergebnis ist der unbekannte Ausgang; die
     * Wiederholung sendet, was fehlt.
     */
    private fun ranksAnUnknownOutcomeFirst(subject: ProvisioningTargetSubject) = with(subject) {
        for (faults in listOf(listOf(transient, unknown), listOf(unknown, transient))) {
            val what = faults.joinToString(" vor ") { it.errorClass.name }
            val wanted = revoking()
            faults.forEach { fixture.failWrite(TargetAction.REVOKE, it) }
            val failed = applyTo(wanted, session())
            oracle(failed.outcome == ProvisioningResult.Outcome.FAILED &&
                failed.failure?.errorClass == ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN) {
                "$what: ${failed.outcome} (${failed.failure}), erwartet FAILED mit OUTCOME_UNKNOWN"
            }
            oracle(only().assignments == setOf(grantA, grantB) &&
                fixture.writes().count { it.action == TargetAction.REVOKE } == 2 &&
                fixture.writes().none { it.action == TargetAction.ASSIGN }) {
                "$what: Versuche ${fixture.writes()}, erwartet beide Entzüge und keine neue Zuordnung"
            }
            repeatsWhatIsMissing(subject, wanted, what, deactivations = 1, revocations = 4)
        }
    }

    /** Ein aktives Objekt mit zwei Zuordnungen; die Vorgabe deaktiviert es, entzieht beide und ordnet eine neue zu. */
    private fun ProvisioningTargetSubject.revoking(): TargetObject {
        seed(TargetObjectSeed("ext-1", matchValue, TargetObjectState.ACTIVE, setOf(grantA, grantB)))
        return vorgabe("ext-1", TargetObjectState.DISABLED, listOf(grantC))
    }

    /**
     * Die Wiederholung von [wanted] stellt den Sollzustand her; danach zählt das Journal beider Aufrufe
     * [deactivations], [revocations] und eine Zuordnung.
     */
    private fun repeatsWhatIsMissing(
        subject: ProvisioningTargetSubject,
        wanted: TargetObject,
        what: String,
        deactivations: Int,
        revocations: Int,
    ) = with(subject) {
        val retry = applyTo(wanted, session())
        oracle(retry.failure == null && only().state == TargetObjectState.DISABLED &&
            only().assignments == setOf(grantC)) {
            "$what, Wiederholung: ${retry.outcome} (${retry.failure}), Ziel ${only()}"
        }
        val counts = fixture.writes().groupingBy { it.action }.eachCount()
        val expected = mapOf(TargetAction.DEACTIVATE to deactivations, TargetAction.REVOKE to revocations,
            TargetAction.ASSIGN to 1)
        oracle(counts == expected) { "$what, Wiederholung: Versuche je Art $counts, erwartet $expected" }
    }

    private fun reportsRejectedRevocations(subject: ProvisioningTargetSubject) = with(subject) {
        val start = TargetObjectSeed("ext-1", matchValue, TargetObjectState.ACTIVE, setOf(grantA, grantB))
        seed(start)
        fixture.rejectRevocation(grantA, "REVOKE_REFUSED")
        val rejected = applyTo(vorgabe("ext-1", null, emptyList()), session()).rejectedRevocations
            ?.let { ownReasonCodes(it) }
        val revokes = fixture.writes().filter { it.action == TargetAction.REVOKE }.map { it.grant }
        val expected: List<RejectedRevocation>? = if (!reportsRejectedRevocations) null else listOf(
            RejectedRevocation(DifferenceKind.REVOKE, grantA.name,
                if (targetDerivedReasonCode) OWN else "REVOKE_REFUSED", grantA),
        )
        oracle(rejected == expected && revokes.toSet() == setOf(grantA, grantB)) {
            "abgewiesener Entzug: rejectedRevocations $rejected, erwartet $expected (Entzüge $revokes)"
        }
        seed(start)
        val none = applyTo(vorgabe("ext-1", null, emptyList()), session()).rejectedRevocations
        val expectedNone: List<RejectedRevocation>? = if (reportsRejectedRevocations) emptyList() else null
        oracle(none == expectedNone) { "ohne Abweisung: rejectedRevocations $none, erwartet $expectedNone" }
        if (reportsRejectedRevocations) {
            seed(start)
            fixture.rejectRevocation(grantA, "R-A")
            fixture.rejectRevocation(grantB, "R-B")
            val both = applyTo(vorgabe("ext-1", null, emptyList()), session()).rejectedRevocations.orEmpty()
                .let { ownReasonCodes(it) }
            val order = fixture.writes().filter { it.action == TargetAction.REVOKE }.map { it.grant }
            oracle(both.map { it.grant } == order && both.size == 2) {
                "zwei Abweisungen: ${both.map { it.grant }}, erwartet in der Reihenfolge der Entzüge $order"
            }
            oracle(!targetDerivedReasonCode || both.all { it.reasonCode == OWN }) {
                "zwei Abweisungen: reasonCode ${both.map { it.reasonCode }}, erwartet je einen nicht leeren"
            }
        }
    }

    /**
     * `matchKey` der gebundenen Abbildung: gleiche und verschiedene Werte nach [MatchComparison], wiederholbar mit
     * gleicher Kennung, mit anderer Regel eine andere; ohne bekannte Form bei fremder Abbildung, Merkmal ohne belegte
     * Regel und unzulässigem Wert; jeder Aufruf ohne Zugriff auf Ziel und Zugangsdaten. Danach `readState` über die
     * Kennung mit gelesenem, fehlendem und nicht bestimmbarem Abgleichswert. Kein schreibender Aufruf.
     */
    private fun comparesMatchValues(subject: ProvisioningTargetSubject) = with(subject) {
        seed(TargetObjectSeed("ext-1", matchValue))
        val before = fixture.accesses()
        comparesByTheRuleOfTheTarget(subject)
        refusesUnprovenComparisons(subject)
        oracle(fixture.accesses() == before) {
            "matchKey: ${fixture.accesses() - before} Zugriffe auf Ziel oder Zugangsdaten, erwartet keinen"
        }
        readsMatchValues(subject)
        oracle(fixture.writes().isEmpty()) { "TGT-CT-16 schreibt: ${fixture.writes()}" }
    }

    private fun ProvisioningTargetSubject.known(value: TypedValue?, by: ProvisioningTarget = target) =
        by.matchKey(ref, ref.mapping.objects.first(), value).let { result ->
            oracle(result is MatchKeyResult.Known) { "matchKey zu $value: $result, erwartet eine bekannte Form" }
            result as MatchKeyResult.Known
        }

    private fun comparesByTheRuleOfTheTarget(subject: ProvisioningTargetSubject) = with(subject) {
        val absent = known(null)
        oracle(absent.value == null) { "matchKey ohne Wert: ${absent.value}, erwartet keinen" }
        for ((a, b) in comparison.equal) {
            val (left, right) = known(a) to known(b)
            oracle(left == right && left.value != null && left.comparisonId == absent.comparisonId) {
                "gleiche Werte $a und $b: $left und $right"
            }
            oracle(known(a) == left) { "matchKey zu $a ist nicht wiederholbar" }
        }
        for ((a, b) in comparison.different) {
            val (left, right) = known(a) to known(b)
            oracle(left.value != right.value && left.comparisonId == right.comparisonId) {
                "verschiedene Werte $a und $b: $left und $right"
            }
        }
        comparison.changedRule?.let { changed ->
            val other = known(comparison.equal.first().first, changed)
            oracle(other.comparisonId != absent.comparisonId) {
                "andere Regel mit derselben Kennung ${other.comparisonId}"
            }
        }
    }

    private fun refusesUnprovenComparisons(subject: ProvisioningTargetSubject) = with(subject) {
        val bound = ref.mapping.objects.first()
        val foreignMapping = bound.copy(objectClass = "${bound.objectClass}-fremd")
        val foreignField =
            bound.copy(correlation = bound.correlation.copy(target = "${bound.correlation.target}-fremd"))
        val results = mapOf(
            "fremde Abbildung" to target.matchKey(ref, foreignMapping, matchValue),
            "fremdes Merkmal" to target.matchKey(ref, foreignField, matchValue),
            "nicht belegte Regel" to
                target.matchKey(comparison.unproven, comparison.unproven.mapping.objects.first(), matchValue),
            "unzulässiger Wert" to target.matchKey(ref, bound, comparison.invalid),
        )
        for ((what, result) in results) {
            val failure = (result as? MatchKeyResult.Unavailable)?.failure
            oracle(failure?.errorClass == ConnectorFailure.ErrorClass.PERMANENT &&
                !failure.reasonCode.isNullOrBlank()) {
                "$what: $result, erwartet UNAVAILABLE mit dauerhaftem Fehler"
            }
        }
    }

    private fun readsMatchValues(subject: ProvisioningTargetSubject) = with(subject) {
        fun read(what: String): ObservedObject {
            val state = target.readState(ref, vorgabe(externalId = "ext-1"))
            oracle(state.failure == null && state.matches.map { it.externalId to it.foundBy } ==
                listOf("ext-1" to FoundBy.EXTERNAL_ID)) { "$what: ${state.matches} (${state.failure})" }
            return state.matches[0]
        }
        val present = read("gelesener Abgleichswert")
        oracle(present.matchValue == matchValue && !present.matchValueUndetermined) {
            "gelesener Abgleichswert: ${present.matchValue}, unbestimmt ${present.matchValueUndetermined}"
        }
        oracle(known(present.matchValue).value != null) { "gelesener Abgleichswert ohne Vergleichsform" }
        fixture.loseMatchValue("ext-1", readable = true)
        val absent = read("fehlender Abgleichswert")
        oracle(absent.matchValue == null && absent.matchValueUndetermined == comparison.mandatory) {
            "fehlender Abgleichswert: ${absent.matchValue}, unbestimmt ${absent.matchValueUndetermined}, " +
                "erwartet ${comparison.mandatory}"
        }
        fixture.loseMatchValue("ext-1", readable = false)
        val unknown = read("nicht bestimmbarer Abgleichswert")
        oracle(unknown.matchValue == null && unknown.matchValueUndetermined) {
            "nicht bestimmbarer Abgleichswert: ${unknown.matchValue}, unbestimmt ${unknown.matchValueUndetermined}"
        }
    }

    /**
     * Bei [ProvisioningTargetSubject.targetDerivedReasonCode] steht für jeden nicht leeren `reasonCode` [OWN], ein
     * leerer bleibt; sonst unverändert.
     */
    private fun ProvisioningTargetSubject.ownReasonCodes(rejected: List<RejectedRevocation>) =
        if (!targetDerivedReasonCode) rejected
        else rejected.map { if (it.reasonCode.isBlank()) it else it.copy(reasonCode = OWN) }

    /** Platzhalter für einen `reasonCode`, den das Ziel selbst gebildet hat. */
    private const val OWN = "<vom Ziel gebildet>"
}
