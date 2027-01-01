package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.Referenzschema
import io.github.pt9912.openiam.referenzanwendung.TabellenDatenbank
import io.github.pt9912.openiam.referenzanwendung.referenceModuleInventory
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Umfang und Lebenslauf des Ausschnitts aus Datenhaltung und Regelkatalog an einem Tabellenbestand im Speicher. */
class KatalogAusschnittTest {
    /**
     * Bau, Start, Übernahme, Schemaabfrage, Ende und die Tabellenzuordnung für die Bereitstellung laufen in einem
     * Klassenlader, der die volle Komposition und die Klassen für Prozesse, Ablage, Identität, Zugriff und
     * Provisionierung abweist. Kein solcher Name wird verlangt.
     */
    @Test
    fun `der Ausschnitt lädt keine Klasse der übrigen Teile`() {
        val loader = Ausschlusslader(KatalogAusschnittTest::class.java.classLoader)
        val run = loader.loadClass(Lebenslauf::class.java.name).getDeclaredConstructor().newInstance() as Runnable

        val outcome = runCatching { run.run() }

        assertEquals(emptyList<String>(), loader.rejected.toList())
        outcome.getOrThrow()
        assertTrue(Datenhaltung::class.java.name in loader.defined)
        assertTrue(Regelkatalog::class.java.name in loader.defined)
    }

    /** Auch ein Feld oder eine Signatur der beiden Bausteine nennt keinen der übrigen Teile. */
    @Test
    fun `die Klassendateien beider Bausteine nennen keinen der übrigen Teile`() {
        val files = listOf(Datenhaltung::class.java, Regelkatalog::class.java).flatMap { type ->
            val own = Path.of(checkNotNull(type.getResource("${type.simpleName}.class")).toURI())
            Files.list(own.parent).use { all ->
                all.filter { it.fileName.toString().matches(Regex("${type.simpleName}(Kt)?(\\$.*)?\\.class")) }.toList()
            }
        }
        assertTrue(files.size > 2, "innere Klassen fehlen: $files")

        for (file in files) {
            val content = Files.readString(file, Charsets.ISO_8859_1)
            assertEquals(emptyList<String>(), FOREIGN.filter { it in content }, file.fileName.toString())
        }
    }

    @Test
    fun `der Ausschnitt ist allein zwischen Start und Ende bereit`() {
        Lebenslauf().run()
    }

    /** Übernahme einer leeren Liste und Schemaabfrage vor dem Start, danach und nach dem Ende und Tabellenzuordnung. */
    class Lebenslauf : Runnable {
        private val database = TabellenDatenbank(Referenzschema.registry(Referenzwerte.registry()).toByteArray())
        private var opened = 0
        private var closed = 0
        private val caller = SecurityContext(
            principalId = "admin", principalType = "USER", issuer = "https://idp.example", tenantId = "ausschnitt",
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.EPOCH,
            correlationId = UUID.randomUUID().toString(),
        )

        override fun run() {
            val tenant = TransactionScope.Tenant(TenantId("ausschnitt"))
            val app = KatalogAusschnitt(
                ::open, grants = listOf(Grant("iam-admin", "schema.read", typeId = null)),
                persistence = PersistenceSettings(connections = 1),
            )
            val apply = { scope: TransactionScope -> app.allowlistPort.apply(scope, emptyList()) }
            val type = { app.schemaQueries.getType(caller, "identity")?.typeId }
            fun rejected() {
                for (scope in listOf(tenant, TransactionScope.Installation)) {
                    assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { apply(scope) }.code)
                }
                assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { type() }.code)
            }
            rejected()

            app.start()
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(tenant.tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            assertEquals(AllowlistState(0, false), apply(tenant))
            assertEquals(AllowlistState(0, false), apply(TransactionScope.Installation))
            assertEquals("identity", type())
            val modules = database.rows("blf_installation_module").map { it["module_name"] }.toSet()
            assertEquals(setOf("blf-catalog", "blf-engine", "open-iam-identity-types", "referenzanwendung"), modules)
            assertEquals(0, closed)

            app.close()
            rejected()
            assertEquals(2, opened)
            assertEquals(2, closed)
            app.close()
            assertEquals(2, closed)
            referenceModuleInventory(Referenzwerte.registry(), listOf("blf-catalog", "blf-engine"))
        }

        private fun open(): java.sql.Connection {
            opened++
            val connection = database.open()
            return object : java.sql.Connection by connection {
                override fun close() {
                    closed++
                    connection.close()
                }
            }
        }
    }

    /** Definiert die Klassen des Repos selbst und weist [FOREIGN] ab; alles andere kommt vom übergeordneten Lader. */
    private class Ausschlusslader(parent: ClassLoader) : ClassLoader(parent) {
        val rejected = ConcurrentLinkedQueue<String>()
        val defined = ConcurrentLinkedQueue<String>()

        override fun loadClass(name: String, resolve: Boolean): Class<*> {
            if (!name.startsWith("io.github.pt9912.openiam.")) return super.loadClass(name, resolve)
            val path = name.replace('.', '/')
            if (FOREIGN.any(path::startsWith)) {
                rejected += name
                throw ClassNotFoundException(name)
            }
            return synchronized(getClassLoadingLock(name)) {
                findLoadedClass(name) ?: define(name, "$path.class")
            }
        }

        private fun define(name: String, path: String): Class<*> {
            val bytes = parent.getResourceAsStream(path)?.use { it.readBytes() } ?: throw ClassNotFoundException(name)
            defined += name
            return defineClass(name, bytes, 0, bytes.size)
        }
    }

    private companion object {
        private const val BASE = "io/github/pt9912/openiam/"
        val FOREIGN = listOf(
            "referenzanwendung/Basiskomposition", "blf/process/", "blf/archive/", "iam/api/", "iam/identity/",
            "iam/access/", "iam/provisioning/", "iam/connector/",
        ).map { BASE + it }
    }
}
