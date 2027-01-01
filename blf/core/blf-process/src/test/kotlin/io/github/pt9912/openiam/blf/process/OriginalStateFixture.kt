package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals

/**
 * Prozesskern aus [StandwahlFixture], dessen Doubles rechnen und schreiben: Die Auswertung bildet Bedingungen
 * ([conditions] je Regelschritt) und Felder aus den Ausdrücken der Definition am Kandidaten, einen Pfad aus [reached].
 * `UPDATE_OBJECT` schreibt am auslösenden Objekt eine Version mit Beleg, ohne Änderung ist es `NO_EFFECT`. Attribute in
 * [masked] speichert es als Pseudonym. Nennt eine Regel oder ein Feld außerhalb von `properties` ein Attribut mit
 * `UndeterminedValue`, endet die Auswertung mit [UndeterminedAttributeRead].
 */
abstract class OriginalStateFixture : StandwahlFixture() {
    protected var conditions = mapOf<String, Expr>()

    /** Die heute über einen Pfad erreichten Objekte, je Weg eines. */
    protected var reached: Map<String, () -> List<ObjectInstance>> = emptyMap()
    protected val masked = mutableSetOf<String>()

    /** Gestellte `resultSteps` je Feld. */
    protected var resultSteps = emptyMap<String, List<String>>()

    /** Urheber der Lesungen eines Schritts an einer Version; ohne Angabe [NO_ACTOR]. */
    protected var readBy: (String, Long) -> CauseSet? = { _, _ -> null }

    /** Auswertungen als `<Schritt>@<Version>` und jede Anwendung als `apply`, in der Reihenfolge der Aufrufe. */
    protected val trace = mutableListOf<String>()
    protected val recordedInputs = mutableListOf<RecordedFieldInputs>()

    protected val definition get() = read.content.processes.single()

    init {
        candidateReads = { ref, version ->
            val step = read.content.stepOf(ref)
            val fields = (step as? Step.ApplyCommand)?.fields.orEmpty().keys
                .associateWith { CandidateDependencies(emptyList(), resultSteps[it].orEmpty()) }
            subjectReads(step, fields = fields, causes = readBy(ref.stepId, version) ?: NO_ACTOR)
        }
    }

    /** Was die Auswertung als Lesungen eines Felds meldet; die Vorgabe meldet die tatsächlichen. */
    protected var reported: (String, List<CandidateNodeReads>) -> List<CandidateNodeReads> = { _, nodes -> nodes }

    /** Fehler jeder erneuten Auswertung auf gespeicherten Eingaben, wenn gesetzt. */
    protected var recordedFailure: BlfException? = null

    override fun candidateNodes(step: StepRef, candidate: CandidateSubject) =
        nodeReads(read.content.stepOf(step), candidate, ::targets).mapValues { (field, nodes) -> reported(field, nodes) }

    override fun currentInputs(step: StepRef) = inputs(step, CandidateSubject(latest(), latest().version, evaluatedAttributes = emptySet())).result

    override fun candidateInputs(
        step: StepRef, candidate: CandidateSubject, results: Map<String, Boolean>,
    ): CandidateStepInputs {
        trace += "${step.stepId}@${candidate.inputObjectVersion}"
        return inputs(step, candidate, results)
    }

    private fun inputs(
        step: StepRef, candidate: CandidateSubject, results: Map<String, Boolean> = emptyMap(),
    ): CandidateStepInputs {
        fun of(expr: Expr) = value(expr, candidate.instance::directly, ::targets, results)
        requireDetermined(step, candidate)
        return when (val bound = read.content.stepOf(step)) {
            is Step.ApplyCommand -> CandidateStepInputs(
                StepInputs(null, null, bound.fields.mapValues { (name, expr) ->
                    of(expr) ?: throw BlfException(ErrorCode.EVALUATION_ERROR, name)
                }),
                fieldDependencies = bound.fields.mapValues { (name, expr) ->
                    CandidateDependencies(expr.direct(candidate), resultSteps[name].orEmpty())
                },
            )
            else -> {
                val condition = conditions[step.stepId]
                CandidateStepInputs(
                    StepInputs(condition == null || of(condition) == TypedValue.Bool(true), UUID.randomUUID(), emptyMap()),
                    ruleDependencies = CandidateDependencies(condition?.direct(candidate).orEmpty()),
                )
            }
        }
    }

