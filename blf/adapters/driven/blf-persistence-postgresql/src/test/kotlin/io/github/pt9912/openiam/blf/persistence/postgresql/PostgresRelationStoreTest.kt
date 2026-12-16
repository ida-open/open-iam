package io.github.pt9912.openiam.blf.persistence.postgresql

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
    private val store = PostgresRelationStore(snapshots) { _, _ -> sql }
    private val values = listOf(
        tenant.value, relation.relationId, relation.sourceId, relation.targetId, relation.version,
    )

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-441 Nr. 4 · Einfügen einer Relation mit Quelle, Ziel und Version */
    @Test
    fun `Einfügen schreibt beide Enden und die Versionsnummer`() {
        sql.expectUpdate(INSERT, values, 1)

        store.insert(tx, tenant, relation)
    }

    /** @spec SPEC-441 Nr. 4 b) · Löschen mit passender oder veralteter Versionsnummer */
    @Test
    fun `Löschen liefert den Treffer zum Versionsvergleich`() {
        val delete = "DELETE FROM rel_zuordnung WHERE tenant_id = ? AND relation_id = ? AND version = ?"
        sql.expectUpdate(delete, listOf(tenant.value, relation.relationId, 2L), 0)
        sql.expectUpdate(delete, listOf(tenant.value, relation.relationId, 3L), 1)

        assertFalse(store.delete(tx, tenant, "zuordnung", relation.relationId, 2L))
        assertTrue(store.delete(tx, tenant, "zuordnung", relation.relationId, 3L))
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

            val failure = assertThrows<StoreViolation> { store.insert(tx, tenant, relation) }
            assertEquals(StoreViolationCode.RELATION_INVALID, failure.code)
            assertEquals("zuordnung", failure.relationTypeId)
        }
    }

    /** @spec SPEC-441 Nr. 4 c) · gewöhnlicher Eindeutigkeitsfehler registrierter Relationen */
    @Test
    fun `Einfügen meldet einen anderen eindeutigen Index als UNIQUENESS_VIOLATED`() {
        val error = PostgresRecordStoreTest.ServerFailure("23505", "relation_some_unique", null)
        sql.expectWriteError(INSERT, values, error)

        val failure = assertThrows<StoreViolation> { store.insert(tx, tenant, relation) }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        assertEquals("zuordnung", failure.relationTypeId)
    }

    /** @spec SPEC-441 Nr. 4 c) · fachliche Zuordnung beschränkt sich auf die Vertragsfehler */
    @Test
    fun `Einfügen erhält einen anderen Datenbankfehler`() {
        val unexpected = SQLException("Speicherfehler", "XX000")
        sql.expectWriteError(INSERT, values, unexpected)

        assertSame(unexpected, assertThrows<SQLException> { store.insert(tx, tenant, relation) })
    }

    /** @spec SPEC-441 Nr. 4 d) · Restlimit über alle Relationstabellen und tatsächliche Löschzahl */
    @Test
    fun `Tilgung gibt jeder Tabelle das verbleibende Limit weiter`() {
        sql.expectUpdate(batch("rel_bezug"), listOf(tenant.value, 3), 2)
        sql.expectUpdate(batch("rel_zubehoer"), listOf(tenant.value, 1), 1)

        assertEquals(3, store.eraseTenant(tx, tenant, 3))
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Relationsmandanten vor dem ersten SQL-Auftrag */
    @Test
    fun `Abweichender Relationsmandant wird vor einem SQL Auftrag abgewiesen`() {
        val differentlyAssigned = relation.copy(tenantId = TenantId("labor"))

        assertThrows<ScopeViolation> { store.insert(tx, tenant, differentlyAssigned) }
    }

    private fun batch(table: String): String = """
        WITH batch AS MATERIALIZED (
            SELECT tenant_id, relation_id FROM $table WHERE tenant_id = ?
            ORDER BY relation_id LIMIT ? FOR UPDATE
        ) DELETE FROM $table WHERE (tenant_id, relation_id) IN (SELECT tenant_id, relation_id FROM batch)
    """.trimIndent()

    private companion object {
        const val INSERT = "INSERT INTO rel_zuordnung (tenant_id, relation_id, source_id, target_id, " +
            "version) VALUES (?, ?, ?, ?, ?)"
    }
}
