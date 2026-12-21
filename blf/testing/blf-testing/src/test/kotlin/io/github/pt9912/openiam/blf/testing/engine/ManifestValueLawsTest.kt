package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.DirectoryFacts
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Endliche Prädikatsfälle über neutrale Tabellennamen. */
class ManifestValueLawsTest {
    private val first = TableIdentity("alpha")
    private val second = TableIdentity("beta")
    private val layout = CurrentModuleLayout("test-layout", null, emptyList())

    /** @spec SPEC-446 Nr. 5 · kardinalitätsgleiche Verzeichnisbestätigung */
    @Test
    fun `die Kardinalität des Verzeichnisses stimmt mit seiner Namensmenge überein`() {
        val names = linkedSetOf("alpha", "beta")
        val value = DirectoryFacts(names, 2)
        names.clear()
        assertEquals(setOf("alpha", "beta"), value.artifactNames)
        assertThrows<IllegalArgumentException> { DirectoryFacts(setOf("alpha", "beta"), 1) }
        assertThrows<IllegalArgumentException> { DirectoryFacts(setOf("alpha", "beta"), 3) }
    }

    /** @spec SPEC-446 Nr. 5 · vollständige endliche Mitgliedschaftstabelle der neutralen Belegform */
    @Test
    fun `genau die geforderten eindeutigen und leeren Befunde erzeugen den Beleg`() {
        for (required in listOf(emptySet(), setOf(first), setOf(second), setOf(first, second))) {
            for (a in states(first)) {
                for (b in states(second)) {
                    val observations = listOfNotNull(a, b)
                    val expected = listOf(first to a, second to b).all { (id, value) ->
                        if (id in required) value?.state == TableState.EMPTY else value == null
                    }
                    val facts = TableFacts(layout.artifactName, layout.layoutIdentity, required, observations)
                    assertEquals(expected, EmptyModuleProof.proveEmpty(facts) != null, "$required / $observations")
                }
            }
        }
        val duplicate = TableFact(first, TableState.EMPTY)
        assertEquals(null, EmptyModuleProof.proveEmpty(TableFacts(
            layout.artifactName, layout.layoutIdentity, setOf(first), listOf(duplicate, duplicate),
        )))
    }

    private fun states(id: TableIdentity) = listOf(null, TableFact(id, TableState.EMPTY), TableFact(id, TableState.OCCUPIED),
        TableFact(id, TableState.UNREADABLE, IllegalStateException("Probe")))
}
