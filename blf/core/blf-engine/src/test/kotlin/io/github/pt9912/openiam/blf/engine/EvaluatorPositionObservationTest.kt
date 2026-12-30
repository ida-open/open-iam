package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Tatsächliche fachliche Positionslesung bei neutralen Ausdrücken mit unverändertem Wert und Aufwand. */
internal class EvaluatorPositionObservationTest {
    private val id = UUID(0, 3)
    private val subject = ObjectInstance(
        TenantId("note"), id, "note", "1", 4,
        mapOf(
            "yes" to TypedValue.Bool(true), "no" to TypedValue.Bool(false),
            "a" to TypedValue.Integer(2), "b" to TypedValue.Integer(4), "negative" to TypedValue.Integer(-3),
            "decimal" to decimal("2.75"), "numberText" to TypedValue.Text("2.50"),
            "integers" to ObjectValue.IntegerList(listOf(4, -2, 7)),
            "decimals" to ObjectValue.DecimalList(listOf(BigDecimal("2.4"), BigDecimal("1.1"))),
            "empty" to ObjectValue.TextList(emptyList()), "open" to UndeterminedValue,
            "day" to ObjectValue.Date(LocalDate.parse("2026-01-31")),
            "nextDay" to ObjectValue.Date(LocalDate.parse("2026-02-28")),
            "form" to PseudonymizedValue("synthetic-form"),
            "word" to TypedValue.Text("AbA"), "space" to TypedValue.Text("  AbA  "),
            "suffix" to TypedValue.Text("A"), "needle" to TypedValue.Text("b"), "replacement" to TypedValue.Text("x"),
            "uuid" to TypedValue.Text(id.toString()), "unread" to TypedValue.Text("only input size"),
        ),
    )
    private val uuidAttributes = setOf("uuid")
    private val candidate = CandidateSubject(subject, 4, mapOf("a" to 2, "word" to 3), evaluatedAttributes = emptySet())

