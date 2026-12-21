package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortGroup
import io.github.pt9912.openiam.blf.api.InitializationPortPlan
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Endliche Prädikatstabellen der tatsächlich vom Engine-Empfänger verwendeten neutralen Wertoperationen. */
class ManifestKernelLawsTest {
    /** @spec SPEC-446 Nr. 5 · Domänengleichheit und lesbare Leerheit */
    @Test
    fun `die ausgegebenen Befunde werden von Kern und API auf gleiche Wertgesetze geprüft`() {
        val first = TableIdentity("alpha")
        val second = TableIdentity("beta")
        val layout = CurrentModuleLayout("test-layout", null, emptyList())
        val domains = listOf(emptySet(), setOf(first), setOf(second), setOf(first, second))
        for (required in domains) {
            for (a in states(first)) {
                for (b in states(second)) {
                    val expected = listOf(first to a, second to b).all { (id, value) ->
                        if (id in required) value?.state == TableState.EMPTY else value == null
                    }
                    val facts = TableFacts(layout.artifactName, layout.layoutIdentity, required, listOfNotNull(a, b))
                    assertEquals(expected, ManifestFactsKernel.completeEmpty(facts))
                    assertEquals(expected, EmptyModuleProof.proveEmpty(facts) != null)
                }
            }
        }
        val observation = TableFact(first, TableState.EMPTY)
        val duplicate = TableFacts(layout.artifactName, layout.layoutIdentity, setOf(first), listOf(observation, observation))
        assertEquals(false, ManifestFactsKernel.completeEmpty(duplicate))
        assertEquals(null, EmptyModuleProof.proveEmpty(duplicate))
    }

    /** @spec SPEC-341 Nr. 1 i) · Projektion aktiver Gruppen */
    @Test
    fun `die Projektion übernimmt genau die aktiven neutralen Gruppen`() {
        val always = InitializationPort("alpha", String::class.java)
        val first = InitializationPort("beta", String::class.java)
        val second = InitializationPort("gamma", String::class.java)
        for (a in listOf(false, true)) {
            for (b in listOf(false, true)) {
                val plan = InitializationPortPlan(listOf(always), InitializationPortGroup(a, first), InitializationPortGroup(b, second))
                val expected = listOfNotNull(always, first.takeIf { a }, second.takeIf { b })
                assertEquals(expected, plan.obligations)
                assertEquals(expected, ManifestPortKernel.active(plan.always, plan.conditional))
            }
        }
    }

    private fun states(id: TableIdentity) = listOf(null, TableFact(id, TableState.EMPTY), TableFact(id, TableState.OCCUPIED),
        TableFact(id, TableState.UNREADABLE, IllegalStateException("Probe")))
}
