package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Der Schreibschritt `copy` und die Regel `gate` lesen einen Relationspfad, dessen Wert [path] sich nach dem Schritt
 * ändert; `null` steht für einen Pfad ohne Ziel. Danach liest `inspect` eine der geschriebenen Positionen. Die Instanz
 * führt kein `originalState`.
 */
internal class ProcessPathWriteTest : StandwahlFixture() {
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val unit = Expr.Attr("name", listOf("einheit"))
    private var path: String? = "berichte"

    /** Der Pfad führt auf eine ruhende Grundlage. */
    private var dormant = false
    private var conditions = mapOf<String, Expr>("gate" to call("eq", unit, literal("berichte")))

    private fun copy(vararg fields: Pair<String, Expr>) = Step.ApplyCommand("copy", null, "UPDATE_OBJECT", mapOf(
        "typeId" to literal("identity"), "objectId" to Expr.Attr(Expr.Attr.ID),
    ) + fields.map { "properties.${it.first}" to it.second })

    private fun inspect(name: String) =
        Step.ApplyCommand("inspect", null, "ASSIGN_ROLE", mapOf("roleId" to Expr.Attr(name)))

    private fun definition(vararg steps: Step) =
        ProcessDefinition("d", Trigger("ObjectChanged.v2", "identity", null), steps.toList(), null, null)

    private fun gated(copy: Step.ApplyCommand, inspect: Step) = definition(
        Step.EvaluateRule("pruefen", null, "gate"), Step.Branch("wahl", "pruefen", "copy", "inspect"), copy, inspect,
    )

    /** Werte des Pfads nach dem Schritt; geschrieben wurde mit dem ersten. */
    private val changes = listOf("berichte", "einkauf", null)

