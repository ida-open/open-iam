package io.github.pt9912.openiam.blf.engine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Elementweise Wahrheitstabelle der Mengendifferenz für neutrale Artefaktnamen. */
class ModuleBindingLawsTest {
    /** @spec SPEC-428 Nr. 8 · exakte Differenz */
    @Test
    fun `die Differenz enthält genau die erforderlichen ungebundenen Namen`() {
        val names = listOf("alpha", "beta")
        val sets = listOf(emptySet(), setOf("alpha"), setOf("beta"), names.toSet())
        for (required in sets) {
            for (bound in sets) {
                val result = ModuleBindingKernel.missing(required, bound)
                for (name in names) {
                    assertEquals(name in required && name !in bound, name in result)
                }
                assertEquals(result, result.intersect(names.toSet()))
            }
        }
    }
}
