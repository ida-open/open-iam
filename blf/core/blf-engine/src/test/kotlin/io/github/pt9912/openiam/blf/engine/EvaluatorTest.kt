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
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Auswertung eines Ausdrucks an einem Objekt nach SPEC-460 Nr. 3, 6, 8 und 10. */
class EvaluatorTest {
    private val id = UUID.fromString("ABCDEF01-0000-0000-0000-000000000001")
    private val resource = ObjectInstance(
        TenantId("t"), id, "note", "1", 1,
        mapOf(
            "title" to TypedValue.Text("  Titel  "), "flag" to TypedValue.Bool(true),
            "tags" to ObjectValue.TextList(listOf("a")), "none" to ObjectValue.TextList(emptyList()),
            "ints" to ObjectValue.IntegerList(listOf(1)), "decs" to ObjectValue.DecimalList(emptyList()),
            "open" to UndeterminedValue,
        ),
    )

    private fun text(value: String) = Expr.Literal(AttributeType.TEXT, TypedValue.Text(value))
    private fun bool(value: Boolean) = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(value))
    private fun integer(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))
    private fun attr(name: String, vararg path: String) = Expr.Attr(name, path.toList())
    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())
    private fun eval(expr: Expr) = Evaluator.evaluate(expr, resource, emptyMap(), emptySet(), ExpressionBudget())

    /** SPEC-460 Nr. 4: Literale haben genau ihren Wert, auch ein Zeitpunkt. */
    @Test
    fun `ein Zeitpunktliteral wertet zu seinem Wert aus`() {
        val value = ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00Z"))
        assertEquals(value, eval(Expr.DateTimeLiteral(value)))
        assertEquals(TypedValue.Text("x"), eval(text("x")))
    }

    /** SPEC-460 Nr. 3 a): `$id` ist die Kennung als Text in Kleinschreibung. */
    @Test
    fun `die Objektkennung ist Text in Kleinschreibung`() {
        assertEquals(TypedValue.Text("abcdef01-0000-0000-0000-000000000001"), eval(attr(Expr.Attr.ID)))
        assertNull(eval(attr("fehlt")))
    }

    /** SPEC-460 Nr. 10 a): Ohne Kurzschluss, aber `if` wählt allein den Zweig, den die Bedingung nennt. */
    @Test
    fun `if waehlt den Zweig der Bedingung und liefert bei jedem fehlenden Argument keinen Wert`() {
        assertEquals(TypedValue.Text("ja"), eval(call("if", bool(true), text("ja"), text("nein"))))
        assertEquals(TypedValue.Text("nein"), eval(call("if", bool(false), text("ja"), text("nein"))))
        assertNull(eval(call("if", attr("fehlt"), text("ja"), text("nein"))))
        assertNull(eval(call("if", bool(true), attr("fehlt"), text("nein"))))
        assertNull(eval(call("if", bool(false), text("ja"), attr("fehlt"))))
    }

    /** SPEC-460 Nr. 10 c): `coalesce` liefert das erste vorhandene Argument, sonst keinen Wert. */
    @Test
    fun `coalesce liefert das erste vorhandene Argument`() {
        assertEquals(TypedValue.Text("b"), eval(call("coalesce", attr("fehlt"), text("b"), text("c"))))
        assertEquals(TypedValue.Text("a"), eval(call("coalesce", text("a"), text("b"))))
        assertNull(eval(call("coalesce", attr("fehlt"), attr("fehlt2"))))
    }

    /** SPEC-460 Nr. 10 b): `isNull` und `exists` sind die Ausnahmen; eine leere Sammlung gilt als nicht vorhanden. */
    @Test
    fun `isNull und exists unterscheiden fehlende Werte und leere Sammlungen`() {
        assertEquals(TypedValue.Bool(true), eval(call("isNull", attr("fehlt"))))
        assertEquals(TypedValue.Bool(false), eval(call("isNull", attr("title"))))
        assertEquals(TypedValue.Bool(false), eval(call("isNull", attr("none"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("fehlt"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("none"))))
        assertEquals(TypedValue.Bool(false), eval(call("exists", attr("decs"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("tags"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("ints"))))
        assertEquals(TypedValue.Bool(true), eval(call("exists", attr("title"))))
    }

    /** SPEC-460 Nr. 10: Ein fehlendes Argument einer anderen Funktion macht das Ergebnis fehlend. */
    @Test
    fun `eine Funktion mit einem fehlenden Argument liefert keinen Wert`() {
        assertNull(eval(call("concat", text("a"), attr("fehlt"))))
        assertNull(eval(call("eq", attr("fehlt"), text("a"))))
    }

    /** SPEC-403: Ein unbestimmter Eingabewert macht jedes Ergebnis unbestimmt, auch bei `if` und `coalesce`. */
    @Test
    fun `ein unbestimmter Wert bleibt in jedem Aufruf unbestimmt`() {
        assertEquals(UndeterminedValue, eval(call("concat", text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("if", bool(true), text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("coalesce", text("a"), attr("open"))))
        assertEquals(UndeterminedValue, eval(call("isNull", attr("open"))))
    }

    /** SPEC-460 Nr. 8: `trim` entfernt `White_Space` beidseitig, `lower` und `upper` bilden ohne Gebietsschema ab. */
    @Test
    fun `trim, lower und upper arbeiten ohne Gebietsschema`() {
        assertEquals(TypedValue.Text("Titel"), eval(call("trim", attr("title"))))
        assertEquals(TypedValue.Text("a b"), eval(call("trim", text(" 　a b\u0085\n"))))
        assertEquals(TypedValue.Text("😀 x"), eval(call("trim", text(" 😀 x "))))
        assertEquals(TypedValue.Text(""), eval(call("trim", text(" \t\r\n "))))
        assertEquals(TypedValue.Text("i"), eval(call("lower", text("I"))))
        assertEquals(TypedValue.Text("STRASSE"), eval(call("upper", text("Straße"))))
    }

    /** SPEC-460 Nr. 6: `and`, `or`, `not` und `eq`, `ne` über Wahrheitswerte und Text. */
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

    /** SPEC-460 Nr. 3 c): Ein nicht vorbereiteter Pfad ist ein Konfigurationsfehler, keine fehlende Beziehung. */
    @Test
    fun `ein nicht vorbereiteter Relationspfad ist PORT_NOT_CONFIGURED`() {
        assertEquals(
            ErrorCode.PORT_NOT_CONFIGURED,
            assertThrows<BlfException> { eval(attr("v", "rel")) }.code,
        )
    }

    /** SPEC-460 Nr. 3 c): Der Fehler der Auflösung eines Pfades wird beim Lesen geworfen. */
    @Test
    fun `der Fehler eines aufgeloesten Pfades wird beim Lesen geworfen`() {
        val failure = BlfException(ErrorCode.EVALUATION_BUDGET_EXCEEDED, "x")
        val thrown = assertThrows<BlfException> { path(attr("v", "rel"), ResolvedRelationPath(emptyList(), 0, failure)) }
        assertEquals(failure, thrown)
    }

    /** SPEC-460 Nr. 3 c): Hat jede Relation `max` 1, ist das Ergebnis ein Wert; ohne genau ein Ziel fehlt er. */
    @Test
    fun `ein Pfad ohne Sammlung liefert den Wert genau eines Ziels, sonst keinen`() {
        val one = target("v" to TypedValue.Text("x"))
        assertEquals(TypedValue.Text("x"), path(attr("v", "rel"), ResolvedRelationPath(listOf(one), 3)))
        assertNull(path(attr("v", "rel"), ResolvedRelationPath(emptyList(), 0)))
        assertNull(path(attr("v", "rel"), ResolvedRelationPath(listOf(one, one), 6)))
        assertNull(path(attr("w", "rel"), ResolvedRelationPath(listOf(one), 3)))
        assertEquals(
            TypedValue.Text(one.id.toString()),
            path(attr(Expr.Attr.ID, "rel"), ResolvedRelationPath(listOf(one), 3)),
        )
    }

    /** SPEC-460 Nr. 3 c): Eine Sammlung von Text ist nach den UTF-8-Bytes sortiert, nicht nach UTF-16-Einheiten. */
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

    /** SPEC-460 Nr. 3 c): Zahlen einer Sammlung sind aufsteigend sortiert. */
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

    /** SPEC-460 Nr. 3 c): Ein unbestimmtes Element macht die Sammlung unbestimmt; eine Sammlung ist kein Skalar. */
    @Test
    fun `eine Sammlung mit unbestimmtem Element ist unbestimmt und eine Sammlung ist kein Skalarwert`() {
        val resolved = ResolvedRelationPath(
            listOf(target("v" to TypedValue.Text("a")), target("v" to UndeterminedValue)), 4,
            collectionEnd = snapshot(DataType.TEXT),
        )
        assertEquals(UndeterminedValue, path(attr("v", "rel"), resolved))
        assertEquals(ObjectValue.TextList(listOf("a")), eval(attr("tags")))
        assertEquals(
            ErrorCode.EVALUATION_ERROR,
            assertThrows<BlfException> { Evaluator.evaluate(attr("tags"), resource) }.code,
        )
        assertEquals(TypedValue.Text("x"), Evaluator.evaluate(text("x"), resource))
    }

    /** SPEC-460 Nr. 3 c): Ein Attribut, das der Zieltyp nicht hat, und ein Elementtyp ohne Listenform sind Fehler. */
    @Test
    fun `eine Sammlung eines unbekannten Attributs oder ohne portable Listenform ist ein Auswertungsfehler`() {
        val element = target("v" to TypedValue.Bool(true))
        val unknown = ResolvedRelationPath(listOf(element), 1, collectionEnd = snapshot(DataType.TEXT))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { path(attr("w", "rel"), unknown) }.code)
        val boolean = ResolvedRelationPath(listOf(element), 1, collectionEnd = snapshot(DataType.BOOLEAN))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { path(attr("v", "rel"), boolean) }.code)
    }
}
