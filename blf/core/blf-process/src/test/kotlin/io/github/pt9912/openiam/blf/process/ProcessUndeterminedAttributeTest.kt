package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Getrennte Fehler und Entscheidungskennungen am Ereignis, am gespeicherten und am gesperrten Stand. */
abstract class UndeterminedAttributeInputs : OriginalStateFixture() {
    protected val o = ProcessDecisionBasis(ProcessDecisionBasis.Candidate.O, 1, emptyList(), 2)

    /** Fehler jeder Kandidatenauswertung am gesperrten Stand. */
    protected var lockedFailure: RuntimeException? = null

    /** Fehler der Auswertung am gespeicherten Objekt. */
    protected var storedFailure: RuntimeException? = null

    /** Fehler der Auswertung des Schritts am Stand des Ereignisses. */
    protected var eventFailure: Pair<String, RuntimeException>? = null

    /** `decisionId` der letzten Auswertung je Schritt und Version; am gespeicherten Objekt steht 0 als Version. */
    protected val decisions = mutableMapOf<Pair<String, Long>, UUID?>()

    protected val writtenContexts = mutableListOf<ProcessCommandContext>()

    /** Läuft beim Anwenden jedes Befehls. */
    protected var onApply: () -> Unit = {}

    override fun candidateInputs(step: StepRef, candidate: CandidateSubject, results: Map<String, Boolean>): CandidateStepInputs {
        if (candidate.inputObjectVersion == latest().version) lockedFailure?.let { throw it }
        eventFailure?.takeIf { step.stepId == it.first && candidate.inputObjectVersion == 1L }?.let { throw it.second }
        return super.candidateInputs(step, candidate, results)
            .also { decisions[step.stepId to candidate.inputObjectVersion] = it.result.decisionId }
    }

    override fun currentInputs(step: StepRef): StepInputs {
        storedFailure?.let { throw it }
        return super.currentInputs(step).also { decisions[step.stepId to 0L] = it.decisionId }
    }

    override fun currentReads(step: StepRef) = candidateReads(step, latest().version)

    override fun written(
        context: ProcessCommandContext, fields: Map<String, ObjectValue>, provenance: List<ProcessFieldProvenance>,
    ) = super.written(context, fields, provenance).also {
        writtenContexts += context
        onApply()
    }

    /** Version mit [properties]; `?` ist der unbestimmte Wert. Ohne [by] fehlt der Herkunftsbeleg. */
    protected fun state(version: Long, vararg properties: Pair<String, String>, by: ActorRecord? = p2) {
        version(version, properties.toMap(), *listOfNotNull(by).toTypedArray())
        val row = versions.getValue(version)
        val values = row.instance.properties.mapValues { (_, value) ->
            if (value == TypedValue.Text("?")) UndeterminedValue else value
        }
        versions[version] = ObjectVersionWithProvenance(row.instance.copy(properties = values), row.provenance)
    }

    /** Anlage der Instanz aus Version 1, die [p1] mit [properties] schrieb. */
    protected fun event(vararg properties: Pair<String, String>): UUID {
        state(1, *properties, by = p1)
        return start(1, p1, correlation = "c-1")
    }
}

/**
 * Ein Prozess beendet eine Rolle, wenn das berechnete Attribut `k` beim Ereignis „nein“ ist; danach ist `k` am
 * gesperrten Stand unbestimmt. Der Entzug wirkt dann aus dem Stand des Ereignisses, am fälligen Befehl und am fälligen
 * `EVALUATE_RULE`. V8 prüft auch andere Fehler. `?` steht in den Versionen für den unbestimmten Wert.
 * Die betroffene Person ist das auslösende Objekt und trägt [p2]; [p3] ist ein Dritter.
 *
 * @spec SPEC-401 Nr. 4 Geltung und Grenzen der Standwahl am Prozessschritt
 */
class ProcessUndeterminedAttributeTest : UndeterminedAttributeInputs() {

    private fun reads(vararg steps: Pair<String, String>) {
        conditions = steps.associate { (step, attribute) -> step to equal(attribute, "ja") }
    }

    private fun revoke(command: String = END, next: String? = null, roleField: String = lit("$role")) =
        assign("entzug", attr("${'$'}id"), roleField, command, next)

    private fun simple(command: String = END) {
        steps = "[${rule("pruefen")}, ${branch("pruefen", "END", "entzug")}, ${revoke(command)}]"
        reads("pruefen" to "k")
    }

    /** Der nächste Versuch ist sofort fällig. */
    private fun due(id: UUID) = store(id, "next_run_at" to RecordValue.DateTime(now))

    /** Die Frist des Warteschritts von [id] läuft ab. */
    private fun elapse(id: UUID) {
        store(id, "next_run_at" to RecordValue.DateTime(now), "wait_until" to RecordValue.DateTime(now))
        release(id)
    }

