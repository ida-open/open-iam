package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.Connection
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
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
    }
}
