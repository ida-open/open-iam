package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import java.sql.Connection
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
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

            assertEquals(2, database.opens)
            assertInstanceOf(PostgresConnectionPool::class.java, database.leaseBindings.single())
            assertEquals(4, database.startLeases)
            assertEquals(database.startLeases, database.moduleStore.confirmations)
            assertEquals(database.startLeases * (database.moduleStore.artifacts.size + 1), database.moduleStore.protections)
            assertEquals(Referenzschema.module.toSet() + "referenzanwendung",
                database.moduleStore.artifacts)
            assertEquals(0, database.closes)
        }
        assertEquals(2, database.closes)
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

    /**
     * I15 a: Der Messaging-Adapter genügt für beide Rollen; eine weitere Angabe zur Prozessrolle gibt es nicht.
     *
     * @spec SPEC-429 Nr. 5 d) und e), Nr. 9 Die gebundene Brokerprüfung erhält Rollentypen und Dauerhaftigkeit.
     */
    @Test
    fun `Die Basiskomposition fordert die Abonnements ihrer gebundenen Brokerrollen an`() {
        val coreTypes = setOf("ObjectChanged.v2", "RelationChanged.v2")
        val expected = mapOf(
            "blf_broker-start_recalculation" to coreTypes,
            "blf_broker-start_process" to (coreTypes + IAM_PROCESS_EVENTS),
        )

        for (durability in listOf(Durability.REQUIRED, Durability.DEVIATION)) assertBrokerBinding(durability, expected)
    }

    /**
     * Ohne Schlüsselverwaltung gibt es weder Abgleich noch Worker, mit ihr beide; vor dem Start und nach dem Ende weist
     * der Abgleich ab. Einen Abstand außerhalb der Grenzen weist der Bau vor der ersten Verbindung ab, auch ohne
     * Schlüsselverwaltung.
     *
     * @spec SPEC-236 Nr. 4
     * @spec SPEC-236 Nr. 6
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `Der Abgleich der Schlüssel ist mit der Schlüsselverwaltung gebunden und sein Abstand geprüft`() {
        fun build(database: Verbindungsprobe, keys: PseudonymKeyProvider?, interval: Duration) = Basiskomposition(
            connections = database::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
            pseudonymKeys = keys,
            pseudonymKeyCheckInterval = interval,
        )
        val keys = MemoryPseudonymKeys(null)
        val valid = Duration.ofSeconds(300)
        build(Verbindungsprobe(), null, valid).use { app ->
            assertNull(app.pseudonymizationWork)
            assertNull(app.pseudonymizationWorker())
        }
        val database = Verbindungsprobe()
        val bound = build(database, keys, valid)
        checkNotNull(bound.pseudonymizationWorker()).close()
        bound.close()
        val leases = database.startLeases
        val refused = assertThrows<BlfException> {
            checkNotNull(bound.pseudonymizationWork).runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, refused.code)
        assertEquals(leases, database.startLeases)
        for (provider in listOf(null, keys)) {
            val unopened = Verbindungsprobe()
            val failure = assertThrows<InitializationFailed> { build(unopened, provider, Duration.ofSeconds(301)) }
            assertEquals(ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, failure.code)
            assertEquals(0, unopened.opens)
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
            assertEquals(4, database.startLeases)
            assertEquals(0, database.closes)
        }
        assertEquals(2, database.closes)
    }

    /**
     * Jeder Faden des Prozess-Workers hält beim Griff nach seiner Verbindung an. Das Abschalten der Komposition ohne
     * Wartezeit nennt so viele laufende Aufrufe wie Fäden, ohne Angabe zwei. Danach weisen `runDue`, `advance` und
     * eine Transaktion des Prozesskerns ohne Verbindung ab. Einen Faden weist der Bau vor der ersten Verbindung ab.
     *
     * @spec SPEC-1010
     * @spec SPEC-428 Nr. 7 Ende mit der Frist
     */
    @Test
    @Timeout(20)
    fun `Die Komposition gibt die Zahl der Prozessfäden weiter und schaltet trotz angehaltener Fäden ab`() {
        for (threads in listOf(null, 3)) {
            val held = CountDownLatch(threads ?: 2)
            val release = CountDownLatch(1)
            val database = Verbindungsprobe()
            val app = build(database, threads) {
                if (Thread.currentThread().name.startsWith("process-step-")) {
                    held.countDown()
                    release.await()
                }
            }
            val worker = app.processWorker(Duration.ofMillis(1)).start()
            held.await()
            assertEquals(threads ?: 2, app.close(Duration.ZERO))
            assertEquals(2, database.closes)

            val leases = database.startLeases
            val ref = ProcessExecutionRef(TenantId("t"), UUID(0, 1), "c")
            for (call in listOf<() -> Unit>(
                { app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants) },
                { app.processSteps.advance(ref) }, { app.processes.claim(ref.tenantId) },
            )) assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { call() }.code)
            assertEquals(leases, database.startLeases)
            release.countDown()
            assertEquals(0, worker.close(Duration.ofSeconds(10)))
        }
        val unopened = Verbindungsprobe()
        val failure = assertThrows<InitializationFailed> { build(unopened, 1) {} }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
        assertEquals(0, unopened.opens)
    }

    /**
     * F4: Zwei Prozessfäden halten das Abschalten an. Schon währenddessen weist der Brokereingang eine Nachricht ab, die
     * er vorher quittiert hat, der Faden des Archivtransports endet, und Neuberechnung und Provisionierung übernehmen
     * nichts. Ein zweiter Aufruf lässt den Vorrat offen; nach dem ersten ist er einmal geschlossen.
     *
     * @spec SPEC-428 Nr. 7 Worker und Consumer übernehmen keine Arbeit mehr; ein weiterer Aufruf hat keine Wirkung
     * @spec SPEC-428 Nr. 2
     */
    @Test
    @Timeout(60)
    fun `Ab dem Abschalten nimmt kein Eingang Arbeit an und ein zweiter Aufruf wirkt nicht`() {
        val held = CountDownLatch(2)
        val release = CountDownLatch(1)
        val archive = CompletableFuture<Thread>()
        val recalculations = AtomicInteger()
        val database = Verbindungsprobe()
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration {}
        }
        val messaging = CalculationMessaging(ReferenceBrokerReceptionTest.PublisherProbe(BrokerVerdict.VERIFIED), observer)
        val app = build(database, null, messaging) {
            val thread = Thread.currentThread()
            when (thread.name.substringBeforeLast('-')) {
                "process-step" -> {
                    held.countDown()
                    release.await()
                }
                "archive" -> archive.complete(thread)
                "recalculation" -> recalculations.incrementAndGet()
            }
        }
        val intake = checkNotNull(app.calculationIntake)
        fun receive() = intake.receive("blf_${Basiskomposition.INSTALLATION_ID}_recalculation",
            InboundMessage("RoleAssignmentChanged.v1", emptyMap(), byteArrayOf()))
        assertEquals(IntakeResult.ACKNOWLEDGE, receive())
        app.processWorker(Duration.ofMillis(1)).start()
        held.await()
        val delivery = archive.get()
        val closed = CompletableFuture<Int>()
        Thread { closed.complete(app.close(Duration.ofSeconds(50))) }.apply { isDaemon = true }.start()

        delivery.join(Duration.ofSeconds(20))
        assertFalse(delivery.isAlive, "der Archivtransport läuft während des Abschaltens weiter")
        assertEquals(IntakeResult.RETRY, receive())
        val leases = database.startLeases
        val refused = assertThrows<BlfException> {
            app.provisioningWork.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, refused.code)
        assertEquals(leases, database.startLeases)
        val worker = app.worker(idleWait = Duration.ofMillis(1)).start()
        while (worker.lastFailure.get() == null) {
            check(!Thread.currentThread().isInterrupted) { "kein Aufruf abgewiesen" }
            Thread.onSpinWait()
        }
        worker.close()
        assertEquals(0, recalculations.get())

        assertEquals(0, app.close(Duration.ZERO))
        assertEquals(0, database.closes)
        assertFalse(closed.isDone)
        release.countDown()
        assertEquals(0, closed.get())
        assertEquals(2, database.closes)
        assertEquals(0, app.close(Duration.ZERO))
        assertEquals(2, database.closes)
    }

    /**
     * F4: Der schließende Faden ist unterbrochen, während zwei Schritte und der Archivtransport anhalten. Das Schließen
     * wartet nicht, nennt zwei laufende Aufrufe und schließt den Vorrat; das Unterbrechungszeichen steht noch.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    @Timeout(20)
    fun `Ein unterbrochenes Abschalten schließt alle Teile`() {
        val held = CountDownLatch(3)
        val released = AtomicBoolean()
        val database = Verbindungsprobe()
        val app = build(database, null) {
            val thread = Thread.currentThread()
            if (thread.name.startsWith("process-step-") || thread.name == "archive-delivery") {
                held.countDown()
                while (!released.get()) Thread.onSpinWait()
            }
        }
        app.processWorker(Duration.ofMillis(1)).start()
        held.await()
        Thread.currentThread().interrupt()
        val running = app.close(Duration.ofSeconds(50))
        assertTrue(Thread.interrupted(), "das Unterbrechungszeichen fehlt")
        released.set(true)
        assertEquals(2, running)
        assertEquals(2, database.closes)
    }

    /**
     * F4: Das Abmelden der Momentmetrik scheitert beim Ende des Archivtransports. Das Schließen wirft diesen Fehler;
     * der Vorrat der Verbindungen ist trotzdem geschlossen. Der Prozesskern weist schon beim Abmelden ab, also bevor der
     * Archivtransport endet.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    @Timeout(60)
    fun `Ein gescheitertes Ende eines Teils lässt die übrigen Teile enden`() {
        val failure = IllegalStateException("Abmelden")
        val closing = AtomicReference<Basiskomposition>()
        val late = AtomicReference<Throwable?>()
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration {
                late.set(runCatching { closing.get().processes.claim(TenantId("t")) }.exceptionOrNull())
                throw failure
            }
        }
        val database = Verbindungsprobe()
        val messaging = CalculationMessaging(ReferenceBrokerReceptionTest.PublisherProbe(BrokerVerdict.VERIFIED), observer)
        val app = build(database, null, messaging) {}

        closing.set(app)
        assertSame(failure, assertThrows<IllegalStateException> { app.close() })
        assertEquals(ErrorCode.NOT_INITIALIZED, (late.get() as? BlfException)?.code)
        assertEquals(2, database.closes)
        val refused = assertThrows<BlfException> { app.processes.claim(TenantId("t")) }
        assertEquals(ErrorCode.NOT_INITIALIZED, refused.code)
    }

    /** @spec SPEC-428 Nr. 4 · K3 Fehlende Schlüsselspalten beim ersten Eintrag verhindern den Start. */
    @Test
    fun `fehlende Schlüssel des Verzeichnisses führen zum technischen Startfehler`() {
        val database = Verbindungsprobe()
        database.moduleStore.directoryMissing = true
        val failure = assertThrows<InitializationFailed> { build(database, null) {}.close() }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals("blf_installation_module", failure.parameter)
        assertTrue(database.moduleStore.artifacts.isEmpty())
        assertEquals(2, database.closes)
    }

    /** @spec SPEC-428 Nr. 3 c) · K2 Fehler der Sitzung beim Eintragen oder in der folgenden Startarbeit */
    @Test
    fun `eine ausgefallene Bestätigung im Start gibt Vorrat und Bindung frei`() {
        for (lease in listOf(1, 2)) {
            val database = Verbindungsprobe()
            val failure = assertThrows<InitializationFailed> {
                build(database, null) {
                    if (database.startLeases + 1 == lease) database.moduleStore.bindingValid = false
                }.close()
            }
            assertEquals(ErrorCode.PORT_UNAVAILABLE, failure.code)
            assertEquals("ModuleUseStore", failure.port)
            assertEquals(lease == 1, database.moduleStore.artifacts.isEmpty())
            assertEquals(2, database.closes)
        }
    }

    /** @spec SPEC-480 Nr. 6 f) · K3 Die Ausstellerprüfung verlangt beide Bereitschaftsmeldungen bei jedem Aufruf. */
    @Test
    @Timeout(20)
    fun `die gespeicherte Ausstellerprüfung erkennt fehlende Bereitschaft und Bindungsverlust`() {
        val database = Verbindungsprobe()
        build(database, null) {}.use { app ->
            var ready = false
            val record = app.issuerKeyRecord { ready }
            fun failure() = assertThrows<BlfException> { record.isRecorded(TenantId("t"), "issuer", 2048) }.code
            database.moduleStore.startThreadBindingValid = false
            assertEquals(ErrorCode.NOT_INITIALIZED, failure())
            ready = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure())
            assertEquals(ErrorCode.NOT_INITIALIZED, failure())
        }
    }

    /** @spec SPEC-428 Nr. 8 a) · K3 Verlust schließt die Bindung und sperrt Prozess, Broker und Hintergrundarbeit. */
    @Test
    @Timeout(20)
    fun `eine ausgefallene Bestätigung sperrt sofort und schließt die Bindung`() {
        val database = Verbindungsprobe()
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration {}
        }
        val messaging = CalculationMessaging(ReferenceBrokerReceptionTest.PublisherProbe(BrokerVerdict.VERIFIED), observer)
        build(database, null, messaging) {}.use { app ->
            val intake = checkNotNull(app.calculationIntake)
            val work = app.eventProcessing
            val process = app.processes
            val steps = app.processSteps
            val adoption = app.operatorBindings
            database.moduleStore.bindingValid = false
            val failure = assertThrows<TransactionFailed> {
                app.unitOfWork.execute(TransactionScope.Installation) { error("ungeschützte Arbeit") }
            }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
            assertNotReady(work, database)
            val ref = ProcessExecutionRef(TenantId("t"), UUID(0, 1), "c")
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
                adoption.apply(ref.tenantId, emptyList(), emptyList(), null)
            }.code)
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
                process.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants)
            }.code)
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { steps.advance(ref) }.code)
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
                process.claim(ref.tenantId)
            }.code)
            assertEquals(IntakeResult.RETRY, intake.receive("blf_${Basiskomposition.INSTALLATION_ID}_recalculation",
                InboundMessage("RoleAssignmentChanged.v1", emptyMap(), byteArrayOf())))
            assertEquals(1, database.closes)
        }
        assertEquals(2, database.closes)
    }

    /** Eine Komposition, die vor jeder geliehenen Verbindung [take] ruft. */
    private fun build(
        database: Verbindungsprobe, threads: Int?, messaging: CalculationMessaging? = null, take: () -> Unit,
    ) = Basiskomposition(
        connections = database::open,
        registry = ModulstartDatenbank.registry,
        identityLookupKeys = ModulstartDatenbank.lookupKeys,
        identityDeletionArchive = ModulstartDatenbank.archive(),
        identityMarkArchive = ModulstartDatenbank.archive(),
        persistence = PersistenceSettings(connections = 1),
        lease = { pool ->
            val counted = database.decorate(pool);
            {
                take()
                counted()
            }
        },
        calculationMessaging = messaging,
        processWorkerThreads = threads ?: ProcessWorker.PROCESS_WORKER_THREADS,
    )

    /** @spec SPEC-120 · PORT_NOT_CONFIGURED bei fehlender Bindung der Zugriffslesesicht */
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
            assertEquals(4, database.startLeases)
        }
    }

    /**
     * Scheitert ein Teil beim Ende, enden die folgenden trotzdem: erst die Bindung des Modulverzeichnisses, danach der
     * Vorrat. Der Aufrufer erhält den Fehler dieses Teils; ein zweiter Aufruf wirkt nicht.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `Das Ende schließt Modulbindung und Vorrat in dieser Folge auch nach dem Fehler eines Teils`() {
        val database = Verbindungsprobe()
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration { error("Metrik") }
        }
        val app = Basiskomposition(
            connections = database::open,
            registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1),
            lease = database::decorate,
            archiveObservability = observer,
        )
        assertEquals(emptyList<Int>(), database.closed)

        assertEquals("Metrik", assertThrows<IllegalStateException> { app.close() }.message)

        assertEquals(listOf(2, 1), database.closed)
        app.close()
        assertEquals(2, database.closes)
    }

    private fun assertBrokerBinding(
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
            assertEquals(4, database.startLeases)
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

        /** Nummern der geschlossenen Verbindungen nach [opens]: 1 gehört dem Vorrat, 2 der Bindung der Module. */
        val closed = mutableListOf<Int>()

        fun open(): Connection {
            val number = ++opens
            return moduleStore.open {
                closes++
                closed += number
            }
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

/** Ereignisse von Access und Identity in der Basiskomposition (SPEC-465 Nr. 4). */
val IAM_PROCESS_EVENTS = setOf(
    "RoleAssignmentChanged.v1", "RoleChanged.v1", "AccessOfferChanged.v1", "AccessGrantChanged.v1",
    "IdentityLifecycleChanged.v1", "ServiceIdentityResponsibilityLost.v1", "SourceRunHeld.v1",
)
