package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Die Sperre und die Versionslesung der Standwahl liefern eine Zeile eines anderen Mandanten oder eine eigene zu einer
 * anderen Kennung. Jeder Fall mit fremder Zeile läuft auch mit fehlender; beide haben dasselbe Ergebnis.
 */
internal class ProcessForeignRowsTest : OriginalStateFixture() {
    private val foreign = TenantId("t2")

    private fun ObjectInstance.strange() = copy(tenantId = foreign, properties = mapOf("source" to TypedValue.Text("fremd")))

    private fun ObjectVersionWithProvenance.strange() = copy(instance = instance.strange())

    /** Ein `UPDATE_OBJECT` kopiert `source` nach `label`; die Versionen 2 und 3 schrieb ein Dritter. */
    private fun copying(): UUID {
        steps = process(update("schreiben", "label" to attr("source")), update("lesen", "gelesen" to attr("label")))
        val id = first("label" to "0", "source" to "o")
        version(2, mapOf("label" to "0", "source" to "x"), p3)
        version(3, mapOf("label" to "0", "source" to "n"), p3)
        return id
    }

    /** Ausgang des fälligen Schritts und alles, was er hinterließ, ohne zufällige Kennungen. */
    private fun ran(id: UUID): List<Any?> {
        val outcome = stepAssign(id)
        val after = instance(id)
        return listOf(
            outcome, after.status, after.currentStep, after.stepAttempts, after.results.size, after.originalState,
            followUps(id).size, applied.toList(), commands.size, versions.keys.toList(),
            selections().map { Triple(it.outcome, it.processSelection?.stepId, it.processSelection?.basisReason) },
        )
    }

    private fun failure(id: UUID) = assertThrows<RuntimeException> { peek(id) }
        .let { Triple(it.javaClass, it.message, it.cause) }

    private fun <T> each(cases: Iterable<T>, run: ProcessForeignRowsTest.(T) -> Unit) =
        cases.forEach { ProcessForeignRowsTest().run(it) }

    /** Ergebnis je Lage in eigener Welt; die Lage gilt ab dem fälligen Schritt. */
    private fun <T> inWorld(condition: ProcessForeignRowsTest.() -> Unit, run: ProcessForeignRowsTest.(UUID) -> T): T =
        with(ProcessForeignRowsTest()) {
            val id = copying()
            condition()
            run(id)
        }

