package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import java.util.UUID

/** Typen und Relationsarten, die [declareObjectModel] in der Fixture anlegt. */
internal object ObjectModel {
    const val ITEM = "item"
    const val OTHER = "other_item"
    const val NEEDY = "needy"

    /** `item` nach `item`, ohne Grenze. */
    const val LINK = "link"

    /** `item` nach `item`, höchstens eine je Quelle. */
    const val SINGLE = "single_link"

    /** `needy` nach `item`, mindestens eine und höchstens zwei je Quelle. */
    const val NEEDS = "needs"

    /** `item` nach `item`, die Deklaration schließt das Lesen über die Objekt-Ports aus (SPEC-253 Nr. 10 d)). */
    const val HIDDEN = "hidden_link"

    const val NAME = "name"
    const val NOTE = "note"
    const val TOTAL = "total"

    /** Eine Typkennung nach der Form von SPEC-253 Nr. 2, die die Installation nicht deklariert. */
    const val GHOST = "ghost"

    /** Eine Relationsart, die kein Typ deklariert. */
    const val UNDECLARED_LINK = "ghost_link"

    val allTypes = setOf(ITEM, OTHER, NEEDY, GHOST)
    val allRelations = setOf(LINK, SINGLE, NEEDS, HIDDEN)
}

internal fun ObjectPortsSubject.declareObjectModel() {
    val attributes = setOf(ObjectModel.NAME, ObjectModel.NOTE, ObjectModel.TOTAL)
    fixture.declareType(ObjectModel.ITEM, attributes, calculated = setOf(ObjectModel.TOTAL))
    fixture.declareType(ObjectModel.OTHER, setOf(ObjectModel.NAME))
    fixture.declareType(ObjectModel.NEEDY, setOf(ObjectModel.NAME))
    fixture.declareRelation(RelationDeclaration(ObjectModel.LINK, ObjectModel.ITEM, ObjectModel.ITEM))
    fixture.declareRelation(RelationDeclaration(ObjectModel.SINGLE, ObjectModel.ITEM, ObjectModel.ITEM, max = 1))
    fixture.declareRelation(
        RelationDeclaration(ObjectModel.NEEDS, ObjectModel.NEEDY, ObjectModel.ITEM, min = 1, max = 2),
    )
    fixture.declareRelation(
        RelationDeclaration(ObjectModel.HIDDEN, ObjectModel.ITEM, ObjectModel.ITEM, readableViaObjectPorts = false),
    )
}

/** Alle Rechte an allen Typen und Relationsarten des Modells, auch am nicht deklarierten Typ. */
internal val everything = ObjectRights(
    readTypes = ObjectModel.allTypes,
    create = ObjectModel.allTypes,
    update = ObjectModel.allTypes,
    delete = ObjectModel.allTypes,
    createRelation = ObjectModel.allRelations,
    deleteRelation = ObjectModel.allRelations,
)

internal fun ObjectPortsSubject.admin(tenantId: TenantId = A, id: String = "admin"): SecurityContext =
    fixture.principal(tenantId, id, everything)

internal fun text(value: String) = TypedValue.Text(value)

internal fun named(name: String) = mapOf(ObjectModel.NAME to text(name))

/** Kennung einer Anlage, deren Reihenfolge nach der vorzeichenlosen Bytefolge [number] folgt. */
internal fun lowId(number: Long): UUID = UUID(0L, number)

internal fun ObjectPortsSubject.create(
    context: SecurityContext,
    name: String = "n",
    relations: List<RelationAddition> = emptyList(),
    typeId: String = ObjectModel.ITEM,
): ObjectWriteResult =
    commands.create(context, ObjectCreation(commandId(), typeId, named(name), relations = relations))

internal fun ObjectPortsSubject.link(
    context: SecurityContext,
    source: UUID,
    target: UUID,
    relationTypeId: String = ObjectModel.LINK,
): RelationWriteResult = commands.createRelation(context, RelationCreation(commandId(), relationTypeId, source, target))

/** Alle Einträge von `list`, Seite für Seite mit [limit]. */
internal fun ObjectPortsSubject.listAll(
    context: SecurityContext,
    typeId: String = ObjectModel.ITEM,
    limit: Int? = null,
): List<ObjectPageItem> = pagesOf(context, typeId, limit).flatMap { it.items }

internal fun ObjectPortsSubject.pagesOf(
    context: SecurityContext,
    typeId: String = ObjectModel.ITEM,
    limit: Int? = null,
): List<ObjectPage> {
    val pages = ArrayList<ObjectPage>()
    var cursor: String? = null
    do {
        val page = queries.list(context, typeId, cursor, limit)
        pages += page
        cursor = page.nextCursor
        oracle(pages.size <= PAGE_GUARD) { "die Seiten von list enden nicht" }
    } while (cursor != null)
    return pages
}

internal fun ObjectPortsSubject.relationPagesOf(
    context: SecurityContext,
    query: RelationQuery,
): List<RelationPage> {
    val pages = ArrayList<RelationPage>()
    var cursor: String? = query.cursor
    do {
        val page = queries.listRelations(context, query.copy(cursor = cursor))
        pages += page
        cursor = page.nextCursor
        oracle(pages.size <= PAGE_GUARD) { "die Seiten von listRelations enden nicht" }
    } while (cursor != null)
    return pages
}

internal fun ObjectPortsSubject.relationsFrom(
    context: SecurityContext,
    source: UUID,
    relationTypeId: String = ObjectModel.LINK,
): List<RelationInstance> =
    relationPagesOf(context, RelationQuery(relationTypeId, sourceId = source)).flatMap { it.items }

internal fun ObjectPortsSubject.relationsTo(
    context: SecurityContext,
    target: UUID,
    relationTypeId: String = ObjectModel.LINK,
): List<RelationInstance> =
    relationPagesOf(context, RelationQuery(relationTypeId, targetId = target)).flatMap { it.items }

internal fun ObjectPortsSubject.versionOf(context: SecurityContext, id: UUID, typeId: String = ObjectModel.ITEM) =
    queries.get(context, typeId, id).version

private const val PAGE_GUARD = 2000
