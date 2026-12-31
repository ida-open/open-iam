package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Liefert ein Speicher entgegen seinem Vertrag eine Zeile eines anderen Mandanten, wirkt sie weder auf den Pfad noch
 * auf die Quellen des Lesens. Dass der Speicher keine solche Zeile liefert, verlangt der Vertrag des Persistenzadapters
 * als Voraussetzung; der Fall hält die Verteidigung der Engine: Die Zeile verhält sich wie nicht vorhanden.
 *
 * Der Aufbau der Fälle: Die Doubles geben gezielt eine Relation oder ein Objekt des Mandanten `fremd` heraus, sonst
 * stimmen Kennungen, Relationsart und Typ. Eine fremde Relation fehlt ohne Fehler; ein fremdes Ende einer eigenen
 * Relation ist ein fehlendes Ende (SPEC-441 Nr. 1 b)).
 */
internal class RelationRowsOfForeignTenantTest {
    private val own = TenantId("eigen")
    private val stranger = TenantId("fremd")
    private val sourceId = UUID(0, 1)
    private val targetId = UUID(0, 2)
    private val source = ObjectInstance(own, sourceId, "person", "", 1, emptyMap())
    private val target = ObjectInstance(own, targetId, "person", "", 1, emptyMap())
    private val snapshot = SchemaSnapshot("person", "", emptyList(), listOf(RelationDefinition(NEXT, "person", 0, null)))
    private val stands = RuleStands(StubCatalog(listOf(snapshot)), ProcessDeclarations(emptyList()))
    private val state = InMemoryState().apply { tenants += own; tenants += stranger }
    private val objects = InMemoryObjects(state)

    private fun edge(tenant: TenantId) = RelationInstance(tenant, UUID(0, 9), NEXT, sourceId, targetId, 1)

    private fun relationsOf(row: RelationInstance) = object : RelationStore by UnusedRelations {
        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ): List<RelationInstance> = if (after == null) listOf(row) else emptyList()

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ): List<RelationInstance> = if (after == null) listOf(row) else emptyList()
    }

    private fun <T> inTenant(work: (Transaction) -> T): T {
        val result = mutableListOf<T>()
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(own)) { tx -> result += work(tx) }
        return result.single()
    }

    /**
     * @spec SPEC-300 Nr. 6
     * @spec SPEC-300 Nr. 5
     */
    @Test
    fun `eine Relation eines anderen Mandanten aus dem Speicher wird nicht gefolgt`() {
        val reads = inTenant { tx ->
            objects.insertFixture(tx, own, source)
            objects.insertFixture(tx, own, target)
            val reads = RelationExpressionReads(tx, stands, objects, relationsOf(edge(stranger)).checked())
            val image = reads.resolve(source, listOf(listOf(NEXT))).getValue(listOf(NEXT))
            assertTrue(image.targets.isEmpty())
            assertNull(image.failure)
            reads
        }
        assertTrue(reads.pathRelations.isEmpty())
    }

    /**
     * @spec SPEC-300 Nr. 6
     * @spec SPEC-441 Nr. 1 b)
     */
    @Test
    fun `ein Zielobjekt eines anderen Mandanten aus dem Speicher wird nicht gelesen`() {
        val foreignTarget = target.copy(tenantId = stranger)
        val store = object : ObjectStoreReads by objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance? = if (objectId == targetId) foreignTarget else objects.find(
                tx, tenantId, typeId, objectId, forUpdate,
            )
        }
        val reads = inTenant { tx ->
            objects.insertFixture(tx, own, source)
            val reads = RelationExpressionReads(tx, stands, store.checked(), relationsOf(edge(own)).checked())
            val image = reads.resolve(source, listOf(listOf(NEXT))).getValue(listOf(NEXT))
            assertTrue(image.targets.isEmpty())
            assertEquals(TransactionFailed.Kind.CONFLICT, (image.failure as TransactionFailed).kind)
            reads
        }
        assertTrue(reads.pathObjects.none { it.id == targetId })
    }

    /**
     * @spec SPEC-300 Nr. 6
     * @spec SPEC-300 Nr. 5
     */
    @Test
    fun `eine Relation eines anderen Mandanten liefert keine Quelle des rückwärts gelesenen Pfads`() {
        val roots = inTenant { tx ->
            val reverse = ReverseRelationReads(
                tx, own, ReadObject("person", targetId), stands, relationsOf(edge(stranger)).checked(),
            )
            reverse.roots("person", listOf(NEXT))
        }
        assertEquals(emptySet<UUID>(), roots)
    }

    private companion object {
        const val NEXT = "next"
    }
}
