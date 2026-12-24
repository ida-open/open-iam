package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Lesesicht der Ausgangslage eines Prüffalls (`ModelCaseState`) nach dem Vertrag `PolicyReadView` (SPEC-388 Nr. 7 a)
 * bis c), SPEC-384 Nr. 4): Objekte und Beziehungen tragen den Mandanten der Sicht, `page` liefert aufsteigend nach
 * Kennung, `relations` nach `relationId`.
 */
class ModelCaseStateTest {
    private val low = UUID.fromString("10000000-0000-4000-8000-000000000001")
    private val mid = UUID.fromString("70000000-0000-4000-8000-000000000001")
    private val high = UUID.fromString("f0000000-0000-4000-8000-000000000001")
    private val unit = UUID.fromString("20000000-0000-4000-8000-000000000001")
    private val name = mapOf("name" to TypedValue.Text("offen"))

    private val view = ModelCaseState(
        linkedMapOf(
            ("document" to high) to name, ("document" to low) to emptyMap(), ("org_unit" to unit) to emptyMap(),
            ("document" to mid) to emptyMap(),
        ),
        listOf(
            CaseEdge(UUID(0, 1), "document_unit", low, unit, false),
            CaseEdge(UUID(0, 2), "document_unit", mid, unit, true),
            CaseEdge(UUID(0, 3), "document_unit", high, unit, false),
            CaseEdge(UUID(0, 4), "document_owner", low, unit, false),
        ),
    ).view(tx(OTHER_TENANT), OTHER_TENANT)

    /**
     * SPEC-388 Nr. 7 a) und b): `find` liefert das Objekt mit dem Mandanten der Sicht, eine fremde Kennung nicht.
     *
     * @spec SPEC-388 Nr. 7 a) und b) Mandant der Lesesicht, Objektsuche und unbekannte Kennung
     */
    @Test
    fun `find liefert das Objekt im Mandanten der Sicht`() {
        assertEquals(TransactionScope.Tenant(OTHER_TENANT), view.scope)
        assertEquals(ObjectInstance(OTHER_TENANT, high, "document", "", 1, name), view.find("document", high))
        assertNull(view.find("org_unit", high))
        assertNull(view.find("document", UUID(0, 9)))
    }

    /** @spec SPEC-388 Nr. 7 b) `valueEqualityForms` ohne abgelegte Formen: leere Liste am Objekt, sonst `null` */
    @Test
    fun `valueEqualityForms unterscheidet das Objekt des Prueffalls vom fehlenden`() {
        assertEquals(emptyList<EqualityForm>(), view.valueEqualityForms("document", high, "name", "D1.k1.A"))
        assertNull(view.valueEqualityForms("org_unit", high, "name", "D1.k1.A"))
        assertNull(view.valueEqualityForms("document", UUID(0, 9), "name", "D1.k1.A"))
    }

    /**
     * SPEC-388 Nr. 7: `page` liefert Objekte des Typs aufsteigend nach Kennung hinter `after`, höchstens `limit`.
     *
     * @spec SPEC-388 Nr. 7
     */
    @Test
    fun `page liefert aufsteigend nach Kennung hinter after`() {
        val ids = { after: UUID?, limit: Int -> view.page("document", after, limit).map(ObjectInstance::id) }
        assertEquals(listOf(low, mid, high), ids(null, 10))
        assertEquals(listOf(low, mid), ids(null, 2))
        assertEquals(listOf(high), ids(mid, 10))
        assertEquals(emptyList<UUID>(), ids(high, 10))
        assertEquals(listOf(OTHER_TENANT), view.page("document", null, 10).map(ObjectInstance::tenantId).distinct())
        assertEquals(listOf(unit), view.page("org_unit", null, 10).map(ObjectInstance::id))
    }

    /**
     * SPEC-388 Nr. 7 a): `count` zählt die Beziehungen der Art, an denen der Knoten am genannten Ende steht.
     *
     * @spec SPEC-388 Nr. 7 a)
     */
    @Test
    fun `count zaehlt je Art und Ende`() {
        assertEquals(3L, view.count("document_unit", unit, RelationEnd.TARGET))
        assertEquals(0L, view.count("document_unit", unit, RelationEnd.SOURCE))
        assertEquals(1L, view.count("document_unit", low, RelationEnd.SOURCE))
        assertEquals(1L, view.count("document_owner", unit, RelationEnd.TARGET))
    }

    /**
     * Die Lesesicht übernimmt das Ruhensmerkmal der bereits aufgebauten Beziehung. Sie liefert die Beziehungen
     * der Art am genannten Ende nach `relationId`, hinter `after` und höchstens `limit` (SPEC-388 Nr. 7).
     *
     * @spec SPEC-388 Nr. 7 und Nr. 7 a) Auswahl nach Ende, Paginierung und gelieferter dormant-Wert
     */
    @Test
    fun `relations liefert je Art und Ende nach relationId hinter after`() {
        val all = view.relations("document_unit", unit, RelationEnd.TARGET, null, 10)
        assertEquals(
            listOf(
                ViewRelation(RelationInstance(OTHER_TENANT, UUID(0, 1), "document_unit", low, unit, 1), false),
                ViewRelation(RelationInstance(OTHER_TENANT, UUID(0, 2), "document_unit", mid, unit, 1), true),
                ViewRelation(RelationInstance(OTHER_TENANT, UUID(0, 3), "document_unit", high, unit, 1), false),
            ),
            all,
        )
        val ids = { after: UUID?, limit: Int ->
            view.relations("document_unit", unit, RelationEnd.TARGET, after, limit).map { it.relation.relationId }
        }
        assertEquals(listOf(UUID(0, 1)), ids(null, 1))
        assertEquals(listOf(UUID(0, 2), UUID(0, 3)), ids(UUID(0, 1), 10))
        assertEquals(emptyList<UUID>(), ids(UUID(0, 3), 10))
        assertEquals(
            listOf(UUID(0, 4)),
            view.relations("document_owner", low, RelationEnd.SOURCE, null, 10).map { it.relation.relationId },
        )
    }
}
