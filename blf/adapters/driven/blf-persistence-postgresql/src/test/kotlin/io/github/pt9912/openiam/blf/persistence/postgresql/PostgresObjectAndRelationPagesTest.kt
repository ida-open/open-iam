package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.UUID

class PostgresObjectAndRelationPagesTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val sql = RecordSqlProbe()
    private val source = UUID(0, 1)
    private val target = UUID(0, 2)
    private val cursor = UUID(0, 3)
    private val id = UUID(0, 4)

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /**
     * @spec SPEC-441 Nr. 4 a) (2) · Objektseite aus Kennung und Versionsnummer
     * @spec SPEC-441 Nr. 4 e) (1) · erste Seite, nachfolgende Seite und Limit
     */
    @Test
    fun `Objektseite gibt Kennung und Version nach dem gewählten Cursor zurück`() {
        val store = PostgresObjectStore { _, _ -> LegacyObjectProbe(sql) }
        val select = "SELECT id, version FROM obj_werkzeug WHERE tenant_id = ?"
        val first = ObjectEntry(cursor, 3L)
        val next = ObjectEntry(id, 5L)
        sql.expectQuery("$select ORDER BY id LIMIT ?", listOf(tenant.value, 1), rows(listOf(first.id, first.version)))
        sql.expectQuery("$select AND id > ? ORDER BY id LIMIT ?", listOf(tenant.value, cursor, 2), rows(listOf(id, 5L)))

        assertEquals(listOf(first), store.page(tx, tenant, "werkzeug", null, 1))
        assertEquals(listOf(next), store.page(tx, tenant, "werkzeug", cursor, 2))
    }

    /** @spec SPEC-441 Nr. 4 e) · Relationsseiten zu Quelle und Ziel mit optionaler Cursorgrenze */
    @Test
    fun `Relationsseiten verwenden das gewählte Ende und geben vollständige Relationen zurück`() {
        val store = PostgresRelationStore(null, { _, _, _, _ -> error("reiner Lesepfad") }) { _, _ -> sql }
        val relation = RelationInstance(tenant, id, "zuordnung", source, target, 8L)
        val select = "SELECT relation_id, source_id, target_id, version FROM rel_zuordnung WHERE tenant_id = ?"
        sql.expectQuery(
            "$select AND source_id = ? ORDER BY relation_id LIMIT ?",
            listOf(tenant.value, source, 2),
            rows(listOf(id, source, target, 8L)),
        )
        sql.expectQuery(
            "$select AND target_id = ? AND relation_id > ? ORDER BY relation_id LIMIT ?",
            listOf(tenant.value, target, cursor, 1),
            rows(listOf(id, source, target, 8L)),
        )

        assertEquals(listOf(relation), store.bySource(tx, tenant, "zuordnung", source, null, 2))
        assertEquals(listOf(relation), store.byTarget(tx, tenant, "zuordnung", target, cursor, 1))
    }

    /** @spec SPEC-441 Nr. 4 · Relationsauswahl zwischen Quelle und Ziel */
    @Test
    fun `Between liefert die Relation zwischen beiden Enden oder null`() {
        val store = PostgresRelationStore(null, { _, _, _, _ -> error("reiner Lesepfad") }) { _, _ -> sql }
        val relation = RelationInstance(tenant, id, "zuordnung", source, target, 8L)
        val select = "SELECT relation_id, source_id, target_id, version FROM rel_zuordnung WHERE tenant_id = ? " +
            "AND source_id = ? AND target_id = ? ORDER BY relation_id LIMIT 1"
        sql.expectQuery(select, listOf(tenant.value, source, target), rows(listOf(id, source, target, 8L)))
        sql.expectQuery(select, listOf(tenant.value, source, UUID(0, 5)), rows())

        assertEquals(relation, store.between(tx, tenant, "zuordnung", source, target))
        assertEquals(null, store.between(tx, tenant, "zuordnung", source, UUID(0, 5)))
    }

    private fun rows(vararg cells: List<Any>) = RecordRowsProbe(emptyList(), cells.toList())
}
