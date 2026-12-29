package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.State
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/** Der erste Schritt schreibt die Entscheidung ins auslösende Objekt, der zweite liest sie wieder. */
internal class ProcessEqualityKernelTest {
    private var outage: ErrorCode? = null
    private var noKey = false
    private var distinct = false
    private var original: String? = null
    private val seen = mutableListOf<String>()
    private val source = PolicyDataSource { tx, scope, restricted ->
        val data = MemoryPolicyData(null, MemoryDeterminations()).view(tx, scope, restricted)
        object : PolicyReadView by data {
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm> {
                seen += form
                outage?.let { throw BlfException(it) }
                if (noKey) return emptyList()
                val start = original ?: form.also { original = it }
                val value = if ((form == start) == distinct) "B" else "A"
                return listOf(EqualityForm("gemeinsam", "D1.gemeinsam." + value.repeat(42) + "A"))
            }
        }
    }

    private fun start() = ProcessPseudonymKernelWorld("title", compare = source).also {
        it.order("erste")
        it.foreign("zweite")
    }

    /**
     * @spec SPEC-238 Nr. 1 f) Ausfall meldet der Schritt vor der Wirkung.
     * @spec SPEC-124
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `Ausfall und defekte Form wiederholen ohne Versuch und bewirken einmal`() {
        val kernel = start()
        for ((index, code) in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE).withIndex()) {
            outage = code
            assertEquals(State("merke", "RUNNING", 0, index + 1L), kernel.advance())
            assertEquals(TypedValue.Text(""), kernel.note())
            assertEquals(emptyList<Any>(), kernel.selections())
        }
        outage = null
        assertEquals(State("setzen", "RUNNING", 0), kernel.advance())
        assertEquals(TypedValue.Text("gleich"), kernel.note())
        assertEquals(3L, kernel.noteVersion())
        assertEquals(State("beenden", "RUNNING", 0), kernel.advance())
        assertEquals("gleich", kernel.written())
        assertEquals(2L, kernel.world.current(kernel.target).version)
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (2) Ursprüngliches Feld bleibt nach beiden Eingabeversionen bekannt
     * @spec SPEC-238 Nr. 1 b) Audit und Ergebnis ohne Formen und Kennung
     */
    @Test
    fun `das Ergebnis der gespeicherten Eingaben bestimmt den zweiten Befehl`() {
        for (different in listOf(false, true)) {
            distinct = different
            original = null
            seen.clear()
            val kernel = start()
            val expected = if (different) "anders" else "gleich"
            assertEquals(State("setzen", "RUNNING", 0), kernel.advance())
            val forms = seen.toList()
            kernel.steps.advantage = { different && kernel.prepared.last() == "gleich" }
            assertEquals(3, forms.toSet().size, "Zwei Kandidaten und ein Ziel")
            seen.clear()
            assertEquals(State("beenden", "RUNNING", 0), kernel.advance())
            assertEquals(expected, kernel.written(), "$forms $seen ${kernel.prepared} ${kernel.selections()}")
            assertEquals(forms.take(2), seen.take(2))
            assertEquals(2, seen.take(2).size)
            val output = listOf(kernel.world.fixture.state.audit, kernel.written(), kernel.state()).toString()
            for (secret in forms + listOf("gemeinsam", "D1.")) assertFalse(secret in output)
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Offene Position und Ausfall der Schlüssellesung bei der erneuten Auswertung */
    @Test
    fun `nur der nicht entscheidbare Vergleich oeffnet die Position`() {
        val kernel = start()
        assertEquals(State("setzen", "RUNNING", 0), kernel.advance())
        val choices = kernel.selections()
        outage = ErrorCode.POLICY_UNAVAILABLE
        assertEquals(State("setzen", "RUNNING", 0, 1), kernel.advance())
        assertEquals(choices, kernel.selections())
        assertEquals("ziel", kernel.written())
        outage = null
        noKey = true
        assertEquals(State("beenden", "RUNNING", 0), kernel.advance())
        assertEquals(choices.size + 1, kernel.selections().size)
    }
}
