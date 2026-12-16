package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.iam.api.Endpoint
import java.lang.reflect.Proxy
import java.sql.Connection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class KompositionsStartTest {
    /**
     * @spec SPEC-441 Nr. 2 h) (1) Die lokale Komposition öffnet den konfigurierten Verbindungsvorrat beim Bau.
     * @spec SPEC-453 Nr. 1 Das konfigurierte Keycloak-Ziel behält seine Kennungen, den Mandanten und die Adresse.
     */
    @Test
    fun `Die lokale Basiskomposition bindet Verbindungsvorrat Katalog und Keycloak-Ziel`() {
        val database = Verbindungsprobe()
        val workerCatalogs = mutableListOf<CatalogView>()
        val tenant = TenantId("start-ziel")
        val endpoint = Endpoint("https", "keycloak-start.invalid", 443)
        val targetId = "keycloak-start"
        val bindingId = "keycloak-start-bindung"
        val target = Basiskomposition.keycloak(tenant, endpoint, targetId = targetId, bindingId = bindingId)

        Basiskomposition(
            connections = database::open,
            secrets = SecretProvider { throw AssertionError("Der Start liest kein Zielgeheimnis") },
            targets = listOf(target),
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
            workerCatalog = { catalog ->
                workerCatalogs.add(catalog)
                catalog
            },
        ).use { app ->
            val workerCatalog = workerCatalogs.single()
            assertSame(app.rules, workerCatalog)
            assertEquals(Basiskomposition.IDENTITY, workerCatalog.snapshot("identity"))

            val binding = app.targetBindings.single()
            val ref = binding.ref()
            assertEquals(tenant, ref.tenantId)
            assertEquals(targetId, ref.targetId)
            assertEquals(bindingId, ref.access.bindingId)
            assertEquals(listOf(endpoint), ref.access.endpoints)
            assertEquals("keycloak", binding.target.targetType)

            assertEquals(1, database.opens)
            assertInstanceOf(PostgresConnectionPool::class.java, database.leaseBindings.single())
            assertEquals(0, database.leases)
            assertEquals(0, database.closes)
        }
        assertEquals(1, database.closes)
    }

    /**
     * @spec SPEC-441 Nr. 2 h) (1) Die Modellkomposition öffnet den konfigurierten Verbindungsvorrat beim Bau.
     */
    @Test
    fun `Die neutrale Modellkomposition bindet Verbindungsvorrat und Messpersonenkatalog`() {
        val database = Verbindungsprobe()
        val workerCatalogs = mutableListOf<CatalogView>()

        BlfModelComposition(
            connections = database::open,
            installationId = "start-modell",
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
            workerCatalog = { catalog ->
                workerCatalogs.add(catalog)
                catalog
            },
        ).use { app ->
            val workerCatalog = workerCatalogs.single()
            assertSame(app.catalog, workerCatalog)
            assertEquals(BlfModelComposition.snapshot, workerCatalog.snapshot("blf_messperson"))
            assertNull(workerCatalog.snapshot("identity"))

            assertEquals(1, database.opens)
            assertInstanceOf(PostgresConnectionPool::class.java, database.leaseBindings.single())
            assertEquals(0, database.leases)
            assertEquals(0, database.closes)
        }
        assertEquals(1, database.closes)
    }

    private class Verbindungsprobe {
        val leaseBindings = mutableListOf<() -> Connection>()
        var opens = 0
            private set
        var leases = 0
            private set
        var closes = 0
            private set

        fun open(): Connection {
            opens++
            return Proxy.newProxyInstance(
                Connection::class.java.classLoader,
                arrayOf(Connection::class.java),
            ) { _, method, _ ->
                when (method.name) {
                    "close" -> {
                        closes++
                        null
                    }
                    else -> throw AssertionError("Unerwarteter JDBC-Aufruf beim Start: ${method.name}")
                }
            } as Connection
        }

        fun decorate(pool: () -> Connection): () -> Connection {
            leaseBindings.add(pool)
            return {
                leases++
                pool()
            }
        }
    }
}
