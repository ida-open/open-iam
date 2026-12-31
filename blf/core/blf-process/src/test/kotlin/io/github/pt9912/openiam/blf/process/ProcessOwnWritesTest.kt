package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Zwei Schreibfelder desselben Befehls, eine Feldkopie und ein Literal, vor einer weiteren Auswertung einer Instanz
 * ohne `originalState`.
 */
internal class ProcessOwnWritesTest : StandwahlFixture() {
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val copy = Step.ApplyCommand("copy", null, "UPDATE_OBJECT", mapOf(
        "typeId" to literal("identity"), "objectId" to Expr.Attr(Expr.Attr.ID),
        "properties.copy" to Expr.Attr("source"), "properties.label" to literal("fest"),
    ))
    private val inspect = Step.ApplyCommand("inspect", null, "ASSIGN_ROLE", mapOf("roleId" to Expr.Attr("copy")))
    private val check = Step.EvaluateRule("read", null, "r")
    private val gate = Step.EvaluateRule("gate", null, "r")
    private val branch = Step.Branch("route", "gate", copy.stepId, inspect.stepId)
    private var definition = ProcessDefinition("d", io.github.pt9912.openiam.blf.model.Trigger("ObjectChanged.v2", "identity", null),
        listOf(copy, check, inspect), null, null)
    private val row = mapOf("source" to "alt", "copy" to "anfang", "label" to "anfang", "enabled" to "ja")

    private val evaluatedSteps = mutableListOf<String>()
    private val evaluation: ProcessCandidateCauseEvaluation = withCandidateCauses({ current, _, step, candidate, _, _ ->
        evaluatedIn += current to candidate.inputObjectVersion
        evaluatedSteps += step.stepId
        when (step.stepId) {
            "gate", "read" -> {
                val key = if (step.stepId == "gate") "enabled" else "label"
                CandidateStepInputs(StepInputs(if (key == "enabled") candidate.instance.properties[key] == text("ja")
                    else candidate.instance.properties[key] == text("fest"), UUID.randomUUID(), emptyMap()),
                    ruleDependencies = dependency(candidate, key))
            }
            else -> {
                val command = definition.step(step.stepId) as Step.ApplyCommand
                val values = command.fields.mapValues { (_, expr) ->
                    when {
                        expr is Expr.Literal -> expr.value
                        expr == Expr.Attr(Expr.Attr.ID) -> text(subject.toString())
                        else -> candidate.instance.properties.getValue((expr as Expr.Attr).name)
                    }
                }
                val dependencies = command.fields.mapValues { (_, expr) ->
                    if (expr is Expr.Attr && expr.name != Expr.Attr.ID) dependency(candidate, expr.name)
                    else CandidateDependencies(emptyList())
                }
                CandidateStepInputs(StepInputs(null, null, values), fieldDependencies = dependencies)
            }
        }
    }) { step, inputs -> subjectReads(definition.step(step.stepId), inputs.ruleDependencies, inputs.fieldDependencies) }
    private val history = object : ObjectVersionProvenanceStore {
        override fun read(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
            fromVersion: Long, throughVersion: Long) = versions.values.filter { it.instance.version in fromVersion..throughVersion }

        override fun record(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
            provenance: ObjectVersionProvenance) = error("Vorschau schreibt nichts")
    }
    private val writerDefinitions = mutableMapOf<UUID, ProcessDefinition>()
    private val chooser = ProcessStandwahl({ _, _, _, _ -> latest() }, history, evaluation, commandLedger) { _, _, id ->
        writerDefinitions[id]
    }

    private fun dependency(candidate: CandidateSubject, key: String) = CandidateDependencies(listOf(
        CandidateRead("identity", subject, candidate.positionVersions[key] ?: candidate.inputObjectVersion, key),
    ))

    private fun run(id: UUID, step: Step.ApplyCommand) =
        chooser.chooseCommand(tx, withoutList(id).copy(currentStep = step.stepId), definition, step)

