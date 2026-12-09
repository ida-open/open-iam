package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.testing.PseudonymVaultContract
import io.github.pt9912.openiam.blf.testing.PseudonymVaultSubject
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Das abgeleitete Tresorschema trägt die Portfälle sowie Rechte und Commit an den echten PostgreSQL-Logins. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresPseudonymVaultDurchstichTest {
    private lateinit var url: String
    private lateinit var app: Basiskomposition
    private val objects = PostgresObjectStore()

    @BeforeAll
    fun install(@TempDir work: Path) {
        val schema = PostgresSchema.deriveExtension(
            javaClass.classLoader, emptyList(), setOf("blf_vault_entry", "blf_vault_lookup"),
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
                """.trimIndent(),
            )
            admin.executeAdmin(PostgresVaultSetup.sql(OWNER, APP))
            admin.executeAdmin("GRANT USAGE ON SCHEMA blf_vault TO $NO_EXECUTE")
        }
        app = Basiskomposition({ connectionAs(APP) })
    }

    @AfterAll
    fun close() {
        if (::app.isInitialized) app.close()
    }

    @Test
    fun `Tresor erfüllt VLT-CT und Isolation mit eingeschränktem Anwendungslogin`() {
        val report = PseudonymVaultContract.run("postgresql") {
            connectionAs().use {
                it.executeAdmin("TRUNCATE blf_vault.blf_vault_lookup, blf_vault.blf_vault_entry")
            }
            PseudonymVaultSubject(app.unitOfWork, app.pseudonymVault)
        }
        assertEquals(EXPECTED_CASES, report.cases.map { it.fixtureId })
        report.assertPassed()
    }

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
        app.unitOfWork.execute(TransactionScope.Tenant(context.tenantId)) { tx ->
            app.pseudonymVault.insert(tx, context.tenantId, entry(context, "role-proof"))
            assertNotNull(app.pseudonymVault.get(tx, context.tenantId, context, "role-proof"))
        }
    }

    @Test
    fun `Objekt und Tresor sind vor Commit unsichtbar und rollen bei Abbruch gemeinsam zurück`() {
        val context = AttributeContext(TenantId("vault-joint"), "identity", "email")
        val objectId = UUID.randomUUID()
        val entry = entry(context, "joint-proof")
        val instance = storedObject(context, objectId, entry.token)
        val scope = TransactionScope.Tenant(context.tenantId)
        val abort = IllegalStateException("Mutation abgebrochen")
        assertSame(abort, assertThrows(IllegalStateException::class.java) {
            app.unitOfWork.execute(scope) { tx ->
                objects.insert(tx, context.tenantId, instance, emptyMap())
                app.pseudonymVault.insert(tx, context.tenantId, entry)
                assertVisible(context, objectId, entry.token, false)
                throw abort
            }
        })
        assertVisible(context, objectId, entry.token, false)

        app.unitOfWork.execute(scope) { tx ->
            objects.insert(tx, context.tenantId, instance, emptyMap())
            app.pseudonymVault.insert(tx, context.tenantId, entry)
            assertVisible(context, objectId, entry.token, false)
        }
        assertVisible(context, objectId, entry.token, true)
    }

    @Test
    fun `Bereich und Zahlengrenzen werden vor dem Funktionsaufruf geprüft`() {
        val allowed = TenantId("vault-ok")
        val foreign = AttributeContext(TenantId("vault-fremd"), "identity", "email")
        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val vault = app.pseudonymVault
        val context = foreign.copy(tenantId = allowed)
        restricted.execute(TransactionScope.Installation) { tx ->
            assertThrows(ScopeViolation::class.java) { vault.get(tx, allowed, foreign, "fremd") }
            assertThrows(ScopeViolation::class.java) { vault.insert(tx, allowed, entry(foreign, "fremd")) }
            assertThrows(IllegalArgumentException::class.java) {
                vault.insert(tx, allowed, entry(context, "null-ref", refs = 0))
            }
            assertThrows(IllegalArgumentException::class.java) { vault.eraseTenant(tx, allowed, 0) }
        }
        restricted.execute(TransactionScope.Tenant(allowed)) { tx ->
            assertThrows(ScopeViolation::class.java) { vault.get(tx, foreign.tenantId, foreign, "fremd") }
        }
    }

    @Test
    fun `Nicht verfügbare Tresorfunktion verwirft auch die Objektmutation`() {
        val context = AttributeContext(TenantId("vault-ausfall"), "identity", "email")
        val objectId = UUID.randomUUID()
        val entry = entry(context, "broken-proof")
        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val fault = assertThrows(TransactionFailed::class.java) {
            restricted.execute(TransactionScope.Tenant(context.tenantId)) { tx ->
                objects.insert(tx, context.tenantId, storedObject(context, objectId, entry.token), emptyMap())
                app.pseudonymVault.insert(tx, context.tenantId, entry)
            }
        }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, fault.kind)
        val cause = fault.cause as SQLException
        assertEquals("42501", cause.sqlState)
        assertEquals("Tresorspeicher konnte die Operation nicht ausführen", cause.message)
        assertNull(cause.cause)
        assertVisible(context, objectId, entry.token, false)
    }

    @Test
    fun `Nicht verfügbare Referenzerhöhung verwirft die Objektmutation wertfrei`() {
        val context = AttributeContext(TenantId("vault-ref-ausfall"), "identity", "email")
        val tenantId = context.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val objectId = UUID.randomUUID()
        val entry = entry(context, "ref-proof")
        val vault = app.pseudonymVault
        app.unitOfWork.execute(scope) { tx -> vault.insert(tx, tenantId, entry) }

        val restricted = PostgresUnitOfWork { connectionAs(NO_EXECUTE) }
        val fault = assertThrows(BlfException::class.java) {
            restricted.execute(scope) { tx ->
                objects.insert(tx, tenantId, storedObject(context, objectId, entry.token), emptyMap())
                vault.addRef(tx, tenantId, context, entry.token)
            }
        }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, fault.code)
        assertNull(fault.cause)
        app.unitOfWork.execute(scope) { tx ->
            assertNull(objects.find(tx, tenantId, context.typeId, objectId, false))
            assertEquals(1L, vault.get(tx, tenantId, context, entry.token)?.refCount)
        }
    }

    @Test
    fun `Kollisionen hinterlassen auch nach gefangener Ausnahme keine Teilwirkung`() {
        val context = AttributeContext(TenantId("vault-kollision"), "identity", "email")
        val vault = app.pseudonymVault
        val first = entry(context, "first", refs = Long.MAX_VALUE)
        val second = entry(context, "second")
        val tenantId = context.tenantId
        app.unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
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

    private fun assertVisible(context: AttributeContext, objectId: UUID, token: String, expected: Boolean) {
        val tenantScope = TransactionScope.Tenant(context.tenantId)
        val observer = PostgresUnitOfWork { connectionAs(APP) }
        observer.execute(tenantScope) { tx ->
            assertEquals(expected, objects.find(tx, context.tenantId, context.typeId, objectId, false) != null)
            assertEquals(expected, app.pseudonymVault.get(tx, context.tenantId, context, token) != null)
        }
    }

    private fun connectionAs(role: String = "postgres"): Connection =
        DriverManager.getConnection(url.substringBefore('?'), role, "")

    private fun Connection.executeAdmin(sql: String) = createStatement().use { it.execute(sql) }

    private fun denied(connection: Connection, sql: String) {
        assertEquals("42501", assertThrows(SQLException::class.java) { connection.executeAdmin(sql) }.sqlState)
    }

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
        val EXPECTED_CASES = (1..6).map { "VLT-CT-0$it" } + listOf("ISO-01", "ISO-02", "ISO-03", "ISO-04", "ISO-06")
    }
}
