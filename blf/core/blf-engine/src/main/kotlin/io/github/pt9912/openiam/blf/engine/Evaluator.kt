package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OpenConditionReads
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.CollectionExpressions
import io.github.pt9912.openiam.blf.model.DateExpressions
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.model.ExpressionValue
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.TextExpressions
import io.github.pt9912.openiam.blf.model.expressionValue
import io.github.pt9912.openiam.blf.model.objectValue

/**
 * Auswertung eines typgeprüften Ausdrucks an einem Objekt (SPEC-460): `null` ist ein fehlender Wert (Nr. 10). Jedes
 * Argument wird ausgewertet, ohne Kurzschluss; fehlt eines, fehlt das Ergebnis, außer bei `exists`, `isNull` und
 * `coalesce` (Nr. 10 a) bis c)). Text wird nicht normalisiert, `lower` und `upper` bilden ohne Gebietsschema ab, `trim`
 * entfernt Zeichen mit der Unicode-Eigenschaft `White_Space` an beiden Enden (Nr. 8). `$id` ist die Kennung des Objekts
 * als Text in Kleinschreibung. Ein Aufruf aus `decimalChoices` gibt einen gewählten `INTEGER`-Wert als `DECIMAL`
 * desselben Zahlenwerts zurück (Nr. 5, [DecimalChoices]).
 */
object Evaluator {
    private val EQUALITY = setOf("eq", "ne")

    fun evaluate(expr: Expr, resource: ObjectInstance): TypedValue? =
        evaluate(expr, resource, emptyMap())?.let {
            it as? TypedValue ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Ausdruck liefert keinen Skalarwert")
        }

    internal fun evaluate(
        expr: Expr,
        resource: ObjectInstance,
        related: Map<List<String>, ResolvedRelationPath>,
        uuidAttributes: Set<String> = emptySet(),
        budget: ExpressionBudget = ExpressionBudget(),
        decimalChoices: Set<Expr> = emptySet(),
        equality: ProtectedEquality? = null,
    ): ObjectValue? = evaluate(expr, Input(resource, related, uuidAttributes, budget, decimalChoices, equality = equality))
        .value.objectValue()

    /** Eine typwidrige Lesung überträgt den Befund an jeden Elternknoten (SPEC-456 Nr. 2 b)). */
    internal fun rejects(
        expr: Expr, resource: ObjectInstance, related: Map<List<String>, ResolvedRelationPath>,
        uuidAttributes: Set<String>, budget: ExpressionBudget, decimalChoices: Set<Expr>, views: ValidationViews,
    ): Boolean {
        val result = evaluate(expr, Input(resource, related, uuidAttributes, budget, decimalChoices,
            equality = views.equality, invalid = views.invalid))
        if (result.invalid) return false
        return when (val value = result.value.objectValue()) {
            null -> true
            is TypedValue.Bool -> value.value
            else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Validierung liefert keinen Wahrheitswert")
        }
    }

    /** Fachlich gelesene direkte Attributpositionen des erfolgreichen Auswertungsaufrufs. */
    internal class ObservedValue(val value: ObjectValue?, val positions: List<String>)

    internal fun evaluateObserved(
        expr: Expr,
        resource: ObjectInstance,
        uuidAttributes: Set<String> = emptySet(),
        budget: ExpressionBudget = ExpressionBudget(),
        decimalChoices: Set<Expr> = emptySet(),
    ): ObservedValue {
        val positions = linkedSetOf<String>()
        val value = evaluate(expr, Input(resource, emptyMap(), uuidAttributes, budget, decimalChoices, positions))
        return ObservedValue(value.value.objectValue(), java.util.List.copyOf(positions))
    }

    /** Regelresultate eines Felds in der Reihenfolge des ersten Zugriffs, auch bei fehlendem Wert. */
    internal class ResultReads(private val results: Map<String, Boolean>) {
        private val accessed = linkedSetOf<String>()

        fun read(stepId: String): TypedValue.Bool? {
            accessed.add(stepId)
            return results[stepId]?.let { TypedValue.Bool(it) }
        }

        fun steps(): List<String> = java.util.List.copyOf(accessed)
    }