    private fun written(id: UUID, number: Long, properties: Map<String, String>, fields: List<ProcessFieldProvenance>,
        step: Step.ApplyCommand = copy) {
        version(number, properties, p1)
        val record = versions.getValue(number)
        versions[number] = record.copy(provenance = checkNotNull(record.provenance).copy(
            processWrite = ProcessWriteProvenance(id, step.stepId, "$id:${step.stepId}:0", fields)))
    }

    /**
     * Die Kopie liest den fremd geänderten Wert. O übernimmt allein das Literal der gleichen Eigenversion, N behält
     * den fremden Ursprung der Kopie. Die Regellesung des Literals in O nennt genau dessen Positionsversion.
     *
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 h)
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `zwei Positionen derselben Eigenversion haben unterschiedliche Grundlagen`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "felder")
        val edited = row + ("source" to "fremd")
        version(2, edited, p3)
        val write = run(id, copy).gewaehlt
        assertEquals(ProcessDecisionBasis.Candidate.N, write.kind)
        written(id, 3, edited + mapOf("copy" to "fremd", "label" to "fest"), write.fieldProvenance)

        val choice = run(id, inspect)
        assertEquals(text("anfang"), choice.o.values?.get("roleId"))
        assertEquals(listOf(ProcessDecisionBasis.OwnOverlay(3, listOf("label"))), choice.o.basis("read", 3).ownOverlays)
        assertEquals(text("fremd"), choice.gewaehlt.values?.get("roleId"))
        assertEquals(causes(p1, p3), choice.gewaehlt.causes)
        assertEquals(emptyList<ProcessDecisionBasis.OwnOverlay>(), choice.gewaehlt.basis("read", 3).ownOverlays)

        written(id, 3, edited + mapOf("copy" to "fremd", "label" to "fest"),
            write.fieldProvenance.filter { it.attributeId == "label" })
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(id, inspect) }
    }

    /**
     * Nach einer eigenen Schreibung wertet der Schritt die Kandidaten und die Nachprüfung der geschriebenen Felder am
     * selben Transaktionsobjekt aus; der Schreibschritt selbst kommt allein in der Nachprüfung vor.
     *
     * @spec SPEC-457 Nr. 5 a)
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     */
    @Test
    fun `die Nachpruefung einer Eigenschreibung hat die Transaktion der Kandidaten`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "nachpruefung")
        written(id, 2, row + mapOf("copy" to "alt", "label" to "fest"), run(id, copy).gewaehlt.fieldProvenance)
        evaluatedIn.clear()
        evaluatedSteps.clear()

        run(id, inspect)
        assertTrue(copy.stepId in evaluatedSteps)
        assertTrue(inspect.stepId in evaluatedSteps)
        evaluatedIn.forEach { assertSame(tx, it.first) }
    }

    /**
     * Das Literal eines allein auf N erreichten Schreibschritts ändert O nicht. Seine Herkunft in N enthält den
     * Urheber der gelesenen Wegbedingung. Die gespeicherten Bezüge binden Branch und Entscheidung desselben Besuchs.
     *
     * @spec SPEC-441 Nr. 4 f) (3)
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     * @spec SPEC-401 Nr. 4 b)
     */
    @Test
    fun `das Literal eines allein auf N erreichten Schritts bleibt aus O`() {
        val inspectLabel = inspect.copy(fields = mapOf("roleId" to Expr.Attr("label")))
        definition = definition.copy(steps = listOf(gate, branch, copy, check, inspectLabel))
        version(1, row + ("enabled" to "nein"), p1)
        val id = start(1, p1, correlation = "zweig")
        version(2, row, p3)
        val fields = run(id, copy).gewaehlt.fieldProvenance
        val proof = fields.single { it.attributeId == "label" }
        assertEquals("enabled", proof.reads.single().attributeId)
        assertEquals("gate", proof.decisions.single().stepId)
        assertEquals(proof.decisions.single().decisionId, proof.branches.single().decisionId)
        assertEquals("copy", proof.branches.single().targetStepId)
        written(id, 3, row + mapOf("copy" to "alt", "label" to "fest"), fields)

        val choice = run(id, inspectLabel)
        assertEquals(text("anfang"), choice.o.values?.get("roleId"))
        assertEquals(text("fest"), choice.gewaehlt.values?.get("roleId"))
        assertEquals(causes(p1, p3), choice.gewaehlt.causes)
        assertEquals(emptyList<ProcessDecisionBasis.OwnOverlay>(), choice.o.basis("read", 3).ownOverlays)
    }

    /**
     * Ein aktiver Altprozess hat APPLIED für dieses Objekt festgeschrieben. Fehlt bei der veränderten Position der
     * Prozessbezug, reicht die allgemeine Versionsherkunft für den nächsten Schritt nicht. Ein NO_EFFECT trägt keine Version.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `alte wirksame Schreibung ist ohne Beleg keine Fremdaenderung`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "alt")
        version(2, row + ("copy" to "neu"), p1)
        val key = CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:copy:0")
        fun saved(outcome: String) = CommandReplay(emptyList(), """{"outcome":"$outcome","resourceId":"$subject"}""")
        commands[key] = saved("APPLIED")
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(id, inspect) }
        commands[key] = saved("NO_EFFECT")
        assertEquals(text("neu"), run(id, inspect).gewaehlt.values?.get("roleId"))
    }

    /**
     * Zwei Schritte derselben Instanz schreiben dieselbe Position. O liest zuletzt die zweite Version. Eine
     * gleichartige Version einer anderen Instanz mit denselben Urhebern ändert allein N.
     *
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `Eigenpositionen folgen der Commitreihenfolge und der Instanzkennung`() {
        val again = copy.copy(stepId = "erneut", fields = copy.fields + ("properties.label" to literal("zuletzt")))
        definition = definition.copy(steps = listOf(copy, again, check, inspect))
        version(1, row, p1)
        val id = start(1, p1, correlation = "folge")
        val first = run(id, copy).gewaehlt.fieldProvenance
        val secondState = row + mapOf("copy" to "alt", "label" to "fest")
        written(id, 2, secondState, first)
        val second = run(id, again).gewaehlt.fieldProvenance.filter { it.attributeId == "label" }
        written(id, 3, secondState + ("label" to "zuletzt"), second, step = again)
        written(UUID.randomUUID(), 4, secondState + ("label" to "andere"), second, step = again)

        val choice = run(id, inspect)
        assertEquals(listOf(ProcessDecisionBasis.OwnOverlay(3, listOf("label"))), choice.o.basis("read", 4).ownOverlays)
        assertEquals(1L, choice.o.inputObjectVersion)
        assertEquals(4L, choice.lockedVersion)
    }

    /**
     * Eine Lesung der Abwesenheit bindet die Positionsversion einer belegten Entfernung. Der generische
     * Herkunftsleser übernimmt sie nur, wenn beide Feldwirkungen die Abwesenheit ergeben.
     *
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `eine belegte Entfernung bindet die Version der gelesenen Abwesenheit`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "entfernt")
        val proof = ProcessFieldProvenance("label", emptyList(), emptyList(), emptyList())
        val definition = definition.copy(steps = listOf(copy.copy(fields = copy.fields.filterKeys { it != "properties.copy" }), check, inspect))
        val current = withoutList(id).copy(currentStep = inspect.stepId)
        val reader = withCandidateCauses({ a, b, step, value, result, correlation ->
            val inputs = evaluation.evaluate(a, b, step, value, result, correlation)
            if (step.stepId == copy.stepId) inputs.copy(result = inputs.result.copy(values = inputs.result.values - "properties.label"))
            else inputs
        }) { step, inputs ->
            subjectReads(definition.step(step.stepId), inputs.ruleDependencies, inputs.fieldDependencies)
        }
        written(id, 2, row - "label", listOf(proof))

        val choice = ProcessStandwahl({ _, _, _, _ -> latest() }, history, reader, commandLedger) { _, _, _ -> null }
            .chooseCommand(tx, current, definition, inspect)
        assertEquals(listOf(ProcessDecisionBasis.OwnOverlay(2, listOf("label"))), choice.o.basis("read", 2).ownOverlays)
        assertEquals(false, choice.o.results.single().matched)
    }

    /**
     * Ein Feld mit result-Bezügen trägt die konkrete ausgewertete Entscheidung samt ihrer Leseposition.
     * Der übersprungene Regelschritt am otherwise-Zweig trägt NOT_EVALUATED ohne Entscheidungskennung.
     *
     * @spec SPEC-441 Nr. 4 f) (3)
     * @spec SPEC-457 Nr. 5 b)
     */
    @Test
    fun `Regelentscheidung und belegte Nichtauswertung sind verschiedene Feldbezuege`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "regelbezug")
        val current = instance(id).copy(pathChanges = 2)
        val decision = UUID.randomUUID()
        val known = ProcessInstance.StepResult("read", false, decision)
        val way = ProcessStandwahl.Weg(listOf("read", "copy"), listOf(known), true,
            listOf(ProcessStandwahl.Abzweig(branch.stepId, "copy", 1)))
        val bound = definition.copy(steps = listOf(gate, check, branch.copy(then = inspect.stepId, otherwise = copy.stepId), copy))
        val fields = copy.fields.mapValues { CandidateDependencies(emptyList()) } + ("properties.label" to
            CandidateDependencies(emptyList(), listOf("read", "gate")))
        val rule = CandidateDependencies(listOf(CandidateRead("identity", subject, 1, "source")))
        val proof = ProcessFieldEvidence(current, bound, way, mapOf("read" to rule), fields, 1)
            .properties(copy).single { it.attributeId == "label" }
        assertEquals(listOf("source"), proof.reads.map { it.attributeId })
        assertEquals(mapOf("read" to (ProvenanceRuleState.NOT_MATCHED to decision),
            "gate" to (ProvenanceRuleState.NOT_EVALUATED to null)), proof.decisions.associate {
            it.stepId to (it.ruleState to it.decisionId)
        })
        val visit = proof.branches.single()
        assertEquals(ProvenanceRuleState.NOT_EVALUATED, visit.ruleState)
        assertEquals(null, visit.decisionId)
        assertEquals(2L, visit.pathChanges)
        assertThrows<ProcessStandwahl.ProvenanceMissing> {
            ProcessFieldEvidence(current, bound, way, emptyMap(), fields, 1).properties(copy)
        }
    }

    /**
     * Nach dem festgeschriebenen Rückwechsel ist eine Eigenänderung an der gelesenen Position kein neuer
     * Fremdstand. Erst eine spätere Änderung dieser Position durch eine andere Instanz öffnet den Zweig.
     *
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Rückwechsel unterscheidet eigene und fremde Schreibung an derselben Position`() {
        version(1, row, p1)
        val id = start(1, p1, correlation = "grenze")
        version(2, row + ("label" to "zwei"), p3)
        written(id, 3, row + ("label" to "drei"), listOf(ProcessFieldProvenance("label", emptyList(), emptyList(), emptyList())))
        version(4, row + mapOf("label" to "drei", "other" to "irrelevant"), p3)
        fun history() = ProcessVersionHistory(versions, versions.getValue(1).instance, latest(), id, emptySet()) { emptySet() }
        assertEquals(false, history().foreignSince(2, setOf("label")))
        written(UUID.randomUUID(), 5, row + ("label" to "fuenf"),
            listOf(ProcessFieldProvenance("label", emptyList(), emptyList(), emptyList())))
        assertEquals(true, history().foreignSince(2, setOf("label")))
    }

    /**
     * Bei gleicher Pseudonymform benennt der Schreibschritt die geänderte Position. Ein fehlender Feldbeleg und ein
     * APPLIED-Alteintrag ohne Versionsbezug beenden die spätere Lesung. Ein NO_EFFECT und eine ungenannte Position
     * bleiben lesbar. Die Eingänge sind feste Testformen ohne Personenbezug.
     *
     * @spec SPEC-401 Nr. 1 e) (2)
     * @spec SPEC-401 Nr. 4 a) (6) Instanz ohne Liste
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-441 Nr. 4 f) (3)
     */
    @Test
    fun `gleiche Pseudonymform verlangt den Beleg der im Schreibschritt genannten Position`() {
        val probe = copy.copy(stepId = "lesen", fields = copy.fields - "properties.copy" +
            ("properties.label" to Expr.Attr("label")))
        definition = definition.copy(steps = listOf(copy, check, probe))
        val values = row + ("copy" to "alt")
        val form = PseudonymizedValue("D1.test.neutral")
        fun setForm(v: Long) {
            val entry = versions.getValue(v)
            versions[v] = entry.copy(instance = entry.instance.copy(properties = entry.instance.properties + ("label" to form)))
        }
        version(1, values, p1)
        setForm(1)
        val id = start(1, p1, correlation = "feldform")
        val proof = run(id, copy).gewaehlt.fieldProvenance.single { it.attributeId == "label" }
        written(id, 2, values, listOf(proof))
        setForm(2)
        val overlay = ProcessDecisionBasis.OwnOverlay(2, listOf("label"))
        assertEquals(listOf(overlay), run(id, probe).o.basis("read", 2).ownOverlays)

        written(id, 2, values, emptyList())
        setForm(2)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(id, probe) }

        version(2, values, p1)
        setForm(2)
        val key = CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:copy:0")
        fun replay(outcome: String) = CommandReplay(emptyList(), """{"outcome":"$outcome","resourceId":"$subject"}""")
        commands[key] = replay("APPLIED")
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(id, probe) }
        commands[key] = replay("NO_EFFECT")
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(id, probe) }
        val row = versions.getValue(2)
        versions[2] = row.copy(provenance = checkNotNull(row.provenance).copy(changedAttributeIds = setOf("copy")))
        assertEquals(emptyList<ProcessDecisionBasis.OwnOverlay>(), run(id, probe).o.basis("read", 2).ownOverlays)
        commands[key] = replay("APPLIED")
        definition = definition.copy(steps = listOf(copy.copy(fields = copy.fields - "properties.label"), check, probe))
        assertEquals(emptyList<ProcessDecisionBasis.OwnOverlay>(), run(id, probe).o.basis("read", 2).ownOverlays)
    }

    /**
     * Bei gleicher gespeicherter Testform entscheidet der Schreibschritt der anderen Instanz über eine fehlende
     * Feldzuordnung. Eine gelesene fremde Positionsschreibung trägt P3 und öffnet die Rückwechselgrenze. Ein nachweislich
     * anderer Schreibgegenstand trägt keinen Urheber bei. Der Positionsleser ruft keine Befehlswirkung auf.
     *
     * @spec SPEC-401 Nr. 1 e) (2)
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `gleiche Fremdform unterscheidet geschriebenes und unberuehrtes Feld`() {
        val reader = UUID.randomUUID()
        val writer = UUID.randomUUID()
        val form = PseudonymizedValue("D1.test.neutral")
        version(1, row, p1)
        version(2, row + ("copy" to "notiz"), p3)
        for (v in 1L..2L) {
            val entry = versions.getValue(v)
            versions[v] = entry.copy(instance = entry.instance.copy(properties = entry.instance.properties +
                mapOf("label" to form, "nebenfeld" to form)))
        }
        val second = versions.getValue(2)
        val record = checkNotNull(second.provenance)
        val note = ProcessFieldProvenance("copy", emptyList(), emptyList(), emptyList())
        val label = note.copy(attributeId = "label")
        val write = ProcessWriteProvenance(writer, "notieren", "$writer:notieren:0", listOf(note, label))
        fun history(fields: List<ProcessFieldProvenance>, declared: Set<String>?): ProcessVersionHistory {
            versions[2] = second.copy(provenance = record.copy(processWrite = write.copy(fields = fields)))
            return ProcessVersionHistory(versions, versions.getValue(1).instance, latest(), reader, emptySet()) { declared }
        }
        fun ordinary(positions: Set<String>?): ProcessVersionHistory {
            versions[2] = second.copy(provenance = record.copy(changedAttributeIds = positions))
            return ProcessVersionHistory(versions, versions.getValue(1).instance, latest(), reader, emptySet()) { null }
        }
        val both = ordinary(setOf("label", "copy"))
        assertEquals(listOf(causes(p3)), both.foreign(setOf("label")))
        assertEquals(true, both.foreignSince(1, setOf("label")))
        val onlyNote = ordinary(setOf("copy"))
        assertEquals(emptyList<Any>(), onlyNote.foreign(setOf("label")))
        assertEquals(false, onlyNote.foreignSince(1, setOf("label")))
        val unknown = ordinary(null)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { unknown.foreign(setOf("label")) }
        assertThrows<ProcessStandwahl.ProvenanceMissing> { unknown.foreignSince(1, setOf("label")) }
        fun modern(proofs: List<ProcessFieldProvenance>): ProcessVersionHistory {
            versions[2] = second.copy(provenance = record.copy(
                processWrite = write.copy(fields = proofs), changedAttributeIds = setOf("label", "copy"),
            ))
            return ProcessVersionHistory(versions, versions.getValue(1).instance, latest(), reader, emptySet()) { null }
        }
        val fresh = modern(listOf(note, label))
        assertEquals(listOf(causes(p3)), fresh.foreign(setOf("label")))
        assertEquals(true, fresh.foreignSince(1, setOf("label")))
        val missing = modern(listOf(note))
        assertThrows<ProcessStandwahl.ProvenanceMissing> { missing.foreign(setOf("label")) }
        assertThrows<ProcessStandwahl.ProvenanceMissing> { missing.foreignSince(1, setOf("label")) }
        assertEquals(emptyList<Any>(), missing.foreign(setOf("nebenfeld")))
        assertEquals(false, missing.foreignSince(1, setOf("nebenfeld")))
        val fields = setOf("label", "copy")
        val complete = history(listOf(note, label), fields)
        assertEquals(listOf(causes(p3)), complete.foreign(setOf("label")))
        assertEquals(true, complete.foreignSince(1, setOf("label")))
        val incomplete = history(listOf(note), fields)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { incomplete.foreign(setOf("label")) }
        assertThrows<ProcessStandwahl.ProvenanceMissing> { incomplete.foreignSince(1, setOf("label")) }
        assertEquals(emptyList<Any>(), incomplete.foreign(setOf("nebenfeld")))
        assertEquals(false, incomplete.foreignSince(1, setOf("nebenfeld")))
        val archived = history(listOf(note), null)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { archived.foreign(setOf("label")) }
        assertEquals(listOf(causes(p3)), archived.foreign(setOf("copy")))

        val selection = start(1, p1, correlation = "fremdform")
        val neutral = copy.copy(stepId = "lesen", fields = copy.fields - "properties.copy" +
            ("properties.label" to Expr.Attr("label")))
        definition = definition.copy(steps = listOf(neutral))
        val sender = copy.copy(stepId = "notieren")
        writerDefinitions[writer] = definition.copy(steps = listOf(sender))
        history(listOf(note), fields)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(selection, neutral) }
        writerDefinitions[writer] = definition.copy(steps = listOf(sender.copy(fields = sender.fields - "properties.label")))
        assertEquals(ProcessDecisionBasis.Candidate.O, run(selection, neutral).gewaehlt.kind)
        writerDefinitions.clear()
        assertThrows<ProcessStandwahl.ProvenanceMissing> { run(selection, neutral) }
    }

    private fun text(value: String) = TypedValue.Text(value)
    private fun literal(value: String) = Expr.Literal(AttributeType.TEXT, text(value))
}
