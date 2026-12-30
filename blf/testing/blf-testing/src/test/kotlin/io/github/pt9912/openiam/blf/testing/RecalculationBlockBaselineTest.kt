package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.CALC
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.TYPE
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Der Vermerk eines abgewiesenen berechneten Attributs trägt `baseline` als letzten bestimmten Wert in seiner Form,
 * und die Vorschau liefert ihn als Vorherwert. Je Zelle der Matrix der Stände des Vorherwerts: abwesend,
 * `UndeterminedValue`, jede Wertform, ohne und mit bestehendem Vermerk.
 */
internal class RecalculationBlockBaselineTest {
    /** Eine Zelle: Datentyp von `src` und `calc`, Vorherwert, ein Wert der Eingabe und ein anderer. */
    private data class Cell(
        val name: String, val type: DataType, val element: DataType?, val value: ObjectValue?,
        val src: ObjectValue, val other: ObjectValue,
    ) {
        /** `baseline` ist der Vorherwert, bei abwesendem und bei unbestimmtem `null`. */
        val baseline: ObjectValue? get() = value.takeUnless { it == UndeterminedValue }
    }

    private val text = TypedValue.Text("alt")
    private val absent = Cell("abwesend", DataType.TEXT, null, null, text, TypedValue.Text("neu"))
    private val undetermined = absent.copy(name = "unbestimmt", value = UndeterminedValue)