    /**
     * Wertet [expr] eines Prozessschritts aus und sammelt in [stands] jeden gelesenen Stand (SPEC-402 Nr. 7 e)): bei
     * einer direkten Lesung die Position des auslösenden Objekts, über einen Pfad jede durchlaufene Kantenmenge und
     * die Position jedes Ziels. [resource] fehlt allein bei einem Ausdruck ohne Lesung.
     */
    internal fun evaluateStep(
        expr: Expr,
        resource: ObjectInstance?,
        related: Map<List<String>, ResolvedRelationPath>,
        uuidAttributes: Set<String>,
        decimalChoices: Set<Expr>,
        stands: MutableSet<StandKey>,
        results: ResultReads,
        budget: ExpressionBudget = ExpressionBudget(),
        equality: ProtectedEquality? = null,
        evaluatedAttributes: Set<String> = emptySet(),
    ): ObjectValue? = evaluate(
        expr, Input(resource, related, uuidAttributes, budget, decimalChoices, stands = stands,
            evaluatedAttributes = evaluatedAttributes, results = results,
            equality = equality.takeIf { expr is Expr.Call }),
    ).value.objectValue()

    /** Wert und direkte Positionsbezüge derselben gebundenen fachlichen Kandidatenauswertung. */
    internal class CandidateValue internal constructor(
        val value: ObjectValue?, val reads: List<CandidateRead>, val observedPositions: List<String>,
    )

    internal fun evaluateCandidate(
        expr: Expr,
        subject: CandidateSubject,
        uuidAttributes: Set<String> = emptySet(),
        budget: ExpressionBudget = ExpressionBudget(),
        decimalChoices: Set<Expr> = emptySet(),
        observe: Boolean = false,
        related: Map<List<String>, ResolvedRelationPath> = emptyMap(),
        stands: MutableSet<StandKey>? = null,
        equality: ProtectedEquality? = null,
        results: ResultReads? = null,
        collectOpen: Boolean = false,
    ): CandidateValue {
        val positions = if (observe) linkedSetOf<String>() else null
        val input = Input(
            subject.instance, related, uuidAttributes, budget, decimalChoices, positions, subject, stands,
            equality.takeIf { expr is Expr.Call }, results = results, collectOpen = collectOpen,
        )
        val result = evaluate(expr, input)
        input.open?.let { throw it }
        return CandidateValue(result.value.objectValue(), result.reads, java.util.List.copyOf(positions.orEmpty()))
    }

    private fun evaluate(expr: Expr, input: Input): Evaluated {
        input.budget.start()
        input.resource?.let { input.budget.subject(it, input.uuidAttributes) }
        return evaluate(expr, input, 1).also { input.budget.finish() }
    }

    private class Input(
        val resource: ObjectInstance?,
        val related: Map<List<String>, ResolvedRelationPath>,
        val uuidAttributes: Set<String>,
        val budget: ExpressionBudget,
        val decimalChoices: Set<Expr>,
        val positions: MutableSet<String>? = null,
        val candidate: CandidateSubject? = null,
        val stands: MutableSet<StandKey>? = null,
        val equality: ProtectedEquality? = null,
        val evaluatedAttributes: Set<String> = candidate?.evaluatedAttributes.orEmpty(),
        val results: ResultReads? = null,
        val invalid: Set<String> = emptySet(),
        val collectOpen: Boolean = false,
    ) {
        var open: RuntimeException? = null
        private val countedPaths = mutableSetOf<List<String>>()

        fun charge(key: List<String>, path: ResolvedRelationPath) {
            if (!path.countOnce || countedPaths.add(key)) budget.inputBytes(path.inputBytes)
        }
    }

    private class Evaluated(
        val value: ExpressionValue?, val reads: List<CandidateRead>, val uuid: Boolean = false,
        val operand: ProtectedEquality.Operand? = null, val invalid: Boolean = false,
    )

