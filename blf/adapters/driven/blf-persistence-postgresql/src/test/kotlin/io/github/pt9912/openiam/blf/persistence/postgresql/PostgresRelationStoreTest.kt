package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException
import java.util.UUID

class PostgresRelationStoreTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val sql = RecordSqlProbe()
    private val relation = RelationInstance(tenant, UUID(0, 3), "zuordnung", UUID(0, 1), UUID(0, 2), 3L)
    private val snapshots = listOf(
        SchemaSnapshot(
            "werkzeug", "v2", emptyList(),
            listOf(
                RelationDefinition("zuordnung", "werkzeug", 0, 1),
                RelationDefinition("bezug", "werkzeug", 0, null),
                RelationDefinition("zubehoer", "werkzeug", 0, null),
            ),
        ),
    )
    private val fixtureOperationCauses = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val writtenCauses = mutableListOf<Pair<StandKey.Edges, CauseSet>>()
    private val store = PostgresRelationStore(snapshots, { _, actualTenant, stand, causes ->
        assertEquals(tenant, actualTenant)
        writtenCauses += stand to causes
    }) { _, _ -> sql }
    private val values = listOf(
        tenant.value, relation.relationId, relation.sourceId, relation.targetId, relation.version,
    )

    @AfterEach
    fun verifySql() = sql.assertComplete()

    @Test
    fun `Einzelabruf liefert die gespeicherte Relation oder keinen Treffer`() {
        val find = "SELECT relation_id, source_id, target_id, version FROM rel_zuordnung " +
            "WHERE tenant_id = ? AND relation_id = ? ORDER BY relation_id LIMIT ?"
        val stored = namedRows(linkedMapOf(
            "relation_id" to relation.relationId,
            "source_id" to relation.sourceId,
            "target_id" to relation.targetId,
            "version" to relation.version,
        ))
        sql.expectQuery(find, listOf(tenant.value, relation.relationId, 1), stored)
        val absentId = UUID(0, 4)
        sql.expectQuery(find, listOf(tenant.value, absentId, 1), namedRows())

        assertEquals(relation, store.find(tx, tenant, relation.relationTypeId, relation.relationId))
        assertNull(store.find(tx, tenant, relation.relationTypeId, absentId))
    }

    /** @spec SPEC-441 Nr. 4 · Einfügen einer Relation mit Quelle, Ziel und Version */
    @Test
    fun `Einfügen schreibt beide Enden und die Versionsnummer`() {
        sql.expectUpdate(INSERT, values, 1)

        store.insert(tx, tenant, relation, fixtureOperationCauses)
        assertEquals(listOf(StandKey.Edges("werkzeug", relation.sourceId, "zuordnung") to fixtureOperationCauses),
            writtenCauses)
    }

    /** @spec SPEC-441 Nr. 4 b) · Löschen mit passender oder veralteter Versionsnummer */
    @Test
    fun `Löschen liefert den Treffer zum Versionsvergleich`() {
        val delete = "DELETE FROM rel_zuordnung WHERE tenant_id = ? AND relation_id = ? AND version = ? RETURNING source_id"
        sql.expectQuery(delete, listOf(tenant.value, relation.relationId, 2L), namedRows())
        sql.expectQuery(delete, listOf(tenant.value, relation.relationId, 3L), namedRows(mapOf("source_id" to relation.sourceId)))

        assertFalse(store.delete(tx, tenant, "zuordnung", relation.relationId, 2L, fixtureOperationCauses))
        assertTrue(writtenCauses.isEmpty())
        assertTrue(store.delete(tx, tenant, "zuordnung", relation.relationId, 3L, fixtureOperationCauses))
        assertEquals(listOf(StandKey.Edges("werkzeug", relation.sourceId, "zuordnung") to fixtureOperationCauses),
            writtenCauses)
    }

    /** @spec SPEC-441 Nr. 4 c) · Fremdschlüssel- und Kardinalitätsfehler werden als RELATION_INVALID gemeldet */
    @Test
    fun `Einfügen ordnet Referenzfehler und den Quellenindex für max eins zu`() {
        val maxOne = RegisteredTableNames.index("rel_zuordnung", "source_id", true)
        val failures = listOf(
            SQLException("Referenz", "23001"),
            SQLException("Referenz", "23503"),
            PostgresRecordStoreTest.ServerFailure("23505", maxOne, null),
        )
        for (error in failures) {
            sql.expectWriteError(INSERT, values, error)

            val failure = assertThrows<StoreViolation> { store.insert(tx, tenant, relation, fixtureOperationCauses) }
            assertEquals(StoreViolationCode.RELATION_INVALID, failure.code)
            assertEquals("zuordnung", failure.relationTypeId)
        }
    }

    /** @spec SPEC-441 Nr. 4 c) · gewöhnlicher Eindeutigkeitsfehler registrierter Relationen */
    @Test
    fun `Einfügen meldet einen anderen eindeutigen Index als UNIQUENESS_VIOLATED`() {
        val error = PostgresRecordStoreTest.ServerFailure("23505", "relation_some_unique", null)
        sql.expectWriteError(INSERT, values, error)

        val failure = assertThrows<StoreViolation> { store.insert(tx, tenant, relation, fixtureOperationCauses) }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        assertEquals("zuordnung", failure.relationTypeId)
    }

    /** @spec SPEC-441 Nr. 4 c) · fachliche Zuordnung beschränkt sich auf die Vertragsfehler */
    @Test
    fun `Einfügen erhält einen anderen Datenbankfehler`() {
        val unexpected = SQLException("Speicherfehler", "XX000")
        sql.expectWriteError(INSERT, values, unexpected)

        assertSame(unexpected, assertThrows<SQLException> { store.insert(tx, tenant, relation, fixtureOperationCauses) })
    }

    /** @spec SPEC-441 Nr. 4 d) · Restlimit über alle Relationstabellen und tatsächliche Löschzahl */
    @Test
    fun `Tilgung gibt jeder Tabelle das verbleibende Limit weiter`() {
        sql.expectUpdate(batch("rel_bezug"), listOf(tenant.value, 3), 2)
        sql.expectUpdate(batch("rel_zubehoer"), listOf(tenant.value, 1), 1)

        assertEquals(3, store.eraseTenant(tx, tenant, 3))
    }

    @Test
    fun `Historische Relation ordnet den aus dem Katalog gelesenen Quellenindex zu`() {
        val legacy = PostgresRelationStore(null, { _, _, _, _ -> error("kein erfolgreicher Schreibaufruf") }) { _, _ -> sql }
        val sourceIndex = "ux_legacy_source"
        val catalog = "SELECT c.relname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid WHERE i.indrelid = " +
            "to_regclass(?) AND i.indisunique AND NOT i.indisprimary AND i.indnatts = 2 AND " +
            "(SELECT array_agg(a.attname::text ORDER BY k.position) FROM unnest(i.indkey::int2[]) WITH " +
            "ORDINALITY AS k(attnum, position) JOIN pg_attribute a ON a.attrelid = i.indrelid AND " +
            "a.attnum = k.attnum) = ARRAY['tenant_id', 'source_id']"
        val inventory = PostgresReplayInventory.layouts(setOf("werkzeug"), setOf("zuordnung"))
        sql.expectQuery(ReplayCatalogReader.READ_INVENTORY, emptyList(), namedRows(
            linkedMapOf("manifest" to inventory.manifest, "digest" to inventory.digest),
        ))
        sql.expectQuery(LEGACY_SOURCE_TABLE, listOf("rel_zuordnung"), namedRows(mapOf("relname" to "obj_werkzeug")))
        sql.expectQuery(catalog, listOf("rel_zuordnung"), namedRows(mapOf("relname" to sourceIndex)))
        sql.expectWriteError(INSERT, values, PostgresRecordStoreTest.ServerFailure("23505", sourceIndex, null))

        val failure = assertThrows<StoreViolation> { legacy.insert(tx, tenant, relation, fixtureOperationCauses) }
        assertEquals(StoreViolationCode.RELATION_INVALID, failure.code)
        assertEquals(relation.relationTypeId, failure.relationTypeId)
    }

    @Test
    fun `Tilgung historischer Relationen nutzt die Katalogtabellen bis zum Gesamtlimit`() {
        val legacy = PostgresRelationStore(null, { _, _, _, _ -> error("kein erfolgreicher Schreibaufruf") }) { _, _ -> sql }
        val catalog = "SELECT table_name FROM information_schema.tables WHERE table_schema = current_schema() AND " +
            "table_name LIKE 'rel\\_%' ORDER BY table_name"
        sql.expectQuery(catalog, emptyList(), namedRows(
            mapOf("table_name" to "rel_bezug"), mapOf("table_name" to "rel_zubehoer"),
            mapOf("table_name" to "rel_zuordnung"),
        ))
        sql.expectUpdate(batch("rel_bezug"), listOf(tenant.value, 3), 2)
        sql.expectUpdate(batch("rel_zubehoer"), listOf(tenant.value, 1), 1)

        assertEquals(3, legacy.eraseTenant(tx, tenant, 3))
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Relationsmandanten vor dem ersten SQL-Auftrag */
    @Test
    fun `Abweichender Relationsmandant wird vor einem SQL Auftrag abgewiesen`() {
        val differentlyAssigned = relation.copy(tenantId = TenantId("labor"))

        assertThrows<ScopeViolation> { store.insert(tx, tenant, differentlyAssigned, fixtureOperationCauses) }
    }

    private fun batch(table: String): String = """
        WITH batch AS MATERIALIZED (
            SELECT tenant_id, relation_id FROM $table WHERE tenant_id = ?
            ORDER BY relation_id LIMIT ? FOR UPDATE
        ) DELETE FROM $table WHERE (tenant_id, relation_id) IN (SELECT tenant_id, relation_id FROM batch)
    """.trimIndent()

    private companion object {
        const val LEGACY_SOURCE_TABLE = "SELECT target.relname FROM pg_constraint c " +
            "JOIN pg_class target ON target.oid = c.confrelid WHERE c.conrelid = to_regclass(?) " +
            "AND c.contype = 'f' AND target.relnamespace = to_regnamespace(current_schema()) AND " +
            "ARRAY(SELECT a.attname::text FROM unnest(c.conkey) WITH ORDINALITY AS k(attnum, position) " +
            "JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = k.attnum ORDER BY k.position) " +
            "= ARRAY['tenant_id', 'source_id'] AND " +
            "ARRAY(SELECT a.attname::text FROM unnest(c.confkey) WITH ORDINALITY AS k(attnum, position) " +
            "JOIN pg_attribute a ON a.attrelid = c.confrelid AND a.attnum = k.attnum ORDER BY k.position) " +
            "= ARRAY['tenant_id', 'id']"
        const val INSERT = "INSERT INTO rel_zuordnung (tenant_id, relation_id, source_id, target_id, " +
            "version) VALUES (?, ?, ?, ?, ?)"
    }
}