    /**
     * @spec SPEC-460 Nr. 2, Nr. 3 a), Nr. 4 und Nr. 10
     * @spec SPEC-340 Nr. 7
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `Literale und Kennung sind keine Lesepositionen, gelesene Attribute auch bei fehlendem Wert schon`() {
        val cases = listOf(
            Case(text("hello"), TypedValue.Text("hello"), emptyList()),
            Case(bool(true), TypedValue.Bool(true), emptyList()),
            Case(integer(7), TypedValue.Integer(7), emptyList()),
            Case(Expr.DecimalLiteral(decimal("3.5")), decimal("3.5"), emptyList()),
            Case(Expr.DateLiteral(ObjectValue.Date(LocalDate.parse("2026-02-28"))),
                ObjectValue.Date(LocalDate.parse("2026-02-28")), emptyList()),
            Case(Expr.DateTimeLiteral(ObjectValue.DateTime(Instant.parse("2026-02-28T01:02:03.000001Z"))),
                ObjectValue.DateTime(Instant.parse("2026-02-28T01:02:03.000001Z")), emptyList()),
            Case(Expr.EnumLiteral(TypedValue.Text("OPEN")), TypedValue.Text("OPEN"), emptyList()),
            Case(Expr.ListLiteral(ExpressionCollection(DataType.TEXT, listOf(TypedValue.Text("a")))),
                ObjectValue.TextList(listOf("a")), emptyList()),
            Case(Expr.ListLiteral(ExpressionCollection(DataType.INTEGER, listOf(TypedValue.Integer(7)))),
                ObjectValue.IntegerList(listOf(7)), emptyList()),
            Case(Expr.ListLiteral(ExpressionCollection(DataType.DECIMAL, listOf(decimal("3.5")))),
                ObjectValue.DecimalList(listOf(BigDecimal("3.5"))), emptyList()),
            Case(Expr.Literal(AttributeType.UUID, TypedValue.Text(id.toString())), TypedValue.Text(id.toString()),
                emptyList()),
            Case(attr(Expr.Attr.ID), TypedValue.Text(id.toString()), emptyList()),
            Case(attr("a"), TypedValue.Integer(2), listOf("a")),
            Case(attr("uuid"), TypedValue.Text(id.toString()), listOf("uuid")),
            Case(attr("missing"), null, listOf("missing")),
            Case(attr("empty"), ObjectValue.TextList(emptyList()), listOf("empty")),
            Case(attr("open"), UndeterminedValue, listOf("open")),
            Case(attr("form"), PseudonymizedValue("synthetic-form"), listOf("form")),
        )
        cases.forEach { assertObservation(it) }
    }

    /**
     * @spec SPEC-460 Nr. 4 und 6
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `nicht portable Literal Sammlungen liefern Wert aber keine Leseposition`() {
        val elements = mapOf(
            DataType.BOOLEAN to TypedValue.Bool(true),
            DataType.DATE to ObjectValue.Date(LocalDate.parse("2026-02-28")),
            DataType.DATETIME to ObjectValue.DateTime(Instant.parse("2026-02-28T01:02:03.000001Z")),
            DataType.UUID to TypedValue.Text(id.toString()),
            DataType.ENUM to TypedValue.Text("OPEN"),
        )
        elements.forEach { (type, value) ->
            val list = Expr.ListLiteral(ExpressionCollection(type, listOf(value)))
            assertObservation(Case(call("size", list), TypedValue.Integer(1), emptyList()))
            val empty = Expr.ListLiteral(ExpressionCollection(type, emptyList()))
            assertObservation(Case(call("isEmpty", empty), TypedValue.Bool(true), emptyList()))
        }
    }

    /**
     * @spec SPEC-460 Nr. 5 bis Nr. 8, Nr. 10 und Nr. 11
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `alle vom Reader gebundenen Funktionen haben einen unabhaengig bestimmten Lesesatz und Sollwert`() {
        val cases = booleanCases() + numericCases() + textCases() + collectionDateCases()
        assertEquals(RulePackageReader.OPERATIONS.keys, cases.map { (it.expression as Expr.Call).op }.toSet())
        cases.forEach { assertObservation(it) }
    }

    /**
     * @spec SPEC-460 Nr. 5, Nr. 6, Nr. 10 b) und c), Nr. 11
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `verschachtelte Auswertung wahrt erste Lesereihenfolge und dezimale Zweigwahl`() {
        val nested = call("add", call("mul", attr("b"), attr("a")), attr("b"))
        assertObservation(Case(nested, TypedValue.Integer(12), listOf("b", "a")))
        val choice = call("if", attr("yes"), attr("a"), attr("decimal"))
        assertObservation(Case(choice, decimal("2"), listOf("yes", "a", "decimal")), setOf(choice))
        val coalesce = call("coalesce", attr("missing"), attr("a"), attr("decimal"))
        assertObservation(Case(coalesce, decimal("2"), listOf("missing", "a", "decimal")), setOf(coalesce))
    }

    /**
     * @spec SPEC-043
     * @spec SPEC-460 Nr. 11
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `gleiche fachliche Fehler und gleiche Aufwandsgrenzen`() {
        val divide = call("div", attr("a"), integer(0))
        val invalidText = call("substring", attr("word"), integer(-1))
        assertSameFailure(divide, { ExpressionBudget(onStep = it) }, null)
        assertSameFailure(invalidText, { ExpressionBudget(onStep = it) }, null)
        val expression = call("concat", attr("word"), attr("suffix"))
        assertSameFailure(expression, { ExpressionBudget(maxSteps = 1, onStep = it) }, "maxSteps")
        assertSameFailure(expression, { ExpressionBudget(maxInputBytes = 1, onStep = it) }, "maxInputBytes")
        assertSameFailure(expression, { ExpressionBudget(maxValueBytes = 3, onStep = it) }, "maxValueBytes")
    }

    /**
     * @spec SPEC-460 Nr. 3 a) und Nr. 11
     * @spec SPEC-457 Nr. 5 e)
     */
    @Test
    fun `Positionssnapshot ist von spaeteren Aufrufen getrennt und nicht mutierbar`() {
        val first = Evaluator.evaluateObserved(attr("word"), subject)
        val second = Evaluator.evaluateObserved(attr("suffix"), subject)
        assertEquals(listOf("word"), first.positions)
        assertEquals(listOf("suffix"), second.positions)
        assertThrows<UnsupportedOperationException> { (first.positions as MutableList).add("unread") }
        assertEquals(listOf("word"), first.positions)
        val bound = Evaluator.evaluateCandidate(attr("word"), candidate)
        val later = Evaluator.evaluateCandidate(attr("word"), candidate.copy(positionVersions = emptyMap()))
        val read = CandidateRead("note", id, 3, "word")
        assertEquals(listOf(read), bound.reads)
        assertEquals(listOf(read.copy(version = 4)), later.reads)
        assertThrows<UnsupportedOperationException> { (bound.reads as MutableList).add(read) }
        assertEquals(listOf(read), bound.reads)
    }

