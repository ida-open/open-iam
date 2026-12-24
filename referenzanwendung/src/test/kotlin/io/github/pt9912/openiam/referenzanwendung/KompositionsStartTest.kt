package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.iam.api.Endpoint
import java.sql.Connection
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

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
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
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
            assertEquals(checkNotNull(ModulstartDatenbank.registry.snapshot("schema_device")), workerCatalog.snapshot("schema_device"))

            val binding = app.targetBindings.single()
            val ref = binding.ref()
            assertEquals(tenant, ref.tenantId)
            assertEquals(targetId, ref.targetId)
            assertEquals(bindingId, ref.access.bindingId)
            assertEquals(listOf(endpoint), ref.access.endpoints)
            assertEquals("keycloak", binding.target.targetType)

            assertEquals(1, database.opens)
            assertInstanceOf(PostgresConnectionPool::class.java, database.leaseBindings.single())
            assertEquals(3, database.startLeases)
            assertEquals(Referenzschema.module.toSet() + "referenzanwendung",
                database.moduleStore.artifacts)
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
            assertEquals(0, database.startLeases)
            assertEquals(0, database.closes)
        }
        assertEquals(1, database.closes)
    }

    /**
     * I9: Beide Kompositionen binden die Verarbeitung an ihren Betriebszustand: Die lokale weist nach ihrem Ende ab,
     * die neutrale vor ihrem Start. Keine leiht dafür eine Verbindung.
     *
     * @spec SPEC-486 Nr. 3 `EVENT_PROCESSING` vor READY und nach dem Ende
     */
    @Test
    fun `Die Verarbeitung der Ereignisse weist ausserhalb der Bereitschaft beider Kompositionen ab`() {
        val local = Verbindungsprobe()
        val ended = Basiskomposition(
            connections = local::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1),
            lease = local::decorate,
        )
        ended.close()
        assertNotReady(ended.eventProcessing, local)
        val model = Verbindungsprobe()
        BlfModelComposition(
            connections = model::open,
            installationId = "start-ereignisse",
            persistence = PersistenceSettings(connections = 1),
            lease = model::decorate,
        ).use { app -> assertNotReady(app.eventProcessing, model) }
    }

    private fun assertNotReady(work: BackgroundWorkPort, database: Verbindungsprobe) {
        val leases = database.startLeases
        val refused = assertThrows<BlfException> { work.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.AllTenants) }
        assertEquals(ErrorCode.NOT_INITIALIZED, refused.code)
        assertEquals(leases, database.startLeases)
    }

    /** @spec SPEC-429 Nr. 5 d) und e), Nr. 9 Die gebundene Brokerprüfung erhält Rollentypen und Dauerhaftigkeit. */
    @Test
    fun `Die Basiskomposition fordert die Abonnements ihrer gebundenen Brokerrollen an`() {
        val coreTypes = setOf("ObjectChanged.v2", "RelationChanged.v2")
        val calculation = mapOf("blf_broker-start_recalculation" to coreTypes)
        val combined = calculation + ("blf_broker-start_process" to (coreTypes + "RoleAssignmentChanged.v1"))

        for (durability in listOf(Durability.REQUIRED, Durability.DEVIATION)) {
            assertBrokerBinding(false, durability, calculation)
            assertBrokerBinding(true, durability, combined)
        }
    }

    /**
     * @spec SPEC-511 Die Factory akzeptiert einen Faden und weist eine Fadenzahl von 0 ab.
     * @spec SPEC-512 Die Factory akzeptiert eine positive Leerlaufwartezeit und weist Duration.ZERO ab.
     */
    @Test
    fun `Die lokale Worker-Factory hält beide unteren Konfigurationsgrenzen`() {
        val database = Verbindungsprobe()

        Basiskomposition(
            connections = database::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
        ).use { app ->
            app.worker().close()
            app.worker(threads = 1, idleWait = Duration.ofMillis(1)).close()

            assertThrows<IllegalArgumentException> { app.worker(threads = 0) }
            assertThrows<IllegalArgumentException> { app.worker(idleWait = Duration.ZERO) }
            assertEquals(3, database.startLeases)
            assertEquals(0, database.closes)
        }
        assertEquals(1, database.closes)
    }

    @Test
    fun `Die Zugriffslesesicht meldet im unregistrierten Profil die fehlende Bindung`() {
        val database = Verbindungsprobe()

        Basiskomposition(
            connections = database::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
        ).use { app ->
            val failure = assertThrows<BlfException> { app.accessReads() }

            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(3, database.startLeases)
        }
    }

    private fun assertBrokerBinding(
        processEventsFromBroker: Boolean,
        durability: Durability,
        expected: Map<String, Set<String>>,
    ) {
        val database = Verbindungsprobe()
        val publisher = ReferenceBrokerReceptionTest.PublisherProbe(BrokerVerdict.VERIFIED)
        val gauges = mutableListOf<Pair<String, () -> List<Sample>>>()
        var gaugeClosed = false
        val archiveObserver = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>): Registration {
                gauges += name to read
                return Registration { gaugeClosed = true }
            }
        }
        Basiskomposition(
            connections = database::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            installationId = "broker-start",
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
            processEventsFromBroker = processEventsFromBroker,
            archiveObservability = archiveObserver,
            calculationMessaging = CalculationMessaging(
                publisher, ReferenceBrokerReceptionTest.Observer, durability = durability,
            ),
        ).use { app ->
            val request = publisher.requests.single()
            assertEquals(durability, request.durability)
            assertEquals(expected.size, request.subscriptions.size)
            assertEquals(expected, request.subscriptions.associate { it.name to it.types.toSet() })
            assertEquals(BrokerVerdict.VERIFIED, app.verifyCalculationBroker())
            assertEquals(listOf(request), publisher.requests)
            assertEquals(3, database.startLeases)
            assertEquals(0L, app.pendingArchiveEntries)
            val (metric, read) = gauges.single()
            assertEquals("blf.archive.pending.age", metric)
            assertEquals(setOf(Sample(0.0, mapOf("kind" to "deletion")), Sample(0.0, mapOf("kind" to "mark"))),
                read().toSet())
        }
        assertTrue(gaugeClosed)
    }

    private class Verbindungsprobe {
        val moduleStore = ModulstartDatenbank()
        val leaseBindings = mutableListOf<() -> Connection>()
        var opens = 0
            private set
        private val startThread = Thread.currentThread()
        var startLeases = 0
            private set
        var closes = 0
            private set

        fun open(): Connection {
            opens++
            return moduleStore.open { closes++ }
        }

        fun decorate(pool: () -> Connection): () -> Connection {
            leaseBindings.add(pool)
            return {
                if (Thread.currentThread() === startThread) startLeases++
                pool()
            }
        }
    }
}