    /**
     * V1: Unter der Sperre steht ein Objekt eines anderen Mandanten. Der Versuch scheitert wie bei fehlendem Objekt:
     * keine Wahl, keine Wirkung.
     *
     * @spec SPEC-300 Nr. 5 und 6 gesperrtes Objekt wie eine unbenutzte Kennung
     */
    @Test
    fun `ein fremdes Objekt unter der Sperre gilt als fehlend`() {
        val gone: ProcessForeignRowsTest.() -> Unit = { lockedRow = { null } }
        val strange: ProcessForeignRowsTest.() -> Unit = { lockedRow = { it?.strange() } }
        assertEquals(
            Triple(BlfException::class.java, "schreiben: auslösendes Objekt fehlt", null), inWorld(gone) { failure(it) },
        )
        assertEquals(inWorld(gone) { failure(it) }, inWorld(strange) { failure(it) })
        val expected = listOf(
            StepOutcome.RETRY, ProcessKernel.RUNNING, "schreiben", 1L, 0, emptyList<Any>(), 0, emptyList<Any>(), 0,
            listOf(1L, 2L, 3L), emptyList<Any>(),
        )
        assertEquals(expected, inWorld(gone) { ran(it) })
        assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeMessages {
            assertEquals(expected, inWorld(strange) { ran(it) })
        })
    }

    /**
     * V2: Die Ereignisversion, eine Version dazwischen und die gesperrte Version in der Historie sind je fremd. Der
     * Schritt verläuft wie ohne diese Version und schreibt nichts aus ihrem Wert.
     *
     * @spec SPEC-300 Nr. 5 Version der Historie
     * @spec SPEC-401 Nr. 4 g) fehlende Version
     */
    @Test
    fun `eine fremde Version der Historie fehlt der Standwahl`() {
        val outcomes = mapOf(1L to StepOutcome.RETRY, 2L to StepOutcome.FAILED, 3L to StepOutcome.FAILED)
        each(outcomes.entries) { (version, outcome) ->
            val gone: ProcessForeignRowsTest.() -> Unit =
                { historyRow = { row -> row.takeUnless { it.instance.version == version } } }
            val strange: ProcessForeignRowsTest.() -> Unit =
                { historyRow = { row -> if (row.instance.version == version) row.strange() else row } }
            val missing = inWorld(gone) { ran(it) }
            assertEquals(outcome, missing.first(), "$version")
            assertEquals(listOf(emptyList<Any>(), 0, listOf(1L, 2L, 3L)), missing.subList(7, 10), "$version")
            assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeMessages {
                assertEquals(missing, inWorld(strange) { ran(it) }, "$version")
            }, "$version")
            assertEquals(inWorld(gone) { failure(it) }, inWorld(strange) { failure(it) }, "$version")
        }
    }

    /**
     * V3: Ein Eintrag nennt das Endobjekt eines Pfads in seiner Version; die Lesung liefert eine fremde. Die Position
     * ist offen wie beim gelöschten Objekt, und der fremde Wert steht in keiner Auswertung.
     *
     * @spec SPEC-300 Nr. 5 gespeicherte Eingabe
     * @spec SPEC-401 Nr. 4 a) (5)
     */
    @Test
    fun `eine fremde Version hinter einer gespeicherten Eingabe ist nicht lesbar`() {
        fun open(row: (ObjectVersionWithProvenance) -> ObjectVersionWithProvenance?): Boolean =
            with(ProcessForeignRowsTest()) {
                val id = pathed()
                historyRow = { if (it.instance.id == OTHER) row(it) else it }
                stepAssign(id)
                assertEquals(ProcessKernel.RUNNING, instance(id).status)
                assertEquals(TypedValue.Text("n"), latest().properties["gelesen"])
                assertEquals(emptyList<Any>(), recordedInputs.flatMap { it.paths.values.flatten() }
                    .filter { it.tenantId != tenant })
                entries(id).last().value == OriginalValue.Open
            }
        with(ProcessForeignRowsTest()) { assertEquals("1+o", onO(pathed(), "gelesen")) }
        assertEquals(false, open { it })
        assertEquals(true, open { null })
        assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeMessages {
            assertEquals(true, open { it.strange() })
        }.distinct())
    }

    /**
     * `schreiben` setzt `label` aus einem Pfad und `source`, das ein Dritter nach dem Ereignis änderte. Danach ändert er
     * `label`, und `lesen` ist fällig.
     */
    private fun pathed(): UUID {
        steps = process(update("schreiben", "label" to call("concat", attr("name", "einheit"), attr("source"))),
            update("lesen", "gelesen" to attr("label")))
        val unit = other(OTHER, 1, "name" to "1")
        reached = mapOf("einheit" to { listOf(unit) })
        val id = first("label" to "0", "source" to "o")
        version(2, mapOf("label" to "0", "source" to "x"), p3)
        steps(id)
        version(4, mapOf("label" to "n", "source" to "x"), p3)
        return id
    }

    /** Fälliger Schritt aus [start] und die vertragswidrige Antwort [answer] des Speichers. */
    private data class Wrong(
        val name: String, val start: ProcessForeignRowsTest.() -> UUID, val answer: ProcessForeignRowsTest.() -> Unit,
    )

    /**
     * V1a bis V3a: Eine eigene Zeile zu einer anderen Kennung beendet den Versuch mit `PERSISTENCE_UNAVAILABLE` ohne
     * Wirkung.
     *
     * @spec SPEC-441 Nr. 1 a) Objekt und Version anderer Kennung
     */
    @Test
    fun `eine eigene Zeile zu anderer Kennung ist ein Portausfall`() {
        val wrong = UUID(9, 9)
        val cases = listOf(
            Wrong("Sperre", { copying() }) { lockedRow = { it?.copy(id = wrong) } },
            Wrong("Typ unter der Sperre", { copying() }) { lockedRow = { it?.copy(typeId = UNIT) } },
            Wrong("Historie", { copying() }) { historyRow = { it.copy(instance = it.instance.copy(id = wrong)) } },
            Wrong("Eingabe", { pathed() }) {
                historyRow = { if (it.instance.id == OTHER) it.copy(instance = it.instance.copy(id = wrong)) else it }
            },
        )
        each(cases) { (name, start, answer) ->
            val id = start()
            answer()
            val before = versions.keys.toList()
            applied.clear()
            val failure = assertThrows<BlfException>(name) { peek(id) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code, name)
            assertEquals("PERSISTENCE_UNAVAILABLE", failure.message, name)
            assertNull(failure.cause, name)
            assertEquals(BlfException::class.java, failure.javaClass, name)
            assertEquals(listOf(StoreAnswers.BROKEN), storeMessages { assertEquals(StepOutcome.RETRY, stepAssign(id), name) })
            assertEquals(1L, instance(id).stepAttempts, name)
            assertEquals(emptyList<Any>(), applied, name)
            assertEquals(before, versions.keys.toList(), name)
        }
    }
}
