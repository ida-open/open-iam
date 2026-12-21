package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Auswertung eines Ausdrucks an einem Objekt: Literale, Quellen von `attr`, Textfunktionen, fehlende und
 * unbestimmte Werte.
 *
 * @spec SPEC-460 Nr. 6
 */
class EvaluatorTest {
    private val id = UUID.fromString("ABCDEF01-0000-0000-0000-000000000001")
    private val resource = ObjectInstance(
        TenantId("t"), id, "note", "1", 1,
        mapOf(
            "title" to TypedValue.Text("  Titel  "), "flag" to TypedValue.Bool(true),
            "tags" to ObjectValue.TextList(listOf("a")), "none" to ObjectValue.TextList(emptyList()),
            "ints" to ObjectValue.IntegerList(listOf(1)), "decs" to ObjectValue.DecimalList(emptyList()), "noints" to ObjectValue.IntegerList(emptyList()),
            "open" to UndeterminedValue,
        ),
    )

    private fun text(value: String) = Expr.Literal(AttributeType.TEXT, TypedValue.Text(value))
    private fun bool(value: Boolean) = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(value))
    private fun integer(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))
    private fun attr(name: String, vararg path: String) = Expr.Attr(name, path.toList())
    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())
    private fun eval(expr: Expr) = Evaluator.evaluate(expr, resource, emptyMap(), emptySet(), ExpressionBudget())

    /** @spec SPEC-460 Nr. 6 und Nr. 8 */
    @Test
    fun `laenge und teilstring zaehlen Codepunkte`() {
        val value = text("A😀B")
        assertEquals(TypedValue.Integer(3), eval(call("length", value)))
        assertEquals(TypedValue.Text("😀"), eval(call("substring", value, integer(1), integer(2))))
        assertEquals(TypedValue.Text("😀B"), eval(call("substring", value, integer(1))))
        assertEquals(TypedValue.Text("B"), eval(call("substring", value, integer(2), integer(Long.MAX_VALUE))))
        assertEquals(TypedValue.Text(""), eval(call("substring", value, integer(Long.MAX_VALUE))))
        assertEquals(TypedValue.Text(""), eval(call("substring", value, integer(1), integer(1))))
    }

    /** @spec SPEC-460 Nr. 8 */
    @Test
    fun `ein ungueltiges Zeichenintervall liefert einen Auswertungsfehler`() {
        val value = text("A😀B")
        for ((start, end) in listOf(-1L to 1L, 2L to 1L, Long.MAX_VALUE to 4L)) {
            val failure = assertThrows<BlfException> { eval(call("substring", value, integer(start), integer(end))) }
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        }
    }

    /** @spec SPEC-460 Nr. 8 */
    @Test
    fun `Textsuche ist literal und Ordnung folgt Codepunkten`() {
        assertEquals(TypedValue.Bool(true), eval(call("contains", text("A😀.B"), text("😀."))))
        assertEquals(TypedValue.Bool(false), eval(call("contains", text("Cafe\u0301"), text("é"))))
        assertEquals(TypedValue.Bool(true), eval(call("startsWith", text("😀B"), text("😀"))))
        assertEquals(TypedValue.Bool(false), eval(call("startsWith", text("A😀"), text("😀"))))
        assertEquals(TypedValue.Bool(true), eval(call("endsWith", text("A😀"), text("😀"))))
        assertEquals(TypedValue.Bool(false), eval(call("endsWith", text("😀B"), text("😀"))))
        assertEquals(TypedValue.Bool(true), eval(call("lt", text("\uE000"), text("😀"))))
        assertEquals(TypedValue.Bool(false), eval(call("lt", text("😀"), text("\uE000"))))
        assertEquals(TypedValue.Bool(true), eval(call("lt", text("😀"), text("😀B"))))
        assertEquals(TypedValue.Bool(false), eval(call("eq", text("é"), text("e\u0301"))))
    }

    /** @spec SPEC-460 Nr. 6 und Nr. 8 */
    @Test
    fun `Literalersetzung ersetzt alle Treffer von links`() {
        val expression = call("replaceLiteral", text("a.a."), text("."), text("\$"))
        assertEquals(TypedValue.Text("a\$a\$"), eval(expression))
        assertEquals(TypedValue.Text("xa"), eval(call("replaceLiteral", text("aaa"), text("aa"), text("x"))))
        assertEquals(TypedValue.Text("a"), eval(call("replaceLiteral", text("a"), text("b"), text("c"))))
        val empty = call("replaceLiteral", text("ab"), text(""), text("c"))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { eval(empty) }.code)
    }

    /**
     * @spec SPEC-186 Nr. 2
     * @spec SPEC-043
     */
    @Test
    fun `Literalersetzung zaehlt UTF 8 Bytes an der Wertgrenze`() {
        val expression = call("replaceLiteral", text("éé"), text("é"), text("ßa"))
        val result = Evaluator.evaluate(expression, resource, emptyMap(), budget = ExpressionBudget(maxValueBytes = 6))
        assertEquals(TypedValue.Text("ßaßa"), result)
        val failure = assertThrows<EvaluationBudgetExceeded> {
            Evaluator.evaluate(expression, resource, emptyMap(), budget = ExpressionBudget(maxValueBytes = 5))
        }
        assertEquals("maxValueBytes", failure.limit)
    }

    /**
     * @spec SPEC-460 Nr. 4 und Nr. 6
     * @spec SPEC-443 Nr. 3
     */
    @Test
    fun `toText schreibt kanonische Skalarwerte`() {
        val values = listOf(
            text("é") to "é",
            bool(false) to "false",
            integer(-12) to "-12",
            Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal("1200.00"))) to "1200",
            Expr.DateTimeLiteral(ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00.123Z"))) to
                "2026-12-01T10:00:00.123000Z",
            attr(Expr.Attr.ID) to "abcdef01-0000-0000-0000-000000000001",
        )
        for ((value, expected) in values) {
            assertEquals(TypedValue.Text(expected), eval(call("toText", value)))
        }
        val date = resource.copy(properties = mapOf("date" to ObjectValue.Date(LocalDate.parse("2026-12-01"))))
        assertEquals(TypedValue.Text("2026-12-01"), Evaluator.evaluate(call("toText", attr("date")), date))
    }

    /**
     * Ein Literal vom Typ `DATETIME` wertet zu seinem Wert aus.
     *
     * @spec SPEC-460 Nr. 4
     */
    @Test
    fun `ein Zeitpunktliteral wertet zu seinem Wert aus`() {
        val value = ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00Z"))
        assertEquals(value, eval(Expr.DateTimeLiteral(value)))
        assertEquals(TypedValue.Text("x"), eval(text("x")))
    }

    /**
     * `$id` ist die Objektkennung als Text in Kleinschreibung; ein nicht gesetztes Attribut fehlt.
     *
     * @spec SPEC-460 Nr. 3 a)
     * @spec SPEC-460 Nr. 10
     */
    @Test
    fun `die Objektkennung ist Text in Kleinschreibung`() {
        assertEquals(TypedValue.Text("abcdef01-0000-0000-0000-000000000001"), eval(attr(Expr.Attr.ID)))
        assertNull(eval(attr("fehlt")))
    }

    /**
     * `if` wählt den Zweig der Bedingung; ausgewertet wird jedes Argument ohne Kurzschluss, und fehlt eines, fehlt das
     * Ergebnis.
     *
     * @spec SPEC-460 Nr. 10 a)
     * @spec SPEC-460 Nr. 10 b)
     */
    @Test
    fun `if waehlt den Zweig der Bedingung und liefert bei jedem fehlenden Argument keinen Wert`() {
        assertEquals(TypedValue.Text("ja"), eval(call("if", bool(true), text("ja"), text("nein"))))
        assertEquals(TypedValue.Text("nein"), eval(call("if", bool(false), text("ja"), text("nein"))))
        assertNull(eval(call("if", attr("fehlt"), text("ja"), text("nein"))))
        assertNull(eval(call("if", bool(true), attr("fehlt"), text("nein"))))
        assertNull(eval(call("if", bool(true), text("ja"), attr("fehlt"))))
        assertNull(eval(call("if", bool(false), text("ja"), attr("fehlt"))))
    }

    /**
     * `coalesce` liefert das erste nicht fehlende Argument, sonst keinen Wert.
     *
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `coalesce liefert das erste vorhandene Argument`() {
        assertEquals(TypedValue.Text("b"), eval(call("coalesce", attr("fehlt"), text("b"), text("c"))))
        assertEquals(TypedValue.Text("a"), eval(call("coalesce", text("a"), text("b"))))
        assertNull(eval(call("coalesce", attr("fehlt"), attr("fehlt2"))))
    }

    /**
     * `isNull` ist wahr, wenn das Argument fehlt; `exists` ist wahr, wenn der `attr`-Knoten einen Wert oder mindestens
     * ein Element liefert; eine leere Sammlung ist ein Wert.
     *
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `isNull und exists unterscheiden fehlende Werte und leere Sammlungen`() {
        assertEquals(TypedValue.Bool(true), eval(call("isNull", attr("fehlt"))))
        assertEquals(TypedValue.Bool(false), eval(call("isNull", attr("title"))))
        assertEquals(TypedValue.Bool(false), eval(call("isNull", attr("none"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("fehlt"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("none"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("decs"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("noints"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("tags"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("ints"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("title"))))
    }

    /**
     * Fehlt ein Argument einer anderen Funktion, fehlt das Ergebnis.
     *
     * @spec SPEC-460 Nr. 10 a)
     */
    @Test
    fun `eine Funktion mit einem fehlenden Argument liefert keinen Wert`() {
        assertNull(eval(call("concat", text("a"), attr("fehlt"))))
        assertNull(eval(call("eq", attr("fehlt"), text("a"))))
    }

    /**
     * Ein Ausdruck, dessen Baum ein unbestimmtes Attribut nennt, ist unbestimmt, ohne Kurzschluss und auch bei `if`,
     * `coalesce` und `isNull`.
     *
     * @spec SPEC-340 Nr. 7
     * @spec SPEC-460 Nr. 10 d)
     */
    @Test
    fun `ein unbestimmter Wert bleibt in jedem Aufruf unbestimmt`() {
        assertEquals(UndeterminedValue, eval(call("concat", text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("if", bool(true), text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("coalesce", text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("isNull", attr("open"))))
    }

    /**
     * `trim` entfernt Zeichen mit der Unicode-Eigenschaft `White_Space` an beiden Enden, `lower` und `upper` bilden
     * ohne Gebietsschema ab; ein Zeichen ist ein Codepunkt.
     *
     * @spec SPEC-460 Nr. 8
     */
    @Test
    fun `trim, lower und upper arbeiten ohne Gebietsschema`() {
        assertEquals(TypedValue.Text("Titel"), eval(call("trim", attr("title"))))
        assertEquals(TypedValue.Text("a b"), eval(call("trim", text(" 　a b\u0085\n"))))
        assertEquals(TypedValue.Text("😀 x"), eval(call("trim", text(" 😀 x "))))
        assertEquals(TypedValue.Text(""), eval(call("trim", text(" \t\r\n "))))
        assertEquals(TypedValue.Text("i"), eval(call("lower", text("I"))))
        assertEquals(TypedValue.Text("STRASSE"), eval(call("upper", text("Straße"))))
    }

    /**
     * `trim` entfernt genau die Zeichen mit der Unicode-Eigenschaft `White_Space` an beiden Enden und keine ihrer
     * Nachbarn; `lower` und `upper` hängen nicht vom Gebietsschema der Laufzeit ab.
     *
     * @spec SPEC-460 Nr. 8
     */
    @Test
    fun `trim entfernt jedes White_Space-Zeichen und kein Nachbarzeichen, lower und upper ignorieren das Gebietsschema`() {
        val whiteSpace = (0x09..0x0D) + listOf(0x20, 0x85, 0xA0, 0x1680) + (0x2000..0x200A) +
            listOf(0x2028, 0x2029, 0x202F, 0x205F, 0x3000)
        for (code in whiteSpace) {
            val c = String(Character.toChars(code))
            assertEquals(TypedValue.Text("x"), eval(call("trim", text(c + "x" + c))), "U+%04X".format(code))
        }
        val others = listOf(0x08, 0x0E, 0x1F, 0x21, 0x84, 0x86, 0xA1, 0x180E, 0x1681, 0x1FFF, 0x200B, 0x2027,
            0x202A, 0x202E, 0x2030, 0x205E, 0x2060, 0x2FFF, 0x3001)
        for (code in others) {
            val c = String(Character.toChars(code))
            assertEquals(TypedValue.Text(c + "x" + c), eval(call("trim", text(c + "x" + c))), "U+%04X".format(code))
        }
        val saved = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"))
            assertEquals(TypedValue.Text("i"), eval(call("lower", text("I"))))
            assertEquals(TypedValue.Text("I"), eval(call("upper", text("i"))))
        } finally {
            java.util.Locale.setDefault(saved)
        }
    }

    /**
     * `and`, `or`, `not`, `eq`, `ne` und die Ordnung liefern ihre Wahrheitswerte.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `logische Funktionen und Gleichheit liefern ihre Wahrheitswerte`() {
        assertEquals(TypedValue.Bool(false), eval(call("and", bool(true), bool(false))))
        assertEquals(TypedValue.Bool(true), eval(call("or", bool(false), bool(true))))
        assertEquals(TypedValue.Bool(false), eval(call("or", bool(false), bool(false))))
        assertEquals(TypedValue.Bool(false), eval(call("not", bool(true))))
        assertEquals(TypedValue.Bool(true), eval(call("eq", text("a"), text("a"))))
        assertEquals(TypedValue.Bool(false), eval(call("eq", text("a"), text("b"))))
        assertEquals(TypedValue.Bool(true), eval(call("ne", text("a"), text("b"))))
        assertEquals(TypedValue.Bool(true), eval(call("lt", integer(1), integer(2))))
        assertEquals(TypedValue.Bool(false), eval(call("ge", integer(1), integer(2))))
    }

    private val tags = PropertyDefinition("tag", DataType.TEXT)

    private fun target(vararg props: Pair<String, ObjectValue>) =
        ObjectInstance(TenantId("t"), UUID.randomUUID(), "tag", "1", 1, props.toMap())

    private fun snapshot(type: DataType) = SchemaSnapshot("tag", "1", listOf(PropertyDefinition("v", type)), emptyList())

    private fun related(path: ResolvedRelationPath) = mapOf(listOf("rel") to path)

    private fun path(expr: Expr, resolved: ResolvedRelationPath, uuid: Set<String> = emptySet()) =
        Evaluator.evaluate(expr, resource, related(resolved), uuid, ExpressionBudget())

    /**
     * Hat jede Relation des Pfads `max` 1, ist das Ergebnis der Wert des Ziels; ohne Ziel fehlt er.
     *
     * @spec SPEC-460 Nr. 3 c)
     * @spec SPEC-460 Nr. 10
     */
    @Test
    fun `ein Pfad ohne Sammlung liefert den Wert seines Ziels, ohne Ziel keinen`() {
        val one = target("v" to TypedValue.Text("x"))
        assertEquals(TypedValue.Text("x"), path(attr("v", "rel"), ResolvedRelationPath(listOf(one), 3)))
        assertNull(path(attr("v", "rel"), ResolvedRelationPath(emptyList(), 0)))
        assertNull(path(attr("w", "rel"), ResolvedRelationPath(listOf(one), 3)))
        assertEquals(
            TypedValue.Text(one.id.toString()),
            path(attr(Expr.Attr.ID, "rel"), ResolvedRelationPath(listOf(one), 3)),
        )
    }

    /**
     * Die Elemente einer Textsammlung stehen aufsteigend nach der Bytefolge der kanonischen Textform (UTF-8), nicht
     * nach UTF-16-Einheiten; ein erreichtes Objekt ohne den Wert trägt kein Element bei.
     *
     * @spec SPEC-460 Nr. 3 c)
     */
    @Test
    fun `eine Textsammlung ordnet nach den Bytes der UTF-8-Form`() {
        val bmp = target("v" to TypedValue.Text("￿"))
        val supplementary = target("v" to TypedValue.Text("𐀀"))
        val ascii = target("v" to TypedValue.Text("b"))
        val missing = target("w" to TypedValue.Text("x"))
        val resolved = ResolvedRelationPath(listOf(supplementary, bmp, missing, ascii), 12, collectionEnd = snapshot(DataType.TEXT))
        val result = Evaluator.evaluate(attr("v", "rel"), resource, related(resolved), emptySet(), ExpressionBudget())
        assertEquals(ObjectValue.TextList(listOf("b", "￿", "𐀀")), result)
    }

    /**
     * `INTEGER` und `DECIMAL` einer Sammlung stehen numerisch aufsteigend.
     *
     * @spec SPEC-460 Nr. 3 c)
     */
    @Test
    fun `eine Zahlensammlung ordnet aufsteigend`() {
        val ints = ResolvedRelationPath(
            listOf(5L, -1L, 3L).map { target("v" to TypedValue.Integer(it)) }, 24, collectionEnd = snapshot(DataType.INTEGER),
        )
        assertEquals(ObjectValue.IntegerList(listOf(-1, 3, 5)), path(attr("v", "rel"), ints))
        val decs = ResolvedRelationPath(
            listOf("2.5", "-1.0", "10").map { target("v" to ObjectValue.Decimal(BigDecimal(it))) }, 24,
            collectionEnd = snapshot(DataType.DECIMAL),
        )
        assertEquals(
            ObjectValue.DecimalList(listOf(BigDecimal("-1.0"), BigDecimal("2.5"), BigDecimal("10"))),
            path(attr("v", "rel"), decs),
        )
    }

    /**
     * Ein unbestimmtes Element macht die Sammlung unbestimmt; ein Listenattribut des Objekts bleibt als Liste lesbar.
     *
     * @spec SPEC-340 Nr. 7
     * @spec SPEC-460 Nr. 10 d)
     */
    @Test
    fun `eine Sammlung mit unbestimmtem Element ist unbestimmt`() {
        val resolved = ResolvedRelationPath(
            listOf(target("v" to TypedValue.Text("a")), target("v" to UndeterminedValue)), 4,
            collectionEnd = snapshot(DataType.TEXT),
        )
        assertEquals(UndeterminedValue, path(attr("v", "rel"), resolved))
        assertEquals(ObjectValue.TextList(listOf("a")), eval(attr("tags")))
    }


    /** @spec SPEC-460 Nr. 5, 6 und 10 */
    @Test
    fun `Sammlung unterscheidet leere und fehlende Werte und behaelt erste Vorkommen`() {
        val values = Expr.ListLiteral(ExpressionCollection(DataType.TEXT, listOf("b", "a", "b").map { TypedValue.Text(it) }))
        val repeated = call("distinct", values)
        assertEquals(ObjectValue.TextList(listOf("b", "a")), eval(repeated))
        assertEquals(TypedValue.Integer(2), eval(call("size", repeated)))
        assertEquals(TypedValue.Bool(true), eval(call("isEmpty", attr("none"))))
        assertNull(eval(call("isEmpty", attr("missing"))))
        assertEquals(TypedValue.Bool(true), eval(call("in", integer(1), attr("ints"))))
        val decimalOne = Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal("1.00")))
        val decimalList = Expr.ListLiteral(ExpressionCollection(DataType.DECIMAL, listOf(ObjectValue.Decimal(BigDecimal("1.0")))))
        assertEquals(TypedValue.Bool(true), eval(call("in", decimalOne, attr("ints"))))
        assertEquals(TypedValue.Bool(true), eval(call("in", integer(1), decimalList)))
        assertEquals(TypedValue.Bool(false), eval(call("in", integer(2), decimalList)))
        assertEquals(TypedValue.Bool(false), eval(call("in", Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal("2.00"))), attr("ints"))))
        assertEquals(TypedValue.Bool(true), eval(call("containsItem", attr("ints"), Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal("1.0"))))))
    }

    /** @spec SPEC-460 Nr. 4 und 6 */
    @Test
    fun `interne BOOLEAN und DATE Sammlungen bleiben in der Auswertung typisiert`() {
        val booleans = Expr.ListLiteral(ExpressionCollection(DataType.BOOLEAN, listOf(TypedValue.Bool(false), TypedValue.Bool(true))))
        val dates = Expr.ListLiteral(ExpressionCollection(DataType.DATE, listOf(ObjectValue.Date(LocalDate.parse("2026-02-28")))))
        assertEquals(TypedValue.Integer(2), eval(call("size", booleans)))
        assertEquals(TypedValue.Bool(true), eval(call("in", bool(true), booleans)))
        assertEquals(TypedValue.Bool(false), eval(call("in", Expr.DateLiteral(ObjectValue.Date(LocalDate.parse("2026-03-01"))), dates)))
        val start = Expr.DateLiteral(ObjectValue.Date(LocalDate.parse("2026-01-31")))
        val added = call("dateAdd", start, integer(1), text("MONTHS"))
        assertEquals(TypedValue.Bool(true), eval(call("in", added, dates)))
        assertNull(eval(call("dateAdd", attr("missing"), integer(1), text("DAYS"))))
    }

}