    private fun booleanCases() = listOf(
        case("coalesce", TypedValue.Integer(2), listOf("missing", "a", "b"), attr("missing"), attr("a"), attr("b")),
        case("coalesce", TypedValue.Integer(2), listOf("a", "b"), attr("a"), attr("b")),
        case("and", TypedValue.Bool(false), listOf("no", "yes"), attr("no"), attr("yes")),
        case("or", TypedValue.Bool(true), listOf("yes", "no"), attr("yes"), attr("no")),
        case("not", TypedValue.Bool(false), listOf("yes"), attr("yes")),
        case("isNull", TypedValue.Bool(true), listOf("missing"), attr("missing")),
        case("isNull", TypedValue.Bool(false), listOf("a"), attr("a")),
        case("exists", TypedValue.Bool(false), listOf("empty"), attr("empty")),
        case("exists", TypedValue.Bool(false), listOf("missing"), attr("missing")),
        case("exists", TypedValue.Bool(true), listOf("a"), attr("a")),
        case("if", TypedValue.Integer(2), listOf("yes", "a", "b"), attr("yes"), attr("a"), attr("b")),
        case("if", TypedValue.Integer(4), listOf("no", "a", "b"), attr("no"), attr("a"), attr("b")),
        case("if", null, listOf("yes", "a", "missing"), attr("yes"), attr("a"), attr("missing")),
        case("eq", TypedValue.Bool(true), listOf("a"), attr("a"), attr("a")),
        case("ne", TypedValue.Bool(true), listOf("a", "b"), attr("a"), attr("b")),
        case("eq", UndeterminedValue, listOf("open", "a"), attr("open"), attr("a")),
    )

    private fun numericCases() = listOf(
        case("lt", TypedValue.Bool(true), listOf("a", "b"), attr("a"), attr("b")),
        case("le", TypedValue.Bool(true), listOf("a", "b"), attr("a"), attr("b")),
        case("gt", TypedValue.Bool(true), listOf("b", "a"), attr("b"), attr("a")),
        case("ge", TypedValue.Bool(true), listOf("b", "a"), attr("b"), attr("a")),
        case("add", TypedValue.Integer(6), listOf("a", "b"), attr("a"), attr("b")),
        case("sub", TypedValue.Integer(2), listOf("b", "a"), attr("b"), attr("a")),
        case("mul", TypedValue.Integer(8), listOf("a", "b"), attr("a"), attr("b")),
        case("div", decimal("2"), listOf("b", "a"), attr("b"), attr("a")),
        case("abs", TypedValue.Integer(3), listOf("negative"), attr("negative")),
        case("min", TypedValue.Integer(2), listOf("a", "b"), attr("a"), attr("b")),
        case("max", TypedValue.Integer(4), listOf("a", "b"), attr("a"), attr("b")),
        case("min", TypedValue.Integer(-2), listOf("integers"), attr("integers")),
        case("max", TypedValue.Integer(7), listOf("integers"), attr("integers")),
        case("min", decimal("1.1"), listOf("decimals"), attr("decimals")),
        case("max", decimal("2.4"), listOf("decimals"), attr("decimals")),
        case("round", TypedValue.Integer(3), listOf("decimal"), attr("decimal")),
        case("round", decimal("2.8"), listOf("decimal"), attr("decimal"), integer(1)),
        case("floor", TypedValue.Integer(2), listOf("decimal"), attr("decimal")),
        case("ceil", TypedValue.Integer(3), listOf("decimal"), attr("decimal")),
        case("toNumber", decimal("2.5"), listOf("numberText"), attr("numberText")),
    )

    private fun textCases() = listOf(
        case("concat", TypedValue.Text("AbAAb"), listOf("word", "suffix", "needle"),
            attr("word"), attr("suffix"), attr("needle")),
        case("trim", TypedValue.Text("AbA"), listOf("space"), attr("space")),
        case("lower", TypedValue.Text("aba"), listOf("word"), attr("word")),
        case("upper", TypedValue.Text("ABA"), listOf("word"), attr("word")),
        case("length", TypedValue.Integer(3), listOf("word"), attr("word")),
        case("substring", TypedValue.Text("b"), listOf("word"), attr("word"), integer(1), integer(2)),
        case("substring", TypedValue.Text("bA"), listOf("word"), attr("word"), integer(1)),
        case("contains", TypedValue.Bool(true), listOf("word", "needle"), attr("word"), attr("needle")),
        case("startsWith", TypedValue.Bool(true), listOf("word", "suffix"), attr("word"), attr("suffix")),
        case("endsWith", TypedValue.Bool(true), listOf("word", "suffix"), attr("word"), attr("suffix")),
        case("replaceLiteral", TypedValue.Text("AxA"), listOf("word", "needle", "replacement"),
            attr("word"), attr("needle"), attr("replacement")),
        case("toText", TypedValue.Text("2"), listOf("a"), attr("a")),
    )

