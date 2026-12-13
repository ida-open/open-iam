package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.testing.MutationRightsWorld.Companion.OTHER_AUTHOR
import io.github.pt9912.openiam.blf.testing.MutationRightsWorld.Companion.OTHER_END_AUTHOR
import io.github.pt9912.openiam.blf.testing.MutationRightsWorld.Companion.READ_AUTHOR
import io.github.pt9912.openiam.blf.testing.MutationRightsWorld.Companion.READ_END_AUTHOR
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Rückschreiben der Neuberechnung unter der Rechteprüfung: Urheber der gelesenen offenen Eingaben und die
 * Erstbestimmung aus der Anlage.
 */
internal class RecalculationAuthorsTest {
    private val test = MutationRightsWorld()

    /** @spec SPEC-386 Nr. 8 b) */
    @Test
    fun `Rückschreiben führt den offenen Urheber allein der gelesenen Kante`() {
        test.component.update(test.context, test.update())
        test.addOpenEdgeCauses()
        val before = test.state()
        assertEquals(JobOutcome.COMPLETED, test.calculate())
        val after = test.state()
        assertEquals(TypedValue.Text("nachher"), after.value?.properties?.get("summary"))
        val authors = test.eventActors(after.outbox - before.outbox)
        assertTrue(READ_AUTHOR in authors)
        assertFalse(OTHER_AUTHOR in authors)
    }

    /** @spec SPEC-386 Nr. 4 e) */
    @Test
    fun `Rückschreiben der Erstbestimmung aus der Anlage prüft das Objekt als neu angelegt`() {
        val created = test.component.create(test.context, test.createLinked())
        assertEquals(setOf(JobOutcome.COMPLETED), test.calculateAll()[created.objectId]?.toSet())
        assertEquals(TypedValue.Text("nachher") to false, test.summary(created.objectId))
        val write = test.checked.single { it.context == RightsCheckContext.RECALCULATION_WRITE }
            .planned.objects.single()
        assertNull(write.before)
        assertEquals(created.objectId, write.after?.id)
    }

    /** @spec SPEC-386 Nr. 8 b) */
    @Test
    fun `Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts`() {
        test.component.update(test.context, test.update())
        test.addOpenEndCauses()
        val before = test.state()
        assertEquals(JobOutcome.COMPLETED, test.calculate())
        val after = test.state()
        assertEquals(TypedValue.Text("nachher"), after.value?.properties?.get("summary"))
        val authors = test.eventActors(after.outbox - before.outbox)
        assertTrue(READ_END_AUTHOR in authors)
        assertFalse(OTHER_AUTHOR in authors)
        assertFalse(OTHER_END_AUTHOR in authors)
    }
}