    private fun requireDetermined(step: StepRef, candidate: CandidateSubject) {
        val bound = read.content.stepOf(step) as? Step.ApplyCommand
        val named = if (bound == null) listOfNotNull(conditions[step.stepId])
        else bound.fields.filterKeys { !it.startsWith(PROPERTY) }.values
        val undetermined = named.flatMap { it.attributeNodes() }
            .any { value(it.attr, candidate.instance::directly, ::targets) == UndeterminedValue }
        if (!undetermined) return
        throw UndeterminedAttributeRead(
            if (bound == null) ErrorCode.EVALUATION_BASIS_DORMANT else ErrorCode.EVALUATION_ERROR, step.stepId,
            (bound?.fields?.values ?: named).flatMap { it.direct(candidate) },
        )
    }

    override fun recordedValue(step: StepRef, field: String, inputs: RecordedFieldInputs): ObjectValue {
        recordedInputs += inputs
        recordedFailure?.let { throw it }
        val expr = (read.content.stepOf(step) as Step.ApplyCommand).fields.getValue(field)
        return value(expr, inputs.subject::directly, inputs.paths::getValue, inputs.results)
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, field)
    }

    private fun targets(path: List<String>) = reached.getValue(path.joinToString(".")).invoke()

    private fun Expr.direct(candidate: CandidateSubject) = attributeNodes()
        .filter { it.attr.path.isEmpty() && it.attr.name != Expr.Attr.ID }.map { it.attr.name }.distinct().map {
            CandidateRead("identity", subject, candidate.positionVersions[it] ?: candidate.inputObjectVersion, it)
        }

    /** Mehrere Endobjekte ergeben den Text ihrer Werte mit `|`, ein fehlender als `-`; keines ergibt keinen Wert. */
    private fun value(
        expr: Expr, own: (String) -> ObjectValue?, targets: (List<String>) -> List<ObjectInstance>,
        results: Map<String, Boolean> = emptyMap(),
    ): ObjectValue? = when (expr) {
        is Expr.Result -> results[expr.stepId]?.let { TypedValue.Bool(it) }
        is Expr.Literal -> expr.value
        is Expr.Attr -> if (expr.path.isEmpty()) own(expr.name) else {
            val values = targets(expr.path).map { it.properties[expr.name] }
            if (values.size < 2) values.singleOrNull() else TypedValue.Text(values.joinToString("|") {
                (it as? TypedValue.Text)?.value ?: "-"
            })
        }
        is Expr.Call -> if (expr.attributeNodes().any { value(it.attr, own, targets) == UndeterminedValue }) {
            UndeterminedValue
        } else {
            val args = expr.args.map { value(it, own, targets, results) }
            applyCall(expr.op, args)
        }
        else -> error("nicht gebraucht")
    }

    private fun applyCall(op: String, args: List<ObjectValue?>): ObjectValue? = when (op) {
        "if" -> (args.first() as? TypedValue.Bool)?.let { if (it.value) args[1] else args[2] }
        "toText" -> (args.single() as? TypedValue.Bool)?.let { TypedValue.Text(it.value.toString()) }
        "coalesce" -> args.firstNotNullOfOrNull { it }
        "concat" -> args.takeIf { null !in it }
            ?.let { TypedValue.Text(it.joinToString("+") { part -> (part as TypedValue.Text).value }) }
        "max" -> args.takeIf { null !in it }?.maxByOrNull { (it as TypedValue.Text).value }
        else -> TypedValue.Bool(args[0] == args[1])
    }

    override fun outcomeOf(fields: Map<String, ObjectValue>) =
        if ("objectId" in fields && changed(fields).isEmpty()) CommandResult.Outcome.NO_EFFECT
        else CommandResult.Outcome.APPLIED

    /** Die Felder am auslösenden Objekt mit anderem Wert; ein pseudonymisiertes zählt immer (SPEC-401 Nr. 1 e) (2)). */
    private fun changed(fields: Map<String, ObjectValue>): Map<String, ObjectValue> = fields
        .filterKeys { it.startsWith(PROPERTY) }.mapKeys { it.key.removePrefix(PROPERTY) }
        .filter { (name, value) -> name in masked || !own(fields) || latest().properties[name] != value }

    private fun own(fields: Map<String, ObjectValue>) = fields["objectId"] == TypedValue.Text(subject.toString())

    override fun written(
        context: ProcessCommandContext, fields: Map<String, ObjectValue>, provenance: List<ProcessFieldProvenance>,
    ): CommandResult {
        trace += "apply"
        val changes = if ("objectId" in fields) changed(fields) else emptyMap()
        if (changes.isEmpty() || !own(fields)) return CommandResult(outcomeOf(fields))
        val before = latest()
        val stored = changes.mapValues { (name, value) -> if (name in masked) PseudonymizedValue(FORM) else value }
        versions[before.version + 1] = ObjectVersionWithProvenance(
            before.copy(version = before.version + 1, properties = before.properties + stored),
            ObjectVersionProvenance(
                context.causes, ObjectVersionEvent(UUID.randomUUID(), now, "eigen-${before.version + 1}"),
                ProcessWriteProvenance(context.instanceId, context.stepId, context.commandId,
                    provenance.filter { it.attributeId in changes }),
                changes.keys.toSet(),
            ),
        )
        return CommandResult(CommandResult.Outcome.APPLIED, subject)
    }

    /** Die Wahl des fälligen Befehls von [id], ohne ihn auszuführen. */
    internal fun peek(id: UUID, current: ProcessInstance = instance(id)): ProcessStandwahl.Wahl {
        val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
        return ProcessStandwahl({ _, _, _, _ -> lockedRow(latest()) }, provenanceStore, candidates, commandLedger) {
            _, _, _ -> null
        }
            .chooseCommand(tx, current, definition, definition.step(current.currentStep) as Step.ApplyCommand)
    }

    /** Wert, den der fällige Befehl von [id] auf O für das Feld [name] ergibt. */
    protected fun onO(id: UUID, name: String): String? =
        (peek(id).o.values?.get(PROPERTY + name) as? TypedValue.Text)?.value

    /** Die Einträge von [id]; die Instanz führt eine Liste. */
    protected fun entries(id: UUID): List<OriginalStateEntry> = checkNotNull(instance(id).originalState)

    /** Führt [count] fällige Schritte von [id] aus. */
    protected fun steps(id: UUID, count: Int = 1) = repeat(count) { assertEquals(StepOutcome.STEPPED, stepAssign(id)) }

    protected fun store(id: UUID, vararg columns: Pair<String, RecordValue?>) {
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields + columns)
    }

    protected fun storeEntries(id: UUID, entries: List<OriginalStateEntry>) =
        store(id, "original_state" to ProcessEvidenceJson.encodeOriginalState(entries))

    /** Version [version] eines anderen Objekts [id] mit [properties]. */
    protected fun other(id: UUID, version: Long, vararg properties: Pair<String, String>): ObjectInstance {
        val instance = ObjectInstance(tenant, id, UNIT, "1", version, properties.toMap().mapValues { TypedValue.Text(it.value) })
        related.getOrPut(id) { sortedMapOf() }[version] = ObjectVersionWithProvenance(instance, null)
        return instance
    }

    protected fun first(vararg properties: Pair<String, String>, by: ActorRecord = p1): UUID {
        version(1, properties.toMap(), by)
        return start(1, by, correlation = "c-1")
    }

    protected companion object {
        const val PROPERTY = "properties."
        const val UNIT = "unit"
        const val FORM = "D1.test.neutral"

        fun attr(name: String, vararg path: String) = """{"op": "attr", "source": "resource", "name": "$name"""" +
            (if (path.isEmpty()) "" else """, "path": [${path.joinToString { "\"$it\"" }}]""") + "}"

        fun lit(value: String) = """{"op": "literal", "type": "TEXT", "value": "$value"}"""

        fun call(op: String, vararg args: String) = """{"op": "$op", "args": [${args.joinToString()}]}"""

        fun rule(id: String, next: String? = null) =
            """{"stepId": "$id", "type": "EVALUATE_RULE"${next(next)}, "ruleId": "r"}"""

        fun branch(on: String, then: String, otherwise: String, id: String = "weg") =
            """{"stepId": "$id", "type": "BRANCH", "on": "$on", "then": "$then", "otherwise": "$otherwise"}"""

        fun update(id: String, vararg fields: Pair<String, String>, next: String? = null, at: String = attr("${'$'}id")) =
            """{"stepId": "$id", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT"${next(next)}, "fields": {
            "typeId": {"op": "literal", "type": "TEXT", "value": "identity"}, "objectId": $at,
            "properties": {${fields.joinToString { (name, expr) -> "\"$name\": $expr" }}}}}"""

        fun assign(
            id: String, identity: String, role: String, command: String = "ASSIGN_ROLE", next: String? = null,
        ) =
            """{"stepId": "$id", "type": "APPLY_COMMAND", "commandType": "$command"${next(next)}, "fields": {
            "identityId": $identity, "roleId": $role}}"""

        fun process(vararg steps: String) = (steps.toList() +
            """{"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}""").joinToString(",", "[", "]")

        fun equal(name: String, value: String) = Expr.Call("eq", listOf(
            Expr.Attr(name), Expr.Literal(io.github.pt9912.openiam.blf.api.AttributeType.TEXT, TypedValue.Text(value)),
        ))

        private fun next(step: String?) = step?.let { """, "next": "$it"""" }.orEmpty()
    }
}

private fun ObjectInstance.directly(name: String): ObjectValue? =
    if (name == Expr.Attr.ID) TypedValue.Text(id.toString()) else properties[name]