    private fun collectionDateCases() = listOf(
        case("in", TypedValue.Bool(true), listOf("b", "integers"), attr("b"), attr("integers")),
        case("containsItem", TypedValue.Bool(true), listOf("integers", "b"), attr("integers"), attr("b")),
        case("size", TypedValue.Integer(3), listOf("integers"), attr("integers")),
        case("isEmpty", TypedValue.Bool(true), listOf("empty"), attr("empty")),
        case("distinct", ObjectValue.IntegerList(listOf(4, -2, 7)), listOf("integers"), attr("integers")),
        case("dateAdd", ObjectValue.Date(LocalDate.parse("2026-02-02")), listOf("day", "a"),
            attr("day"), attr("a"), text("DAYS")),
        case("dateDiff", TypedValue.Integer(0), listOf("day", "nextDay"), attr("day"), attr("nextDay"), text("MONTHS")),
    )

    private data class Case(val expression: Expr, val expected: ObjectValue?, val positions: List<String>)

    private fun case(op: String, expected: ObjectValue?, positions: List<String>, vararg args: Expr) =
        Case(call(op, *args), expected, positions)

    private fun assertObservation(case: Case, decimalChoices: Set<Expr> = emptySet()) {
        var ordinarySteps = 0
        var observedSteps = 0
        val ordinary = Evaluator.evaluate(
            case.expression, subject, emptyMap(), uuidAttributes,
            ExpressionBudget(onStep = { ordinarySteps++ }), decimalChoices,
        )
        val observed = Evaluator.evaluateObserved(
            case.expression, subject, uuidAttributes, ExpressionBudget(onStep = { observedSteps++ }), decimalChoices,
        )
        assertEquals(case.expected, ordinary, case.expression.toString())
        assertEquals(case.expected, observed.value, case.expression.toString())
        assertEquals(case.positions, observed.positions, case.expression.toString())
        assertEquals(ordinarySteps, observedSteps, case.expression.toString())
        var candidateSteps = 0
        val bound = Evaluator.evaluateCandidate(
            case.expression, candidate, uuidAttributes,
            ExpressionBudget(onStep = { candidateSteps++ }), decimalChoices, observe = true,
        )
        val expectedReads = case.positions.map { attribute ->
            val version = when (attribute) {
                "a" -> 2L
                "word" -> 3L
                else -> 4L
            }
            CandidateRead("note", id, version, attribute)
        }
        assertEquals(case.expected, bound.value, case.expression.toString())
        assertEquals(expectedReads, bound.reads, case.expression.toString())
        assertEquals(case.positions, bound.observedPositions, case.expression.toString())
        assertEquals(ordinarySteps, candidateSteps)
    }

    private fun assertSameFailure(expression: Expr, budget: (() -> Unit) -> ExpressionBudget, limit: String?) {
        var ordinarySteps = 0
        var observedSteps = 0
        val ordinary = assertThrows<BlfException> {
            Evaluator.evaluate(expression, subject, emptyMap(), uuidAttributes, budget { ordinarySteps++ })
        }
        val observed = assertThrows<BlfException> {
            Evaluator.evaluateObserved(expression, subject, uuidAttributes, budget { observedSteps++ })
        }
        assertEquals(ordinarySteps, observedSteps)
        assertEquals(ordinary.code, observed.code)
        assertEquals(ordinary.message, observed.message)
        assertEquals(limit, (ordinary as? EvaluationBudgetExceeded)?.limit)
        assertEquals(limit, (observed as? EvaluationBudgetExceeded)?.limit)
        var candidateSteps = 0
        val bound = assertThrows<BlfException> {
            Evaluator.evaluateCandidate(expression, candidate, uuidAttributes, budget { candidateSteps++ })
        }
        assertEquals(ordinarySteps, candidateSteps)
        assertEquals(ordinary.code, bound.code)
        assertEquals(ordinary.message, bound.message)
        assertEquals(limit, (bound as? EvaluationBudgetExceeded)?.limit)
    }

    private fun attr(name: String) = Expr.Attr(name, emptyList())
    private fun integer(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))
    private fun text(value: String) = Expr.Literal(AttributeType.TEXT, TypedValue.Text(value))
    private fun bool(value: Boolean) = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(value))
    private fun decimal(value: String) = ObjectValue.Decimal(BigDecimal(value))
    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())
}
