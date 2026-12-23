package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Standwahl des fälligen `APPLY_COMMAND` (SPEC-401 Nr. 4) am Prozesskern aus [StandwahlFixture]: Wahl, Rückgriff,
 * Folgeinstanz und fehlende Herkunft mit der Vorgabe-Definition.
 *
 * @spec SPEC-401 Nr. 4
 */
class ProcessStandwahlTest : StandwahlFixture() {
    /**
     * Gleicher Weg und gleiche Felder: O wirkt mit den Urhebern der Instanz; das Regelergebnis trägt `processBasis` mit
     * O, der Ereignisversion und der gesperrten Version, und kein `PROCESS_STEP_SELECTION` entsteht.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `gleicher Weg und gleiche Felder wirken mit O`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "other" to "x"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(1, applied.size)
        val basis = instance(id).results.single().processBasis
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.O, 1, emptyList(), 2), basis)
        assertEquals(emptyList<AuditEventDraft>(), selections())
    }

    /**
     * Gleicher Weg, verschiedene Felder ohne hinzugekommene Identität: N wirkt mit den Urhebern des Ereignisses und der
     * relevanten Fremdänderung; derselbe Commit schreibt `PROCESS_STEP_SELECTION` mit N und `FOREIGN_CHANGE`.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `verschiedene Felder wirken mit N`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(otherRole.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
        assertEquals(ProcessDecisionBasis.Candidate.N, instance(id).results.single().processBasis?.candidate)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2),
            observed(),
        )
        assertEquals(listOf("p" to "1"), selections().map { it.rulePackageId to it.rulePackageVersion })
    }

    /**
     * Eine Fremdänderung an einer Position, die N nicht liest, bringt ihre Urheber nicht in N; N wirkt hier wegen
     * einer späteren relevanten Änderung allein mit deren Urhebern.
     *
     * @spec SPEC-401 Nr. 4 b)
     */
    @Test
    fun `irrelevante Fremdaenderung bleibt ohne Urheber`() {
        val p4 = actor("p4", UUID.fromString("00000000-0000-0000-0000-0000000000a4"))
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "other" to "y"), p3)
        version(3, mapOf("dept" to "berichte", "other" to "y", "role" to otherRole.toString()), p4)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p4)), prepared)
        assertEquals(otherRole.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
    }

    /**
     * Beispiel aus der Bedrohung, beide Reihenfolgen: P1 setzt `vertrieb` (I1), P2 setzt sich auf `berichte` (I2).
     * I1 lief den Regelschritt auf `berichte`; der N-Befehl betrifft P2, das als Urheber hinzugekommen ist, also wählt
     * die Wahl O, und O endet an `route` ohne Befehl: Der Commit von I1 schreibt den Wegwechsel nach `END` mit dem
     * Rückwechsel (verlassenes Ziel `assign`, gesperrte Version 3), legt die Folgeinstanz zur Version 3 genau einmal an
     * und nennt sie in `PROCESS_STEP_SELECTION` mit O, `ADDED_IDENTITY` und dem Branch. I2 endet mit
     * `OWN_ADVANTAGE_REJECTED`. Keine Zuweisung entsteht.
     *
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung`() {
        for (i1First in listOf(true, false)) {
            rows.clear()
            versions.clear()
            prepared.clear()
            appended.clear()
            version(1, mapOf("dept" to "berichte"), p1)
            version(2, mapOf("dept" to "vertrieb"), p1)
            version(3, mapOf("dept" to "berichte"), p2)
            val i1 = start(2, p1, correlation = "i1-$i1First")
            val i2 = start(3, p2, correlation = "i2-$i1First")
            kernel.claim(tenant).forEach { assertEquals(StepOutcome.STEPPED, kernel.step(it)) }

            val claimed = kernel.claim(tenant).associateBy { it.instanceId }
            val order = if (i1First) listOf(i1, i2) else listOf(i2, i1)
            val expected = mapOf(i1 to StepOutcome.STEPPED, i2 to StepOutcome.FAILED)
            order.forEach { assertEquals(expected[it], kernel.step(claimed.getValue(it)), "i1First=$i1First") }

            assertEquals(listOf(causes(p2)), prepared)
            assertEquals(emptyList<Map<String, TypedValue>>(), applied)
            assertEquals(emptyList<Map<String, TypedValue>>(), executed)
            assertEquals(
                listOf(1L, listOf(ProcessInstance.BranchReturn("route", "assign", 3)), ProcessDefinition.END,
                    ProcessKernel.COMPLETED),
                wege(i1),
            )
            val followUp = followUps(i1).single()
            assertEquals(3L to causes(p2), followUp.triggerObjectVersion to followUp.triggerCauses)
            assertEquals(
                listOf(Triple("EXECUTED", ObjectRef("PROCESS_INSTANCE", null, i1.toString(), null),
                    AuditProcessSelection("assign", AuditProcessSelection.Reason.ADDED_IDENTITY, 2, 3,
                        ProcessDecisionBasis.Candidate.O, "route", followUp.instanceId))),
                observed(),
            )
        }
    }

    /**
     * Weist die Vorbereitung von N mit `OWN_ADVANTAGE_REJECTED` ab, bereitet der Schritt O mit dessen Urhebern vor und
     * wendet allein O an; der verworfene Versuch hinterlässt nichts, und `PROCESS_STEP_SELECTION` nennt O mit
     * `OWN_ADVANTAGE_FALLBACK`. Das Zweigziel bleibt gleich: kein Wegwechsel, kein Rückwechsel.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Abweisung von N faellt auf O zurueck`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3), causes(p1)), prepared)
        assertEquals(role.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
        assertEquals(ProcessDecisionBasis.Candidate.O, instance(id).results.single().processBasis?.candidate)
        assertEquals(
            executedSelection(
                id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK, 2,
            ),
            observed(),
        )
        assertEquals(
            listOf(0L, emptyList<ProcessInstance.BranchReturn>(), ProcessDefinition.END, ProcessKernel.COMPLETED),
            wege(id),
            "die andere Grundlage bei unverändertem Zweigziel verbraucht keinen Rückwechsel",
        )
    }

    /**
     * Fällt der Rückgriff auf O und führt O einen anderen Weg als den gelaufenen, wechselt der Schritt den Weg nach e):
     * Der verworfene Versuch von N hinterlässt nichts, die Instanz endet an `route` ohne Befehl mit dem Rückwechsel,
     * ohne Folgeinstanz, und `PROCESS_STEP_SELECTION` nennt O, `OWN_ADVANTAGE_FALLBACK` und den Branch.
     *
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Fallback mit abweichendem Weg wechselt den Weg`() {
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "assign", 2)), ProcessDefinition.END,
                ProcessKernel.COMPLETED),
            wege(id),
        )
        assertEquals(emptyList<ProcessInstance>(), followUps(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK,
                2, branch = "route"),
            observed(),
        )
    }

    /**
     * Enthält allein N den Befehl und geht N den gelaufenen Weg, wirkt N mit den Urhebern der Fremdänderung.
     *
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `Befehl allein in N wirkt mit N`() {
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(1, applied.size)
        assertEquals(ProcessDecisionBasis.Candidate.N, instance(id).results.single().processBasis?.candidate)
    }

    /**
     * Weist nach dem Rückgriff auch die Vorbereitung von O mit `OWN_ADVANTAGE_REJECTED` ab, endet die Instanz ohne
     * Wiederholung in `FAILED`, ohne Wirkung.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `Abweisung von O ist endgueltig`() {
        version(1, mapOf("dept" to "berichte", "owner" to p1.identityId.toString()), p1)
        val id = started(1, p1)
        val owner = p1.identityId.toString()
        version(2, mapOf("dept" to "berichte", "owner" to owner, "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3), causes(p1)), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(ProcessKernel.FAILED, instance(id).status)
    }

    /**
     * Eine `BlfException` aus der Vorbereitung erreicht die Fehlerbehandlung mit Code und Stand, beim ersten
     * vorbereiteten Kandidaten (O bei gleichem Weg und gleichen Feldern) wie bei O nach dem Rückgriff:
     * `POLICY_UNAVAILABLE` wiederholt den Schritt ohne Versuch, `CAUSES_MISSING` beendet ihn ohne Wiederholung in
     * `FAILED`, eine Ladeabweisung zählt den Versuch und erfasst `RULE_PACKAGE_CHANGE` mit `REJECTED` und ihrem Code.
     * Keine Zelle wendet an, legt einen Ledger-Eintrag an oder schreibt `PROCESS_STEP_SELECTION`.
     *
     * @spec SPEC-401 Nr. 3 e) (3)
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     */
    @Test
    fun `Code und Stand aus der Vorbereitung entscheiden den Schritt`() {
        data class Zelle(
            val name: String, val failure: RuntimeException, val fallback: Boolean, val outcome: StepOutcome,
            val attempts: Long, val status: String, val events: List<Pair<String, String?>>,
        )
        val load = RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val zellen = listOf(
            Zelle("erste Vorbereitung, POLICY_UNAVAILABLE", BlfException(ErrorCode.POLICY_UNAVAILABLE), false,
                StepOutcome.RETRY, 0, ProcessKernel.RUNNING, emptyList()),
            Zelle("erste Vorbereitung, CAUSES_MISSING", BlfException(ErrorCode.CAUSES_MISSING), false,
                StepOutcome.FAILED, 1, ProcessKernel.FAILED, emptyList()),
            Zelle("erste Vorbereitung, Ladeabweisung", load, false, StepOutcome.RETRY, 1, ProcessKernel.RUNNING,
                listOf("RULE_PACKAGE_CHANGE" to "RULE_PACKAGE_INTEGRITY_FAILED")),
            Zelle("nach dem Rueckgriff, POLICY_UNAVAILABLE", BlfException(ErrorCode.POLICY_UNAVAILABLE), true,
                StepOutcome.RETRY, 0, ProcessKernel.RUNNING, emptyList()),
        )
        for (zelle in zellen) {
            rows.clear()
            versions.clear()
            prepared.clear()
            commands.clear()
            blocked.clear()
            prepareFailure = null
            version(1, mapOf("dept" to "berichte"), p1)
            val id = started(1, p1)
            if (zelle.fallback) {
                version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)
                blocked += "p3"
            } else {
                version(2, mapOf("dept" to "berichte", "other" to "x"), p3)
            }
            appended.clear()
            prepareFailure = zelle.failure

            assertEquals(zelle.outcome, stepAssign(id), zelle.name)

            val expectedPrepared = if (zelle.fallback) listOf(causes(p1, p3), causes(p1)) else listOf(causes(p1))
            assertEquals(expectedPrepared, prepared, zelle.name)
            assertEquals(emptyList<Map<String, TypedValue>>(), applied, zelle.name)
            assertEquals(emptyMap<CommandKey, CommandReplay>(), commands, zelle.name)
            assertEquals(zelle.status, instance(id).status, zelle.name)
            assertEquals(
                TypedValue.Integer(zelle.attempts), rows.getValue(id.toString()).fields["step_attempts"], zelle.name,
            )
            assertEquals(zelle.events, appended.map { it.action to it.reasonCode }, zelle.name)
        }
        prepareFailure = null
    }

    /**
     * Ein Code aus der Auswertung der Kandidaten und aus der Anwendung erreicht den Kern wie einer aus der Vorbereitung:
     * `POLICY_UNAVAILABLE` aus der Wahl wiederholt ohne gezählten Versuch, `CAUSES_MISSING` aus der Anwendung endet
     * ohne Wiederholung in `FAILED`. Keiner zeichnet den Befehl auf.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-124
     */
    @Test
    fun `Code aus Wahl und Anwendung entscheidet den Schritt`() {
        for ((choose, apply) in listOf(BlfException(ErrorCode.POLICY_UNAVAILABLE) to null,
            null to BlfException(ErrorCode.CAUSES_MISSING))) {
            rows.clear()
            versions.clear()
            commands.clear()
            version(1, mapOf("dept" to "berichte"), p1)
            val id = started(1, p1)
            chooseFailure = choose
            applyFailure = apply

            val name = (choose ?: apply)?.message
            val expected = if (choose != null) StepOutcome.RETRY to 0L else StepOutcome.FAILED to 1L
            assertEquals(expected.first, stepAssign(id), name)
            assertEquals(TypedValue.Integer(expected.second), rows.getValue(id.toString()).fields["step_attempts"],
                name)
            assertEquals(emptyMap<CommandKey, CommandReplay>(), commands, name)
        }
        chooseFailure = null
        applyFailure = null
    }

    /**
     * Ein Befehl, der eine hinzugekommene Identität betrifft, wählt O, ohne N vorzubereiten; bei gleichem Weg wirkt O,
     * und derselbe Commit legt die Folgeinstanz mit `followUpOf` und dem Auslöser der gesperrten Version an und schreibt
     * `PROCESS_STEP_SELECTION` mit O, `ADDED_IDENTITY` und der Kennung der Folgeinstanz. Ihr `start_key` ist
     * `["followUp", Elterninstanz, Ereigniskennung der gesperrten Version]`. Ihre Kennung leitet der Kern aus Mandant
     * und diesem Schlüssel ab; das hält der Fall als Ist fest, die Spezifikation legt die Ableitung nicht fest.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `hinzugekommene Identitaet waehlt O und legt die Folgeinstanz an`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val lockedEvent = version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(subject.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        val followUp = rows.values.map { ProcessInstances(records).decode(tenant, it) }.single { it.followUpOf != null }
        assertEquals(ProcessInstance.FollowUpOf(id, "assign"), followUp.followUpOf)
        assertEquals(lockedEvent, followUp.triggerEventId)
        assertEquals(2L, followUp.triggerObjectVersion)
        assertEquals(causes(p3), followUp.triggerCauses)
        val key = CanonicalJson.write(listOf("followUp", id.toString(), lockedEvent.toString()))
        assertEquals(TypedValue.Text(key), rows.getValue(followUp.instanceId.toString()).fields["start_key"])
        assertEquals(UUID.nameUUIDFromBytes("$tenant|$key".toByteArray()), followUp.instanceId)
        assertEquals(
            executedSelection(
                id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp.instanceId,
            ),
            observed(),
        )
    }

    /**
     * Ob die Folgeinstanz besteht, entscheidet ihr Anlageschlüssel, nicht ihre Kennung: Eine übernommene
     * Bestandsfolgezeile (`COMPLETED`, `followUpOf` an `assign`, Auslöser das Ereignis der gesperrten Version 2) mit
     * der Kennung aus ihrem alten Schlüssel `["followUp", id, "assign"]` trägt nach dem Upgrade ihren Folgeschlüssel.
     * Der Schritt legt keine zweite an, lässt die vorhandene unverändert und schreibt sein Ergebnis fest;
     * `PROCESS_STEP_SELECTION` nennt keine Folgeinstanz.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Folgeinstanz bleibt eindeutig`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val lockedEvent = version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)
        val oldKey = CanonicalJson.write(listOf("followUp", id.toString(), "assign"))
        val oldId = UUID.nameUUIDFromBytes("$tenant|$oldKey".toByteArray())
        val present = Record(rows.getValue(id.toString()).fields + mapOf(
            "instance_id" to RecordValue.Uuid(oldId),
            "start_key" to TypedValue.Text(StartKey.followUp(id, lockedEvent)),
            "status" to TypedValue.Text(ProcessKernel.COMPLETED),
            "follow_up_of" to ProcessInstances.encodeFollowUpOf(ProcessInstance.FollowUpOf(id, "assign")),
            "trigger_event_id" to RecordValue.Uuid(lockedEvent),
            "trigger_object_version" to TypedValue.Integer(2),
        ))
        rows[oldId.toString()] = present
        assertEquals(listOf(oldId), followUps(id).map { it.instanceId })

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(setOf(id.toString(), oldId.toString()), rows.keys)
        assertTrue(present === rows.getValue(oldId.toString()))
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(1, applied.size)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2),
            observed(),
        )
    }

    /**
     * Beide Kandidaten eines Schritts werden am selben Transaktionsobjekt ausgewertet, die des nächsten Schritts an
     * einem anderen.
     *
     * @spec SPEC-457 Nr. 5 a)
     */
    @Test
    fun `beide Kandidaten eines Schritts haben dieselbe Transaktion`() {
        steps = ZWEI_BEFEHLE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "x" to "2"), p3)
        val perStep = List(2) {
            evaluatedIn.clear()
            assertEquals(StepOutcome.STEPPED, stepAssign(id))
            assertEquals(setOf(1L, 2L), evaluatedIn.map { it.second }.toSet())
            evaluatedIn.map { it.first }
        }
        perStep.forEach { step -> step.forEach { assertSame(step.first(), it) } }
        assertNotSame(perStep[0].first(), perStep[1].first())
    }

    /**
     * Zwei Befehlsschritte derselben Elterninstanz wählen bei derselben gesperrten Version O wegen derselben
     * hinzugekommenen Identität: Der erste legt die Folgeinstanz an, `followUpOf` nennt ihn, und sein
     * `PROCESS_STEP_SELECTION` nennt ihre Kennung. Der zweite findet sie über ihren Anlageschlüssel, legt keine zweite
     * an, lässt ihre Herkunft, ihren Schlüssel und ihre Ereignisgrundlage unverändert, schreibt sein Ergebnis fest und
     * nennt keine Folgeinstanz. Die Elterninstanz endet.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `zweiter Befehlsschritt bei derselben gesperrten Version legt keine zweite Folgeinstanz an`() {
        steps = ZWEI_BEFEHLE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val lockedEvent = version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val followUp = followUps(id).single()
        val before = anlage(followUp.instanceId)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(followUp.instanceId), followUps(id).map { it.instanceId })
        assertEquals(before, anlage(followUp.instanceId))
        assertEquals(ProcessInstance.FollowUpOf(id, "first_cmd"), followUps(id).single().followUpOf)
        assertEquals(lockedEvent, followUp.triggerEventId)
        assertEquals(2, applied.size)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp.instanceId, step = "first_cmd") +
                executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                    step = "second_cmd"),
            observed(),
        )
    }

    /**
     * Ein O-Befehl, der eine hinzugekommene Identität betrifft, wählt ebenso O.
     *
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `hinzugekommene Identitaet im O-Befehl waehlt O`() {
        version(1, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "owner" to p1.identityId.toString()), p3)

        stepAssign(id)

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(p3.identityId.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
    }

    /**
     * Fehlt die Herkunft der Ereignisversion, endet der Schritt ohne Wiederholung in `FAILED`, ohne Wirkung; der Commit
     * von `FAILED` schreibt `PROCESS_STEP_SELECTION` mit `REJECTED`, `EVALUATION_ERROR`, `PROVENANCE_MISSING`, beiden
     * Versionen und ohne Kandidaten.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `fehlende Herkunft der Ereignisversion`() {
        version(1, mapOf("dept" to "berichte"))
        val id = started(1, p1)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        val missing = AuditProcessSelection("assign", AuditProcessSelection.Reason.PROVENANCE_MISSING, 1, 1)
        assertEquals(
            listOf(Triple("REJECTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null), missing)),
            observed(),
        )
        assertEquals(listOf("EVALUATION_ERROR"), selections().map { it.reasonCode })
    }

    /**
     * Fehlt die Herkunft einer relevanten Zwischenversion, endet der Schritt nach g).
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `fehlende Herkunft einer Zwischenversion`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()))

        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyList<CauseSet>(), prepared)
    }

    /** @spec SPEC-401 Nr. 4 g) Erforderlicher Feldbeleg beim endgültigen Anwenden */
    @Test
    fun `fehlender Feldbeleg beim Anwenden schreibt allein den Fehlerabschluss`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        applyFailure = CommandRejected("PROVENANCE_MISSING")
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        val selected = AuditProcessSelection("assign", AuditProcessSelection.Reason.PROVENANCE_MISSING, 1, 1)
        assertEquals(listOf(Triple("REJECTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null), selected)), observed())
        assertEquals(listOf("EVALUATION_ERROR"), selections().map { it.reasonCode })
    }

    /**
     * Eine relevante Version aus dieser Instanz ohne Positionsbeleg endet nach g).
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `eigene Schreibung ohne Positionsbeleg`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3, ownOf = id)

        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyList<CauseSet>(), prepared)
    }

    /**
     * Eine regulär gelöschte Ereignisversion folgt dem bisherigen `EVALUATION_ERROR`-Pfad: ein Versuch nach
     * `retryPolicy`, nicht endgültig.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `geloeschte Ereignisversion`() {
        version(1, mapOf("dept" to "berichte"), p1)
        version(2, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        versions.remove(1L)

        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
    }

    /**
     * Ein vorübergehender Lesefehler der Historie führt in den Wiederholungsweg ohne `FAILED`.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `voruebergehender Lesefehler wiederholt`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        historyMissing = true

        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
    }

    /**
     * Ein aufgezeichneter Befehl liefert sein erstes Ergebnis ohne Standwahl: kein Objekt wird gesperrt, nichts
     * vorbereitet.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `Replay ohne Standwahl`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        commands[CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:assign:0")] =
            CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")
        lockOrder.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertTrue("object" !in lockOrder)
    }

    /**
     * Der Schritt sperrt das auslösende Objekt vor der Instanz (SPEC-386 Nr. 6, SPEC-454 Nr. 11).
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Sperrfolge des Schritts`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val claimed = kernel.claim(tenant).single { it.instanceId == id }
        lockOrder.clear()

        kernel.step(claimed)

        assertEquals("object", lockOrder.first())
        assertTrue(lockOrder.indexOf("instance") > 0)
    }

    /**
     * Eine Instanz unter `ObjectChanged.v2` ohne Ereignisversion endet am frischen Befehl nach g): `FAILED` ohne
     * Vorbereitung, ohne `execute`, ohne Aufzeichnung und ohne Folgeinstanz; `PROCESS_STEP_SELECTION` mit `REJECTED`,
     * `EVALUATION_ERROR`, `PROVENANCE_MISSING`, ohne Versionen und ohne Kandidaten. Ein schon aufgezeichneter Befehl
     * derselben Lage liefert sein Ergebnis unverändert.
     *
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-401 Nr. 3 b) Instanz ohne Ereignisgrundlage folgt Nr. 4 g), nicht execute
     * @spec SPEC-124 Fehlende Ereignisgrundlage folgt SPEC-401 Nr. 4 g)
     */
    @Test
    fun `Instanz ohne Ereignisversion ohne Standwahl`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        dropEventVersion(id)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), executed)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id.toString()).fields["status"])
        assertEquals(emptyList<UUID>(), rows.values.map { ProcessInstances(records).decode(tenant, it) }
            .filter { it.followUpOf != null }.map { it.instanceId })
        val missing = AuditProcessSelection("assign", AuditProcessSelection.Reason.PROVENANCE_MISSING)
        assertEquals(
            listOf(Triple("REJECTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null), missing)),
            observed(),
        )
        assertEquals(listOf("EVALUATION_ERROR"), selections().map { it.reasonCode })

        val replayed = start(1, p1, correlation = "c-replay")
        assertEquals(StepOutcome.STEPPED, stepAssign(replayed))
        dropEventVersion(replayed)
        val key = CommandKey(tenant, CommandCaller.Process(replayed), "ProcessCommands.execute", "$replayed:assign:0")
        commands[key] = CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")
        assertEquals(StepOutcome.STEPPED, stepAssign(replayed))
        assertEquals(emptyList<Map<String, TypedValue>>(), executed)
        assertEquals(1, selections().size)
    }
}
