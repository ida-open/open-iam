package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

class PostgresCommandRecordTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val sql = RecordSqlProbe()
    private val store = PostgresCommandStore(openSql = { _, _ -> sql }, openBatch = { _, _ -> error("Löschauftrag") })
    private val objectId = UUID(0, 7)
    private val time = Instant.parse("2026-12-01T10:00:00.123456789Z")
    private val micros = OffsetDateTime.parse("2026-12-01T10:00:00.123456Z")
    private val key = CommandKey(tenant, CommandCaller.Principal("issuer-a", "alva"), "tenant.read", "befehl-1")

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /**
     * @spec SPEC-441 Nr. 8 · derselbe vollständige Schlüssel für Schreiben und Lesen einer Aufzeichnung
     * @spec SPEC-443 Nr. 8 · Zeit, Digest, Fragen, Ergebnis und betroffene Objekte bleiben beim Rundweg erhalten
     */
    @Test
    fun `Speichern und Lesen behalten die vollständige Aufzeichnung`() {
        val questions = listOf(Question("tenant.read", Resource(ResourceKind.TENANT, null)))
        val record = CommandRecord(key, time, "digest-1", "key-1", questions, """{"ok":true}""", listOf(objectId))
        val parameters = parameters(key, """P["issuer-a","alva"]""")
        val payload = listOf(
            micros, 789L, "digest-1", "key-1", """[{"action":"tenant.read","resource":{"kind":"TENANT"}}]""",
            """{"ok":true}""", """["$objectId"]""",
        )
        expectLock(parameters)
        sql.expectUpdate(WRITE, parameters + payload, 1)
        expectLock(parameters)
        sql.expectQuery(READ, parameters, RecordRowsProbe(COLUMNS, listOf(payload)))

        store.put(tx, tenant, record)
        assertEquals(record, store.lock(tx, tenant, key))
    }

    /** @spec SPEC-443 Nr. 8 · Aufzeichnung mit fehlendem Digest und leeren Fragen und Objekten */
    @Test
    fun `Aufzeichnung ohne Digest behält fehlende Felder beim Rundweg`() {
        val instance = UUID(0, 8)
        val processKey = key.copy(caller = CommandCaller.Process(instance))
        val record = CommandRecord(processKey, micros.toInstant(), null, null, emptyList(), "{}", emptyList())
        val parameters = parameters(processKey, "I$instance")
        val payload = listOf(micros, 0L, null, null, "[]", "{}", "[]")
        expectLock(parameters)
        sql.expectUpdate(WRITE, parameters + payload, 1)
        expectLock(parameters)
        sql.expectQuery(READ, parameters, RecordRowsProbe(COLUMNS, listOf(payload)))

        store.put(tx, tenant, record)
        assertEquals(record, store.lock(tx, tenant, processKey))
    }

    /** @spec SPEC-443 Nr. 2 und Nr. 8 · unbelegte Schlüssel und Aufruferformen der Aufzeichnungen */
    @Test
    fun `Schlüssel unterscheidet Mandant, Aufrufer, Operation und Kennung auch bei unbelegter Zeile`() {
        val instance = UUID(0, 8)
        val run = UUID(0, 9)
        val alternateTenant = TenantId("labor")
        val keys = listOf(
            key to """P["issuer-a","alva"]""",
            key.copy(tenantId = alternateTenant) to """P["issuer-a","alva"]""",
            key.copy(caller = CommandCaller.Principal("issuer-b", "alva")) to """P["issuer-b","alva"]""",
            key.copy(caller = CommandCaller.Principal("issuer-a", "bea")) to """P["issuer-a","bea"]""",
            key.copy(caller = CommandCaller.Process(instance)) to "I$instance",
            key.copy(caller = CommandCaller.SourceRun(run)) to "S$run",
            key.copy(operation = "object.read") to """P["issuer-a","alva"]""",
            key.copy(commandId = "befehl-2") to """P["issuer-a","alva"]""",
        )

        for ((request, caller) in keys) {
            val parameters = parameters(request, caller)
            expectLock(parameters)
            sql.expectQuery(READ, parameters, RecordRowsProbe(COLUMNS, emptyList()))

            val context = ProbeTransaction(TransactionScope.Tenant(request.tenantId))
            assertNull(store.lock(context, request.tenantId, request))
        }
    }

    /** @spec SPEC-441 Nr. 8 b) · nur Digest und Schlüsselkennung zum betroffenen Objekt entfernen */
    @Test
    fun `Digestentzug betrifft die beiden Digestfelder zum Objektbezug`() {
        val query = "UPDATE blf_command SET digest = NULL, mac_key_id = NULL WHERE tenant_id = ? " +
            "AND (digest IS NOT NULL OR mac_key_id IS NOT NULL) AND subjects::jsonb @> CAST(? AS jsonb)"
        val parameters = listOf(tenant.value, """["$objectId"]""")
        sql.expectUpdate(query, parameters, 1)
        sql.expectUpdate(query, parameters, 0)

        store.dropDigests(tx, tenant, objectId)
        store.dropDigests(tx, tenant, objectId)
    }

    /** @spec SPEC-441 Nr. 8 · Entfernen der Aufzeichnungen eines Aufrufers */
    @Test
    fun `Aufruferbereinigung adressiert die Aufzeichnungen des Aufrufers`() {
        val run = UUID(0, 9)
        sql.expectUpdate(
            "DELETE FROM blf_command WHERE tenant_id = ? AND caller = ?",
            listOf(tenant.value, "S$run"),
            2,
        )

        store.removeByCaller(tx, tenant, CommandCaller.SourceRun(run))
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Mandanten von Befehlsschlüssel und Aufzeichnung */
    @Test
    fun `Abweichender Befehlsmandant wird vor dem Datenbankzugang abgewiesen`() {
        val guardedStore = PostgresCommandStore(
            openSql = { _, _ -> error("Datenbankzugang") },
            openBatch = { _, _ -> error("Löschauftrag") },
        )
        val differentlyAssigned = key.copy(tenantId = TenantId("labor"))
        val record = CommandRecord(differentlyAssigned, time, null, null, emptyList(), "{}", emptyList())

        assertThrows<ScopeViolation> { guardedStore.lock(tx, tenant, differentlyAssigned) }
        assertThrows<ScopeViolation> { guardedStore.put(tx, tenant, record) }
    }

    private fun expectLock(parameters: List<String>) =
        sql.expectAdvisory("pg_advisory_xact_lock", parameters.joinToString(":"))

    private fun parameters(key: CommandKey, caller: String) =
        listOf(key.tenantId.value, caller, key.operation, key.commandId)

    private companion object {
        const val READ =
            "SELECT created_at, COALESCE(created_at_submicro, 0) AS created_at_submicro, " +
                "digest, mac_key_id, questions, result, subjects FROM blf_command " +
                "WHERE tenant_id = ? AND caller = ? AND operation = ? AND command_id = ?"
        const val WRITE =
            "INSERT INTO blf_command (tenant_id, caller, operation, command_id, created_at, created_at_submicro, " +
                "digest, mac_key_id, questions, result, subjects) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS json), ?, CAST(? AS json)) " +
                "ON CONFLICT (tenant_id, caller, operation, command_id) DO UPDATE SET " +
                "created_at = EXCLUDED.created_at, created_at_submicro = EXCLUDED.created_at_submicro, " +
                "digest = EXCLUDED.digest, mac_key_id = EXCLUDED.mac_key_id, " +
                "questions = EXCLUDED.questions, result = EXCLUDED.result, subjects = EXCLUDED.subjects"
        val COLUMNS = listOf(
            RecordSqlColumn("created_at", "timestamptz"),
            RecordSqlColumn("created_at_submicro", "int8"),
            RecordSqlColumn("digest", "text"),
            RecordSqlColumn("mac_key_id", "text"),
            RecordSqlColumn("questions", "json"),
            RecordSqlColumn("result", "text"),
            RecordSqlColumn("subjects", "json"),
        )
    }
}
