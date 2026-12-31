package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Vorher- und Nachhersicht einer vorgesehenen Änderung als Überlagerung der Lesesicht des Mandanten: Eine Anlage
 * hat keinen Vorherstand, eine Löschung keinen Nachherstand; `page` und `relations` liefern aufsteigend nach der
 * vorzeichenlosen Folge der 16 Bytes der Kennung, `count` ist gleich der Zahl der gelieferten Beziehungen.
 *
 * @spec SPEC-388 Nr. 1 b)
 */
class MutationReadViewTest {
    private val tenant = TenantId("a")
    private val other = TenantId("b")
    private val low = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val mid = UUID.fromString("7fffffff-ffff-ffff-ffff-ffffffffffff")
    private val high = UUID.fromString("ffffffff-0000-0000-0000-000000000001")
    private val node = UUID.fromString("00000000-0000-0000-0000-0000000000ff")

    private fun obj(id: UUID, version: Long = 1, owner: TenantId = tenant, typeId: String = "note", text: String = "x") =
        ObjectInstance(owner, id, typeId, "1", version, mapOf("title" to TypedValue.Text(text)))

    private fun relation(id: UUID, target: UUID = id, source: UUID = node, type: String = "link") =
        RelationInstance(tenant, id, type, source, target, 1)

    private fun ref(target: UUID, source: UUID = node, type: String = "link") = RelationRef(type, source, target)

    /**
     * Lesesicht des Mandanten über Listen: `page` und `relations` liefern aufsteigend nach der Kennung höchstens
     * `limit` Einträge (`SPEC-441` Nr. 4 e)), `count` zählt die Beziehungen des Knotens.
     */
    private class Source(
        val tenantId: TenantId,
        val objects: List<ObjectInstance>,
        val relations: List<ViewRelation>,
        override val scope: TransactionScope = TransactionScope.Tenant(tenantId),
    ) : PolicyReadView {
        override val transaction: Transaction = object : Transaction { override val scope = this@Source.scope }

        override fun find(typeId: String, objectId: UUID) = objects.firstOrNull { it.typeId == typeId && it.id == objectId }

        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> {
            return objects.filter { it.typeId == typeId && (after == null || before(after, it.id)) }
                .sortedBy { it.id.toString() }.take(limit)
        }

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) =
            relations.count { matches(it, relationTypeId, nodeId, end) }.toLong()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = find(typeId, objectId)?.let { emptyList() }

        override fun relations(
            relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<ViewRelation> {
            return relations.filter { matches(it, relationTypeId, nodeId, end) }
                .filter { after == null || before(after, it.relation.relationId) }
                .sortedBy { it.relation.relationId.toString() }.take(limit)
        }

        private fun matches(view: ViewRelation, type: String, node: UUID, end: RelationEnd) =
            view.relation.relationTypeId == type &&
                (if (end == RelationEnd.SOURCE) view.relation.sourceId else view.relation.targetId) == node

        private fun before(left: UUID, right: UUID) = left.toString() < right.toString()
    }

    private fun view(
        source: PolicyReadView, planned: PlannedChange, after: Boolean, owner: TenantId = tenant,
    ) = MutationReadView(source, owner, planned, after)

    private fun source(objects: List<ObjectInstance> = emptyList(), relations: List<ViewRelation> = emptyList()) =
        Source(tenant, objects, relations)

    private fun <T> pages(
        expectedSize: Int, limit: Int, id: (T) -> UUID, read: (UUID?, Int) -> List<T>,
    ): List<T> {
        val result = mutableListOf<T>()
        var after: UUID? = null
        do {
            val page = read(after, limit)
            assertTrue(page.size <= limit, "Seite überschreitet das Limit")
            result += page
            assertTrue(result.size <= expectedSize, "Unerwartete Einträge über die Seitengrenze")
            after = page.lastOrNull()?.let(id)
        } while (after != null)
        return result
    }

    /** Lesesicht, die ihre Seiten und Objekte durch [objects] bzw. [relations] geändert liefert. */
    private inner class Reshaped(
        private val source: Source,
        val objects: (List<ObjectInstance>) -> List<ObjectInstance> = { it },
        val relations: (List<ViewRelation>) -> List<ViewRelation> = { it },
    ) : PolicyReadView by source {
        override fun find(typeId: String, objectId: UUID) =
            objects(listOfNotNull(source.find(typeId, objectId))).singleOrNull()

        override fun page(typeId: String, after: UUID?, limit: Int) = objects(source.page(typeId, after, limit))

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            relations(source.relations(relationTypeId, nodeId, end, after, limit))
    }