    private fun evaluate(expr: Expr, input: Input, depth: Int): Evaluated {
        input.budget.step(depth + ((expr as? Expr.Attr)?.path?.size ?: 0))
        val result = when (expr) {
            is Expr.Literal -> Evaluated(expr.value.expressionValue(), emptyList(), expr.type == AttributeType.UUID)
            is Expr.DecimalLiteral -> Evaluated(expr.value.expressionValue(), emptyList())
            is Expr.DateTimeLiteral -> Evaluated(expr.value.expressionValue(), emptyList())
            is Expr.DateLiteral -> Evaluated(expr.value.expressionValue(), emptyList())
            is Expr.EnumLiteral -> Evaluated(expr.value.expressionValue(), emptyList())
            is Expr.ListLiteral -> Evaluated(expr.value, emptyList())
            is Expr.Result -> Evaluated(checkNotNull(input.results).read(expr.stepId).expressionValue(), emptyList())
            is Expr.Attr -> conditionAttribute(expr, input)
            is Expr.Call -> {
                val args = expr.args.map { evaluate(it, input, depth + 1) }
                if (input.open != null) return Evaluated(null, emptyList())
                val result = evaluatedCall(expr, args, input)
                if (!result.invalid && expr in input.decimalChoices) {
                    Evaluated(DecimalChoices.widened(result.value.objectValue()).expressionValue(), result.reads)
                } else result
            }
        }
        val value = result.value
        if (value is ExpressionCollection) input.budget.valueBytes(CollectionExpressions.sizeBytes(value))
        else input.budget.value(value.objectValue(), result.uuid)
        return result
    }

    /** Mit `collectOpen` lesen neben einer offenen Position auch die weiteren Eingänge ihren Stand; ein Wert fehlt. */
    private fun conditionAttribute(expr: Expr.Attr, input: Input): Evaluated = try {
        readAttribute(expr, input)
    } catch (failure: RuntimeException) {
        if (!input.collectOpen || failure !is OpenConditionReads) throw failure
        if (input.open == null) input.open = failure
        Evaluated(null, emptyList())
    }

    private fun readAttribute(expr: Expr.Attr, input: Input): Evaluated {
        if (expr.name in input.invalid && (expr.path.isEmpty() ||
                input.related[expr.path]?.targets.orEmpty().any { it === input.resource })
        ) {
            input.related[expr.path]?.failure?.let { throw it }
            input.budget.step()
            return Evaluated(null, emptyList(), invalid = true)
        }
        if (expr.path.isEmpty()) {
            val resource = input.resource
                ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Auslösendes Objekt fehlt")
            input.stands?.add(resource.position(expr.name))
            return readFrom(
                expr.name, resource, input.uuidAttributes, input.budget, input.positions, input.candidate, input.equality,
                evaluated = expr.name in input.evaluatedAttributes,
            )
        }
        val path = input.related[expr.path]
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Vorbereiteter Relationspfad fehlt")
        input.charge(expr.path, path)
        path.failure?.let { throw it }
        input.stands?.let { stands ->
            stands += path.edgeStands
            path.targets.mapTo(stands) { it.position(expr.name) }
        }
        val collection = path.collectionEnd
        if (collection == null) {
            val target = path.targets.singleOrNull() ?: return Evaluated(null, emptyList())
            return readFrom(expr.name, target, path.uuidAttributes, input.budget, equality = input.equality)
        }
        val type = if (expr.name == Expr.Attr.ID) DataType.UUID else {
            collection.propertyDefinitions.firstOrNull { it.attributeId == expr.name }?.dataType
                ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Kein Attribut des Zieltyps")
        }
        val elements = path.targets.mapNotNull {
            readFrom(expr.name, it, path.uuidAttributes, input.budget).value.objectValue()
        }
        if (UndeterminedValue in elements) return Evaluated(UndeterminedValue.expressionValue(), emptyList())
        return Evaluated(CollectionExpressions.sorted(type, elements), emptyList())
    }

    private fun readFrom(
        name: String, resource: ObjectInstance, uuidAttributes: Set<String>, budget: ExpressionBudget,
        positions: MutableSet<String>? = null,
        candidate: CandidateSubject? = null,
        equality: ProtectedEquality? = null,
        evaluated: Boolean = false,
    ): Evaluated {
        budget.step()
        if (name == Expr.Attr.ID) return Evaluated(
            TypedValue.Text(resource.id.toString()).expressionValue(), emptyList(), uuid = true,
        )
        val value = resource.properties[name]
        positions?.add(name)
        val reads = candidate?.let { listOf(it.positionRead(name)) }.orEmpty()
        val operand = equality?.operand(resource, name, value, evaluated)
        return Evaluated(value.expressionValue(), reads, value != null && name in uuidAttributes, operand)
    }

