package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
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
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Vorher- und Nachhersicht einer vorgesehenen Änderung über der Lesesicht des Mandanten (SPEC-388 Nr. 1 b), Nr. 7):
 * Die Sicht liest allein ihren Geltungsraum (Nr. 1, `ScopeViolation`), `page` und `relations` liefern aufsteigend nach
 * der vorzeichenlosen Folge der 16 Bytes der Kennung (SPEC-441 Nr. 4 e)), `count` ist gleich der Zahl der gelieferten
 * Beziehungen (`PDS-CT-02`), und Listen sind vollständig, soweit die Operation keine Grenze nennt.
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

    /** Lesesicht mit festen Seiten; der Aufruf zählt mit, jede Seite hat höchstens `limit` Einträge. */
    private class Source(
        val tenantId: TenantId,
        val objects: List<ObjectInstance>,
        val relations: List<ViewRelation>,
        override val scope: TransactionScope = TransactionScope.Tenant(tenantId),
    ) : PolicyReadView {
        var objectPages = 0
        var relationPages = 0
        override val transaction: Transaction = object : Transaction { override val scope = this@Source.scope }

        override fun find(typeId: String, objectId: UUID) = objects.firstOrNull { it.typeId == typeId && it.id == objectId }

        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> {
            objectPages++
            return objects.filter { it.typeId == typeId && (after == null || before(after, it.id)) }
                .sortedBy { it.id.toString() }.take(limit)
        }

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) =
            relations.count { matches(it, relationTypeId, nodeId, end) }.toLong()

        override fun relations(
            relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<ViewRelation> {
            relationPages++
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

    private fun ids(list: List<ObjectInstance>) = list.map { it.id }

    /** SPEC-388 Nr. 1: Ein Widerspruch zwischen Geltungsraum der Sicht und Mandant der Operation ist `ScopeViolation`. */
    @Test
    fun `eine Sicht eines anderen Geltungsraums ist ScopeViolation`() {
        val empty = PlannedChange(emptyList(), emptyList())
        assertThrows<ScopeViolation> { view(Source(other, emptyList(), emptyList()), empty, after = true) }
        assertThrows<ScopeViolation> {
            view(Source(tenant, emptyList(), emptyList(), TransactionScope.Installation), empty, after = false)
        }
    }

    /** SPEC-388 Nr. 1: Eine abweichende Mandantenkennung in einer übergebenen Instanz wirft `ScopeViolation`. */
    @Test
    fun `ein Objekt eines anderen Mandanten im Delta ist ScopeViolation, vorher wie nachher`() {
        val foreignBefore = PlannedChange(listOf(PlannedObjectChange(obj(low, owner = other), null)), emptyList())
        val foreignAfter = PlannedChange(listOf(PlannedObjectChange(null, obj(low, owner = other))), emptyList())
        val mixed = PlannedChange(listOf(PlannedObjectChange(obj(low), obj(low, 2, owner = other))), emptyList())
        for (planned in listOf(foreignBefore, foreignAfter, mixed)) {
            for (after in listOf(false, true)) assertThrows<ScopeViolation> { view(source(), planned, after) }
        }
    }

    @Test
    fun `ein Delta mit wechselnder Kennung oder Typ des Objekts ist ein Programmfehler`() {
        val otherId = PlannedChange(listOf(PlannedObjectChange(obj(low), obj(mid))), emptyList())
        val otherType = PlannedChange(listOf(PlannedObjectChange(obj(low), obj(low, typeId = "andere"))), emptyList())
        for (planned in listOf(otherId, otherType)) assertThrows<IllegalStateException> { view(source(), planned, true) }
        val twice = PlannedChange(listOf(PlannedObjectChange(null, obj(low)), PlannedObjectChange(obj(low), obj(low))),
            emptyList())
        assertThrows<IllegalStateException> { view(source(), twice, true) }
        val twiceRelation = PlannedChange(emptyList(), listOf(
            PlannedRelationChange(ref(mid), null, RelationState(false)),
            PlannedRelationChange(ref(mid), RelationState(false), null),
        ))
        assertThrows<IllegalStateException> { view(source(), twiceRelation, true) }
    }

    /** SPEC-388 Nr. 1 b): Anlage hat keinen Vorherstand, Löschung keinen Nachherstand, Änderung beide. */
    @Test
    fun `find liefert vorher den Vorherstand und nachher den Nachherstand, sonst den Lesestand`() {
        val stored = obj(low, text = "alt")
        val kept = obj(mid)
        val deleted = obj(high)
        val planned = PlannedChange(listOf(
            PlannedObjectChange(stored, obj(low, 2, text = "neu")),
            PlannedObjectChange(null, obj(UUID(1, 1))),
            PlannedObjectChange(deleted, null),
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

    /** PDS-CT-01: aufsteigend nach der Kennung, jedes genau einmal, über mehrere Seiten. */
    @Test
    fun `page nachher fuegt Anlagen ein, ersetzt Aenderungen und laesst Loeschungen weg`() {
        val a = obj(low)
        val b = obj(mid, text = "alt")
        val c = obj(high)
        val created = obj(UUID.fromString("40000000-0000-0000-0000-000000000000"))
        val changed = obj(mid, 2, text = "neu")
        val planned = PlannedChange(listOf(
            PlannedObjectChange(null, created), PlannedObjectChange(b, changed), PlannedObjectChange(c, null),
        ), emptyList())
        val src = source(listOf(a, b, c))
        assertEquals(listOf(a, b, c), view(src, planned, false).page("note", null, 10))
        assertEquals(listOf(a, created, changed), view(src, planned, true).page("note", null, 10))
        assertEquals(listOf(a, created), view(src, planned, true).page("note", null, 2))
        assertEquals(listOf(changed), view(src, planned, true).page("note", created.id, 2))
        assertEquals(emptyList<ObjectInstance>(), view(src, planned, true).page("note", changed.id, 2))
        assertEquals(emptyList<ObjectInstance>(), view(src, planned, true).page("andere", null, 2))
    }

    /** Die Kennung ordnet als vorzeichenlose Folge ihrer 16 Bytes (SPEC-441 Nr. 4 e)): `ffff…` steht hinter `7fff…`. */
    @Test
    fun `page ordnet Kennungen vorzeichenlos und liefert jedes Objekt genau einmal ueber die Seitengrenze`() {
        val stored = (0 until 5).map { obj(UUID.fromString("%08x-0000-0000-0000-000000000000".format(it * 0x30000000L))) }
        val removed = stored[2]
        val planned = PlannedChange(listOf(PlannedObjectChange(removed, null)), emptyList())
        val src = source(stored)
        val after = view(src, planned, true)
        val first = after.page("note", null, 3)
        assertEquals(listOf(stored[0], stored[1], stored[3]), first)
        val second = after.page("note", first.last().id, 3)
        assertEquals(listOf(stored[4]), second)
        assertTrue(src.objectPages >= 3)
    }

    /** Listen sind vollständig (SPEC-388 Nr. 1): bei 101 Beziehungen und Seitengröße 100 liefert die zweite Seite eine. */
    @Test
    fun `relations nachher liefert bei 101 Eintraegen und Seitengroesse 100 zwei Seiten ohne Luecke`() {
        val stored = (1..100).map { relation(UUID(it.toLong(), 0)) }
        val created = RelationRef("link", node, UUID(500, 0))
        val planned = PlannedChange(emptyList(), listOf(PlannedRelationChange(created, null, RelationState(false))))
        val src = source(relations = stored.map { ViewRelation(it, false) })
        val after = view(src, planned, true)
        val first = after.relations("link", node, RelationEnd.SOURCE, null, 100)
        assertEquals(100, first.size)
        val second = after.relations("link", node, RelationEnd.SOURCE, first.last().relation.relationId, 100)
        assertEquals(1, second.size)
        val all = first + second
        assertEquals(all.map { it.relation.relationId.toString() }.sorted(), all.map { it.relation.relationId.toString() })
        assertEquals(101, all.map { it.relation.relationId }.toSet().size)
        assertEquals(setOf(UUID(500, 0)), all.map { it.relation.targetId }.toSet() - stored.map { it.targetId }.toSet())
        assertEquals(100, view(src, planned, false).relations("link", node, RelationEnd.SOURCE, null, 101).size)
    }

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

    /** `after` einer Seite nennt die Kennung des letzten gelesenen Eintrags, die Seite beginnt dahinter. */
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

    /** PDS-CT-02: `count` ist gleich der Zahl der gelieferten Beziehungen, vorher wie nachher. */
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

    /** SPEC-388 Nr. 7: Ein Lesefehler wirft eine Ausnahme; eine Seite über der Grenze oder hinter dem Cursor ist einer. */
    @Test
    fun `eine Quelle mit zu langer oder nicht aufsteigender Seite ist ein Programmfehler`() {
        val planned = PlannedChange(emptyList(), emptyList())
        val tooLong = object : PolicyReadView by source() {
            override fun page(typeId: String, after: UUID?, limit: Int) = listOf(obj(low), obj(mid))
            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ) = listOf(ViewRelation(relation(low), false), ViewRelation(relation(mid), false))
        }
        assertThrows<IllegalStateException> { view(tooLong, planned, true).page("note", null, 1) }
        assertThrows<IllegalStateException> { view(tooLong, planned, true).relations("link", node, RelationEnd.SOURCE, null, 1) }
        val backwards = object : PolicyReadView by source() {
            override fun page(typeId: String, after: UUID?, limit: Int) = listOf(obj(low))
        }
        assertThrows<IllegalStateException> { view(backwards, planned, true).page("note", low, 5) }
    }
}