    /** Jede Wertform eines berechneten Attributs; Datum und Zeitpunkt wertet keine Regel aus. */
    private val forms = listOf(
        absent.copy(name = "Einzelwert Text", value = text, src = TypedValue.Text("quelle")),
        Cell("Decimal", DataType.DECIMAL, null, ObjectValue.Decimal(BigDecimal("1.5")),
            ObjectValue.Decimal(BigDecimal("2")), ObjectValue.Decimal(BigDecimal("3"))),
        Cell("IntegerList", DataType.LIST, DataType.INTEGER, ObjectValue.IntegerList(listOf(3, 5)),
            ObjectValue.IntegerList(listOf(4)), ObjectValue.IntegerList(listOf(6))),
        Cell("leere IntegerList", DataType.LIST, DataType.INTEGER, ObjectValue.IntegerList(emptyList()),
            ObjectValue.IntegerList(listOf(4)), ObjectValue.IntegerList(listOf(6))),
        Cell("TextList", DataType.LIST, DataType.TEXT, ObjectValue.TextList(listOf("a", "")),
            ObjectValue.TextList(listOf("b")), ObjectValue.TextList(listOf("c"))),
        Cell("DecimalList", DataType.LIST, DataType.DECIMAL,
            ObjectValue.DecimalList(listOf(BigDecimal("1.5"), BigDecimal("2"))),
            ObjectValue.DecimalList(listOf(BigDecimal("3"))), ObjectValue.DecimalList(listOf(BigDecimal("4")))),
    )
    private val cells = listOf(absent, undetermined) + forms
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())

    private fun world(cell: Cell) = BlockBaselineWorld(cell.type, cell.element)

    private fun each(cells: List<Cell>, check: (Cell) -> Unit): List<DynamicTest> =
        cells.map { cell -> dynamicTest(cell.name) { check(cell) } }

    /**
     * Rot, wenn der Vermerk den Vorherwert nicht in seiner Form führt, auch einer Liste (Zellen ohne Vermerk).
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @TestFactory
    fun `ein neuer Vermerk führt den Vorherwert in seiner Form als baseline`() = each(cells) { cell ->
        val test = world(cell).apply { verdict = reject }
        test.seed(cell.value, cell.src)
        assertEquals(JobOutcome.COMPLETED, test.recalculate(cell.other))
        val block = checkNotNull(test.block()) { "kein Vermerk" }
        assertEquals(cell.baseline, block.baseline)
        assertEquals(1L, block.version)
        assertEquals(UndeterminedValue, test.value())
    }

    /**
     * Rot, wenn die Überschreitung der Grenze den Listenwert nicht als `baseline` führt.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @TestFactory
    fun `die Überschreitung der Grenze führt den Vorherwert in seiner Form als baseline`() = each(forms) { cell ->
        val test = world(cell).apply { verdict = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList()) }
        test.seed(cell.value, cell.src)
        assertEquals(JobOutcome.RETRY, test.recalculate(cell.other))
        assertEquals(cell.baseline, test.block()?.baseline)
    }

    /**
     * Rot, wenn ein weiterer abgewiesener Vorteil `baseline` ersetzt oder den Vermerk einer Liste nicht liest.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @TestFactory
    fun `ein bestehender Vermerk behält seine baseline`() = each(cells) { cell ->
        val test = world(cell).apply { verdict = reject }
        test.seed(UndeterminedValue, cell.src)
        val seeded = test.seedBlock(cell.baseline)
        assertEquals(JobOutcome.COMPLETED, test.recalculate(cell.other))
        val block = checkNotNull(test.block())
        assertEquals(cell.baseline, block.baseline)
        assertEquals(seeded.version + 1, block.version)
        assertEquals(UndeterminedValue, test.value())
    }

    /**
     * Rot, wenn der Vermerk einer Liste beim Vergleich der Berechnung nicht gelesen wird oder verloren geht.
     *
     * @spec SPEC-386 Nr. 9 a) (2)
     */
    @TestFactory
    fun `ein bestehender Vermerk bleibt, solange die Berechnung nicht seine baseline ergibt`() = each(cells) { cell ->
        val test = world(cell).apply { verdict = RightsCheck.Allow(emptySet(), emptyList()) }
        test.seed(UndeterminedValue, cell.src)
        val seeded = test.seedBlock(cell.baseline)
        assertEquals(JobOutcome.COMPLETED, test.recalculate(cell.other))
        assertEquals(seeded, test.block())
        assertEquals(UndeterminedValue, test.value())
    }

    /**
     * Rot, wenn eine Berechnung, die `baseline` ergibt, den Vermerk nicht beendet; die Gleichheit folgt dem Wert.
     *
     * @spec SPEC-386 Nr. 9 a) (2)
     */
    @TestFactory
    fun `eine Berechnung gleich baseline beendet den Vermerk`() = each(forms) { cell ->
        val test = world(cell).apply { verdict = RightsCheck.Allow(emptySet(), emptyList()) }
        test.seed(UndeterminedValue, cell.src)
        test.seedBlock(cell.baseline)
        assertEquals(JobOutcome.COMPLETED, test.recalculate(checkNotNull(cell.value)))
        assertNull(test.block())
        assertEquals(cell.value, test.value())
    }

    /**
     * Rot, wenn die zweite Kodierung desselben Dezimalwerts den Vermerk nicht beendet (Wertsemantik, `AGENTS.md`).
     *
     * @spec SPEC-386 Nr. 9 a) (2)
     */
    @TestFactory
    fun `eine Berechnung mit anderer Kodierung desselben Dezimalwerts beendet den Vermerk`() = listOf(
        "Decimal" to ObjectValue.Decimal(BigDecimal("1.50")),
        "DecimalList" to ObjectValue.DecimalList(listOf(BigDecimal("1.50"), BigDecimal("2.0"))),
    ).map { (name, encoded) ->
        dynamicTest(name) {
            val cell = forms.first { it.name == name }
            val test = world(cell).apply { verdict = RightsCheck.Allow(emptySet(), emptyList()) }
            test.seed(UndeterminedValue, cell.src)
            test.seedBlock(cell.baseline)
            assertEquals(JobOutcome.COMPLETED, test.recalculate(encoded))
            assertNull(test.block())
        }
    }

    /**
     * Rot, wenn die Vorschau eines blockierten Werts nicht die `baseline` in ihrer Form als `before` liefert.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @TestFactory
    fun `die Vorschau liefert für einen blockierten Wert die baseline als before in beiden Sichten`() =
        each(cells) { cell ->
            val test = world(cell)
            test.seed(UndeterminedValue, cell.src)
            test.seedBlock(cell.baseline)
            val stored = test.stored()
            val changed = stored.copy(properties = stored.properties + ("src" to cell.other))
            val change = PlannedChange(listOf(PlannedObjectChange(stored, changed, emptyMap())), emptyList())
            val selection = PreviewSelection(setOf(CALC), emptySet(), BUDGET)
            val result = test.world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                test.preview.preview(tx, TENANT, change, selection)
            }
            val values = assertInstanceOf(PreviewResult.Values::class.java, result, "Vorschau ergibt $result")
            val expected = PreviewValues(cell.baseline, cell.other)
            assertEquals(listOf(expected), values.entries.map { it.all })
            assertEquals(listOf(expected), values.entries.map { it.withoutDormant })
        }

    private fun BlockBaselineWorld.stored(): ObjectInstance = world.state.objects[Triple(TENANT, TYPE, objectId)]!!

    private companion object {
        const val BUDGET = 1_000L
    }
}
