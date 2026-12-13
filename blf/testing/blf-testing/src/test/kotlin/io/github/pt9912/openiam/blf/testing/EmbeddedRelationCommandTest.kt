package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.MutationRightsWorld.Companion.LINK
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Objektbefehl mit eingebetteter Relation: Wert, Relation, Aufträge, Ereignis und Aufzeichnung der `commandId`
 * entstehen im selben Versuch, die Wiederholung gibt dasselbe Ergebnis.
 *
 * @spec SPEC-440 Nr. 5 l)
 * @spec SPEC-440 Nr. 5 m)
 */
internal class EmbeddedRelationCommandTest {
    private val test = MutationRightsWorld()

    @Test
    fun `gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch`() {
        val before = test.state()
        val command = test.update()
        val result = test.component.update(test.context, command)
        val after = test.state()
        assertEquals(2L, result.version)
        assertEquals(before.revision + 1, after.revision)
        assertNotNull(after.relation)
        assertEquals(LINK, after.relation?.relationTypeId)
        assertEquals(1L, after.relation?.version)
        assertNotNull(after.command)
        assertTrue((after.jobs - before.jobs).isNotEmpty())
        assertTrue((after.outbox - before.outbox).isNotEmpty())
        assertNull(after.value?.properties?.get("summary"))
        assertEquals(result, test.component.update(test.context, command))
        assertEquals(after, test.state())
        assertEquals(listOf("EXECUTED"), test.outcomes())
    }
}