    private fun evaluatedCall(expr: Expr.Call, args: List<Evaluated>, input: Input): Evaluated {
        if (args.any { it.invalid }) return Evaluated(null, emptyList(), invalid = true)
        val values = args.map { it.value }
        val reads = java.util.List.copyOf(args.flatMap { it.reads }.distinct())
        if (UndeterminedValue.expressionValue() in values) return Evaluated(UndeterminedValue.expressionValue(), reads)
        if (expr.op in EQUALITY && values.none { it == null } && args.any { it.operand != null }) {
            val left = args[0].operand ?: throw BlfException(ErrorCode.EVALUATION_ERROR)
            val right = args[1].operand ?: throw BlfException(ErrorCode.EVALUATION_ERROR)
            val equal = checkNotNull(input.equality).equal(left, right, input.budget)
            return Evaluated(TypedValue.Bool(equal == (expr.op == "eq")).expressionValue(), reads)
        }
        return when (expr.op) {
            "coalesce" -> args.firstOrNull { it.value != null }.withReads(reads)
            "if" -> when (val condition = values.first()) {
                null -> Evaluated(null, reads)
                else -> if (values.any { it == null }) Evaluated(null, reads)
                else args[if (bool(checkNotNull(condition.objectValue()))) 1 else 2].withReads(reads)
            }
            else -> Evaluated(call(expr.op, values, expr.args, input.budget), reads)
        }
    }

    private fun Evaluated?.withReads(reads: List<CandidateRead>) =
        Evaluated(this?.value, reads, this?.uuid ?: false)

    private fun call(
        op: String, args: List<ExpressionValue?>, nodes: List<Expr>, budget: ExpressionBudget,
    ): ExpressionValue? = when (op) {
        "isNull" -> TypedValue.Bool(args.single() == null).expressionValue()
        "exists" -> TypedValue.Bool(hasValue(args.single())).expressionValue().also {
            check(nodes.single() is Expr.Attr)
        }
        else -> if (args.any { it == null }) null else present(op, args.filterNotNull(), budget)
    }

    private fun present(op: String, args: List<ExpressionValue>, budget: ExpressionBudget): ExpressionValue? {
        if (op in CollectionExpressions.operations) {
            return CollectionExpressions.evaluate(op, args) { count -> repeat(count) { budget.step() } }
        }
        return scalarOperation(op, args.map { checkNotNull(it.objectValue()) }, budget).expressionValue()
    }

    private fun scalarOperation(
        op: String, args: List<ObjectValue>, budget: ExpressionBudget,
    ): ObjectValue? = when (op) {
        "and" -> TypedValue.Bool(args.all { bool(it) })
        "or" -> TypedValue.Bool(args.any { bool(it) })
        "not" -> TypedValue.Bool(!bool(args.single()))
        "eq", "ne" -> TypedValue.Bool(NumericExpressions.equal(args[0], args[1]) == (op == "eq"))
        in NumericExpressions.ordering -> TypedValue.Bool(NumericExpressions.ordered(op, compare(args[0], args[1])))
        in TextExpressions.operations -> TextExpressions.evaluate(op, args, budget::valueBytes)
        in NumericExpressions.arithmetic -> NumericExpressions.evaluate(op, args)
        in DateExpressions.operations -> DateExpressions.evaluate(op, args)
        else -> error("Operation ohne Typprüfung: $op")
    }

    private fun compare(left: ObjectValue, right: ObjectValue): Int =
        NumericExpressions.compare(left, right) ?: DateExpressions.compare(left, right) ?:
        TextExpressions.compare(text(left), text(right))

    private fun hasValue(value: ExpressionValue?): Boolean =
        value != null && (CollectionExpressions.collection(value)?.elements?.isNotEmpty() ?: true)

    private fun text(value: ObjectValue): String = (value as TypedValue.Text).value

    private fun bool(value: ObjectValue): Boolean = (value as TypedValue.Bool).value
}

/** Stand der Position [name] dieses Objekts, bei `$id` die Position ohne Attribut. */
internal fun ObjectInstance.position(name: String): StandKey =
    StandKey.Position(typeId, id, name.takeUnless { it == Expr.Attr.ID })

/** Position des tatsächlich gebundenen Kandidatenwerts. */
internal fun CandidateSubject.positionRead(attributeId: String): CandidateRead = CandidateRead(
    instance.typeId, instance.id, positionVersions[attributeId] ?: inputObjectVersion, attributeId,
)

/** Überschreitung mit dem Namen der ausgelösten Grenze nach SPEC-047. */
class EvaluationBudgetExceeded internal constructor(val limit: String) :
    BlfException(ErrorCode.EVALUATION_BUDGET_EXCEEDED, "limit=$limit")

