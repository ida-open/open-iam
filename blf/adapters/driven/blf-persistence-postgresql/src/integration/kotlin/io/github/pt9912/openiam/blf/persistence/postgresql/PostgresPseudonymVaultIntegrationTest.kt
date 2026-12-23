package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.Connection
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Tresorschema des DDL-Fixtures `referenzschema` nach `PostgresVaultSetup` an echten PostgreSQL-Logins: Die Laufzeitrolle
 * erreicht die Tabellen allein über die gewährten Funktionen, Bereich und Zahlengrenzen prüft der Adapter vor dem
 * Funktionsaufruf, und eine Kollision hinterlässt auch nach gefangener Ausnahme keine Teilwirkung.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresPseudonymVaultIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private lateinit var url: String
    private val vault = PostgresPseudonymVault()
    private val unitOfWork = PostgresUnitOfWork { connectionAs(APP) }

    @BeforeAll
    fun install(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
        url = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
        connectionAs("postgres").use { admin ->
            admin.executeAdmin(
                """
                CREATE ROLE $OWNER NOLOGIN;
                CREATE ROLE $APP LOGIN;
                CREATE ROLE $NO_EXECUTE LOGIN;
                GRANT USAGE ON SCHEMA public TO $APP, $NO_EXECUTE;
                """.trimIndent(),
            )
            admin.executeAdmin(PostgresVaultSetup.sql(OWNER, APP))
            admin.executeAdmin("GRANT USAGE ON SCHEMA blf_vault TO $NO_EXECUTE")
        }
    }

    /** @spec SPEC-236 Nr. 1 · getrennter Datenbankzugang des Tresors */
    @Test
    fun `Rollen trennen direkten Tabellenzugriff und ausdrücklich gewährten Funktionsaufruf`() {
        connectionAs(APP).use { runtime ->
            denied(runtime, "SELECT token FROM blf_vault.blf_vault_entry")
            denied(runtime, "SELECT mac FROM blf_vault.blf_vault_lookup")
            denied(runtime, "DELETE FROM blf_vault.blf_vault_entry")
            denied(runtime, "DELETE FROM blf_vault.blf_vault_lookup")
            denied(runtime, "SET ROLE $OWNER")
        }
        connectionAs(NO_EXECUTE).use {
            denied(it, "SELECT * FROM blf_vault.get_entry('eigens', 'identity', 'email', 'token')")
        }
        val context = AttributeContext(TenantId("vault-role"), "identity", "email")
        unitOfWork.execute(TransactionScope.Tenant(context.tenantId)) { tx ->
            vault.insert(tx, context.tenantId, entry(context, "role-proof"))
            assertNotNull(vault.get(tx, context.tenantId, context, "role-proof"))
        }
    }

    /**
     * Die Laufzeitrolle bindet den Eintrag allein über die freigegebene Funktion; die Tabellen kann sie weder sperren
     * noch lesen. Eine Rolle ohne Ausführungsrecht erreicht die Funktion nicht.
     *
     * @spec SPEC-236 Nr. 1 · getrennter Datenbankzugang des Tresors
     * @spec SPEC-236 Nr. 8 j) · gebundene Lesung der Laufzeitrolle
     */
    @Test
    fun `Laufzeitrolle bindet den Eintrag über die Funktion ohne Recht an den Tabellen`() {
        val context = AttributeContext(TenantId("vault-bindung"), "identity", "email")
        unitOfWork.execute(TransactionScope.Tenant(context.tenantId)) { tx ->
            vault.insert(tx, context.tenantId, entry(context, "bound"))
            assertEquals("bound", vault.getForUpdate(tx, context.tenantId, context, "bound")?.token)
        }
        connectionAs(APP).use { runtime ->
            denied(runtime, "SELECT token FROM blf_vault.blf_vault_entry FOR UPDATE")
            denied(runtime, "SELECT token FROM blf_vault.blf_vault_entry")
            denied(runtime, "SELECT mac FROM blf_vault.blf_vault_lookup")
        }
        connectionAs(NO_EXECUTE).use {
            denied(it, "SELECT * FROM blf_vault.get_entry_for_update('vault-bindung', 'identity', 'email', 'bound')")
        }
    }

    /**
     * An einem Tresor ohne `get_entry_for_update` ist die gebundene Lesung `UNAVAILABLE`, und der Eintrag bleibt. Nach
     * dem Nachtrag bindet die Laufzeitrolle ihn vollständig, ohne Recht an den Tabellen; eine Rolle ohne Freigabe
     * erreicht die Funktion nicht. Ein zweiter Lauf und der Nachtrag an einer neuen Einrichtung ändern Einträge, Funktionen und
     * Rechte nicht. Ohne Tresorschema scheitert er, ohne eines anzulegen.
     *
     * @spec SPEC-256 Nr. 7 · letzter Satz, Nachtrag an einer bestehenden Anlage
     * @spec SPEC-236 Nr. 1 · getrennter Datenbankzugang nach dem Nachtrag
     */
    @Test
    fun `der Nachtrag gibt einem bestehenden Tresor die gebundene Lesung und ist wiederholbar`() {
        val database = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
        val older = PostgresUnitOfWork { umgebung.connectionAs(database, APP) }
        val context = AttributeContext(TenantId("vault-nachtrag"), "identity", "email")
        val scope = TransactionScope.Tenant(context.tenantId)
        fun bind() = older.execute(scope) { tx -> vault.getForUpdate(tx, context.tenantId, context, "alt") }
        val upgrade = PostgresVaultSetup.boundReadSql(OWNER, APP)
        umgebung.connectionAs(database, "postgres").use { admin ->
            assertThrows(SQLException::class.java) { admin.executeAdmin(upgrade) }
            admin.executeAdmin("ROLLBACK")
            assertEquals(listOf("0"), admin.rows("SELECT count(*) FROM pg_namespace WHERE nspname = 'blf_vault'"))

            admin.executeAdmin(PostgresVaultSetup.sql(OWNER, APP))
            admin.executeAdmin("GRANT USAGE ON SCHEMA blf_vault TO $NO_EXECUTE")
            val fresh = admin.vaultState()
            admin.executeAdmin(upgrade)
            assertEquals(fresh, admin.vaultState())

            older.execute(scope) { tx -> vault.insert(tx, context.tenantId, entry(context, "alt", refs = 2)) }
            admin.executeAdmin("DROP FUNCTION blf_vault.get_entry_for_update(text, text, text, text)")
            val rows = admin.vaultRows()
            val failure = assertThrows(TransactionFailed::class.java) { bind() }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
            assertEquals(rows, admin.vaultRows())

            repeat(2) {
                admin.executeAdmin(upgrade)
                assertEquals(fresh, admin.vaultState())
                assertEquals(rows, admin.vaultRows())
            }
        }
        val expected = entry(context, "alt", refs = 2)
        val bound = checkNotNull(bind())
        assertEquals(listOf(expected.token, expected.sealKeyId, expected.refCount),
            listOf(bound.token, bound.sealKeyId, bound.refCount))
        assertArrayEquals(expected.sealed, bound.sealed)
        assertArrayEquals(expected.lookups.single().mac, bound.lookups.single().mac)
        umgebung.connectionAs(database, APP).use {
            denied(it, "SELECT token FROM blf_vault.blf_vault_entry FOR UPDATE")
        }
        umgebung.connectionAs(database, NO_EXECUTE).use {
            denied(it, "SELECT * FROM blf_vault.get_entry_for_update('vault-nachtrag', 'identity', 'email', 'alt')")
        }
    }

    /**
     * Ein Fehler der Datenbank in einer Tresorfunktion verlässt den Port eingestuft: Deadlock ist `CONFLICT`, jeder
     * andere SQLSTATE `UNAVAILABLE`. Die Ursache trägt den SQLSTATE ohne die Meldung des Servers, der Bestand bleibt,
     * und mit der ursprünglichen Funktion gelingt derselbe Aufruf.
     *
     * @spec SPEC-236 Nr. 8 · `TransactionFailed` bei jeder Tresoroperation
     * @spec SPEC-441 Nr. 2 c) und d)
     */
    @Test
    fun `ein SQL-Fehler jeder Tresorfunktion ist TransactionFailed in der Einstufung der Datenhaltung`() {
        val database = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
        val work = PostgresUnitOfWork { umgebung.connectionAs(database, APP) }
        val context = AttributeContext(TenantId("vault-fehler"), "identity", "email")
        val tenant = context.tenantId
        val scope = TransactionScope.Tenant(tenant)
        val next = entry(context, "neu")
        val sealed = entry(context, "neu gesiegelt")
        val calls = mapOf<String, (Transaction) -> Any?>(
            "find_entry" to { tx -> vault.find(tx, tenant, context, "key", "alt".toByteArray()) },
            "get_entry" to { tx -> vault.get(tx, tenant, context, "alt") },
            "get_entry_for_update" to { tx -> vault.getForUpdate(tx, tenant, context, "alt") },
            "insert_entry" to { tx -> vault.insert(tx, tenant, next) },
            "add_ref" to { tx -> vault.addRef(tx, tenant, context, "alt") },
            "reseal_entry" to { tx -> vault.reseal(tx, tenant, context, "alt", "seal", sealed.sealed, sealed.lookups) },
            "release_ref" to { tx -> vault.release(tx, tenant, context, "alt") },
            "erase_tenant" to { tx -> vault.eraseTenant(tx, tenant, 1) },
        )
        umgebung.connectionAs(database, "postgres").use { admin ->
            admin.executeAdmin(PostgresVaultSetup.sql(OWNER, APP))
            work.execute(scope) { tx -> vault.insert(tx, tenant, entry(context, "alt")) }
            val rows = admin.vaultRows()
            val kinds = mapOf("40P01" to TransactionFailed.Kind.CONFLICT, "42883" to TransactionFailed.Kind.UNAVAILABLE)
            for ((function, call) in calls) for ((state, kind) in kinds) {
                val original = admin.rows("SELECT pg_get_functiondef(oid) FROM pg_proc " +
                    "WHERE pronamespace = 'blf_vault'::regnamespace AND proname = '$function'").single()
                admin.executeAdmin(original.substringBefore("LANGUAGE") +
                    "LANGUAGE plpgsql AS 'BEGIN RAISE EXCEPTION ''$SERVER_TEXT'' USING ERRCODE = ''$state''; END'")
                var raised: Throwable? = null
                val failure = assertThrows(TransactionFailed::class.java, {
                    work.execute(scope) { tx ->
                        raised = runCatching { call(tx) }.exceptionOrNull()
                        raised?.let { throw it }
                    }
                }, function)
                assertSame(failure, raised, function)
                assertEquals(kind, failure.kind, "$function $state")
                val cause = failure.cause as SQLException
                assertEquals(state, cause.sqlState, function)
                assertFalse(SERVER_TEXT in failure.stackTraceToString(), function)
                admin.executeAdmin(original)
                assertEquals(rows, admin.vaultRows(), "$function $state")
            }
        }
        for (call in calls.values) work.execute(scope, call)
    }

    /** Eigentümer, Rechte und Text jeder Funktion und Tabelle des Tresors. */
    private fun Connection.vaultState() = rows(
        "SELECT p.proname, p.proowner::regrole, p.prosecdef, p.proacl, p.prosrc FROM pg_proc p " +
            "WHERE p.pronamespace = 'blf_vault'::regnamespace ORDER BY p.proname",
    ) + rows(
        "SELECT c.relname, c.relowner::regrole, c.relacl FROM pg_class c " +
            "WHERE c.relnamespace = 'blf_vault'::regnamespace ORDER BY c.relname",
    )

    private fun Connection.vaultRows() = rows("SELECT e FROM blf_vault.blf_vault_entry e ORDER BY e.token") +
        rows("SELECT l FROM blf_vault.blf_vault_lookup l ORDER BY l.token, l.key_id")

    private fun Connection.rows(sql: String): List<String> = createStatement().use { statement ->
        statement.executeQuery(sql).use { result ->
            buildList {
                while (result.next()) {
                    add((1..result.metaData.columnCount).joinToString("|") { result.getString(it).orEmpty() })
                }
            }
        }
    }

    /** @spec SPEC-236 Nr. 8 b), c) und g) · Kontext, Referenzzahl und Limit vor dem Funktionsaufruf */
    @Test
    fun `Bereich und Zahlengrenzen werden vor dem Funktionsaufruf geprüft`() {
        val allowed = TenantId("vault-ok")
        val foreign = AttributeContext(TenantId("vault-fremd"), "identity", "email")
        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val context = foreign.copy(tenantId = allowed)
        restricted.execute(TransactionScope.Installation) { tx ->
            assertThrows(ScopeViolation::class.java) { vault.get(tx, allowed, foreign, "fremd") }
            assertThrows(ScopeViolation::class.java) { vault.getForUpdate(tx, allowed, foreign, "fremd") }
            assertThrows(ScopeViolation::class.java) { vault.insert(tx, allowed, entry(foreign, "fremd")) }
            assertThrows(IllegalArgumentException::class.java) {
                vault.insert(tx, allowed, entry(context, "null-ref", refs = 0))
            }
            assertThrows(IllegalArgumentException::class.java) { vault.eraseTenant(tx, allowed, 0) }
        }
        restricted.execute(TransactionScope.Tenant(allowed)) { tx ->
            assertThrows(ScopeViolation::class.java) { vault.get(tx, foreign.tenantId, foreign, "fremd") }
            assertThrows(ScopeViolation::class.java) { vault.getForUpdate(tx, foreign.tenantId, foreign, "fremd") }
        }
    }

    /** @spec SPEC-236 Nr. 8 c) und f) · Eindeutigkeitsverletzung ohne Teilwirkung */
    @Test
    fun `Kollisionen hinterlassen auch nach gefangener Ausnahme keine Teilwirkung`() {
        val context = AttributeContext(TenantId("vault-kollision"), "identity", "email")
        val first = entry(context, "first", refs = Long.MAX_VALUE)
        val second = entry(context, "second")
        val tenantId = context.tenantId
        unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            vault.insert(tx, tenantId, first)
            vault.insert(tx, tenantId, second)

            val duplicate = VaultEntry(context, "third", first.lookups, "new-seal", first.sealed, 1)
            assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, assertThrows(StoreViolation::class.java) {
                vault.insert(tx, tenantId, duplicate)
            }.code)
            assertNull(vault.get(tx, tenantId, context, duplicate.token))

            assertThrows(StoreViolation::class.java) {
                vault.reseal(tx, tenantId, context, second.token, duplicate.sealKeyId, first.sealed, first.lookups)
            }
            val unchanged = checkNotNull(vault.get(tx, tenantId, context, second.token))
            assertEquals(second.sealKeyId, unchanged.sealKeyId)
            assertArrayEquals(second.sealed, unchanged.sealed)
            assertEquals(second.token, vault.find(tx, tenantId, context, "key", second.lookups.single().mac)?.token)

            assertThrows(IllegalStateException::class.java) { vault.addRef(tx, tenantId, context, first.token) }
            assertThrows(IllegalStateException::class.java) { vault.addRef(tx, tenantId, context, "absent") }
            assertEquals(Long.MAX_VALUE, vault.get(tx, tenantId, context, first.token)?.refCount)
        }
    }

    private fun connectionAs(role: String): Connection = umgebung.connectionAs(url, role)

    private fun Connection.executeAdmin(sql: String) = createStatement().use { it.execute(sql) }

    private fun denied(connection: Connection, sql: String) {
        assertEquals("42501", assertThrows(SQLException::class.java) { connection.executeAdmin(sql) }.sqlState)
    }

    private fun entry(context: AttributeContext, token: String, refs: Long = 1) = VaultEntry(
        context, token, listOf(VaultLookup("key", token.toByteArray())), "sealed-key-$token",
        byteArrayOf(0, -128, -1) + token.toByteArray(), refs,
    )

    private companion object {
        const val OWNER = "tresor_owner"
        const val APP = "tresor_app"
        const val NO_EXECUTE = "tresor_no_execute"
        const val SERVER_TEXT = "Meldung des Servers"
    }
}
