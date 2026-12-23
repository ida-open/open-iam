package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPseudonymVault
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Objekt und Tresor teilen an den echten PostgreSQL-Logins Commit und Abbruch der Objektmutation. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresPseudonymVaultDurchstichTest {
    private lateinit var url: String
    private val work = PostgresUnitOfWork { connectionAs(APP) }
    private val vault = PostgresPseudonymVault()
    private val objects = PostgresObjectStore()

    @BeforeAll
    fun install(@TempDir work: Path) {
        val schema = PostgresSchema.deriveExtension(
            javaClass.classLoader, emptyList(), setOf("blf_vault_entry", "blf_vault_lookup",
                "blf_stand_cause", "blf_stand_cause_setup"),
        )
        url = installDerivedSchema("pseudonym_vault", schema, work)
        connectionAs().use { admin ->
            admin.executeAdmin(Basiskomposition.schema())
            admin.executeAdmin(
                """
                CREATE ROLE $OWNER NOLOGIN;
                CREATE ROLE $APP LOGIN;
                CREATE ROLE $NO_EXECUTE LOGIN;
                GRANT USAGE ON SCHEMA public TO $APP, $NO_EXECUTE;
                GRANT SELECT, INSERT ON public.obj_identity, public.obj_identity_history TO $APP, $NO_EXECUTE;
                GRANT SELECT, INSERT, UPDATE ON public.blf_stand_cause TO $APP, $NO_EXECUTE;
                GRANT SELECT ON public.blf_stand_cause_setup TO $APP, $NO_EXECUTE;
                """.trimIndent(),
            )
            admin.executeAdmin(PostgresVaultSetup.sql(OWNER, APP))
            admin.executeAdmin("GRANT USAGE ON SCHEMA blf_vault TO $NO_EXECUTE")
        }
    }

    /**
     * @spec SPEC-441 Nr. 2 a) bis c) Die direkten Objekt- und Tresor-Inserts mit demselben tx werden für den Beobachter gemeinsam erst nach Commit sichtbar. Beim Abbruch bleiben beide Zeilen aus.
     */
    @Test
    fun `Objekt und Tresor sind vor Commit unsichtbar und rollen bei Abbruch gemeinsam zurück`() {
        val context = AttributeContext(TenantId("vault-joint"), "identity", "email")
        val objectId = UUID.randomUUID()
        val entry = entry(context, "joint-proof")
        val instance = storedObject(context, objectId, entry.token)
        val scope = TransactionScope.Tenant(context.tenantId)
        val abort = IllegalStateException("Mutation abgebrochen")
        assertSame(abort, assertThrows(IllegalStateException::class.java) {
            work.execute(scope) { tx ->
                objects.insertFixture(tx, context.tenantId, instance, emptyMap())
                vault.insert(tx, context.tenantId, entry)
                assertVisible(context, objectId, entry.token, false)
                throw abort
            }
        })
        assertVisible(context, objectId, entry.token, false)

        work.execute(scope) { tx ->
            objects.insertFixture(tx, context.tenantId, instance, emptyMap())
            vault.insert(tx, context.tenantId, entry)
            assertVisible(context, objectId, entry.token, false)
        }
        assertVisible(context, objectId, entry.token, true)
    }

    /**
     * @spec SPEC-441 Nr. 2 c) und d) UNAVAILABLE führt eine SQLException mit SQL-State 42501 und fester Meldung ohne weitere Ursache. Nach dem Rollback fehlen Objekt- und Tresorzeile.
     */
    @Test
    fun `Nicht verfügbare Tresorfunktion verwirft auch die Objektmutation`() {
        val context = AttributeContext(TenantId("vault-ausfall"), "identity", "email")
        val objectId = UUID.randomUUID()
        val entry = entry(context, "broken-proof")
        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val fault = assertThrows(TransactionFailed::class.java) {
            restricted.execute(TransactionScope.Tenant(context.tenantId)) { tx ->
                objects.insertFixture(tx, context.tenantId, storedObject(context, objectId, entry.token), emptyMap())
                vault.insert(tx, context.tenantId, entry)
            }
        }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, fault.kind)
        val cause = fault.cause as SQLException
        assertEquals("42501", cause.sqlState)
        assertEquals("Tresorspeicher konnte die Operation nicht ausführen", cause.message)
        assertNull(cause.cause)
        assertVisible(context, objectId, entry.token, false)
    }

    /**
     * Der direkte addRef-Aufruf ohne Ausführungsrecht ergibt TransactionFailed UNAVAILABLE mit fester Meldung. Nach dem
     * Rollback fehlt die neue Objektzeile, und refCount bleibt bei eins.
     *
     * @spec SPEC-236 Nr. 8
     */
    @Test
    fun `Nicht verfügbare Referenzerhöhung verwirft die Objektmutation wertfrei`() {
        val context = AttributeContext(TenantId("vault-ref-ausfall"), "identity", "email")
        val tenantId = context.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val objectId = UUID.randomUUID()
        val entry = entry(context, "ref-proof")
        work.execute(scope) { tx -> vault.insert(tx, tenantId, entry) }

        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val fault = assertThrows(TransactionFailed::class.java) {
            restricted.execute(scope) { tx ->
                objects.insertFixture(tx, tenantId, storedObject(context, objectId, entry.token), emptyMap())
                vault.addRef(tx, tenantId, context, entry.token)
            }
        }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, fault.kind)
        val cause = fault.cause as SQLException
        assertEquals("42501" to "Tresorspeicher konnte die Operation nicht ausführen", cause.sqlState to cause.message)
        work.execute(scope) { tx ->
            assertNull(objects.find(tx, tenantId, context.typeId, objectId, false))
            assertEquals(1L, vault.get(tx, tenantId, context, entry.token)?.refCount)
        }
    }

    /**
     * @spec SPEC-236 Nr. 1 und Nr. 8 j) Die Laufzeitrolle bindet den vollständigen Eintrag über die freigegebene Funktion und liest die Tabellen nicht selbst. Einer Rolle ohne Ausführungsrecht fehlt die gebundene Lesung.
     */
    @Test
    fun `Laufzeitrolle bindet den Tresoreintrag ohne Recht an den Tabellen`() {
        val context = AttributeContext(TenantId("vault-bindung"), "identity", "email")
        val tenantId = context.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val entry = entry(context, "bound-proof", refs = 2)
        work.execute(scope) { tx -> vault.insert(tx, tenantId, entry) }
        work.execute(scope) { tx ->
            val bound = checkNotNull(vault.getForUpdate(tx, tenantId, context, entry.token))
            assertEquals(entry.refCount, bound.refCount)
            assertEquals(entry.sealKeyId, bound.sealKeyId)
            assertArrayEquals(entry.sealed, bound.sealed)
            assertArrayEquals(entry.lookups.single().mac, bound.lookups.single().mac)
        }
        for (table in listOf("blf_vault_entry", "blf_vault_lookup")) connectionAs(APP).use { runtime ->
            val denied = assertThrows(SQLException::class.java) {
                runtime.executeAdmin("SELECT token FROM blf_vault.$table")
            }
            assertEquals("42501", denied.sqlState)
        }
        val fault = assertThrows(TransactionFailed::class.java) {
            PostgresUnitOfWork { connectionAs(NO_EXECUTE) }.execute(scope) { tx ->
                vault.getForUpdate(tx, tenantId, context, entry.token)
            }
        }
        assertEquals("42501", (fault.cause as SQLException).sqlState)
    }

    private fun assertVisible(context: AttributeContext, objectId: UUID, token: String, expected: Boolean) {
        val tenantScope = TransactionScope.Tenant(context.tenantId)
        val observer = PostgresUnitOfWork { connectionAs(APP) }
        observer.execute(tenantScope) { tx ->
            assertEquals(expected, objects.find(tx, context.tenantId, context.typeId, objectId, false) != null)
            assertEquals(expected, vault.get(tx, context.tenantId, context, token) != null)
        }
    }

    private fun connectionAs(role: String = "postgres"): Connection =
        DriverManager.getConnection(url.substringBefore('?'), role, "")

    private fun Connection.executeAdmin(sql: String) = createStatement().use { it.execute(sql) }

    private fun entry(context: AttributeContext, token: String, refs: Long = 1) = VaultEntry(
        context, token, listOf(VaultLookup("key", token.toByteArray())), "sealed-key-$token",
        byteArrayOf(0, -128, -1) + token.toByteArray(), refs,
    )

    private fun storedObject(context: AttributeContext, id: UUID, token: String) = ObjectInstance(
        context.tenantId, id, context.typeId, "vault-proof", 1, mapOf("x_email" to TypedValue.Text("T1.$token")),
    )

    private companion object {
        const val OWNER = "vault_owner"
        const val APP = "vault_app"
        const val NO_EXECUTE = "vault_no_execute"
    }
}
