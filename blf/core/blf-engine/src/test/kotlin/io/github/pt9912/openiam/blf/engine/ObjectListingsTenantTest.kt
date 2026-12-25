package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Die Lesepfade `list`, `getRelation` und `listRelations` nennen Objekt- und Relationsspeicher den Mandanten des
 * Aufrufers.
 *
 * Der Aufbau der Fälle: Der Aufrufer gehört dem Mandanten `a`; der Mandant `b` führt eigene Zeilen, teils unter
 * denselben Kennungen wie `a`, mit anderem Stand. Die Doubles nehmen allein den Mandanten des Geltungsraums (`ScopeViolation` sonst)
 * und liefern je Mandant nur dessen Zeilen.
 */
internal class ObjectListingsTenantTest {
    private val own = TenantId("a")
    private val foreign = TenantId("b")
    private val state = InMemoryState().apply { tenants += own; tenants += foreign }
    private val sharedId = UUID(0, 2)

    private val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    private val note = SchemaSnapshot(
        "note", "", listOf(PropertyDefinition("title", DataType.TEXT)), listOf(link.definition),
    )
    private val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    private val stub = StubCatalog(listOf(note, person))
    private val catalog = object : CatalogView by stub {
        override fun relation(relationTypeId: String) = link.takeIf { it.definition.relationId == relationTypeId }
    }

    private val rows = mutableMapOf<Pair<TenantId, UUID>, RelationInstance>()
    private val relationStore = object : RelationStore {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID): RelationInstance? {
            requireOwnTenant(tx, tenantId)
            return rows[tenantId to relationId]
        }

        override fun between(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID,
        ): RelationInstance? = error("nicht gebraucht")

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) = error("nicht gebraucht")

        override fun delete(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
            causes: CauseSet,
        ): Boolean = error("nicht gebraucht")

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = of(tx, tenantId, after) { it.sourceId == sourceId }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = of(tx, tenantId, after) { it.targetId == targetId }

        private fun of(tx: Transaction, tenantId: TenantId, after: UUID?, end: (RelationInstance) -> Boolean):
            List<RelationInstance> {
            requireOwnTenant(tx, tenantId)
            if (after != null) return emptyList()
            return rows.values.filter { it.tenantId == tenantId && end(it) }.sortedBy { it.relationId.toString() }
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }
    private val objects = object : ObjectStore by InMemoryObjects(state) {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }

        override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
            requireOwnTenant(tx, tenantId)
            if (after != null) return emptyList()
            return state.objects.values.filter { it.tenantId == tenantId && it.typeId == typeId }
                .sortedBy { it.id.toString() }.map { ObjectEntry(it.id, it.version) }
        }
    }

    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        counters = SharedCounter, relations = relationStore,
        standCauses = InMemoryStandCauses(state),
    )
    private val caller = SecurityContext(
        principalId = "reader", principalType = "USER", issuer = "https://idp.example", tenantId = own.value,
        identityId = null, permissions = setOf("object.read"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    private fun seed(tenant: TenantId, typeId: String, id: UUID, version: Long) {
        state.objects[Triple(tenant, typeId, id)] = ObjectInstance(tenant, id, typeId, "", version, emptyMap())
    }

    private fun relate(tenant: TenantId, id: UUID, source: UUID, target: UUID, version: Long) {
        rows[tenant to id] = RelationInstance(tenant, id, LINK, source, target, version)
    }

    init {
        seed(own, "person", UUID(0, 1), 1)
        seed(own, "person", sharedId, 1)
        seed(foreign, "person", sharedId, 7)
        seed(foreign, "person", UUID(0, 3), 7)
        seed(own, "note", UUID(0, 5), 1)
        seed(foreign, "note", UUID(0, 5), 7)
        relate(own, UUID(0, 11), UUID(0, 5), UUID(0, 1), 1)
        relate(foreign, UUID(0, 11), UUID(0, 5), UUID(0, 3), 7)
        relate(foreign, UUID(0, 12), UUID(0, 5), UUID(0, 3), 7)
        relate(foreign, UUID(0, 13), UUID(0, 5), UUID(0, 1), 7)
    }

    /**
     * `list` fragt den Objektspeicher im Mandanten des Aufrufers; Objekte des Mandanten `b` stehen nicht in der Seite,
     * auch nicht unter einer Kennung, die der Mandant `a` ebenfalls führt.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 6
     */
    @Test
    fun `die Liste der Objekte nennt dem Speicher den Mandanten des Aufrufers`() {
        assertEquals(
            ObjectPage(listOf(ObjectPageItem(UUID(0, 1), 1), ObjectPageItem(sharedId, 1))),
            port.list(caller, "person", null, null),
        )
    }

    /**
     * `getRelation` liest die Relation im Mandanten des Aufrufers; die Relation gleicher Kennung des Mandanten `b`
     * ist nicht das Ergebnis.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 6
     */
    @Test
    fun `die Relation liest der Aufruf im Mandanten des Aufrufers`() {
        assertEquals(rows.getValue(own to UUID(0, 11)), port.getRelation(caller, LINK, UUID(0, 11)))
    }

    /**
     * `listRelations` ab einer Quelle liest den Typ des Objekts und die Relationen im Mandanten des Aufrufers; die
     * Relationen des Mandanten `b` von derselben Quelle stehen nicht in der Seite.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 6
     */
    @Test
    fun `die Relationen ab einer Quelle liest der Aufruf im Mandanten des Aufrufers`() {
        assertEquals(
            RelationPage(listOf(rows.getValue(own to UUID(0, 11)))),
            port.listRelations(caller, RelationQuery(LINK, sourceId = UUID(0, 5))),
        )
    }

    /**
     * `listRelations` auf ein Ziel liest den Typ des Objekts und die Relationen im Mandanten des Aufrufers; die
     * Relationen des Mandanten `b` auf das Ziel stehen nicht in der Seite.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 6
     */
    @Test
    fun `die Relationen auf ein Ziel liest der Aufruf im Mandanten des Aufrufers`() {
        assertEquals(
            RelationPage(listOf(rows.getValue(own to UUID(0, 11)))),
            port.listRelations(caller, RelationQuery(LINK, targetId = UUID(0, 1))),
        )
    }

    private companion object {
        const val LINK = "link"
    }
}