    /**
     * @spec SPEC-401 Nr. 4 a) (6) beim eigenen Schritt bekannte Eingaben und Ergebnisse
     * @spec SPEC-457 Nr. 5 a)
     */
    @Test
    fun `das Feld mit Pfad behält auf O den geschriebenen Wert`() {
        for (later in changes) {
            path = "berichte"
            val definition = definition(copy("copy" to unit, "label" to literal("fest")), inspect("copy"))
            val id = begin(ROW)
            write(id, definition, 2, ROW + mapOf("copy" to "berichte", "label" to "fest"))
            path = later
            val o = choose(id, definition).o
            assertEquals(text("berichte"), o.values?.get("roleId"), "$later")
            assertEquals(mapOf("copy" to 2L, "label" to 2L), o.positionVersions, "$later")
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (6) der Weg des eigenen Schritts folgt der damaligen Entscheidung */
    @Test
    fun `die Regel mit Pfad behält auf O ihre damalige Entscheidung`() {
        for (later in changes) {
            path = "berichte"
            val definition = gated(copy("label" to literal("fest")), inspect("label"))
            val id = begin(ROW)
            write(id, definition, 2, ROW + ("label" to "fest"))
            path = later
            assertEquals(text("fest"), choose(id, definition).o.values?.get("roleId"), "$later")
        }
    }

    /**
     * Eine Fremdänderung an `source` liegt vor der Eigenschreibung, der Schritt wirkte auf N. Je Zelle: Feld,
     * Bedingung, Lage des Pfads danach und Wert in O; `null` heißt ungeklärt.
     *
     * @spec SPEC-401 Nr. 4 a) (6) übernommen wird nur, was auf O dieselbe Wirkung ergibt
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `nach einer Fremdänderung entscheidet jede direkte Lesung über die Wirkung auf O`() {
        val own = Expr.Attr("source")
        val ownRule = call("eq", own, literal("fremd"))
        val always = call("eq", unit, unit)
        val both = call("coalesce", unit, own)
        val cells = listOf(
            Cell("Feld allein mit Pfad", unit, always, "einkauf", "berichte"),
            Cell("Regel ohne Pfad trifft auf O nicht", unit, ownRule, "einkauf", "anfang"),
            Cell("Regel ohne Pfad trifft auf beiden", unit, call("exists", own), "einkauf", "berichte"),
            Cell("Feld ohne Pfad mit anderem Wert", own, always, "einkauf", "anfang"),
            Cell("Feld ohne Pfad mit gleichem Wert", call("coalesce", literal("fest"), own), always, "einkauf", "fest"),
            Cell("Feld mit Pfad und geänderter Lesung", both, always, "einkauf", null),
            Cell("Regel mit Pfad und geänderter Lesung", literal("fest"), call("eq", both, literal("berichte")),
                "einkauf", null),
            Cell("Regel ohne Pfad entscheidet vor dem ungeklärten Feld", both, ownRule, "einkauf", "anfang"),
            Cell("unveränderter Pfad", both, always, "berichte", null),
        )
        for (cell in cells) {
            path = "berichte"
            conditions = mapOf("gate" to cell.condition)
            val definition = gated(copy("copy" to cell.field), inspect("copy"))
            val id = begin(ROW)
            val foreign = ROW + ("source" to "fremd")
            version(2, foreign, p3)
            write(id, definition, 3, foreign + ("copy" to value(cell.field, foreign)))
            path = cell.later
            if (cell.onOriginal == null) {
                assertThrows<ProcessStandwahl.ProvenanceMissing>(cell.name) { choose(id, definition) }
            } else {
                assertEquals(text(cell.onOriginal), choose(id, definition).o.values?.get("roleId"), cell.name)
            }
        }
    }

    /**
     * Der Pfadwert beim Schritt ergab die Wirkung allein auf N. Kein späterer Pfadwert bestätigt sie auf O, auch nicht
     * der, mit dem die heutige Auswertung auf O und N das Geschriebene ergibt.
     *
     * @spec SPEC-401 Nr. 4 a) (6) auf dem Fremdstand beruhende Wirkung gilt in O nicht
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `ein später passender Pfadwert bestätigt eine Wirkung auf O nicht`() {
        val own = Expr.Attr("source")
        fun assertUnproven(atStep: String?, later: List<String?>, foreign: String, field: Expr, written: String) {
            val definition = gated(copy("copy" to field), inspect("copy"))
            for (today in later) {
                path = atStep
                val id = begin(ROW + ("source" to "3"))
                val changed = ROW + ("source" to foreign)
                version(2, changed, p3)
                write(id, definition, 3, changed + ("copy" to written))
                path = today
                assertThrows<ProcessStandwahl.ProvenanceMissing>("$written $today") { choose(id, definition) }
            }
        }
        conditions = mapOf("gate" to call("eq", call("coalesce", unit, own), literal("fremd")))
        assertUnproven(null, listOf("fremd", "einkauf", null), "fremd", literal("fest"), "fest")
        conditions = mapOf("gate" to call("eq", unit, unit))
        assertUnproven("1", listOf("5", "1", null), "5", call("max", unit, own), "5")
    }

    /**
     * Ein Beleg, der nicht zur Definition oder zum geschriebenen Wert passt, bleibt auch neben einem Pfad ungeklärt.
     *
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-441 Nr. 4 f) (3)
     */
    @Test
    fun `ein unstimmiger Beleg bleibt neben einem Pfad ungeklärt`() {
        val own = call("eq", Expr.Attr("enabled"), literal("ja"))
        val cases = mapOf<String, (ProcessFieldProvenance) -> ProcessFieldProvenance>(
            "ohne Lesung" to { it.copy(reads = emptyList()) },
            "ohne Entscheidung" to { it.copy(decisions = emptyList()) },
            "ohne Branch" to { it.copy(branches = emptyList()) },
            "anderes Ziel" to { it.copy(branches = it.branches.map { b -> b.copy(targetStepId = "inspect") }) },
            "andere Entscheidung" to { proof ->
                proof.copy(
                    decisions = proof.decisions.map { it.copy(ruleState = ProvenanceRuleState.NOT_MATCHED) },
                    branches = proof.branches.map { it.copy(ruleState = ProvenanceRuleState.NOT_MATCHED) },
                )
            },
            "fremde Entscheidungskennung" to { proof ->
                proof.copy(branches = proof.branches.map { it.copy(decisionId = UUID.randomUUID()) })
            },
        )
        conditions = mapOf("gate" to own)
        val definition = gated(copy("copy" to unit, "label" to literal("fest")), inspect("copy"))
        val properties = ROW + mapOf("copy" to "berichte", "label" to "fest")
        val valid = begin(ROW)
        write(valid, definition, 2, properties)
        path = "einkauf"
        assertEquals(text("berichte"), choose(valid, definition).o.values?.get("roleId"))
        for ((name, change) in cases) {
            path = "berichte"
            val id = begin(ROW)
            write(id, definition, 2, properties, change)
            path = "einkauf"
            assertThrows<ProcessStandwahl.ProvenanceMissing>(name) { choose(id, definition) }
        }
        path = "berichte"
        val id = begin(ROW)
        write(id, definition, 2, properties + ("label" to "anders"))
        path = "einkauf"
        val label = definition.copy(steps = definition.steps.dropLast(1) + inspect("label"))
        assertThrows<ProcessStandwahl.ProvenanceMissing>("Literal") { choose(id, label) }
    }

    /**
     * Entscheidung, Branch und Ziel des Belegs passen zueinander, der Weg endet aber vor dem Schreibschritt.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `ein Beleg, dessen Weg den Schreibschritt verfehlt, bleibt ungeklärt`() {
        val definition = gated(copy("label" to literal("fest")), inspect("label"))
        val id = begin(ROW)
        write(id, definition, 2, ROW + ("label" to "fest"), { proof ->
            proof.copy(
                decisions = proof.decisions.map { it.copy(ruleState = ProvenanceRuleState.NOT_MATCHED) },
                branches = proof.branches.map {
                    it.copy(ruleState = ProvenanceRuleState.NOT_MATCHED, targetStepId = "inspect")
                },
            )
        })
        path = "einkauf"
        assertThrows<ProcessStandwahl.ProvenanceMissing> { choose(id, definition) }
    }

    /**
     * Die umgekehrte Entscheidung einer Regel ohne Pfad widerspricht ihrer Auswertung, obwohl Weg und Branch passen.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `die gespeicherte Entscheidung einer Regel ohne Pfad stimmt mit ihrer Auswertung überein`() {
        conditions = mapOf("gate" to call("eq", Expr.Attr("enabled"), literal("nein")))
        val definition = gated(copy("copy" to unit), inspect("copy"))
        val id = begin(ROW + ("enabled" to "nein"))
        write(id, definition, 2, ROW + mapOf("enabled" to "nein", "copy" to "berichte"))
        version(1, ROW, p1)
        path = "einkauf"
        assertThrows<ProcessStandwahl.ProvenanceMissing> { choose(id, definition) }
    }

    /**
     * Liest der Beleg eine Position, die in O ungeklärt ist, ist auch die daraus geschriebene ungeklärt, selbst bei
     * gleichem Wert.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `eine ungeklärte Lesung macht auch die Eigenschreibung mit Pfad ungeklärt`() {
        val second = copy("copy" to call("coalesce", unit, Expr.Attr("label"))).copy(stepId = "zweiter")
        val definition = definition(copy("label" to unit), second, inspect("copy"))
        val id = begin(ROW)
        write(id, definition, 2, ROW + ("label" to "berichte"))
        write(id, definition, 3, ROW + mapOf("label" to "berichte", "copy" to "berichte"), step = second)
        path = "einkauf"
        assertEquals(text("berichte"), choose(id, definition).o.values?.get("roleId"))
        val row = versions.getValue(2)
        val write = checkNotNull(row.provenance?.processWrite)
        versions[2] = row.copy(provenance = row.provenance?.copy(
            processWrite = write.copy(fields = emptyList()), changedAttributeIds = setOf("label"),
        ))
        version(1, ROW + ("label" to "berichte"), p1)
        assertThrows<ProcessStandwahl.ProvenanceMissing> { choose(id, definition) }

        val (event, before, after) = (1L..3L).map { versions.getValue(it).instance }
        val proof = checkNotNull(versions.getValue(3).provenance?.processWrite).fields.single()
        val recorded = ProcessPathWrite(definition, withoutList(id).copy(currentStep = second.stepId), conditions,
            CandidateSubject(event, 1, evaluatedAttributes = emptySet()), CandidateSubject(before, 2, evaluatedAttributes = emptySet()), after, 3) { _, _, _ -> null }
        assertEquals(true, recorded.overlay(proof, emptySet()))
        assertEquals(null, recorded.overlay(proof, setOf("label")))
    }

    /**
     * Der Pfad führt heute auf eine ruhende Grundlage; der Schritt ergibt damit keine Feldwerte. Das Feld mit Pfad gilt
     * nach seinem Beleg, das geänderte Feld daneben bleibt ungeklärt.
     * Jeder andere Fehler der Auswertung bleibt sichtbar.
     *
     * @spec SPEC-401 Nr. 4 a) (6)
     */
    @Test
    fun `ein Fehler am heutigen Pfad betrifft die frühere Schreibung nicht`() {
        val changing = copy("copy" to unit, "label" to Expr.Attr("source"))
        val definition = definition(changing, inspect("label"))
        val id = begin(ROW)
        val foreign = ROW + ("source" to "fremd")
        version(2, foreign, p3)
        write(id, definition, 3, foreign + mapOf("copy" to "berichte", "label" to "fremd"))
        dormant = true
        assertThrows<ProcessStandwahl.ProvenanceMissing> { choose(id, definition) }
        val copied = definition(changing, inspect("copy"))
        assertEquals(text("berichte"), choose(id, copied).o.values?.get("roleId"))
        chooseFailure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { choose(id, copied) }.code)
    }

    private class Cell(
        val name: String, val field: Expr, val condition: Expr, val later: String?, val onOriginal: String?,
    )

    private fun begin(properties: Map<String, String>): UUID {
        versions.clear()
        version(1, properties, p1)
        return start(1, p1, correlation = "pfad-${rows.size}")
    }

    private fun write(
        id: UUID, definition: ProcessDefinition, number: Long, properties: Map<String, String>,
        change: (ProcessFieldProvenance) -> ProcessFieldProvenance = { it },
        step: Step.ApplyCommand = definition.step("copy") as Step.ApplyCommand,
    ) {
        val kind = if (versions.lastKey() == 1L) ProcessDecisionBasis.Candidate.O else ProcessDecisionBasis.Candidate.N
        val fields = chooser(definition).candidate(tx, withoutList(id).copy(currentStep = step.stepId), definition, kind,
            CandidateSubject(latest(), latest().version, evaluatedAttributes = emptySet()), latest().version).fieldProvenance.map(change)
        version(number, properties, p1)
        val record = versions.getValue(number)
        versions[number] = record.copy(provenance = checkNotNull(record.provenance).copy(
            processWrite = ProcessWriteProvenance(id, step.stepId, "$id:${step.stepId}:0", fields)))
    }

    private fun choose(id: UUID, definition: ProcessDefinition): ProcessStandwahl.Wahl {
        val step = definition.step("inspect") as Step.ApplyCommand
        val current = withoutList(id).copy(currentStep = step.stepId)
        return chooser(definition).chooseCommand(tx, current, definition, step, conditions)
    }

    private val history = object : ObjectVersionProvenanceStore {
        override fun read(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
            fromVersion: Long, throughVersion: Long) = versions.subMap(fromVersion, throughVersion + 1).values.toList()

        override fun record(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
            provenance: ObjectVersionProvenance) = error("Vorschau schreibt nichts")
    }

    private fun chooser(definition: ProcessDefinition) =
        ProcessStandwahl({ _, _, _, _ -> latest() }, history, evaluation(definition), commandLedger) { _, _, _ -> null }

    /** Wertet Bedingungen und Felder am Kandidaten aus; ein Feld ohne Wert ist `EVALUATION_ERROR` (SPEC-462 Nr. 4). */
    private fun evaluation(definition: ProcessDefinition): ProcessCandidateCauseEvaluation =
        withCandidateCauses({ _, _, ref, candidate, _, _ ->
            if (ref.stepId == "copy") chooseFailure?.let { throw it }
            when (val step = definition.step(ref.stepId)) {
                is Step.EvaluateRule -> {
                    val condition = conditions.getValue(step.ruleId)
                    CandidateStepInputs(StepInputs(value(condition, candidate) == TypedValue.Bool(true),
                        UUID.randomUUID(), emptyMap()), ruleDependencies = dependencies(condition, candidate))
                }
                else -> {
                    val fields = (step as Step.ApplyCommand).fields
                    CandidateStepInputs(
                        StepInputs(null, null, fields.mapValues { (name, expr) ->
                            value(expr, candidate) ?: throw BlfException(ErrorCode.EVALUATION_ERROR, name)
                        }),
                        fieldDependencies = fields.mapValues { dependencies(it.value, candidate) },
                    )
                }
            }
        }) { ref, inputs ->
            subjectReads(definition.step(ref.stepId), inputs.ruleDependencies, inputs.fieldDependencies)
        }

    private fun value(expr: Expr, properties: Map<String, String>): String =
        (value(expr) { name -> properties[name]?.let(::text) } as TypedValue.Text).value

    private fun value(expr: Expr, candidate: CandidateSubject): ObjectValue? = value(expr) { name ->
        if (name == Expr.Attr.ID) text(subject.toString()) else candidate.instance.properties[name]
    }

    private fun value(expr: Expr, own: (String) -> ObjectValue?): ObjectValue? = when (expr) {
        is Expr.Literal -> expr.value
        is Expr.Attr -> if (expr.path.isEmpty()) own(expr.name) else {
            if (dormant) throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
            path?.let(::text)
        }
        is Expr.Call -> {
            val args = expr.args.map { value(it, own) }
            when (expr.op) {
                "coalesce" -> args.firstNotNullOfOrNull { it }
                "max" -> args.takeIf { null !in it }?.maxByOrNull { (it as TypedValue.Text).value }
                "exists" -> TypedValue.Bool(args.single() != null)
                else -> TypedValue.Bool(args[0] == args[1])
            }
        }
        else -> error("nicht gebraucht")
    }

    private fun dependencies(expr: Expr, candidate: CandidateSubject): CandidateDependencies = CandidateDependencies(
        own(expr).distinct().map { name ->
            CandidateRead("identity", subject, candidate.positionVersions[name] ?: candidate.inputObjectVersion, name)
        },
    )

    private fun own(expr: Expr): List<String> = when (expr) {
        is Expr.Attr -> listOf(expr.name).filter { expr.path.isEmpty() && it != Expr.Attr.ID }
        is Expr.Call -> expr.args.flatMap(::own)
        else -> emptyList()
    }

    private fun text(value: String) = TypedValue.Text(value)
    private fun literal(value: String) = Expr.Literal(AttributeType.TEXT, text(value))
    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())

    private companion object {
        val ROW = mapOf("source" to "alt", "copy" to "anfang", "label" to "anfang", "enabled" to "ja")
    }
}
