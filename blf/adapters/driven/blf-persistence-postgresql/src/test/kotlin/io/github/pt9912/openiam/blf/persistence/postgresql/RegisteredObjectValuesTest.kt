package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class RegisteredObjectValuesTest {
    private val tenant = TenantId("rot")
    private val id = UUID(0, 7)

    /**
     * @spec SPEC-254 · skalare Typen binden ihre Werte und behalten die Typen im Live- und Historienwert
     * @spec SPEC-256 Nr. 2 · die Historie erhält die Eigenschaften der geschriebenen Version
     */
    @Test
    fun bindsAndReadsEachRegisteredScalarType() {
        val date = LocalDate.of(2026, 12, 14)
        val instant = Instant.parse("2026-12-14T01:02:03.123456789Z")
        val storedInstant = Instant.parse("2026-12-14T01:02:03.123456Z")
        val uuid = UUID.fromString("1abcdef0-e123-41e1-bafb-83b8d2dbe123")
        val text = TypedValue.Text("Nia")
        val enum = TypedValue.Text("LIVE")
        val negative = TypedValue.Integer(-42)
        val zero = TypedValue.Bool(false)
        val decimal = ObjectValue.Decimal(BigDecimal("12.34"))
        val cases = listOf(
            Scalar(DataType.TEXT, text, RecordValue.Json("\"Nia\""), "\"Nia\"", "Nia"),
            Scalar(DataType.ENUM, enum, enum, "LIVE", "LIVE"),
            Scalar(DataType.INTEGER, negative, negative, -42L, -42L),
            Scalar(DataType.BOOLEAN, zero, zero, false, false),
            Scalar(DataType.DECIMAL, decimal, RecordValue.Decimal(BigDecimal("12.34")),
                BigDecimal("12.34"), BigDecimal("12.34")),
            Scalar(DataType.DECIMAL, ObjectValue.Decimal(BigDecimal("12")), RecordValue.Decimal(BigDecimal("12")),
                BigDecimal("12"), 12L),
            Scalar(DataType.DATE, ObjectValue.Date(date), RecordValue.Date(date), date, date.toString()),
            Scalar(DataType.DATETIME, ObjectValue.DateTime(instant), RecordValue.DateTime(instant),
                storedInstant.atOffset(ZoneOffset.ofHours(2)), storedInstant.toString(), ObjectValue.DateTime(storedInstant)),
            Scalar(DataType.UUID, TypedValue.Text(uuid.toString()), RecordValue.Uuid(uuid), uuid, uuid.toString()),
        )
        for (case in cases) {
            val mapping = property(case.type)
            assertEquals(case.physical, mapping.physical(case.input), case.type.name)
            assertEquals(case.output, mapping.live(row(case.jdbc)), case.type.name)
            assertEquals(case.output, mapping.fromHistory(case.history), case.type.name)
            assertNull(mapping.live(row(null)), case.type.name)
            val differentType = if (case.input is TypedValue.Text) DataType.INTEGER else DataType.TEXT
            assertNull(property(differentType).physical(case.input), case.type.name)
            if (case.type != DataType.DECIMAL || case.history is BigDecimal) {
                assertEquals(case.history, objectHistoryValue(case.input), case.type.name)
            }
        }
        assertEquals(storedInstant.atOffset(ZoneOffset.UTC), recordParameter(RecordValue.DateTime(instant)))
    }

    /**
     * @spec SPEC-254 Nr. 5 · Nullzeichen bleiben vom Markerwortlaut unterscheidbar und verlangen einen gültigen Marker
     */
    @Test
    fun distinguishesNullSeparatedTextFromTextThatLooksLikeTheMarker() {
        val property = property(DataType.TEXT)
        val original = TypedValue.Text("\u0000A\u0000\u0000😀\u0000")
        val marker = """{"textParts":["","A","","😀",""]}"""
        val markerText = TypedValue.Text(marker)
        val encodedMarkerText = "\"{\\\"textParts\\\":[\\\"\\\",\\\"A\\\",\\\"\\\",\\\"😀\\\",\\\"\\\"]}\""

        assertEquals(RecordValue.Json(marker), property.physical(original))
        assertEquals(original, property.live(row(marker)))
        assertEquals(original, property.fromHistory(mapOf("textParts" to listOf("", "A", "", "😀", ""))))
        assertEquals(mapOf("textParts" to listOf("", "A", "", "😀", "")), objectHistoryValue(original))

        assertEquals(RecordValue.Json(encodedMarkerText), property.physical(markerText))
        assertEquals(markerText, property.live(row(encodedMarkerText)))
        assertEquals(markerText, property.fromHistory(marker))
        assertThrows<IllegalStateException> {
            property.live(row("""{"textParts":["A","B"],"weiter":true}"""))
        }
        assertThrows<IllegalStateException> {
            property.fromHistory(mapOf("textParts" to listOf("A")))
        }
    }

    /** @spec SPEC-254 Nr. 5 · einzelnes UTF-16-Surrogat ist ungültiger Objekttext */
    @Test
    fun rejectsAnIsolatedSurrogateBeforeBinding() {
        val property = property(DataType.TEXT)
        assertThrows<IllegalArgumentException> { property.physical(TypedValue.Text("\uD800")) }
        assertNull(property.searchable(TypedValue.Text("\uD800")))
        assertThrows<IllegalArgumentException> { objectHistoryValue(TypedValue.Text("\uD800")) }
        val value = TypedValue.Text("😀")
        assertEquals(RecordValue.Json("\"😀\""), property.physical(value))
    }

    /**
     * @spec SPEC-001 · Listen tragen typisierte Elemente in der gespeicherten Reihenfolge
     * @spec SPEC-254 · leere Listen und fehlende Werte bleiben verschiedene Speicherstände
     */
    @Test
    fun readsTextAndIntegerListsIncludingEmptyAndMissingLists() {
        val text = property(DataType.LIST, DataType.TEXT)
        val integer = property(DataType.LIST, DataType.INTEGER)
        val words = ObjectValue.TextList(listOf("z", "a"))
        val numbers = ObjectValue.IntegerList(listOf(4L, -2L))
        assertEquals(RecordValue.Json("""["z","a"]"""), text.physical(words))
        assertEquals(words, text.live(row("""["z","a"]""")))
        assertEquals(words, text.fromHistory(listOf("z", "a")))
        assertEquals(RecordValue.Json("[4,-2]"), integer.physical(numbers))
        assertEquals(numbers, integer.live(row("[4,-2]")))
        assertEquals(numbers, integer.fromHistory(listOf(4L, -2L)))
        assertEquals(ObjectValue.TextList(emptyList()), text.live(row("[]")))
        assertEquals(ObjectValue.IntegerList(emptyList()), integer.fromHistory(emptyList<Any>()))
        assertNull(text.live(row(null)))
        assertNull(integer.live(row(null)))
        assertNull(text.physical(numbers))
        assertNull(integer.physical(words))
    }

    /** @spec SPEC-254 Nr. 6 · Dezimalliste bewahrt die Ordnung und kanonisiert gleiche Dezimalwerte */
    @Test
    fun canonicalizesDecimalListsByValueWhileRetainingOrder() {
        val property = property(DataType.LIST, DataType.DECIMAL)
        val first = ObjectValue.DecimalList(listOf(BigDecimal("1000.00"), BigDecimal("-2.500"), BigDecimal("0.00")))
        val equal = ObjectValue.DecimalList(listOf(BigDecimal("1E+3"), BigDecimal("-2.5"), BigDecimal.ZERO))
        val reversed = ObjectValue.DecimalList(equal.values.reversed())
        val canonical = """["1E+3","-2.5","0"]"""
        assertEquals(RecordValue.Json(canonical), property.physical(first))
        assertEquals(RecordValue.Json(canonical), property.physical(equal))
        assertEquals(RecordValue.Json("""["0","-2.5","1E+3"]"""), property.physical(reversed))
        assertEquals(listOf("1E+3", "-2.5", "0"), objectHistoryValue(first))
        assertEquals(equal, property.live(row(canonical)))
        assertEquals(equal, property.fromHistory(listOf("1E+3", "-2.5", "0")))
        assertEquals(ObjectValue.DecimalList(emptyList()), property.live(row("[]")))
    }

    /** @spec SPEC-254 Nr. 6 · ein einziges unzulässiges Element weist den gesamten gespeicherten Stand ab */
    @Test
    fun rejectsEachNoncanonicalDecimalInLiveAndHistoricalState() {
        val layout = layout(PropertyDefinition("wert", DataType.LIST, elementType = DataType.DECIMAL))
        for (element in listOf("1.25", "null", "\"-2.50\"", "\"-0\"", "\"1000\"")) {
            val json = """["0",$element,"1E+3"]"""
            val live = assertThrows<IllegalStateException> {
                layout.live(result(mapOf("a_wert" to json)), tenant)
            }
            val historical = assertThrows<IllegalStateException> {
                layout.historical(result(mapOf("state" to """{"wert":$json}""")), tenant)
            }
            assertEquals("gespeicherter Objektstand passt nicht zum registrierten Typ", live.message)
            assertEquals(live.message, historical.message)
        }
    }

    /**
     * @spec SPEC-001 · UUID über ihre kanonische Textform
     * @spec SPEC-254 · gespeichertes Pseudonym ist die Form des Werts
     */
    @Test
    fun bindsCanonicalUuidAndReadsOnlyTheFormOfEachPseudonymization() {
        val uuid = property(DataType.UUID)
        assertEquals(RecordValue.Uuid(UUID(0, 1)), uuid.physical(TypedValue.Text(UUID(0, 1).toString())))
        assertNull(uuid.physical(TypedValue.Text("00000000-0000-0000-0000-00000000000A")))
        assertNull(uuid.searchable(TypedValue.Text("keine Kennung")))
        assertNull(property(DataType.TEXT).physical(PseudonymizedValue("gespeicherte Form")))
        for (mode in listOf(Pseudonymization.TOKENIZED, Pseudonymization.DETERMINISTIC)) {
            val property = RegisteredObjectProperty(PropertyDefinition("wert", DataType.TEXT, pseudonymization = mode), TYPE)
            val pseudonym = PseudonymizedValue("gespeicherte Form")
            assertEquals(TypedValue.Text(pseudonym.form), property.physical(pseudonym))
            assertEquals(pseudonym.form, objectHistoryValue(pseudonym))
            assertEquals(pseudonym, property.live(row(pseudonym.form)))
            assertEquals(pseudonym, property.fromHistory(pseudonym.form))
            assertNull(property.physical(TypedValue.Text("Klartext")))
        }
    }

    /**
     * @spec SPEC-256 Nr. 2 und Nr. 11 · Snapshot bindet Basis-, Erweiterungs- und Markerspalten
     * @spec SPEC-254 Nr. 4 · gemischte Schreibweise der Erweiterung bleibt ihrem Fachwert zugeordnet
     */
    @Test
    fun mapsCalculatedAndExtensionFieldsByTheirPhysicalColumns() {
        val layout = layout(
            PropertyDefinition("displayName", DataType.TEXT, calculated = true),
            PropertyDefinition("summary", DataType.INTEGER, calculated = true),
            PropertyDefinition("x_label", DataType.TEXT),
        )
        val label = TypedValue.Text("Erweiterung")
        val determined = instance(mapOf("displayName" to TypedValue.Text("Nia"), "summary" to TypedValue.Integer(3),
            "x_label" to label))
        val undetermined = instance(mapOf("displayName" to UndeterminedValue, "summary" to UndeterminedValue, "x_label" to label))
        val missing = instance(mapOf("x_label" to label))
        assertEquals("obj_objekt", layout.table)
        assertEquals("obj_objekt_history", layout.history)
        assertEquals(listOf("a_displayname", "a_summary", "a_x_label", "undetermined_attributes"), layout.valueColumns)

        assertEquals(listOf(RecordJsonParameter("\"Nia\""), 3L, RecordJsonParameter("\"Erweiterung\""), null),
            layout.parameters(determined))
        assertEquals(listOf(null, null, RecordJsonParameter("\"Erweiterung\""),
            RecordJsonParameter("""["displayName","summary"]""")), layout.parameters(undetermined))
        assertEquals(listOf(null, null, RecordJsonParameter("\"Erweiterung\""), null), layout.parameters(missing))

        assertEquals(determined, layout.live(result(mapOf(
            "a_x_label" to "\"Erweiterung\"", "a_summary" to 3L, "undetermined_attributes" to null, "a_displayname" to "\"Nia\"",
        )), tenant))
        assertEquals(undetermined, layout.live(result(mapOf(
            "a_summary" to null, "undetermined_attributes" to """["displayName","summary"]""",
            "a_x_label" to "\"Erweiterung\"", "a_displayname" to null,
        )), tenant))
        assertEquals(missing, layout.live(result(mapOf(
            "a_summary" to null, "a_x_label" to "\"Erweiterung\"", "undetermined_attributes" to null, "a_displayname" to null,
        )), tenant))
        assertEquals(undetermined, layout.historical(result(mapOf(
            "state" to """{"displayName":{"undetermined":true},"summary":{"undetermined":true},"x_label":"Erweiterung"}""",
        )), tenant))
        assertEquals(missing, layout.historical(result(mapOf("state" to """{"x_label":"Erweiterung"}""")), tenant))
        val plain = layout(PropertyDefinition("x_label", DataType.TEXT))
        assertEquals(listOf("a_x_label"), plain.valueColumns)
        assertEquals(missing, plain.live(result(mapOf("a_x_label" to "\"Erweiterung\"")), tenant))
    }

    /** @spec SPEC-256 Nr. 2 · ein unbestimmter berechneter Wert hat genau eine Markierung und keine gesetzte Spalte */
    @Test
    fun rejectsAnInconsistentCalculatedMarkerWithoutReturnOfAPartialObject() {
        val layout = layout(
            PropertyDefinition("displayName", DataType.TEXT, calculated = true),
            PropertyDefinition("x_label", DataType.TEXT),
        )
        val badStates = listOf(
            mapOf("a_displayname" to "\"gesetzt\"", "a_x_label" to "\"Label\"",
                "undetermined_attributes" to """["displayName"]"""),
            mapOf("a_displayname" to null, "a_x_label" to "\"Label\"", "undetermined_attributes" to """["x_label"]"""),
            mapOf("a_displayname" to null, "a_x_label" to "\"Label\"", "undetermined_attributes" to """["unbekannt"]"""),
            mapOf("a_displayname" to null, "a_x_label" to "\"Label\"", "undetermined_attributes" to """[5]"""),
        )
        for (state in badStates) {
            assertThrows<IllegalStateException> { layout.live(result(state), tenant) }
        }
        assertThrows<IllegalStateException> { layout.historical(result(
            mapOf("state" to """{"x_label":{"undetermined":true}}"""),
        ), tenant) }
    }

    private fun property(type: DataType, elementType: DataType? = null): RegisteredObjectProperty {
        val definition = PropertyDefinition(
            "wert",
            type,
            elementType = elementType,
            decimal = DecimalDefinition(8, 2).takeIf { type == DataType.DECIMAL || elementType == DataType.DECIMAL },
            enumValues = listOf("LIVE").takeIf { type == DataType.ENUM },
        )
        return RegisteredObjectProperty(definition, TYPE)
    }

    private fun layout(vararg definitions: PropertyDefinition) =
        RegisteredObjectLayout(SchemaSnapshot(TYPE, "schema", definitions.toList(), emptyList()))

    private fun instance(properties: Map<String, ObjectValue>) = ObjectInstance(tenant, id, TYPE, "schema", 7, properties)

    private fun row(value: Any?): RecordRows = namedRows(mapOf("a_wert" to value)).apply { assertTrue(next()) }

    private fun result(columns: Map<String, Any?>): RecordRows =
        namedRows(columns + mapOf("version" to 7L, "schema_version" to "schema", "id" to id))
            .apply { assertTrue(next()) }

    private data class Scalar(
        val type: DataType,
        val input: ObjectValue,
        val physical: RecordValue,
        val jdbc: Any,
        val history: Any,
        val output: ObjectValue = input,
    )

    private companion object {
        const val TYPE = "objekt"
    }
}
