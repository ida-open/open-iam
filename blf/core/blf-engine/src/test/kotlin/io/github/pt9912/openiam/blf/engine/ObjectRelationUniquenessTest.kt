package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Eine Verletzung der Eindeutigkeit beim Einfügen einer Relation über den Objektport. */
internal class ObjectRelationUniquenessTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    private val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    private val note = SchemaSnapshot(
        "note", "", listOf(PropertyDefinition("title", DataType.TEXT)), listOf(link.definition),
    )
    private val catalog = object : CatalogView by StubCatalog(listOf(person, note)) {
        override fun relation(relationTypeId: String) = link.takeIf { relationTypeId == LINK }
    }

    private val memory = InMemoryObjects(state)
    private val objects = object : ObjectStore by memory {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }
    }

    /** Ein Relationsspeicher ohne Relationen, dessen `insert` `UNIQUENESS_VIOLATED` meldet (SPEC-441 Nr. 4 c)). */
    private val relations = object : RelationStore by UnusedRelations {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            null.also { requireOwnTenant(tx, tenantId) }

        override fun between(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID,
        ) = null.also { requireOwnTenant(tx, tenantId) }

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            requireOwnTenant(tx, tenantId)
            throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, relationTypeId = relation.relationTypeId)
        }

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = emptyList<RelationInstance>().also { requireOwnTenant(tx, tenantId) }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = emptyList<RelationInstance>().also { requireOwnTenant(tx, tenantId) }
    }

    private val target = seed("person", 1, "name", "P")
    private val source = seed("note", 2, "title", "N")

    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state), counters = SharedCounter,
        relations = relations, versionProvenance = memory,
        standCauses = InMemoryStandCauses(state),
    )
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null,
        permissions = setOf("object.read", "object.create", "object.update", "relation.create"),
        authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 6).toString(),
    )

    /**
     * Meldet der Relationsspeicher beim Einfügen `UNIQUENESS_VIOLATED` (dieselbe `relationId` im Mandanten), enden
     * `createRelation`, `update` mit hinzugefügter und `create` mit eingebetteter Relation mit dem Fehlercode
     * `UNIQUENESS_VIOLATED` des Objektports. Objekte, Outbox und Befehlsaufzeichnung behalten ihren Stand.
     *
     * @spec SPEC-440 Nr. 3 UNIQUENESS_VIOLATED aus dem Einfügen einer Relation
     * @spec SPEC-441 Nr. 4 c)
     */
    @Test
    fun `eine doppelte relationId beim Einfuegen ist UNIQUENESS_VIOLATED des Objektports`() {
        val objectsBefore = state.objects.toMap()
        val outboxBefore = state.outbox.toList()
        val attempts = mapOf<String, () -> Any>(
            "createRelation" to { port.createRelation(caller, RelationCreation("relation", LINK, source.id, target.id)) },
            "update" to {
                port.update(caller, ObjectUpdate("update", "note", source.id, 1,
                    mapOf("title" to TypedValue.Text("U")), addRelations = listOf(RelationAddition(LINK, target.id))))
            },
            "create" to {
                port.create(caller, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("C")),
                    relations = listOf(RelationAddition(LINK, target.id))))
            },
        )
        for ((name, attempt) in attempts) {
            assertEquals(ErrorCode.UNIQUENESS_VIOLATED, assertThrows<BlfException> { attempt() }.code, name)
        }
        assertEquals(objectsBefore, state.objects)
        assertEquals(outboxBefore, state.outbox)
        assertEquals(emptyMap<Any, Any>(), state.commands)
    }

    private fun seed(type: String, id: Long, attribute: String, value: String): ObjectInstance =
        ObjectInstance(tenant, UUID(0, id), type, "", 1, mapOf(attribute to TypedValue.Text(value))).also {
            state.objects[Triple(tenant, type, it.id)] = it
        }

    private companion object {
        const val LINK = "link"
    }
}