    private val nothing = PlannedChange(emptyList(), emptyList())

    /**
     * A3: Je Verletzung einer Seite der Lesesicht, vorher und nachher, für Objekte und Beziehungen.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Antwort der Lesesicht
     */
    @Test
    fun `eine vertragswidrige Antwort der Lesesicht ist POLICY_UNAVAILABLE`() {
        val ids = listOf(low, mid, high)
        val filled = source(ids.map { obj(it) }, ids.map { ViewRelation(relation(it), false) })
        val pages = listOf<(List<Any>) -> List<Any>>(
            { it.reversed() }, { listOf(it.first()) + it }, { it + it },
        )
        val views = pages.map { page ->
            Reshaped(filled, { rows -> page(rows).filterIsInstance<ObjectInstance>() },
                { rows -> page(rows).filterIsInstance<ViewRelation>() })
        } + listOf(
            Reshaped(filled, { rows -> rows.map { it.copy(typeId = "other") } },
                { rows -> rows.map { it.copy(relation = it.relation.copy(relationTypeId = "other")) } }),
            Reshaped(filled, { rows -> rows + obj(UUID(-1, -1)) },
                { rows -> rows.map { it.copy(relation = it.relation.copy(sourceId = low)) } }),
        )
        for (broken in views) for (after in listOf(false, true)) {
            val view = view(broken, nothing, after)
            for (read in listOf<() -> Any>(
                { view.page("note", null, 3) }, { view.relations("link", node, RelationEnd.SOURCE, null, 3) },
            )) assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { read() }.code)
        }
        val wrongFind = view(Reshaped(filled, { rows -> rows.map { it.copy(id = mid) } }), nothing, after = true)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { wrongFind.find("note", low) }.code)
    }

    /**
     * R4 und R8 an der Lesesicht: Fremde Zeilen füllen die erste Seite und stehen am Ende der zweiten; jede eigene
     * kommt genau einmal. Zur Kennung einer fremden Zeile liefert `find` nichts. Je Antwort mit fremden ein Logeintrag.
     *
     * @spec SPEC-300 Nr. 5 fremde Zeile der Lesesicht
     */
    @Test
    fun `fremde Zeilen der Lesesicht sind verworfen und verdecken keine eigene`() {
        val ids = (1L..6L).map { UUID(0, it) }
        fun owner(index: Int) = if (index in setOf(0, 1, 3)) other else tenant
        val mixed = source(ids.mapIndexed { index, id -> obj(id, owner = owner(index)) }, ids.mapIndexed { index, id ->
            ViewRelation(relation(id).copy(tenantId = owner(index)), false)
        })
        val expected = listOf(ids[2], ids[4], ids[5])
        for (after in listOf(false, true)) {
            val view = view(mixed, nothing, after)
            assertEquals(expected, pages(3, 2, ObjectInstance::id) { from, limit -> view.page("note", from, limit) }
                .map { it.id })
            assertEquals(expected, pages(3, 2, { it: ViewRelation -> it.relation.relationId }) { from, limit ->
                view.relations("link", node, RelationEnd.SOURCE, from, limit)
            }.map { it.relation.relationId })
            for (read in listOf<() -> Any>(
                { view.page("note", null, 2) }, { view.relations("link", node, RelationEnd.SOURCE, null, 2) },
            )) assertEquals(List(2) { StoreAnswers.FOREIGN_ROW }, storeLog { read() }, "keine Zeile zweimal gelesen")
            assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog { assertNull(view.find("note", ids[0])) })
            assertEquals(ids[2], view.find("note", ids[2])?.id)
        }
    }

    /**
     * Eine Lesesicht, deren Geltungsraum nicht der Mandant der Operation ist, wird abgewiesen: Objekte und Beziehungen
     * eines anderen Mandanten oder der Installation stehen nie in der Sicht.
     *
     * @spec SPEC-388 Nr. 1
     * @spec LH-FA-36
     */
    @Test
    fun `eine Sicht eines anderen Geltungsraums ist ScopeViolation`() {
        val empty = PlannedChange(emptyList(), emptyList())
        assertThrows<ScopeViolation> { view(Source(other, emptyList(), emptyList()), empty, after = true) }
        assertThrows<ScopeViolation> {
            view(Source(tenant, emptyList(), emptyList(), TransactionScope.Installation), empty, after = false)
        }
    }

    /**
     * Ein Objekt eines anderen Mandanten in der vorgesehenen Änderung, als Vorher- wie als Nachherstand, wird mit
     * `ScopeViolation` abgewiesen.
     *
     * @spec SPEC-388 Nr. 1
     * @spec LH-FA-36
     */
    @Test
    fun `ein Objekt eines anderen Mandanten im Delta ist ScopeViolation, vorher wie nachher`() {
        val foreignBefore = PlannedChange(
            listOf(PlannedObjectChange(obj(low, owner = other), null, emptyMap())), emptyList(),
        )
        val foreignAfter = PlannedChange(
            listOf(PlannedObjectChange(null, obj(low, owner = other), emptyMap())), emptyList(),
        )
        val mixed = PlannedChange(
            listOf(PlannedObjectChange(obj(low), obj(low, 2, owner = other), emptyMap())), emptyList(),
        )
        for (planned in listOf(foreignBefore, foreignAfter, mixed)) {
            for (after in listOf(false, true)) assertThrows<ScopeViolation> { view(source(), planned, after) }
        }
    }

    /**
     * Anlage: kein Vorherstand; Löschung: kein Nachherstand; Änderung: beide; unberührte Objekte kommen aus dem
     * Lesestand.
     *
     * @spec SPEC-388 Nr. 1 b)
     */
    @Test
    fun `find liefert vorher den Vorherstand und nachher den Nachherstand, sonst den Lesestand`() {
        val stored = obj(low, text = "alt")
        val kept = obj(mid)
        val deleted = obj(high)
        val planned = PlannedChange(listOf(
            PlannedObjectChange(stored, obj(low, 2, text = "neu"), emptyMap()),
            PlannedObjectChange(null, obj(UUID(1, 1)), emptyMap()),
            PlannedObjectChange(deleted, null, emptyMap()),
        ), emptyList())
        val src = source(listOf(stored, kept, deleted))
        val before = view(src, planned, after = false)
        val after = view(src, planned, after = true)
        assertEquals(stored, before.find("note", low))
        assertEquals(obj(low, 2, text = "neu"), after.find("note", low))
        assertNull(before.find("note", UUID(1, 1)))
        assertEquals(obj(UUID(1, 1)), after.find("note", UUID(1, 1)))
        assertEquals(deleted, before.find("note", high))
        assertNull(after.find("note", high))
        assertEquals(kept, before.find("note", mid))
        assertEquals(kept, after.find("note", mid))
        assertNull(after.find("andere", low))
    }

    /**
     * Die Seiten der Nachhersicht enthalten Anlagen und geänderte Stände, aber keine gelöschten Objekte, aufsteigend
     * nach der Kennung und jedes genau einmal.
     *
     * @spec SPEC-388 Nr. 1 b)
     * @spec SPEC-441 Nr. 4 e) (1)
     */
    @Test
    fun `page nachher fuegt Anlagen ein, ersetzt Aenderungen und laesst Loeschungen weg`() {
        val a = obj(low)
        val b = obj(mid, text = "alt")
        val c = obj(high)
        val created = obj(UUID.fromString("40000000-0000-0000-0000-000000000000"))
        val changed = obj(mid, 2, text = "neu")
        val planned = PlannedChange(listOf(
            PlannedObjectChange(null, created, emptyMap()), PlannedObjectChange(b, changed, emptyMap()),
            PlannedObjectChange(c, null, emptyMap()),
        ), emptyList())
        val src = source(listOf(a, b, c))
        val before = view(src, planned, false)
        val after = view(src, planned, true)
        assertEquals(listOf(a, b, c), pages(3, 10, ObjectInstance::id) { cursor, limit ->
            before.page("note", cursor, limit)
        })
        assertEquals(listOf(a, created, changed), pages(3, 2, ObjectInstance::id) { cursor, limit ->
            after.page("note", cursor, limit)
        })
        assertEquals(emptyList<ObjectInstance>(), after.page("andere", null, 2))
    }

    /**
     * Eine Seite liefert höchstens `limit` Objekte, auch wenn die Quelle nach dem Wegfall gelöschter Objekte mehr als
     * eine Seite brauchte; die Folge bleibt aufsteigend und ohne Lücke.
     *
     * @spec SPEC-388 Nr. 1 b)
     * @spec SPEC-441 Nr. 4 e) (1)
     */
    @Test
    fun `page nachher liefert hoechstens limit Objekte, wenn geloeschte Objekte mehrere Quellseiten fuellen`() {
        val stored = (1..200).map { obj(UUID.fromString("%08x-0000-0000-0000-000000000000".format(it))) }
        val planned = PlannedChange(stored.take(60).map { PlannedObjectChange(it, null, emptyMap()) }, emptyList())
        val after = view(source(stored), planned, true)
        val remaining = stored.drop(60)
        assertEquals(remaining, pages(remaining.size, 100, ObjectInstance::id) { cursor, limit ->
            after.page("note", cursor, limit)
        })
    }

    /**
     * Die Kennung ordnet als vorzeichenlose Folge ihrer 16 Bytes: `ffff...` steht hinter `7fff...`; ein gelöschtes
     * Objekt fehlt, und über die Seitengrenze erscheint jedes Objekt genau einmal.
     *
     * @spec SPEC-441 Nr. 4 e)
     */
    @Test
    fun `page ordnet Kennungen vorzeichenlos und liefert jedes Objekt genau einmal ueber die Seitengrenze`() {
        val stored = (0 until 5).map { obj(UUID.fromString("%08x-0000-0000-0000-000000000000".format(it * 0x30000000L))) }
        val removed = stored[2]
        val planned = PlannedChange(
            listOf(PlannedObjectChange(removed, null, emptyMap())), emptyList(),
        )
        val after = view(source(stored), planned, true)
        val remaining = stored - removed
        assertEquals(remaining, pages(remaining.size, 3, ObjectInstance::id) { cursor, limit ->
            after.page("note", cursor, limit)
        })
    }

    /**
     * Über Relationsseiten mit höchstens 100 Einträgen erscheinen die 100 bestehenden Beziehungen und nachher
     * zusätzlich die neue Beziehung. Die Kennungen steigen strikt über den Cursor.
     *
     * @spec SPEC-388 Nr. 1 b) und Nr. 7
     * @spec SPEC-441 Nr. 4 e)
     */
    @Test
    fun `relations nachher liefert bei 101 Eintraegen lueckenlos mit exklusivem Cursor`() {
        val stored = (1..100).map { ViewRelation(relation(UUID(it.toLong(), 0)), false) }
        val created = RelationRef("link", node, UUID(500, 0))
        val planned = PlannedChange(emptyList(), listOf(PlannedRelationChange(created, null, RelationState(false))))
        val src = source(relations = stored)
        val relationId = { row: ViewRelation -> row.relation.relationId }
        val before = view(src, planned, false)
        val after = view(src, planned, true)
        assertEquals(stored, pages(100, 100, relationId) { cursor, limit ->
            before.relations("link", node, RelationEnd.SOURCE, cursor, limit)
        })
        val result = pages(101, 100, relationId) { cursor, limit ->
            after.relations("link", node, RelationEnd.SOURCE, cursor, limit)
        }
        val added = result.single { it.relation.targetId == created.targetId }
        assertEquals(created, RelationRef(added.relation.relationTypeId, added.relation.sourceId, added.relation.targetId))
        assertEquals(tenant, added.relation.tenantId)
        assertEquals(false, added.dormant)
        assertEquals((stored + added).sortedBy { relationId(it).toString() }, result)
        assertEquals(101, result.map(relationId).toSet().size)
    }

    /**
     * Eine Änderung des Ruhens ersetzt den Eintrag der Sicht, eine Löschung entfernt ihn; Art und Ende (Quelle, Ziel)
     * trennen die Beziehungen.
     *
     * @spec SPEC-388 Nr. 1 b)
     */
    @Test
    fun `relations nachher ersetzt eine Aenderung des Ruhens, entfernt eine Loeschung und trennt Art und Ende`() {
        val resting = relation(mid)
        val removed = relation(high)
        val untouched = relation(low)
        val foreignType = relation(UUID(9, 9), type = "andere")
        val planned = PlannedChange(emptyList(), listOf(
            PlannedRelationChange(ref(mid), RelationState(false), RelationState(true)),
            PlannedRelationChange(ref(high), RelationState(false), null),
            PlannedRelationChange(ref(UUID(7, 7), type = "andere"), null, RelationState(false)),
            PlannedRelationChange(ref(UUID(8, 8), source = UUID(3, 3)), null, RelationState(false)),
        ))
        val src = source(relations = listOf(resting, removed, untouched, foreignType).map { ViewRelation(it, false) })
        val before = view(src, planned, false).relations("link", node, RelationEnd.SOURCE, null, 10)
        assertEquals(setOf(low, mid, high), before.map { it.relation.targetId }.toSet())
        assertEquals(3, before.size)
        assertTrue(before.none { it.dormant })
        val after = view(src, planned, true).relations("link", node, RelationEnd.SOURCE, null, 10)
        assertEquals(mapOf(low to false, mid to true), after.associate { it.relation.targetId to it.dormant })
        assertEquals(2, after.size)
        assertEquals(listOf(UUID(3, 3)), view(src, planned, true)
            .relations("link", UUID(8, 8), RelationEnd.TARGET, null, 10).map { it.relation.sourceId })
        assertEquals(emptyList<ViewRelation>(), view(src, planned, true)
            .relations("link", UUID(8, 8), RelationEnd.SOURCE, null, 10))
    }

    /**
     * Die Seite hinter dem `after` einer Seite liefert auch die neu angelegten Beziehungen hinter ihm und keine davor.
     *
     * @spec SPEC-388 Nr. 7
     */
    @Test
    fun `relations hinter einem Cursor liefert auch die neu angelegten Beziehungen hinter ihm`() {
        val planned = PlannedChange(emptyList(), listOf(
            PlannedRelationChange(ref(UUID(5, 5)), null, RelationState(false)),
            PlannedRelationChange(ref(UUID(6, 6)), null, RelationState(false)),
        ))
        val src = source()
        val all = view(src, planned, true).relations("link", node, RelationEnd.SOURCE, null, 10)
        assertEquals(2, all.size)
        val behind = view(src, planned, true).relations("link", node, RelationEnd.SOURCE, all.first().relation.relationId, 10)
        assertEquals(listOf(all.last()), behind)
        assertEquals(emptyList<ViewRelation>(),
            view(src, planned, true).relations("link", node, RelationEnd.SOURCE, all.last().relation.relationId, 10))
    }

    /**
     * `count` ist gleich der Zahl der gelieferten Beziehungen, vorher wie nachher: Anlagen zählen, Löschungen fallen
     * weg, eine Änderung des Ruhens ändert die Zahl nicht.
     *
     * @spec SPEC-388 Nr. 7
     */
    @Test
    fun `count nachher addiert Anlagen, zieht Loeschungen ab und zaehlt eine Aenderung des Ruhens nicht`() {
        val stored = listOf(relation(low), relation(mid), relation(high), relation(UUID(9, 9), type = "andere"))
        val planned = PlannedChange(emptyList(), listOf(
            PlannedRelationChange(ref(UUID(7, 7)), null, RelationState(false)),
            PlannedRelationChange(ref(UUID(8, 8)), null, RelationState(true)),
            PlannedRelationChange(ref(high), RelationState(false), null),
            PlannedRelationChange(ref(mid), RelationState(false), RelationState(true)),
            PlannedRelationChange(ref(UUID(4, 4), type = "andere"), null, RelationState(false)),
            PlannedRelationChange(ref(UUID(5, 5), source = UUID(3, 3)), null, RelationState(false)),
        ))
        val src = source(relations = stored.map { ViewRelation(it, false) })
        assertEquals(3, view(src, planned, false).count("link", node, RelationEnd.SOURCE))
        assertEquals(4, view(src, planned, true).count("link", node, RelationEnd.SOURCE))
        assertEquals(view(src, planned, true).count("link", node, RelationEnd.SOURCE).toInt(),
            view(src, planned, true).relations("link", node, RelationEnd.SOURCE, null, 100).size)
        assertEquals(1, view(src, planned, true).count("link", UUID(7, 7), RelationEnd.TARGET))
        assertEquals(0, view(src, planned, false).count("link", UUID(7, 7), RelationEnd.TARGET))
        assertEquals(1, view(src, planned, true).count("link", UUID(3, 3), RelationEnd.SOURCE))
        assertEquals(0, view(src, planned, true).count("link", UUID(3, 3), RelationEnd.TARGET))
    }

    /**
     * P7v und P7w an der Überlagerung: Das Vorherbild nennt die Formen der Lesesicht. Das Nachherbild nennt für ein
     * Attribut aus `afterEqualityForms` dessen Formen, für ein gesetztes Attribut ohne Eintrag und für ein entferntes
     * die leere Liste, für ein unverändertes und für ein nicht geplantes Objekt die der Lesesicht; die Formen des
     * vorherigen Werts nennt es nie.
     *
     * @spec SPEC-388 Nr. 1 b) Vorher- und Nachherbild von `equalityForms`
     */
    @Test
    fun `Nachherbild nennt die Gleichheitsformen der Mutation`() {
        fun d1(key: String, tag: String) = PseudonymizedValue("D1.$key.$tag")
        fun form(key: String, tag: String) = EqualityForm(key, "D1.$key.$tag")
        val stored = ObjectInstance(
            tenant, low, "note", "1", 1,
            mapOf("listed" to d1("k1", "x"), "unlisted" to d1("k1", "x"), "removed" to d1("k1", "x"),
                "kept" to d1("k1", "x")),
        )
        val changed = stored.copy(
            version = 2,
            properties = mapOf("listed" to d1("k2", "y"), "unlisted" to d1("k2", "y"), "kept" to d1("k1", "x")),
        )
        val old = listOf(form("k1", "x"))
        val src = object : PolicyReadView by source(listOf(stored, obj(mid))) {
            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = old
        }
        val listed = listOf(form("k1", "y"), form("k2", "y"))
        val planned =
            PlannedChange(listOf(PlannedObjectChange(stored, changed, mapOf("listed" to listed))), emptyList())
        val before = view(src, planned, false)
        val after = view(src, planned, true)
        for (attribute in listOf("listed", "unlisted", "removed", "kept")) {
            assertEquals(old, before.equalityForms("note", low, attribute), attribute)
        }
        assertEquals(listed, after.equalityForms("note", low, "listed"))
        assertEquals(emptyList<EqualityForm>(), after.equalityForms("note", low, "unlisted"))
        assertEquals(emptyList<EqualityForm>(), after.equalityForms("note", low, "removed"))
        assertEquals(old, after.equalityForms("note", low, "kept"))
        assertEquals(old, after.equalityForms("note", mid, "listed"))
    }

    /**
     * Vorher- und Nachherbild reichen Typ, Objekt, Attribut und Form an die Lesesicht weiter und liefern deren Antwort,
     * auch `null`, am geänderten, angelegten und gelöschten wie an einem nicht geplanten Objekt. Das Delta trägt keine
     * unter einer Form abgelegten Formen; `afterEqualityForms` geht nicht ein.
     */
    @Test
    fun `beide Bilder lesen valueEqualityForms aus der Lesesicht`() {
        val asked = mutableListOf<List<Any>>()
        val old = listOf(EqualityForm("k1", "D1.k1.x"), EqualityForm("k2", "D1.k2.x"))
        val stored = listOf(low, mid, UUID(9, 9))
        val src = object : PolicyReadView by source(stored.map(::obj)) {
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm>? {
                asked += listOf(typeId, objectId, attributeId, form)
                return old.takeIf { objectId in stored }
            }
        }
        val changed = mapOf("name" to listOf(EqualityForm("k1", "D1.k1.y")))
        val planned = PlannedChange(listOf(
            PlannedObjectChange(obj(low), obj(low).copy(version = 2), changed),
            PlannedObjectChange(null, obj(high), changed),
            PlannedObjectChange(obj(mid), null, emptyMap()),
        ), emptyList())
        for (after in listOf(false, true)) {
            asked.clear()
            val view = view(src, planned, after)
            for (id in stored) assertEquals(old, view.valueEqualityForms("note", id, "name", "D1.k1.x"), "$id")
            assertNull(view.valueEqualityForms("note", high, "name", "D1.k1.x"))
            assertEquals((stored + high).map { listOf<Any>("note", it, "name", "D1.k1.x") }, asked)
        }
    }
}
