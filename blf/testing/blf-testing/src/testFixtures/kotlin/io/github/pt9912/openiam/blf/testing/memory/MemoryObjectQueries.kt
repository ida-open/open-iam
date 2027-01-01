package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import io.github.pt9912.openiam.blf.testing.RelationDeclaration
import java.util.UUID

private const val DEFAULT_LIMIT = 100
private const val MAX_LIMIT = 1000

/**
 * `ObjectQueryPort` im Speicher (SPEC-440 Nr. 1 und Nr. 4, SPEC-126 Existenzaussagen, SPEC-288): Eine Kennung,
 * die nicht vorhanden ist, beantwortet die Berechtigung auf Typebene; ein Objekt, das der Principal nicht lesen
 * darf, ist nie etwas anderes als `ACCESS_DENIED`.
 */
internal class MemoryObjectQueries(private val w: ObjectWorld) : ObjectQueryPort {
    private val d = w::d

    private fun denied(): Nothing = throw BlfException(ErrorCode.ACCESS_DENIED)

    private fun invalid(): Nothing = throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)

    private fun admit(context: SecurityContext): TenantId {
        val tenantId = w.admit(context)
        w.requireActive(tenantId, write = false)
        return tenantId
    }

    @Synchronized
    override fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance {
        val tenantId = w.admit(context)
        w.requireIdentifier(typeId)
        w.requireActive(tenantId, write = false)
        val grants = Grants(context)
        val own = if (d(QRY_GET_IGNORES_TYPE)) w.objectsOf(tenantId)[objectId] else w.find(tenantId, typeId, objectId)
        val stored = if (d(QRY_GET_IGNORES_TENANT)) own ?: w.findAnyTenant(objectId) else own
        if (stored == null) throw missing(grants, typeId)
        if (!grants.reads(stored) && !d(QRY_GET_UNREADABLE_ACCEPTED)) {
            val code = if (d(QRY_GET_UNREADABLE_NOT_FOUND)) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED
            throw BlfException(code)
        }
        val schemaVersion = if (d(QRY_GET_SCHEMA_VERSION_EMPTY)) "" else w.schemaVersion
        val properties = readable(grants, stored)
        return ObjectInstance(tenantId, stored.id, stored.typeId, schemaVersion, stored.version, properties)
    }

    /** `attribute.read` je Attribut: `DENY` verweigert den Abruf, `HIDE` lässt es weg (SPEC-126, SPEC-440 Nr. 4 a)). */
    private fun readable(grants: Grants, stored: StoredObject): Map<String, ObjectValue> {
        if (d(QRY_GET_ATTRIBUTE_UNCHECKED)) return stored.properties
        if (stored.properties.keys.any { grants.denies(it) || grants.hides(it) && d(QRY_GET_HIDE_DENIES) }) denied()
        return stored.properties.filterKeys { !grants.hides(it) }
    }

    /**
     * Die Antwort für eine nicht vorhandene Kennung: ohne Leseberechtigung für den Typ `ACCESS_DENIED`, ebenso bei
     * Berechtigung allein für einzelne Objekte, sonst `OBJECT_NOT_FOUND` (SPEC-126); ein unbekannter Typ ist nach
     * bestandener Berechtigung `SCHEMA_VALIDATION_FAILED`.
     */
    private fun missing(grants: Grants, typeId: String): BlfException {
        val unrestricted = grants.reads(typeId)
        if (!unrestricted && !d(QRY_GET_MISSING_UNPRIVILEGED_NOT_FOUND)) return BlfException(ErrorCode.ACCESS_DENIED)
        if (w.attributes(typeId) == null) return BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return BlfException(ErrorCode.OBJECT_NOT_FOUND)
    }

    @Synchronized
    override fun list(context: SecurityContext, typeId: String, cursor: String?, limit: Int?): ObjectPage {
        val tenantId = w.admit(context)
        if (!d(QRY_LIST_TYPE_FORM_UNCHECKED)) w.requireIdentifier(typeId)
        w.requireActive(tenantId, write = false)
        if (d(QRY_LIST_UNKNOWN_TYPE_BEFORE_PERMISSION) && w.attributes(typeId) == null) invalid()
        if (d(QRY_LIST_PAGE_BEFORE_PERMISSION)) checkPage(cursor, limit)
        val grants = Grants(context)
        val own = w.objectsOf(tenantId).values
        if (!grants.readsAny(typeId, own) && !d(QRY_LIST_NO_PRECONDITION)) denied()
        if (w.attributes(typeId) == null) invalid()
        val size = pageSize(limit)
        val after = cursorOf(cursor)
        val all = if (d(QRY_LIST_IGNORES_TENANT)) w.objects.values.flatMap { it.values } else own.toList()
        val sorted = all.filter { it.typeId == typeId || d(QRY_LIST_IGNORES_TYPE) }.sortedWith(ordering { it.id })
        requireKnownCursor(after != null && sorted.none { it.id == after })
        val rest = if (after == null) sorted else sorted.filter { follows(it.id, after) }
        val readable = { stored: StoredObject -> d(QRY_LIST_SHOWS_UNREADABLE) || grants.reads(stored) }
        val (items, tail) = taking(rest, size, readable)
        val withCursor = items.isNotEmpty() && cursorFollows(tail.any(readable), tail.isNotEmpty())
        val next = if (withCursor) nextCursor(items, tail) else null
        return ObjectPage(items.map { ObjectPageItem(it.id, it.version) }, next)
    }

    private fun nextCursor(items: List<StoredObject>, tail: List<StoredObject>): String =
        (if (d(QRY_LIST_CURSOR_IS_NEXT_ID)) tail.first() else items.last()).id.toString()

    private fun cursorFollows(readableFollows: Boolean, anyFollows: Boolean) = when {
        d(QRY_LIST_CURSOR_ALWAYS) -> true
        d(QRY_LIST_CURSOR_FOR_UNREADABLE) -> anyFollows
        else -> readableFollows
    }

    /** Die ersten [size] lesbaren Einträge und der Rest dahinter; ein nicht lesbarer zählt nicht gegen [size]. */
    private fun taking(rest: List<StoredObject>, size: Int, readable: (StoredObject) -> Boolean):
        Pair<List<StoredObject>, List<StoredObject>> {
        val items = ArrayList<StoredObject>()
        var taken = 0
        for (stored in rest) {
            val full = if (d(QRY_LIST_UNREADABLE_COUNTS)) taken >= size else items.size >= size
            if (full) break
            taken++
            if (readable(stored)) items += stored
        }
        return items to rest.drop(taken)
    }

    private fun pageSize(limit: Int?): Int {
        val defaultSize = if (d(QRY_LIST_DEFAULT_LIMIT_WRONG)) DEFAULT_LIMIT / 2 else DEFAULT_LIMIT
        val size = limit ?: defaultSize
        if (size !in limitRange() && !d(QRY_LIMIT_UNCHECKED)) invalid()
        return if (d(QRY_LIST_IGNORES_LIMIT)) Int.MAX_VALUE else size
    }

    private fun limitRange(): IntRange {
        val low = when {
            d(QRY_LIMIT_ONE_REJECTED) -> 2
            d(QRY_LIMIT_ZERO_ACCEPTED) -> 0
            else -> 1
        }
        val high = when {
            d(QRY_LIMIT_MAX_EXCLUSIVE) -> MAX_LIMIT - 1
            d(QRY_LIMIT_ABOVE_MAX_ACCEPTED) -> MAX_LIMIT + 1
            else -> MAX_LIMIT
        }
        return low..high
    }

    private fun cursorOf(cursor: String?): UUID? {
        if (cursor == null) return null
        val parsed = runCatching { UUID.fromString(cursor) }.getOrNull()
        if (parsed == null && !d(QRY_CURSOR_MALFORMED_ACCEPTED)) invalid()
        return parsed
    }

    private fun <T> ordering(key: (T) -> UUID): Comparator<T> = when {
        d(QRY_ORDER_UNSORTED) -> Comparator { _, _ -> 0 }
        d(QRY_ORDER_SIGNED) -> compareBy(key)
        else -> Comparator { left, right -> unsignedUuidOrder.compare(key(left), key(right)) }
    }

    private fun requireKnownCursor(unknown: Boolean) {
        if (unknown && d(QRY_CURSOR_MUST_EXIST)) invalid()
    }

    private fun follows(id: UUID, after: UUID): Boolean {
        val order = unsignedUuidOrder.compare(id, after)
        return if (d(QRY_CURSOR_INCLUSIVE)) order >= 0 else order > 0
    }

    @Synchronized
    override fun getRelation(context: SecurityContext, relationTypeId: String, relationId: UUID): RelationInstance {
        val tenantId = w.admit(context)
        w.requireIdentifier(relationTypeId)
        w.requireActive(tenantId, write = false)
        val grants = Grants(context)
        val declaration = w.declarations[relationTypeId]
            ?: if (grants.reads(relationTypeId) || d(QRY_RELATION_UNDECLARED_UNCHECKED)) invalid() else denied()
        if (!declaration.readableViaObjectPorts && !d(QRY_RELATION_HIDDEN_READABLE)) denied()
        val own = w.relationsOf(tenantId)[relationId]
            ?.takeIf { it.relationTypeId == relationTypeId || d(QRY_RELATION_TYPE_IGNORED) }
        val found = if (d(QRY_RELATION_IGNORES_TENANT)) own ?: anyTenant(relationId) else own
        if (found == null) missing(grants, declaration.sourceTypeId, declaration.targetTypeId)
        if (!readable(tenantId, grants, found)) denied()
        return found
    }

    /** Allein mit dem Leserecht an beiden Typen `OBJECT_NOT_FOUND` (SPEC-383 Nr. 4 b)). */
    private fun missing(grants: Grants, sourceType: String, targetType: String): Nothing {
        val target = grants.reads(targetType) || d(QRY_RELATION_MISSING_ONLY_SOURCE_TYPE)
        val open = grants.reads(sourceType) && target && !d(QRY_RELATION_MISSING_DENIED)
        val leaks = d(QRY_RELATION_MISSING_UNPRIVILEGED_NOT_FOUND)
        throw BlfException(if (open || leaks) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED)
    }

    private fun anyTenant(relationId: UUID): RelationInstance? =
        w.relations.values.firstNotNullOfOrNull { it[relationId] }

    /** Eine Relation ist lesbar, wenn der Principal Quelle und Ziel lesen darf (SPEC-440 Nr. 4 c)). */
    private fun readable(tenantId: TenantId, grants: Grants, relation: RelationInstance): Boolean {
        val objects = w.objectsOf(tenantId)
        val source = objects[relation.sourceId]?.let(grants::reads) == true ||
            d(QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED)
        val target = objects[relation.targetId]?.let(grants::reads) == true ||
            d(QRY_RELATION_TARGET_UNREADABLE_ACCEPTED)
        return source && target
    }

    @Synchronized
    override fun listRelations(context: SecurityContext, query: RelationQuery): RelationPage {
        val tenantId = w.admit(context)
        if (!d(QRY_RELATIONS_TYPE_FORM_UNCHECKED)) w.requireIdentifier(query.relationTypeId)
        requireOneEnd(query)
        w.requireActive(tenantId, write = false)
        val declaration = w.declarations[query.relationTypeId]
        if (d(QRY_RELATIONS_UNKNOWN_TYPE_BEFORE_PERMISSION) && declaration == null) invalid()
        if (d(QRY_RELATIONS_PAGE_BEFORE_PERMISSION)) checkPage(query.cursor, query.limit)
        val grants = Grants(context)
        requireEnd(tenantId, grants, query, declaration)
        if (declaration == null) invalid()
        if (!declaration.readableViaObjectPorts && !d(QRY_RELATION_HIDDEN_READABLE)) denied()
        val size = pageSize(query.limit)
        val after = cursorOf(query.cursor)
        val matching = candidates(tenantId, query)
        requireKnownCursor(after != null && matching.none { it.relationId == after })
        val rest = matching.filter { after == null || follows(it.relationId, after) }
        return relationsPage(tenantId, grants, rest, size)
    }

    private fun checkPage(cursor: String?, limit: Int?) {
        pageSize(limit)
        cursorOf(cursor)
    }

    private fun relationsPage(
        tenantId: TenantId,
        grants: Grants,
        relations: List<RelationInstance>,
        size: Int,
    ): RelationPage {
        val visible = { relation: RelationInstance ->
            d(QRY_RELATION_OTHER_END_UNREADABLE_SHOWN) || readable(tenantId, grants, relation)
        }
        val countHidden = d(QRY_RELATIONS_OTHER_END_UNREADABLE_COUNTS)
        val readable = relations.filter(visible)
        val items = if (countHidden) relations.take(size).filter(visible) else readable.take(size)
        val countRemaining = if (d(QRY_RELATIONS_CURSOR_FOR_UNREADABLE)) relations.size else readable.size
        val follows = countRemaining > size
        val more = items.isNotEmpty() && (follows || d(QRY_LIST_CURSOR_ALWAYS))
        return RelationPage(items, if (more) items.last().relationId.toString() else null)
    }

    /** Genau eines von `sourceId` und `targetId` (SPEC-440 Nr. 4 c)), sonst `SCHEMA_VALIDATION_FAILED`. */
    private fun requireOneEnd(query: RelationQuery) {
        val named = listOfNotNull(query.sourceId, query.targetId).size
        val accepted = when (named) {
            1 -> true
            2 -> d(QRY_RELATIONS_BOTH_ENDS_ACCEPTED)
            else -> d(QRY_RELATIONS_NO_END_ACCEPTED)
        }
        if (!accepted) invalid()
    }

    /** Die Relationen der Art mit dem genannten Ende, aufsteigend nach `relationId`. */
    private fun candidates(tenantId: TenantId, query: RelationQuery): List<RelationInstance> {
        val all = if (d(QRY_RELATION_IGNORES_TENANT)) w.relations.values.flatMap { it.values } else {
            w.relationsOf(tenantId).values.toList()
        }
        val sameType = { it: RelationInstance ->
            it.relationTypeId == query.relationTypeId || d(QRY_RELATIONS_TYPE_IGNORED)
        }
        return all.filter { sameType(it) && matches(it, query) }.sortedWith(ordering { it.relationId })
    }

    private fun matches(relation: RelationInstance, query: RelationQuery): Boolean {
        if (d(QRY_RELATIONS_END_IGNORED)) return true
        return (query.sourceId == null || relation.sourceId == query.sourceId) &&
            (query.targetId == null || relation.targetId == query.targetId)
    }

    /** Ohne Leserecht an dem genannten Ende ist die Antwort `ACCESS_DENIED` (SPEC-440 Nr. 4 c)). */
    private fun requireEnd(
        tenantId: TenantId,
        grants: Grants,
        query: RelationQuery,
        declaration: RelationDeclaration?,
    ) {
        val end = query.sourceId ?: query.targetId ?: return
        val typeId = if (query.sourceId != null) declaration?.sourceTypeId else declaration?.targetTypeId
        val stored = w.objectsOf(tenantId)[end]
        val allowed = if (stored != null) grants.reads(stored) else typeId != null && grants.reads(typeId)
        if (!allowed && !d(QRY_RELATIONS_END_UNREADABLE_ACCEPTED)) denied()
    }
}