/** Grenzen einer Auswertung nach SPEC-043. */
internal class ExpressionBudget(
    private val maxSteps: Int = ENGINE_MAX_STEPS,
    private val maxInputBytes: Long = ENGINE_MAX_INPUT_BYTES,
    private val maxValueBytes: Long = ENGINE_MAX_VALUE_BYTES,
    private val maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
    private val maxNanos: Long = Long.MAX_VALUE,
    private val nanoTime: () -> Long = System::nanoTime,
    private val onStep: () -> Unit = {},
) {
    private var steps = 0
    private var inputBytes = 0L
    private var counted = false
    private var elapsed = 0L
    private var startNanos: Long? = null

    /** Die Felder eines Schritts teilen ein Budget. Vorablesen zwischen zwei Feldern bleibt außerhalb der Zeitmessung. */
    fun start() {
        startNanos = nanoTime()
    }

    fun finish() {
        elapsed = duration()
        startNanos = null
    }

    private fun duration(): Long {
        val start = startNanos ?: return elapsed
        val spent = nanoTime() - start
        if (spent > maxNanos - elapsed) throw BlfException(ErrorCode.EVALUATION_TIMEOUT)
        return elapsed + spent
    }

    /** Das auslösende Objekt gehört einmal zur Eingabe, auch bei mehreren Feldern im Schritt. */
    fun subject(resource: ObjectInstance, uuidAttributes: Set<String>, names: Set<String>? = null) {
        if (counted) return
        inputBytes(sizeOf(resource, uuidAttributes, names))
        counted = true
    }

    fun step(depth: Int = 1) {
        duration()
        onStep()
        if (depth > maxDepth) throw EvaluationBudgetExceeded("maxDepth")
        if (steps >= maxSteps) throw EvaluationBudgetExceeded("maxSteps")
        steps++
    }

    /** Der bisherige Verbrauch; [restore] nimmt jeden späteren zurück. */
    fun used(): Used = Used(steps, inputBytes)

    fun restore(used: Used) {
        steps = used.steps
        inputBytes = used.inputBytes
    }

    class Used(val steps: Int, val inputBytes: Long)

    fun input(resource: ObjectInstance, uuidAttributes: Set<String> = emptySet()) =
        inputBytes(sizeOf(resource, uuidAttributes))

    fun inputBytes(bytes: Long) {
        if (bytes > maxInputBytes - inputBytes) throw EvaluationBudgetExceeded("maxInputBytes")
        inputBytes += bytes
    }

    /**
     * Prüft die Größe jedes Werts eines Knotens. Die 38 Stellen prüft allein `NumericExpressions` an einem berechneten
     * Wert; ein gelesener, ein literaler und ein durchgereichter Wert bleiben ausgenommen (SPEC-460 Nr. 7 a)).
     */
    fun value(value: ObjectValue?, uuid: Boolean = false) {
        if (value != null) valueBytes(sizeOf(value, uuid))
    }

    fun valueBytes(bytes: Long) {
        if (bytes > maxValueBytes) throw EvaluationBudgetExceeded("maxValueBytes")
    }

    companion object {
        private const val ENGINE_MAX_STEPS = 100_000
        private const val ENGINE_MAX_INPUT_BYTES = 1_048_576L
        private const val ENGINE_MAX_VALUE_BYTES = 1_048_576L

        fun sizeOf(resource: ObjectInstance, uuidAttributes: Set<String>, names: Set<String>? = null): Long =
            resource.properties.entries.sumOf { (name, value) ->
                if (names == null || name in names) sizeOf(value, name in uuidAttributes) else 0L
            }

        private fun sizeOf(value: ObjectValue, uuid: Boolean): Long = when (value) {
            is TypedValue.Text -> if (uuid) 16 else utf8Bytes(value.value)
            is PseudonymizedValue -> utf8Bytes(value.form)
            is TypedValue.Bool -> 1
            is TypedValue.Integer, is ObjectValue.Decimal, is ObjectValue.Date, is ObjectValue.DateTime -> 8
            is ObjectValue.TextList -> value.values.sumOf(::utf8Bytes)
            is ObjectValue.IntegerList -> value.values.size * 8L
            is ObjectValue.DecimalList -> value.values.size * 8L
            UndeterminedValue -> 0
        }

        private fun utf8Bytes(text: String): Long = text.toByteArray(Charsets.UTF_8).size.toLong()
    }
}
