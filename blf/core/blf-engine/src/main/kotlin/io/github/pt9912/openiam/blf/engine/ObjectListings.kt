package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Liest sichtbare Objekt- und Relationskennungen im Lesestand des Aufrufers (SPEC-440 Nr. 4). */
internal class ObjectListings(
    private val objects: ObjectStore,
    private val catalog: CatalogView,
    private val authorization: AuthorizationStep,
    private val relations: RelationStore?,
    private val relationAccess: (String, String) -> RelationPortAccess?,
) {
    fun list(tx: Transaction, caller: Caller, typeId: String, cursor: String?, limit: Int?): ObjectPage {
        authorize(tx, caller, Resource(ResourceKind.ANY_OF_TYPE, typeId))
        if (catalog.snapshot(typeId) == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val page = visiblePage(
            PageParameters.parse(cursor, limit),
            idOf = { entry -> entry.id },
            fetch = { after, size -> objects.page(tx, caller.tenantId, typeId, after, size) },
            visible = { canRead(tx, caller, typeId, it.id) },
        )
        return ObjectPage(page.items.map { ObjectPageItem(it.id, it.version) }, page.cursor)
    }

    fun getRelation(tx: Transaction, caller: Caller, relationTypeId: String, relationId: UUID): RelationInstance {
        val declaration = catalog.relation(relationTypeId)
        if (declaration == null) {
            authorize(tx, caller, Resource(ResourceKind.ALL_OF_TYPE, relationTypeId))
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        requireReadable(declaration)
        val relation = relationStore().find(tx, caller.tenantId, relationTypeId, relationId)
        if (relation == null) {
            authorize(tx, caller, Resource(ResourceKind.ALL_OF_TYPE, declaration.sourceTypeId))
            throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
        }
        authorize(tx, caller, Resource(ResourceKind.OBJECT, declaration.sourceTypeId, relation.sourceId))
        authorize(tx, caller, Resource(ResourceKind.OBJECT, declaration.definition.targetTypeId, relation.targetId))
        return relation
    }

    fun listRelations(tx: Transaction, caller: Caller, query: RelationQuery): RelationPage {
        val declaration = catalog.relation(query.relationTypeId)
        val end = checkNotNull(query.sourceId ?: query.targetId)
        val found = objects.typeOf(tx, caller.tenantId, end)
        val bySource = query.sourceId != null
        val expected = declaration?.let { if (bySource) it.sourceTypeId else it.definition.targetTypeId }
        val resource = if (found != null) Resource(ResourceKind.OBJECT, found, end)
        else Resource(ResourceKind.ALL_OF_TYPE, expected ?: query.relationTypeId)
        authorize(tx, caller, resource)
        if (declaration == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        requireReadable(declaration)
        val parameters = PageParameters.parse(query.cursor, query.limit)
        if (expected != found) return RelationPage(emptyList())
        val store = relationStore()
        val page = visiblePage(
            parameters,
            idOf = RelationInstance::relationId,
            fetch = { after, size ->
                if (bySource) store.bySource(tx, caller.tenantId, query.relationTypeId, end, after, size)
                else store.byTarget(tx, caller.tenantId, query.relationTypeId, end, after, size)
            },
            visible = { relation ->
                if (bySource) canRead(tx, caller, declaration.definition.targetTypeId, relation.targetId)
                else canRead(tx, caller, declaration.sourceTypeId, relation.sourceId)
            },
        )
        return RelationPage(page.items, page.cursor)
    }

    private fun relationStore(): RelationStore = relations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

    private fun requireReadable(declaration: RegisteredRelation) {
        val marking = relationAccess(declaration.sourceTypeId, declaration.definition.relationId)
        if (marking?.readableViaObjectPorts == false) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun authorize(tx: Transaction, caller: Caller, resource: Resource) {
        authorization.authorize(tx, caller, listOf(Question(ObjectComponent.OBJECT_READ, resource)))
    }

    private fun canRead(tx: Transaction, caller: Caller, typeId: String, id: UUID): Boolean = try {
        authorize(tx, caller, Resource(ResourceKind.OBJECT, typeId, id))
        true
    } catch (denied: BlfException) {
        if (denied.code != ErrorCode.ACCESS_DENIED) throw denied
        false
    }

    private class PageParameters(val after: UUID?, val limit: Int) {
        companion object {
            private const val DEFAULT_LIMIT = 100
            private const val MAX_LIMIT = 1000
            private val CURSOR = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")

            fun parse(cursor: String?, limit: Int?): PageParameters {
                val size = limit ?: DEFAULT_LIMIT
                if (size !in 1..MAX_LIMIT || cursor != null && !CURSOR.matches(cursor)) {
                    throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
                }
                return PageParameters(cursor?.let(UUID::fromString), size)
            }
        }
    }

    private class VisiblePage<T>(val items: List<T>, val cursor: String?)

    private fun <T> visiblePage(
        parameters: PageParameters,
        idOf: (T) -> UUID,
        fetch: (UUID?, Int) -> List<T>,
        visible: (T) -> Boolean,
    ): VisiblePage<T> {
        val accepted = mutableListOf<T>()
        var after = parameters.after
        while (true) {
            val candidates = fetch(after, parameters.limit)
            for (candidate in candidates) {
                if (!visible(candidate)) continue
                if (accepted.size == parameters.limit) {
                    return VisiblePage(accepted, idOf(accepted.last()).toString())
                }
                accepted += candidate
            }
            if (candidates.size < parameters.limit) return VisiblePage(accepted, null)
            after = idOf(candidates.last())
        }
    }
}
