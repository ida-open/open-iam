package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Gewöhnliche eingehende Relationen begrenzen die Löschung über den Objektport. */
internal class ObjectReferencedDeleteTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    private val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    private val note = SchemaSnapshot(
        "note", "", listOf(PropertyDefinition("title", DataType.TEXT)), listOf(link.definition),
    )
    private val catalog = object : CatalogView by StubCatalog(listOf(person, note)) {
        override fun relation(relationTypeId: String) = link.takeIf { relationTypeId == LINK }

        override fun deletionDeclarations(typeId: String) = when (typeId) {
            "person" -> DeletionDeclarations(false, listOf(link))
            "note" -> DeletionDeclarations(false, emptyList())
            else -> null
        }
    }

    private val objects = object : ObjectStore by InMemoryObjects(state) {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            listOfNotNull(find(tx, tenantId, typeId, objectId, forUpdate = false))

        override fun delete(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            val key = Triple(tenantId, typeId, objectId)
            if (state.objects[key]?.version != expectedVersion) return false
            state.objects.remove(key)
            return true
        }

        override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
            requireOwnTenant(tx, tenantId)
            requireOwnTenant(tx, entry.tenantId)
        }
    }

    private val ledger = object : CommandLedger by InMemoryLedger(state) {
        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
            requireOwnTenant(tx, tenantId)
    }

    private val target = seed("person", 1, "name", "P")
    private val first = seed("note", 2, "title", "N")
    private val second = seed("note", 3, "title", "M")
    private val firstLink = RelationInstance(tenant, UUID(0, 4), LINK, first.id, target.id, 1)
    private val secondLink = RelationInstance(tenant, UUID(0, 5), LINK, second.id, target.id, 1)

    /** Lokale Kanten liegen außerhalb des Rückrollabbilds von [InMemoryUnitOfWork]. */
    private val relations = ReferencingRelations(firstLink, secondLink)

    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH },
        ledger = ledger, counters = SharedCounter, relations = relations,
        standCauses = InMemoryStandCauses(state),
    )
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.read", "object.delete", "relation.delete"),
        authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 6).toString(),
    )

    /**
     * Die Löschung wird mit zwei eingehenden Relationen und danach mit einer abgewiesen. Objekt, Referenzierer und
     * verbliebene Relationen bleiben lesbar und behalten Werte und Versionen. Eine erfolgreiche Löschwirkung fehlt.
     *
     * @spec LH-FA-02 Negative (Löschen)
     * @spec SPEC-125 b) OBJECT_REFERENCED mit gewöhnlichen eingehenden Relationen
     */
    @Test
    fun `zwei und eine eingehende Relation hindern das Löschen ohne Zustandsänderung`() {
        assertRejected("delete-with-two", listOf(firstLink, secondLink))
        unlink("remove-first", firstLink)
        assertRejected("delete-with-one", listOf(secondLink))
    }

    /**
     * Nach dem Entfernen der letzten gewöhnlichen Referenz gelingt die Löschung. Der Objektport meldet das gelöschte
     * Ziel als fehlend. Audit und Outbox enthalten die Löschung für den betreffenden Aufruf.
     *
     * @spec LH-FA-02 Boundary (Löschen)
     * @spec SPEC-125 b) Löschung nach Entfernen der letzten eingehenden Referenz
     * @spec SPEC-440 Nr. 2 h) OBJECT_DELETE und ObjectChanged.v2
     */
    @Test
    fun `nach Entfernen der letzten eingehenden Relation ist das Löschen sichtbar und auditiert`() {
        unlink("remove-first", firstLink)
        unlink("remove-second", secondLink)
        assertEquals(emptyList<RelationInstance>(), incoming())

        val deletion = caller.copy(correlationId = UUID(0, 7).toString())
        port.delete(deletion, ObjectDeletion("delete-without-links", target.typeId, target.id, target.version))

        assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows<BlfException> { read(target) }.code)
        assertEquals(listOf(first, second), listOf(read(first), read(second)))
        assertExecutedDeletion(deletion.correlationId)
    }

    private fun assertRejected(commandId: String, expectedRelations: List<RelationInstance>) {
        val expectedObjects = listOf(target, first, second)
        assertEquals(expectedObjects, expectedObjects.map(::read))
        assertEquals(expectedRelations, incoming())
        val outboxBefore = state.outbox.toList()
        val auditBefore = executedDeletionAudits()

        val result = assertThrows<BlfException> {
            port.delete(caller, ObjectDeletion(commandId, target.typeId, target.id, target.version))
        }

        assertEquals(ErrorCode.OBJECT_REFERENCED, result.code)
        assertEquals(auditBefore, executedDeletionAudits())
        assertEquals(expectedObjects, expectedObjects.map(::read))
        assertEquals(expectedRelations, incoming())
        assertEquals(outboxBefore, state.outbox)
    }

    private fun assertExecutedDeletion(correlationId: String) {
        val executed = executedDeletionAudits()
        assertEquals(listOf(target.id.toString()), executed.map { it.objectRef.id })
        assertEquals(correlationId, executed.single().correlationId)

        val changed = state.outbox.filter { (_, entry) -> entry.type == "ObjectChanged.v2" }
        assertEquals(listOf(tenant to target.id), changed.map { (tenantId, entry) -> tenantId to entry.aggregateId })
        val message = JsonReader.read(changed.single().second.body.decodeToString()) as Map<*, *>
        val payload = message["payload"] as Map<*, *>
        assertEquals(correlationId, message["correlationId"])
        assertEquals("DELETED", payload["change"])
    }

    private fun executedDeletionAudits() =
        state.audit.filter { it.action == "OBJECT_DELETE" && it.outcome == "EXECUTED" }

    private fun read(instance: ObjectInstance) = port.get(caller, instance.typeId, instance.id)

    private fun incoming() = port.listRelations(caller, RelationQuery(LINK, targetId = target.id)).items

    private fun unlink(commandId: String, relation: RelationInstance) =
        port.deleteRelation(caller, RelationDeletion(commandId, LINK, relation.relationId, relation.version))

    private fun seed(type: String, id: Long, attribute: String, value: String): ObjectInstance =
        ObjectInstance(tenant, UUID(0, id), type, "", 1, mapOf(attribute to TypedValue.Text(value))).also {
            state.objects[Triple(tenant, type, it.id)] = it
        }

    private companion object {
        const val LINK = "link"
    }
}

