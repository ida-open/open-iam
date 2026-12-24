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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Wegwechsel und Rückwechselgrenze (SPEC-401 Nr. 4 e)) am Prozesskern aus [StandwahlFixture], überwiegend mit der
 * Definition [WEGE].
 *
 * @spec SPEC-401 Nr. 4 e)
 */
class ProcessWegwechselTest : StandwahlFixture() {
    /**
     * Wählt die Wahl N und führt N an `route` einen anderen Weg als den gelaufenen, schreibt der Commit den Wegwechsel
     * ohne Vorbereitung, Befehl und Ledger-Eintrag: Die Instanz steht am Ziel `o_cmd`, trägt das Regelergebnis von N
     * mit neuer `decisionId` und `processBasis`, `pathChanges` 1 und keinen Rückwechsel; `PROCESS_STEP_SELECTION` nennt
     * N, `FOREIGN_CHANGE` und den Branch. Der Zielbefehl läuft erst im nächsten Aufruf, mit den Urhebern von N und der
     * `commandId` `…:o_cmd:1`.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-124
     */
    @Test
    fun `Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest`() {
        steps = WEGE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val before = instance(id).results.single().decisionId
        version(2, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "o_cmd", ProcessKernel.RUNNING), wege(id))
        val result = instance(id).results.single()
        assertEquals("check" to false, result.stepId to result.matched)
        assertTrue(result.decisionId != before, "decisionId aus der Auswertung von N")
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 2, emptyList(), 2), result.processBasis)
        assertEquals(emptyList<ProcessInstance>(), followUps(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                step = "t_cmd", branch = "route"),
            observed(),
        )

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(OTHER.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        assertEquals(listOf("$id:o_cmd:1"), commands.keys.map { it.commandId })
        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "halt", ProcessKernel.RUNNING), wege(id))
    }

    /**
     * Haben O und N gleichen Weg und gleiche Felder und lief der Regelschritt auf einer Zwischenversion, weicht der
     * gelaufene Weg ab: O wirkt mit dem Wegwechsel nach `o_cmd` und dem Rückwechsel, und `PROCESS_STEP_SELECTION` nennt
     * `BRANCH_CHANGE` und den Branch.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Wegwechsel ohne Kandidatenabweichung nennt BRANCH_CHANGE`() {
        steps = WEGE
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        version(3, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 3)), "o_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.BRANCH_CHANGE, 3,
                step = "t_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Eine Instanz ohne `path_changes` gilt mit Wegwechselzahl 0: Ihr aufgezeichneter Befehl unter `…:assign:0` spielt
     * ab, ohne Vorbereitung.
     *
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 3 c)
     */
    @Test
    fun `Instanz ohne Wegwechselzahl spielt den Befehl unter 0 ab`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields - "path_changes")
        commands[CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:assign:0")] =
            CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
    }

    /**
     * Scheitert der Commit eines Wegwechsels mit Folgeanlage, bleibt nichts davon: keine Wegwechselzahl, kein
     * Rückwechsel, keine Folgeinstanz, kein Auswahl-Audit. Der nächste Lauf schreibt den Wechsel mit Zahl 1 und legt
     * die Folgeinstanz genau einmal an.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `zurueckgerollter Wegwechsel verbraucht keine Zahl`() {
        val id = rueckwechsel(failFirst = true)

        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2)), "o_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(1, followUps(id).size)
        assertEquals(1, selections().size)
    }

    /**
     * Rückwechsel N→O: Der gelaufene Weg ging an `route` nach `t_cmd`, der N-Befehl beträfe die hinzugekommene P2,
     * also wechselt O nach `o_cmd`. Derselbe Commit hält Zahl 1 und den Rückwechsel (`t_cmd`, gesperrte Version 2)
     * fest und legt die Folgeinstanz an. Am nächsten Aufruf wählte die Wahl N nach `t_cmd` zurück; der Zweig ist ohne
     * neue relevante Fremdänderung gesperrt, also wirkt O mit `RETURN_LIMIT`, obwohl `o_cmd` keine hinzugekommene
     * Identität betrifft. Die gesperrte Wiederwahl legt keine Folgeinstanz an; Zahl und Rückwechsel bleiben.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     * @spec SPEC-124
     */
    @Test
    fun `Rueckwechsel sperrt den N-Zweig bei unveraenderter Grundlage`() {
        val id = rueckwechsel()
        val returns = listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2))
        assertEquals(listOf(1L, returns, "o_cmd", ProcessKernel.RUNNING), wege(id))
        val followUp = followUps(id).single().instanceId
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp, step = "t_cmd", branch = "route"),
            observed(),
        )
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(OTHER.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        assertEquals(listOf(1L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(listOf(followUp), followUps(id).map { it.instanceId })
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.RETURN_LIMIT, 2,
                step = "o_cmd"),
            observed(),
        )
    }

    /**
     * Eine Fremdänderung an einem Attribut, das die Regel von `route` nicht liest, hebt die Grenze nicht auf.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `irrelevante Fremdaenderung hebt die Grenze nicht auf`() {
        val id = rueckwechsel()
        version(3, mapOf("dept" to "berichte", "other" to "y"), p3)
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.RETURN_LIMIT, 3,
                step = "o_cmd"),
            observed(),
        )
    }

    /**
     * Eine danach festgeschriebene Fremdänderung an `dept` öffnet den N-Zweig: N wirkt mit `FOREIGN_CHANGE` und
     * wechselt zurück nach `t_cmd`, Zahl 2; der Rückwechsel bleibt bis zum nächsten Wechsel nach O stehen.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `neue relevante Fremdaenderung oeffnet den N-Zweig`() {
        val id = rueckwechsel()
        version(3, mapOf("dept" to "vertrieb"), p3)
        version(4, mapOf("dept" to "berichte"), p3)
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(
            listOf(2L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2)), "t_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 4,
                step = "o_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Ein nach dem Wegwechsel erneut erreichter Schritt legt bei einer neueren gesperrten Version eine zweite
     * Folgeinstanz zu deren Ereignis an. Nach dem Rückwechsel (Folgeinstanz zum Ereignis von Version 2 an `t_cmd`)
     * öffnet eine relevante Fremdänderung (Versionen 3 und 4) den N-Zweig zurück nach `t_cmd`. Dort beträfe der
     * N-Befehl die hinzugekommene P2 weiter; O wirkt und wechselt nach `o_cmd`, und derselbe Commit legt die
     * Folgeinstanz zum Ereignis von Version 4 an, mit `followUpOf` an `t_cmd`. Herkunft, Schlüssel und
     * Ereignisgrundlage der ersten bleiben unverändert.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `erneut erreichter Schritt legt bei neuerer Version eine zweite Folgeinstanz an`() {
        val id = rueckwechsel()
        val first = followUps(id).single()
        val firstBefore = anlage(first.instanceId)
        version(3, mapOf("dept" to "vertrieb"), p3)
        val v4 = version(4, mapOf("dept" to "berichte"), p3)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals("t_cmd", instance(id).currentStep)
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(2, followUps(id).size)
        val second = followUps(id).single { it.instanceId != first.instanceId }
        assertEquals(firstBefore, anlage(first.instanceId))
        assertEquals(v4, second.triggerEventId)
        assertEquals(4L, second.triggerObjectVersion)
        assertEquals(ProcessInstance.FollowUpOf(id, "t_cmd"), second.followUpOf)
        assertEquals(TypedValue.Text(CanonicalJson.write(listOf("followUp", id.toString(), v4.toString()))),
            rows.getValue(second.instanceId.toString()).fields["start_key"])
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 4,
                second.instanceId, step = "t_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Wie der Schritt `revoke` des Referenzpakets: P1 setzt `vertrieb` (Ereignis), P2 setzt `berichte`. An `t_cmd`
     * beträfe der N-Befehl die hinzugekommene P2; O wirkt, wechselt nach `r_cmd` und legt die Folgeinstanz zum Ereignis
     * von Version 2 an. Auch `r_cmd` nennt P2 und wirkt mit O bei derselben gesperrten Version: Er findet die
     * Folgeinstanz über ihren Anlageschlüssel, legt keine zweite an, und sein `PROCESS_STEP_SELECTION` nennt keine.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Befehl nach dem Wegwechsel legt bei derselben Version keine zweite Folgeinstanz an`() {
        steps = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_cmd", "otherwise": "r_cmd"},
          ${befehlsschritt("t_cmd", "halt")}, ${befehlsschritt("r_cmd", "halt")},
          {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p2)
        val id = started(1, p1)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val followUp = followUps(id).single()
        val before = anlage(followUp.instanceId)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(followUp.instanceId), followUps(id).map { it.instanceId })
        assertEquals(before, anlage(followUp.instanceId))
        assertEquals(ProcessInstance.FollowUpOf(id, "t_cmd"), followUp.followUpOf)
        assertEquals(listOf(1L, "halt"), wege(id).let { listOf(it[0], it[2]) })
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp.instanceId, step = "t_cmd", branch = "route") +
                executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                    step = "r_cmd"),
            observed(),
        )
    }

    /**
     * Ein Rückwechsel an einem anderen Branch oder mit einem anderen verlassenen Ziel sperrt den N-Zweig an `route`
     * nicht: N wirkt mit `FOREIGN_CHANGE` und wechselt nach `t_cmd`.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Grenze gilt je Branch und Ziel`() {
        for (entry in listOf(ProcessInstance.BranchReturn("anderer", "t_cmd", 2),
            ProcessInstance.BranchReturn("route", "halt", 2))) {
            rows.clear()
            versions.clear()
            appended.clear()
            val id = rueckwechsel()
            rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
                ("branch_returns" to ProcessInstances.encodeBranchReturns(listOf(entry))))
            appended.clear()

            assertEquals(StepOutcome.STEPPED, stepAssign(id), entry.toString())

            assertEquals("t_cmd", instance(id).currentStep, entry.toString())
            assertEquals(
                executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                    step = "o_cmd", branch = "route"),
                observed(),
                entry.toString(),
            )
        }
    }

    /**
     * Nach dem Rückwechsel und dem Befehl unter `RETURN_LIMIT` spielt ein erneuter Lauf desselben Schritts den
     * aufgezeichneten Befehl `…:o_cmd:1` ab: keine Vorbereitung, kein Auswahl-Audit, Zahl und Rückwechsel unverändert.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Replay nach Rueckwechsel bleibt bei O`() {
        val id = rueckwechsel()
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val returns = instance(id).branchReturns
        prepared.clear()
        appended.clear()
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields + mapOf(
            "current_step" to TypedValue.Text("o_cmd"), "wait_until" to null,
            "next_run_at" to RecordValue.DateTime(now),
        ))

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<AuditEventDraft>(), selections())
        assertEquals(listOf(1L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(listOf("$id:o_cmd:1"), commands.keys.map { it.commandId })
    }

    /**
     * Endet der Weg von N an `route` in `END`, schreibt der Wegwechsel den Abschluss ohne Vorbereitung, Befehl und
     * Ledger-Eintrag: Die Instanz ist `COMPLETED`, trägt das Regelergebnis von N mit `processBasis` und `pathChanges`
     * 1; `PROCESS_STEP_SELECTION` nennt N, `FOREIGN_CHANGE` und den Branch.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Wegwechsel zu N endet ohne Befehl`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(
            listOf(1L, emptyList<ProcessInstance.BranchReturn>(), ProcessDefinition.END, ProcessKernel.COMPLETED),
            wege(id),
        )
        val result = instance(id).results.single()
        assertEquals("check" to false, result.stepId to result.matched)
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 2, emptyList(), 2), result.processBasis)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                branch = "route"),
            observed(),
        )
    }

    /**
     * Wertet N hinter dem abweichenden Branch eine weitere Regel aus (`o_rule`), trägt der Wegwechsel allein die
     * Regelergebnisse von N vor dem Branch: Die Instanz steht an `o_rule` mit dem Ergebnis von `check`; das
     * vorausgewertete Ergebnis von `o_rule` und das gelaufene von `t_rule` fehlen.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 3 a)
     */
    @Test
    fun `Wegwechsel traegt allein die Regelergebnisse vor dem Branch`() {
        steps = WEGE_REGELN
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals("t_cmd", instance(id).currentStep)
        version(2, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "o_rule", ProcessKernel.RUNNING), wege(id))
        val result = instance(id).results.single()
        assertEquals("check" to false, result.stepId to result.matched)
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 2, emptyList(), 2), result.processBasis)
    }

    /**
     * Die Grenze hebt allein eine Fremdänderung an einem Attribut auf, das die Regel des Branch liest. Nach dem
     * Rückwechsel an `route` ändert P3 `role`, das N hinter dem Branch in `t_rule` liest, nicht aber `check`: O wirkt
     * an `o_cmd` mit `RETURN_LIMIT`.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Fremdaenderung ausserhalb der Branch-Regel haelt die Grenze`() {
        steps = WEGE_REGELN
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p2)
        val id = started(1, p1)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val returns = listOf(ProcessInstance.BranchReturn("route", "t_rule", 2))
        assertEquals(listOf(1L, returns, "o_rule", ProcessKernel.RUNNING), wege(id))
        version(3, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        prepared.clear()
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(listOf(1L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.RETURN_LIMIT, 3,
                step = "o_cmd"),
            observed(),
        )
    }

    /**
     * Nimmt der gelaufene Weg an `route` schon das Ziel, das `branchReturns` als verlassen nennt, sperrt der Eintrag
     * N nicht: N wirkt an `t_cmd` mit `FOREIGN_CHANGE` ohne Wegwechsel.
     *
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Grenze greift nicht auf dem Weg, den der Lauf schon nimmt`() {
        steps = WEGE
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        val returns = listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2))
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
            ("branch_returns" to ProcessInstances.encodeBranchReturns(returns)))

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(listOf(0L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                step = "t_cmd"),
            observed(),
        )
    }

    /**
     * Die Grenze zählt die Versionen nach der dort gesperrten bis einschließlich der jetzt gesperrten: Nennt der
     * Rückwechsel Version 1, öffnet die Änderung an `dept` in Version 2 den N-Zweig.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Grenze rechnet die Versionen bis zur gesperrten`() {
        val id = rueckwechsel()
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
            ("branch_returns" to ProcessInstances.encodeBranchReturns(
                listOf(ProcessInstance.BranchReturn("route", "t_cmd", 1)))))
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals("t_cmd", instance(id).currentStep)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                step = "o_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Ein `END_ASSIGNMENT` im Wegwechsel beendet nichts: Der Schritt beginnt mit erhöhender Sperre des Rechtezählers,
     * verwirft den Versuch und schreibt den Wegwechsel unter geteilter Sperre.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Wegwechsel an END_ASSIGNMENT erhoeht den Rechtezaehler nicht`() {
        steps = WEGE_ENDE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "vertrieb"), p3)
        rightsModes.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(CounterMode.SHARED, CounterMode.ADVANCE, CounterMode.SHARED), rightsModes)
        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "o_cmd", ProcessKernel.RUNNING), wege(id))
        assertEquals(1, selections().size)
    }

    /**
     * Die Abweisung von N führt auf den Weg von O, der wieder über `meldung` läuft: Jede festgeschriebene Ausführung
     * erzeugt ein eigenes Ereignis.
     *
     * @spec SPEC-462 Nr. 1 erneut erreichter EMIT_EVENT
     * @spec SPEC-465 Nr. 5
     */
    @Test
    fun `erneut erreichtes EMIT_EVENT erzeugt ein weiteres Ereignis`() {
        steps = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "route", "type": "BRANCH", "on": "check", "then": "meldung", "otherwise": "o_rule"},
          {"stepId": "o_rule", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "meldung", "type": "EMIT_EVENT", "eventType": "Gemeldet.v1"}, ${befehlsschritt("t_cmd")}]"""
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        blocked += "p3"
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals("t_cmd" to 1, instance(id).currentStep to emitted.size)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals("o_rule" to 1L, instance(id).let { it.currentStep to it.pathChanges })
        repeat(2) { assertEquals(StepOutcome.STEPPED, stepAssign(id)) }

        assertEquals("t_cmd", instance(id).currentStep)
        assertEquals(2, emitted.map { it.eventId }.toSet().size)
    }

    /**
     * Aufbau des Rückwechsels mit [WEGE]: P1 setzt `vertrieb` (Ereignis), P2 setzt `berichte`, der Regelschritt läuft
     * danach; der Schritt `t_cmd` wechselt nach O. Mit [failFirst] scheitert der erste Commit am Auswahl-Audit; der
     * Fall prüft dann den Stand dazwischen und lässt den Schritt erneut laufen.
     */
    private fun rueckwechsel(failFirst: Boolean = false): UUID {
        steps = WEGE
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p2)
        val id = started(1, p1)
        if (failFirst) {
            selectionFailure = true
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(listOf(0L, emptyList<ProcessInstance.BranchReturn>(), "t_cmd", ProcessKernel.RUNNING),
                wege(id))
            assertEquals(emptyList<ProcessInstance>(), followUps(id))
            assertEquals(emptyList<AuditEventDraft>(), selections())
            rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
                ("next_run_at" to RecordValue.DateTime(now)))
        }
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        return id
    }
}