    /** Das Ereignis, auf das der Warteschritt von [id] wartet, trifft ein und ist verarbeitet. */
    private fun arrive(id: UUID) {
        kernel.process(object : Transaction { override val scope = TransactionScope.Tenant(tenant) }, tenant,
            Events.entry("RoleAssignmentChanged.v1", subject, mapOf("identityId" to "$subject"), "c-1", now))
        release(id)
    }

    /** Die Aufnahme setzt [id] hinter ihren Warteschritt; der nächste Schritt ist sofort fällig. */
    private fun release(id: UUID) {
        kernel.claim(tenant)
        store(id, "lease_until" to null, "next_run_at" to RecordValue.DateTime(now), "step_attempts" to
            TypedValue.Integer(0))
    }

    private fun result(id: UUID, step: String) = instance(id).results.single { it.stepId == step }

    private fun assertRevoked(role: UUID = this.role) = assertEquals(
        listOf(mapOf("identityId" to TypedValue.Text("$subject"), "roleId" to TypedValue.Text("$role"))), applied,
    )

    /** Ein gezählter Versuch ohne Wirkung, ohne Auswahl und mit unverändertem Weg und Resultat. */
    private fun assertFailedAttempt(id: UUID, label: String = "") {
        val before = instance(id)
        assertEquals(StepOutcome.RETRY, stepAssign(id), label)
        val after = instance(id)
        assertEquals(before.stepAttempts + 1, after.stepAttempts, label)
        assertEquals(listOf(before.currentStep, before.results, 0L), listOf(after.currentStep, after.results,
            after.pathChanges), label)
        assertNoEffect(id, label)
    }

    private fun assertNoEffect(id: UUID, label: String = "") {
        assertEquals(emptyList<Map<String, ObjectValue>>(), applied, label)
        assertEquals(emptyList<ProcessInstance>(), followUps(id), label)
        assertEquals(emptyList<Any>(), selections().filter { it.outcome == "EXECUTED" }, label)
    }

    private fun assertProvenanceMissing(id: UUID, step: String, label: String) {
        assertEquals(StepOutcome.FAILED, stepAssign(id), label)
        assertEquals(ProcessKernel.FAILED, instance(id).status, label)
        assertEquals(listOf(step to Reason.PROVENANCE_MISSING),
            selections().map { it.processSelection!!.stepId to it.processSelection!!.basisReason }, label)
        assertNoEffect(id, label)
    }

    /** Jeder Fall läuft in einer eigenen Welt. */
    private fun <T> each(cases: Iterable<T>, run: ProcessUndeterminedAttributeTest.(T) -> Unit) =
        cases.forEach { ProcessUndeterminedAttributeTest().run(it) }