private class ReferencingRelations(vararg initial: RelationInstance) : RelationStore by UnusedRelations {
    private val rows = initial.associateBy { it.relationId }.toMutableMap()

    override fun find(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID,
    ): RelationInstance? {
        requireOwnTenant(tx, tenantId)
        return rows[relationId]?.takeIf { it.tenantId == tenantId && it.relationTypeId == relationTypeId }
    }

    override fun delete(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
        causes: CauseSet,
    ): Boolean {
        if (find(tx, tenantId, relationTypeId, relationId)?.version != expectedVersion) return false
        rows.remove(relationId)
        return true
    }

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ) = page(tx, tenantId, relationTypeId, after, limit) { it.sourceId == sourceId }

    override fun byTarget(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
    ) = page(tx, tenantId, relationTypeId, after, limit) { it.targetId == targetId }

    private fun page(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, after: UUID?, limit: Int,
        matchesEnd: (RelationInstance) -> Boolean,
    ): List<RelationInstance> {
        requireOwnTenant(tx, tenantId)
        return rows.values
            .filter { it.tenantId == tenantId && it.relationTypeId == relationTypeId && matchesEnd(it) }
            .sortedBy { it.relationId.toString() }
            .dropWhile { after != null && it.relationId <= after }
            .take(limit)
    }
}
