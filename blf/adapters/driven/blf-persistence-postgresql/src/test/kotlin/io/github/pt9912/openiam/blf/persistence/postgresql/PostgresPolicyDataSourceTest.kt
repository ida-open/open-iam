package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class PostgresPolicyDataSourceTest {
    private val snapshots = listOf(
        SchemaSnapshot("artikel", "", emptyList(), listOf(RelationDefinition("zubehoer", "artikel", 0, null))),
    )
    private val source = PostgresPolicyDataSource(snapshots)
    private val objectId = UUID(0, 1)
    private val other = UUID(0, 2)
    private val third = UUID(0, 3)
    private val tenant = TenantId("werkstatt")
    private val tenantTx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val sql = RecordSqlProbe()

    @Test
    fun `Installationssicht liefert für registrierte Typen keine Mandantendaten`() {
        val scope = TransactionScope.Installation
        val transaction = ProbeTransaction(scope)
        val view = source.view(transaction, scope, null)

        assertSame(transaction, view.transaction)
        assertEquals(scope, view.scope)
        assertEmpty(view, "artikel", "zubehoer")
    }

    @Test
    fun `Mandantensicht liefert für unregistrierte Typen leere Ergebnisse`() {
        val scope = TransactionScope.Tenant(TenantId("werkstatt"))
        val transaction = ProbeTransaction(scope)
        val view = source.view(transaction, scope, null)

        assertSame(transaction, view.transaction)
        assertEquals(scope, view.scope)
        assertEmpty(view, "notiz", "bezug")
    }

    /**
     * Relationen beider Enden tragen das Kennzeichen ruhend aus der Quelle, in deren Reihenfolge und für den Mandanten
     * der Sicht; eine leere Seite fragt die Quelle nicht.
     *
     * @spec SPEC-388 Nr. 7 · Beziehungen eines Knotens je Art und Richtung mit dem Kennzeichen ruhend
     */
    @Test
    fun `Relationen tragen das Kennzeichen ruhend in der Reihenfolge der Seite`() {
        val asked = mutableListOf<Pair<TenantId, List<RelationRef>>>()
        val view = withRelations { boundTx, tenantId, refs ->
            assertSame(tenantTx, boundTx)
            asked += tenantId to refs
            refs.map { it.sourceId == objectId }
        }
        val first = RelationInstance(tenant, UUID(0, 5), "zubehoer", objectId, other, 1L)
        val second = RelationInstance(tenant, UUID(0, 6), "zubehoer", other, objectId, 2L)
        sql.expectQuery(
            "$SELECT AND source_id = ? ORDER BY relation_id LIMIT ?", listOf(tenant.value, objectId, 2),
            rows(first, second),
        )
        sql.expectQuery(
            "$SELECT AND target_id = ? AND relation_id > ? ORDER BY relation_id LIMIT ?",
            listOf(tenant.value, objectId, first.relationId, 1),
            rows(),
        )

        assertEquals(
            listOf(ViewRelation(first, true), ViewRelation(second, false)),
            view.relations("zubehoer", objectId, RelationEnd.SOURCE, null, 2),
        )
        assertEquals(
            emptyList<ViewRelation>(),
            view.relations("zubehoer", objectId, RelationEnd.TARGET, first.relationId, 1),
        )

        assertEquals(listOf(tenant to listOf(first.ref(), second.ref())), asked)
        sql.assertComplete()
    }

    /**
     * Ohne Quelle des Kennzeichens ist keine Relation ruhend.
     *
     * @spec SPEC-388 Nr. 7 c) · ohne `restricted` ist `dormant` falsch
     */
    @Test
    fun `ohne Quelle des Kennzeichens ist keine Relation ruhend`() {
        val view = source(sql).view(tenantTx, tenantTx.scope, null)
        val relation = RelationInstance(tenant, UUID(0, 5), "zubehoer", other, objectId, 3L)
        sql.expectQuery(
            "$SELECT AND target_id = ? ORDER BY relation_id LIMIT ?", listOf(tenant.value, objectId, 3),
            rows(relation),
        )

        assertEquals(
            listOf(ViewRelation(relation, false)),
            view.relations("zubehoer", objectId, RelationEnd.TARGET, null, 3),
        )
        sql.assertComplete()
    }

    /** Eine Quelle, die nicht je Relation ein Kennzeichen nennt, bricht die Seite ab, statt eines zuzuordnen. */
    @Test
    fun `Kennzeichen in fremder Zahl brechen die Seite ab`() {
        val relation = RelationInstance(tenant, UUID(0, 5), "zubehoer", objectId, other, 1L)
        for (flags in listOf(emptyList(), listOf(false, true))) {
            sql.expectQuery(
                "$SELECT AND source_id = ? ORDER BY relation_id LIMIT ?", listOf(tenant.value, objectId, 1),
                rows(relation),
            )
            val view = withRelations { _, _, _ -> flags }

            assertThrows<IllegalStateException> { view.relations("zubehoer", objectId, RelationEnd.SOURCE, null, 1) }
        }
        sql.assertComplete()
    }

    /** Das Budget der Policy setzt eine Transaktion aus `PostgresUnitOfWork` voraus; eine fremde läuft nicht. */
    @Test
    fun `Budget einer fremden Transaktion bricht vor der Arbeit ab`() {
        val view = source.view(tenantTx, tenantTx.scope, null) as BudgetedPolicyReadView

        var ran = false

        assertThrows<IllegalStateException> { view.withinPolicyBudget(10) { ran = true } }
        assertFalse(ran)
    }

    /**
     * Eine Objektseite liest Kennungen ab dem Anker und je Kennung das ganze Objekt, in der Reihenfolge der Seite.
     *
     * @spec SPEC-388 Nr. 7 · Objekte eines Typs ab einer Kennung, aufsteigend nach Kennung
     */
    @Test
    fun `Objektseite liefert die ganzen Objekte in der Reihenfolge der Kennungen`() {
        val view = source(sql).view(tenantTx, tenantTx.scope, null)
        sql.expectQuery(
            "$OBJECT_PAGE AND o.id > ? ORDER BY o.id LIMIT ?", listOf(tenant.value, objectId, 2),
            namedRows(mapOf("id" to other, "version" to 4L), mapOf("id" to third, "version" to 1L)),
        )
        sql.expectQuery(OBJECT_FIND, listOf(tenant.value, other), objectRow(other, 4L))
        sql.expectQuery(OBJECT_FIND, listOf(tenant.value, third), objectRow(third, 1L))

        assertEquals(
            listOf(ObjectInstance(tenant, other, "artikel", "", 4L, emptyMap()),
                ObjectInstance(tenant, third, "artikel", "", 1L, emptyMap())),
            view.page("artikel", objectId, 2),
        )
        sql.assertComplete()
    }

    /** Verschwindet ein Objekt der Seite vor dem Lesen, bricht die Seite ab, statt eine Lücke zu liefern. */
    @Test
    fun `ein Objekt der Seite ohne Satz bricht die Seite ab`() {
        val view = source(sql).view(tenantTx, tenantTx.scope, null)
        sql.expectQuery(
            "$OBJECT_PAGE ORDER BY o.id LIMIT ?", listOf(tenant.value, 1),
            namedRows(mapOf("id" to other, "version" to 4L)),
        )
        sql.expectQuery(OBJECT_FIND, listOf(tenant.value, other), namedRows())

        assertThrows<IllegalStateException> { view.page("artikel", null, 1) }
        sql.assertComplete()
    }

    private fun objectRow(id: UUID, version: Long) =
        namedRows(mapOf("id" to id, "schema_version" to "", "version" to version))

    /**
     * Die Zahl der Beziehungen eines Knotens zählt je Richtung die Relationen des Mandanten der Sicht.
     *
     * @spec SPEC-388 Nr. 7 · Zahl der Beziehungen eines Knotens je Art und Richtung
     */
    @Test
    fun `Zahl der Beziehungen zählt je Richtung im Mandanten der Sicht`() {
        val view = source(sql).view(tenantTx, tenantTx.scope, null)
        val count = "SELECT count(*) FROM rel_zubehoer WHERE tenant_id = ? AND"
        sql.expectQuery("$count source_id = ?", listOf(tenant.value, objectId), single(3L))
        sql.expectQuery("$count target_id = ?", listOf(tenant.value, objectId), single(0L))

        assertEquals(3L, view.count("zubehoer", objectId, RelationEnd.SOURCE))
        assertEquals(0L, view.count("zubehoer", objectId, RelationEnd.TARGET))
        sql.assertComplete()
    }
    private fun withRelations(restricted: RestrictedRelationSource) =
        source(sql).view(tenantTx, tenantTx.scope, restricted)

    private fun source(probe: RecordSqlProbe) = PostgresPolicyDataSource(
        snapshots,
        PostgresRegisteredObjectStore(snapshots) { _, _ -> ObjectAccess(probe) },
        PostgresRelationStore(snapshots, { _, _, _, _ -> error("reiner Lesepfad") }) { _, _ -> probe },
    )

    private fun single(value: Long) = RecordRowsProbe(emptyList(), listOf(listOf(value)))

    private fun RelationInstance.ref() = RelationRef(relationTypeId, sourceId, targetId)

    private fun rows(vararg relations: RelationInstance) = RecordRowsProbe(
        emptyList(),
        relations.map { listOf(it.relationId, it.sourceId, it.targetId, it.version) },
    )
    private class ObjectAccess(override val sql: RecordSqlProbe) : RegisteredObjectAccess {
        override fun trackWrittenVersion(instance: ObjectInstance) = error("die Sicht schreibt nicht")

        override fun removeRecalculationStands(tenantId: TenantId, id: UUID) = error("die Sicht schreibt nicht")
        override fun removeStandCauses(tenantId: TenantId, typeId: String, id: UUID) = error("die Sicht schreibt nicht")
        override fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses) = error("die Sicht schreibt nicht")

        override fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses) = error("die Sicht schreibt nicht")
    }

    private companion object {
        const val OBJECT_PAGE = "SELECT o.id, o.version FROM obj_artikel o WHERE o.tenant_id = ?"
        const val OBJECT_FIND = "SELECT * FROM obj_artikel WHERE tenant_id = ? AND id = ?"
        const val SELECT = "SELECT relation_id, source_id, target_id, version FROM rel_zubehoer WHERE tenant_id = ?"
    }

    private fun assertEmpty(view: PolicyReadView, typeId: String, relationTypeId: String) {
        assertNull(view.find(typeId, objectId))
        assertNull(view.valueEqualityForms(typeId, objectId, "text", "D1.k1.A"))
        assertTrue(view.page(typeId, null, 2).isEmpty())
        for (end in listOf(RelationEnd.SOURCE, RelationEnd.TARGET)) {
            assertEquals(0L, view.count(relationTypeId, objectId, end))
            assertTrue(view.relations(relationTypeId, objectId, end, null, 2).isEmpty())
        }
    }
}