    /**
     * V1: Der Befehl ist fällig, danach wird `k` unbestimmt. Der Befehl wirkt einmal mit den Urhebern von O und ohne
     * gescheiterten Versuch; das Resultat trägt O als Grundlage.
     *
     * @spec SPEC-401 Nr. 4 h) neuntens
     * @spec SPEC-340 Nr. 7 a)
     */
    @Test
    fun `fälliger Entzug wirkt aus dem Stand des Ereignisses`() = each(listOf(END, DELETE)) { command ->
        simple(command)
        val id = event("k" to "nein")
        steps(id)
        state(2, "k" to "?", by = p3)
        steps(id)
        assertRevoked()
        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(ProcessKernel.COMPLETED to 0L, instance(id).let { it.status to it.stepAttempts })
        assertEquals(false to o, result(id, "pruefen").let { it.matched to it.processBasis })
        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))
        assertEquals(executedSelection(id, ProcessDecisionBasis.Candidate.O, Reason.UNDETERMINED_ATTRIBUTE, 2,
            step = "entzug"), observed())
    }

    /**
     * V2: `k` ist schon unbestimmt, wenn der `EVALUATE_RULE` fällig ist. Er hält das Resultat von O mit `decisionId`,
     * Grundlage und den gelesenen Urhebern. Der Befehl danach wertet neu aus und übergibt die neue Entscheidung.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) und b) Regelschritt ohne Treffer am Entzug
     * @spec SPEC-401 Nr. 3 a), Nr. 4 a) (7) Entscheidung des erneut ausgewerteten Ereignisstands am Handler
     * @spec SPEC-124
     * @spec SPEC-462 Nr. 3
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `fälliger Regelschritt hält das Resultat des Ereignisstands`() {
        simple()
        readBy = { step, _ -> causes(p3).takeIf { step == "pruefen" } }
        val id = event("k" to "nein")
        state(2, "k" to "?", by = p3)
        lockOrder.clear()
        steps(id)
        val held = result(id, "pruefen")
        assertEquals(
            Triple(false, o, ResultCauses.Known(causes(p3))), Triple(held.matched, held.processBasis, held.causes),
        )
        assertEquals(checkNotNull(decisions["pruefen" to 1L]), held.decisionId, "Kennung der Auswertung auf O")
        assertEquals("entzug" to 0L, instance(id).let { it.currentStep to it.stepAttempts })
        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(executedSelection(id, ProcessDecisionBasis.Candidate.O, Reason.UNDETERMINED_ATTRIBUTE, 2,
            step = "pruefen"), observed())
        assertEquals(listOf("instance", "object", "instance", "instance"), lockOrder)
        steps(id)
        assertRevoked()
        val selected = checkNotNull(result(id, "pruefen").decisionId)
        assertTrue(held.decisionId != selected, "der Befehl wertet die Regel neu aus")
        assertEquals(decisions["pruefen" to 1L], selected)
        val context = writtenContexts.single()
        val current = instance(id)
        assertEquals(selected, context.decisionId)
        assertEquals(listOf(AuditEvaluation(current.packageId, current.definitionVersion, selected, emptyList())),
            context.evaluations)
    }

    /** V2: Eine frühere Regel ergab auf N „ja“; ein `BRANCH` hinter dem fälligen Regelschritt liest sie erst danach. */
    @Test
    fun `Regelschritt hält auch die früheren Resultate des Ereignisstands`() {
        steps = "[${rule("vorher")}, ${rule("pruefen")}, ${branch("vorher", "END", "entzug")}, ${revoke()}]"
        reads("vorher" to "d", "pruefen" to "k")
        val id = event("d" to "nein", "k" to "nein")
        state(2, "d" to "ja", "k" to "nein", by = p3)
        steps(id)
        assertEquals(true, result(id, "vorher").matched)
        state(3, "d" to "ja", "k" to "?", by = p3)
        steps(id)
        val basis = o.copy(lockedObjectVersion = 3)
        assertEquals(listOf(false to basis, false to basis),
            listOf("vorher", "pruefen").map { step -> result(id, step).let { it.matched to it.processBasis } })
        assertEquals("entzug", instance(id).currentStep)
    }

    /**
     * V3: Ein Dritter führte N auf den Zweig `t_…`, danach wird `k` unbestimmt. Vom fälligen Befehl und vom fälligen
     * Regelschritt aus wechselt der Weg auf den Zweig von O; dort liest eine weitere Regel `k`, es folgt ein
     * Warteschritt, auf eine Frist oder auf ein Ereignis, dahinter der Entzug.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-123 Auswahl eines Prozessschritts
     */
    @Test
    fun `Wegwechsel führt über Regel und Warteschritt zum Entzug`() = each(listOf(
        "t_befehl" to timer("warten"), "t_regel" to timer("warten"),
        "t_befehl" to waitForEvent("warten"), "t_regel" to waitForEvent("warten"),
    )) { (target, waiting) ->
        steps = """[${rule("pruefen")}, ${branch("pruefen", target, "erneut")},
            ${rule("t_regel", "t_befehl")}, ${assign("t_befehl", attr("${'$'}id"), lit("$otherRole"), next = "ende")},
            ${rule("erneut", "warten")}, $waiting, ${rule("danach")},
            ${branch("danach", "ende", "entzug", "weg2")}, ${revoke()}, ${timer("ende")}]"""
        reads("pruefen" to "k", "t_regel" to "k", "erneut" to "k", "danach" to "k")
        val id = event("k" to "nein")
        state(2, "k" to "ja", by = p3)
        steps(id)
        assertEquals(target, instance(id).currentStep)
        state(3, "k" to "?", by = p3)
        steps(id)
        val returned = listOf(ProcessInstance.BranchReturn("weg", target, 3))
        assertEquals(listOf(1L, returned, "erneut", ProcessKernel.RUNNING), wege(id), target)
        assertEquals(listOf("pruefen" to o.copy(lockedObjectVersion = 3)),
            instance(id).results.map { it.stepId to it.processBasis }, target)
        assertEquals(executedSelection(id, ProcessDecisionBasis.Candidate.O, Reason.UNDETERMINED_ATTRIBUTE, 3,
            step = target, branch = "weg"), observed(), target)
        assertEquals(emptyList<CauseSet>(), prepared)
        steps(id)
        assertEquals("warten", instance(id).currentStep)
        if (waiting == timer("warten")) elapse(id) else arrive(id)
        assertEquals("danach", instance(id).currentStep)
        steps(id, 2)
        assertRevoked()
        assertEquals(
            listOf(Reason.UNDETERMINED_ATTRIBUTE), selections().map { it.processSelection!!.basisReason }.distinct(),
        )
        assertEquals("ende", instance(id).currentStep)
    }

    /** V3: Hinter dem Entzug scheitert eine Regel am Stand des Ereignisses, wegen `m` oder sonst; er wirkt trotzdem. */
    @Test
    fun `der Weg des Ereignisstands endet am nächsten Befehl`() = each(listOf(
        "t_befehl" to true, "t_befehl" to false, "t_regel" to true, "t_regel" to false,
    )) { (target, undetermined) ->
        if (!undetermined) eventFailure = "spaeter" to BlfException(ErrorCode.EVALUATION_ERROR)
        steps = """[${rule("pruefen")}, ${branch("pruefen", target, "entzug")},
            ${rule("t_regel", "t_befehl")},
            ${assign("t_befehl", attr("${'$'}id"), lit("$otherRole"), next = "spaeter")},
            ${revoke(next = "spaeter")}, ${rule("spaeter")}, ${timer("ende")}]"""
        reads("pruefen" to "k", "t_regel" to "k", "spaeter" to "m")
        val m = if (undetermined) "?" else "nein"
        val id = event("k" to "nein", "m" to m)
        state(2, "k" to "ja", "m" to m, by = p3)
        steps(id)
        state(3, "k" to "?", "m" to "nein", by = p3)
        steps(id)
        assertEquals("entzug", instance(id).currentStep, target)
        steps(id)
        assertRevoked()
    }

    /**
     * V4: O führt zu einer Zuweisung, einer Änderung oder zum Ende; je Lauf ist der Regelschritt oder der Befehl
     * fällig. Der Versuch zählt, nach dem letzten endet die Instanz, und nichts wirkt.
     *
     * @spec SPEC-340 Nr. 3 d) (4)
     */
    @Test
    fun `ohne Entzug auf dem Weg des Ereignisstands bleibt es beim gescheiterten Versuch`() {
        val targets = listOf(
            assign("ziel", attr("${'$'}id"), lit("$role")), update("ziel", "label" to lit("neu")), null,
        )
        each(targets.flatMap { listOf(it to true, it to false) }) { (command, atRule) ->
            val label = "$command $atRule"
            steps = """[${rule("pruefen")}, ${branch("pruefen", "entzug", if (command == null) "END" else "ziel")},
                ${revoke(next = "END")}${command?.let { ", $it" }.orEmpty()}]"""
            reads("pruefen" to "k")
            val id = event("k" to "nein")
            if (!atRule) {
                if (command == null) state(2, "k" to "ja", by = p3)
                steps(id)
            }
            state(3L.takeIf { !atRule && command == null } ?: 2, "k" to "?", by = p3)
            assertFailedAttempt(id, label)
            repeat(20) {
                if (instance(id).status == ProcessKernel.RUNNING) {
                    due(id)
                    stepAssign(id)
                }
            }
            assertEquals(ProcessKernel.FAILED, instance(id).status, label)
            assertNoEffect(id, label)
        }
    }

    /**
     * V4: Der Entzug steht auf dem Weg von O erst hinter einem anderen Befehl. Der nächste Befehl zählt: Je
     * Regelschritt und Befehl scheitert der Versuch, und weder jener Befehl noch der Entzug wirkt.
     */
    @Test
    fun `ein Entzug hinter einem anderen Befehl wirkt nicht`() {
        val targets = listOf(assign("ziel", attr("${'$'}id"), lit("$otherRole"), next = "entzug"),
            update("ziel", "label" to lit("neu"), next = "entzug"))
        each(targets.flatMap { listOf(it to true, it to false) }) { (command, atRule) ->
            steps = "[${rule("pruefen")}, ${branch("pruefen", "END", "ziel")}, $command, ${revoke()}]"
            reads("pruefen" to "k")
            val id = event("k" to "nein")
            if (!atRule) steps(id)
            state(2, "k" to "?", by = p3)
            assertFailedAttempt(id, "$command $atRule")
            assertEquals(if (atRule) "pruefen" else "ziel", instance(id).currentStep)
        }
    }

    /** V5: `k` war schon beim Ereignis unbestimmt, oder die Regel liest `k` über eine Relation. */
    @Test
    fun `ein auch beim Ereignis unbestimmtes Attribut ergibt keinen Entzug`() =
        each(listOf(true to true, true to false, false to true, false to false)) { (own, atRule) ->
            simple()
            var linked: ObjectValue = TypedValue.Text("nein")
            if (!own) {
                conditions = mapOf("pruefen" to Expr.Call("eq", listOf(
                    Expr.Attr("k", listOf("ref")), Expr.Literal(AttributeType.TEXT, TypedValue.Text("ja")),
                )))
                reached = mapOf("ref" to { listOf(ObjectInstance(tenant, OTHER, UNIT, "1", 1, mapOf("k" to linked))) })
            }
            val id = event("k" to if (own) "?" else "nein")
            if (!atRule) {
                state(2, "k" to "nein", by = p3)
                steps(id)
            }
            state(3L.takeIf { !atRule } ?: 2, "k" to if (own) "?" else "nein", by = p3)
            linked = UndeterminedValue
            assertFailedAttempt(id, "$own $atRule")
        }

    /**
     * V5: `k` war schon beim Ereignis unbestimmt, und der gesperrte Stand scheitert aus eigenem Grund oder seine
     * Änderung an `k` trägt keinen Beleg: Der Fehler des Ereignisstands gilt, der Versuch zählt.
     */
    @Test
    fun `der Fehler des Ereignisstands geht dem des gesperrten vor`() = each(listOf(true, false)) { fails ->
        simple()
        val id = event("k" to "?")
        state(2, "k" to "nein", by = p3)
        steps(id)
        state(3, "k" to "ja", by = if (fails) p3 else null)
        if (fails) lockedFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        assertFailedAttempt(id, "$fails")
    }

    /**
     * V6: Die Regel gilt allein mit leerer Liste `originalState`. Ohne Liste geht sie auch am Regelschritt der Prüfung
     * der Herkunft vor.
     *
     * @spec SPEC-401 Nr. 4 a) (6)
     */
    @Test
    fun `ohne leere Liste bleibt es beim gescheiterten Versuch`() {
        val entry = OriginalStateEntry("x:schreiben:0", "label", 1, OriginalValue.Version(1), NO_ACTOR)
        each(listOf(null to true, null to false, entry to true, entry to false)) { (listed, atRule) ->
            simple()
            val id = event("k" to "nein", "label" to "alt")
            if (listed == null) store(id, "original_state" to null) else storeEntries(id, listOf(listed))
            if (!atRule) steps(id)
            state(2, "k" to "?", "label" to "alt", by = p3)
            assertFailedAttempt(id, "$listed $atRule")
        }
        simple()
        val id = event("k" to "nein")
        store(id, "original_state" to null)
        state(1, "k" to "nein", by = null)
        state(2, "k" to "?", by = p3)
        assertFailedAttempt(id, "ohne Liste und Herkunft")
    }

    /** V6: Ein anderer Auslöser als `ObjectChanged.v2` hat keine Ereignisversion. */
    @Test
    fun `Regelschritt eines anderen Auslösers bleibt ohne Wahl`() {
        trigger = """{"eventType": "RoleAssignmentChanged.v1", "typeId": "identity"}"""
        simple()
        state(1, "k" to "?", by = p1)
        kernel.start(object : Transaction { override val scope = TransactionScope.Tenant(tenant) }, tenant,
            Events.entry("RoleAssignmentChanged.v1", subject, mapOf("identityId" to "$subject"), "c-1", now))
        assertFailedAttempt(ProcessInstances(records).decode(tenant, rows.values.single()).instanceId)
    }

    /** V7: Ein Feld des Entzugs liest das unbestimmte Attribut selbst; es gilt der Wert der Ereignisversion. */
    @Test
    fun `unmittelbar gelesenes Attribut trägt den Wert des Ereignisses`() {
        steps = "[${revoke(roleField = attr("role"))}]"
        val id = event("role" to "$otherRole")
        state(2, "role" to "?", by = p3)
        steps(id)
        assertRevoked(otherRole)
    }

    /**
     * V7: Ein Feld `properties` von N trägt den unbestimmten Wert. N wirkt nicht: Der Versuch scheitert vor der
     * Vorbereitung, und führt O auf den Zweig mit dem Entzug, wechselt der Weg.
     *
     * @spec SPEC-401 Nr. 1 e) (5)
     */
    @Test
    fun `unbestimmter Wert in einem Feld von properties ergibt keinen Befehl`() {
        steps = "[${update("schreiben", "label" to attr("k"))}]"
        val id = event("k" to "nein")
        state(2, "k" to "?", by = p3)
        assertFailedAttempt(id)
        assertEquals(emptyList<CauseSet>(), prepared)
        each(listOf(Unit)) {
            steps = """[${rule("pruefen")}, ${branch("pruefen", "schreiben", "entzug")},
                ${update("schreiben", "label" to attr("k"), next = "END")}, ${revoke()}]"""
            reads("pruefen" to "d")
            val other = event("d" to "nein", "k" to "alt")
            state(2, "d" to "ja", "k" to "alt", by = p3)
            steps(other)
            state(3, "d" to "ja", "k" to "?", by = p3)
            steps(other)
            assertEquals("entzug" to 1L, instance(other).let { it.currentStep to it.pathChanges })
            assertEquals(emptyList<CauseSet>(), prepared)
        }
    }

    /**
     * V8: N scheitert ohne unbestimmtes Attribut, am Befehl und am Regelschritt, auch mit dem Code des unbestimmten.
     * Der Entzug auf O bleibt aus. Ein Ausfall der Policy oder der Pseudonymisierung zählt keinen Versuch.
     */
    @Test
    fun `ein anderer Fehler des gesperrten Stands bleibt ohne Entzug`() {
        val codes = listOf(ErrorCode.EVALUATION_BASIS_DORMANT,
            ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE)
        each(codes.flatMap { listOf(it to true, it to false) }) { (code, atRule) ->
            simple()
            val id = event("k" to "nein")
            if (!atRule) steps(id)
            state(2, "k" to "ja", by = p3)
            if (atRule) storedFailure = BlfException(code) else lockedFailure = BlfException(code)
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            val deferred = code in setOf(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE)
            assertEquals(if (deferred) 0L to 1L else 1L to 0L,
                instance(id).let { it.stepAttempts to it.stepDeferrals }, "$code")
            assertNoEffect(id, "$code $atRule")
        }
    }

    /**
     * V8 und R4. Erst der Fehler unter der Sperre führt mit O weiter. Eine fehlerhafte Auswertung auch auf O
     * lässt den Versuch scheitern.
     * @spec SPEC-401 Nr. 4 k) (1), (3), (4)
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-462 Nr. 3 und Nr. 4
     * @spec LH-FA-04
     */
    @Test
    fun `Auswertungsfehler unter der Sperre führen mit dem belegten Entzug weiter`() {
        val codes = listOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED)
        each(codes.flatMap { listOf(it to true, it to false) }) { (code, both) ->
            simple()
            ruleCondition = call("eq", attr("k"), lit("ja"))
            val id = event("k" to "nein")
            state(2, "k" to "ja", by = p3)
            storedFailure = BlfException(code)
            lockedFailure = BlfException(code)
            if (both) {
                eventFailure = "pruefen" to BlfException(code)
                assertFailedAttempt(id)
            } else {
                steps(id)
                val held = result(id, "pruefen")
                assertEquals(checkNotNull(decisions["pruefen" to 1L]), held.decisionId)
                assertEquals(o, held.processBasis)
                assertEquals(ResultCauses.Known(causes(p1, p3)), held.causes)
                steps(id)
                assertRevoked()
                assertEquals(ProcessKernel.COMPLETED to 0L, instance(id).let { it.status to it.stepAttempts })
                assertEquals(listOf("pruefen", "entzug"), selections().map { it.processSelection!!.stepId })
                selections().forEach {
                    val selection = checkNotNull(it.processSelection)
                    assertEquals(Reason.REJECTED_FALLBACK, selection.basisReason)
                    assertEquals(code.name, selection.rejectedCode)
                    assertEquals(false, selection.omitted)
                }
            }
        }
    }

    /** V8: Die Vorbereitung von N endet mit dem Code des unbestimmten Attributs; N hatte einen Befehl. */
    @Test
    fun `ein Fehler der Vorbereitung bleibt ohne Entzug`() {
        steps = "[${revoke(roleField = attr("role"))}]"
        val id = event("role" to "$role")
        state(2, "role" to "$otherRole", by = p3)
        prepareFailure = BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
        assertFailedAttempt(id)
        assertEquals(1, prepared.size)
    }

    /**
     * V8: `k` ist unbestimmt, und das auslösende Objekt oder die Ereignisversion ist gelöscht: gescheiterter Versuch.
     * Fehlt der Ereignisversion oder der Version, die `k` änderte, der Herkunftsbeleg, endet die Instanz sofort.
     *
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-462 Nr. 2 c)
     */
    @Test
    fun `fehlende Grundlage bei unbestimmtem Attribut`() = each(listOf(true, false)) { atRule ->
        val losses = listOf<ProcessUndeterminedAttributeTest.() -> Unit>(
            { subjectMissing = true }, { versions.remove(1) },
        )
        each(losses) { loss ->
            val id = undetermined(atRule)
            loss()
            assertFailedAttempt(id, "$atRule")
        }
        each(listOf(1L, 2L)) { version ->
            val id = undetermined(atRule)
            versions[version] = ObjectVersionWithProvenance(versions.getValue(version).instance, null)
            assertProvenanceMissing(id, if (atRule) "pruefen" else "entzug", "$atRule $version")
        }
    }

    private fun undetermined(atRule: Boolean): UUID {
        simple()
        val id = event("k" to "nein")
        if (!atRule) steps(id)
        state(2, "k" to "?", by = p3)
        return id
    }

    /**
     * V9: [p2] steht in der neuesten Urhebermenge von `k`, gleich an welcher Version der Kandidat es liest. Der Entzug
     * nützte ihr; die Prüfung weist ihn ab, und die Instanz endet.
     *
     * @spec SPEC-401 Nr. 4 h) zwölftens
     * @spec SPEC-402 Nr. 7 d)
     */
    @Test
    fun `eigener Vorteil eines Urhebers des unbestimmten Attributs`() {
        simple()
        readBy = { step, _ -> causes(p2).takeIf { step == "pruefen" && versions.lastKey() == 3L } }
        val id = event("k" to "nein")
        steps(id)
        state(2, "k" to "ja", by = p3)
        state(3, "k" to "?", by = p2)
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(listOf(causes(p1, p2)), prepared)
        assertNoEffect(id)
    }

    /**
     * V10: Die betroffene Person kam nach dem Ereignis hinzu. Am Regelschritt ist noch kein Befehl auswertbar; der
     * Commit des Befehls nennt `ADDED_IDENTITY` und legt genau eine Folgeinstanz an.
     *
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-123 Auswahl eines Prozessschritts
     */
    @Test
    fun `hinzugekommene betroffene Person legt die Folgeinstanz an`() {
        val id = undetermined(true)
        val eventId = versions.getValue(2).provenance!!.objectEvent!!.eventId
        versions[2] = ObjectVersionWithProvenance(
            versions.getValue(2).instance, versions.getValue(2).provenance!!.copy(causes = causes(p2)),
        )
        steps(id)
        assertEquals(executedSelection(id, ProcessDecisionBasis.Candidate.O, Reason.UNDETERMINED_ATTRIBUTE, 2,
            step = "pruefen"), observed())
        assertEquals(emptyList<ProcessInstance>(), followUps(id))
        steps(id)
        assertRevoked()
        val followUp = followUps(id).single()
        assertEquals(eventId, followUp.triggerEventId)
        assertEquals(executedSelection(id, ProcessDecisionBasis.Candidate.O, Reason.ADDED_IDENTITY, 2,
            followUp = followUp.instanceId, step = "entzug"), observed().drop(1))
    }

    /**
     * V11: Beide Kandidaten sind vor der Wirkung ausgewertet, danach keiner mehr in derselben Transaktion. Der Schritt
     * dahinter liest in eigener Transaktion die beendete Relation.
     *
     * @spec SPEC-457 Nr. 5 a)
     */
    @Test
    fun `Auswertungen enden vor der ersten Schreibung`() {
        steps = """[${rule("pruefen")}, ${branch("pruefen", "END", "entzug")}, ${revoke(DELETE, "danach")},
            ${rule("danach")}, ${timer("ende")}]"""
        var linked = listOf(ObjectInstance(tenant, OTHER, UNIT, "1", 1, mapOf("name" to TypedValue.Text("ja"))))
        reached = mapOf("ref" to { linked })
        conditions = mapOf("pruefen" to equal("k", "ja"), "danach" to Expr.Call("eq", listOf(
            Expr.Attr("name", listOf("ref")), Expr.Literal(AttributeType.TEXT, TypedValue.Text("ja")),
        )))
        val id = event("k" to "nein")
        state(2, "k" to "?", by = p3)
        steps(id)
        assertTrue(trace.isNotEmpty() && "apply" !in trace && trace.none { it.startsWith("danach") }, "$trace")
        trace.clear()
        var before = emptyList<String>()
        onApply = {
            before = trace.toList()
            linked = emptyList()
        }
        steps(id)
        assertEquals(before, trace)
        assertTrue(before.last() == "apply" && "pruefen@2" in before && "entzug@1" in before, "$before")
        assertTrue(before.none { it.startsWith("danach") }, "$before")
        steps(id)
        assertEquals(false, result(id, "danach").matched)
    }

    /**
     * V13: Hat der Regelschritt am Stand beim Schritt ein Ergebnis, bleibt es dabei: Er liest weder Historie noch
     * Kandidaten, auch wenn O das andere ergäbe, eine betroffene Person hinzukam oder die Ereignisversion gelöscht ist.
     *
     * @spec SPEC-462 Nr. 2 c)
     * @spec SPEC-462 Nr. 3
     */
    @Test
    fun `Regelschritt mit Ergebnis bleibt ohne Wahl`() =
        each(listOf(p3 to false, p2 to false, p3 to true)) { (by, lost) ->
            simple()
            readBy = { _, _ -> causes(p3) }
            val id = event("k" to "nein")
            state(2, "k" to "ja", by = by)
            if (lost) versions.remove(1)
            historyMissing = true
            steps(id)
            assertHeldWithoutChoice(id, 0)
            assertEquals(emptyList<String>(), trace)
        }

    /** V13: Die Auswertung am gespeicherten Objekt las `k` unbestimmt, unter der Sperre hat N ein Ergebnis. */
    @Test
    fun `Ergebnis unter der Sperre gilt ohne Wahl`() {
        simple()
        readBy = { _, _ -> causes(p3) }
        val id = event("k" to "nein")
        state(2, "k" to "ja", by = p2)
        storedFailure = UndeterminedAttributeRead(ErrorCode.EVALUATION_BASIS_DORMANT)
        historyMissing = true
        steps(id)
        assertHeldWithoutChoice(id, 2)
        assertEquals(listOf("pruefen@2"), trace)
    }

    /**
     * Auf dem Weg von O liegt vor dem Entzug ein nicht ausgeführtes `EMIT_EVENT`. Weder der fällige Regelschritt noch
     * der fällige Befehl geht darüber hinweg: Der Versuch scheitert, nichts wirkt.
     *
     * @spec SPEC-401 Nr. 4 a) (7) nächste Wirkung ist ein Entzug
     */
    @Test
    fun `ein nicht ausgeführtes Ereignis vor dem Entzug hält den Versuch fest`() = each(listOf(true, false)) { atRule ->
        steps = """[${rule("pruefen")}, ${branch("pruefen", "zuerst", "meldung")},
            ${assign("zuerst", attr("${'$'}id"), lit("$otherRole"), next = "END")}, $MELDUNG, ${revoke()}]"""
        reads("pruefen" to "k")
        val id = event("k" to "nein")
        if (!atRule) {
            state(2, "k" to "ja", by = p3)
            steps(id)
            assertEquals("zuerst", instance(id).currentStep)
        }
        state(if (atRule) 2 else 3, "k" to "?", by = p3)
        assertFailedAttempt(id, "$atRule")
        assertEquals(emptyList<Any>(), emitted, "$atRule")
    }

    /**
     * Ein ausgeführtes `EMIT_EVENT` hält die Suche nicht auf: Der Entzug dahinter wirkt, unmittelbar und hinter einem
     * Warteschritt.
     *
     * @spec SPEC-401 Nr. 4 a) (7) nächste Wirkung ist ein Entzug
     */
    @Test
    fun `hinter einem ausgeführten Ereignis wirkt der Entzug`() = each(listOf(false, true)) { waiting ->
        steps = """[${rule("pruefen")}, ${branch("pruefen", "END", "meldung")}, $MELDUNG,
            ${if (waiting) timer("warten") + "," else ""} ${revoke()}]"""
        reads("pruefen" to "k")
        val id = event("k" to "nein")
        steps(id, 2)
        assertEquals(1, emitted.size, "$waiting")
        if (waiting) elapse(id)
        assertEquals("entzug", instance(id).currentStep, "$waiting")
        state(2, "k" to "?", by = p3)
        steps(id)
        assertRevoked()
        assertEquals(1, emitted.size, "$waiting")
    }

    /**
     * Das ausgeführte `EMIT_EVENT` nennt mit `next` den Entzug; die Zuweisung dazwischen liegt nicht auf dem Weg und
     * endet mit `END`, führt also nicht selbst zum Entzug.
     *
     * @spec SPEC-401 Nr. 4 a) (7) nächste Wirkung ist ein Entzug
     * @spec SPEC-462 Nr. 1 next an EMIT_EVENT
     */
    @Test
    fun `der Entzug am ausdrücklichen Ziel eines Ereignisses wirkt`() {
        val leading = """{"stepId": "meldung", "type": "EMIT_EVENT", "eventType": "Gemeldet.v1", "next": "entzug"}"""
        steps = """[${rule("pruefen")}, ${branch("pruefen", "END", "meldung")}, $leading,
            ${assign("dazwischen", attr("${'$'}id"), lit("$otherRole"), next = "END")}, ${revoke()}]"""
        reads("pruefen" to "k")
        val id = event("k" to "nein")
        steps(id, 2)
        assertEquals(1, emitted.size)
        assertEquals("entzug", instance(id).currentStep)
        state(2, "k" to "?", by = p3)
        steps(id)
        assertRevoked()
    }

    /** Das Resultat stammt aus der Auswertung [version] in [decisions]. */
    private fun assertHeldWithoutChoice(id: UUID, version: Long) {
        val held = result(id, "pruefen")
        assertEquals(checkNotNull(decisions["pruefen" to version]), held.decisionId)
        assertEquals(
            Triple(true, null, ResultCauses.Known(causes(p3))), Triple(held.matched, held.processBasis, held.causes),
        )
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertNoEffect(id)
        assertEquals(emptyList<Any>(), selections())
    }

    private companion object {
        const val END = "END_ASSIGNMENT"
        const val DELETE = "DELETE_RELATION"
        const val MELDUNG = """{"stepId": "meldung", "type": "EMIT_EVENT", "eventType": "Gemeldet.v1"}"""

        fun timer(id: String) = """{"stepId": "$id", "type": "WAIT_FOR_TIMER", "durationSeconds": "60"}"""

        fun waitForEvent(id: String) = """{"stepId": "$id", "type": "WAIT_FOR_EVENT",
            "eventType": "RoleAssignmentChanged.v1", "timeoutSeconds": "60"}"""
    }
}
