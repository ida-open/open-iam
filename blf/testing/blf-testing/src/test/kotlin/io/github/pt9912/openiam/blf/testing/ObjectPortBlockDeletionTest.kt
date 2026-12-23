package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Das Löschen eines Objekts entfernt seine Vermerke mit der Version, die der Speicher führt:
 * über den portablen Zugang auch einen Vermerk mit Listenwert, ohne ihn einen Vermerk mit einem Einzelwert.
 *
 * @spec SPEC-441 Nr. 6 i)
 */
class ObjectPortBlockDeletionTest {
    private val tenant = TenantId("loeschen")
    private val rights = ObjectRights(readTypes = setOf("item"), create = setOf("item"), delete = setOf("item"))
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "autor")))

    private fun fixture(typedOnly: Boolean) = ObjectPortKernelFixture(typedOnly).apply {
        declareType("item", setOf("name", "note"))
    }

    private fun delete(fixture: ObjectPortKernelFixture, block: (java.util.UUID) -> Unit) {
        val admin = fixture.principal(tenant, "admin", rights)
        val id = fixture.component.create(admin, ObjectCreation("seed", "item", mapOf("name" to TypedValue.Text("n"))))
            .objectId
        block(id)
        assertEquals(2L, fixture.component.delete(admin, ObjectDeletion("delete", "item", id, 1)).version)
    }

    /** Rot, wenn das Löschen ohne portablen Zugang den Vermerk nicht sucht oder mit falscher Version entfernt. */
    @Test
    fun `ohne portablen Zugang entfernt das Löschen den Vermerk mit einem Einzelwert`() {
        val fixture = fixture(typedOnly = true)
        assertTrue(fixture.jobs !is PortableRecalculationBlocks)
        delete(fixture) { id ->
            val block = RecalculationBlock(tenant, id, "note", TypedValue.Text("alt"), emptyList(), causes, emptyList(),
                Instant.EPOCH, 3)
            fixture.inTenant(tenant) { tx -> assertTrue(fixture.jobs.putBlock(tx, tenant, block, null)) }
            assertEquals(1, fixture.state.blocks.size)
        }
        assertTrue(fixture.state.blocks.isEmpty())
    }

    /** Rot, wenn das Löschen den Vermerk mit einem Listenwert nicht entfernt. */
    @Test
    fun `mit portablem Zugang entfernt das Löschen den Vermerk mit einem Listenwert`() {
        val fixture = fixture(typedOnly = false)
        val portable = fixture.jobs as PortableRecalculationBlocks
        delete(fixture) { id ->
            val block = PortableRecalculationBlock(RecalculationBlockKey(tenant, id, "note"),
                ObjectValue.IntegerList(listOf(3, 5)), emptyList(), causes, emptyList(), Instant.EPOCH, 3)
            fixture.inTenant(tenant) { tx -> assertTrue(portable.putPortableBlock(tx, tenant, block, null)) }
            assertEquals(1, fixture.state.blocks.size)
        }
        assertTrue(fixture.state.blocks.isEmpty())
    }
}
