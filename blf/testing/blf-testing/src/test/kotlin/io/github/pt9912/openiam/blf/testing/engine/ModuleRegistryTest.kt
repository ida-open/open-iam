package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.engine.Deregistration
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.ModuleParticipant
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.requireParticipantPorts

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortPlan
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ModuleRegistryTest {
    private val database = MemoryDatabase()
    private val work = MemoryUnitOfWork(database)
    private val port = MemoryModuleUseStore(database) { _, _ -> true }
    private val definitions = mapOf("META-INF/open-iam/schema/werkstatt.yaml" to """
        name: open-iam
        schema_format: '1.0'
        version: '1.0.0'
        tables:
          iam_buchung:
            columns:
              nummer: { required: true, type: text }
              tenant_id: { max_length: 64, required: true, type: text }
            primary_key: [tenant_id, nummer]
    """.trimIndent())
    private val declarations = RecordDeclarations.load(declarations = definitions)
    private val records = MemoryRecordStore(null, declarations)
    private val snapshot = SchemaSnapshot("auftrag", "1", emptyList(), emptyList())
    private val layout = CurrentModuleLayout("werkstatt", "werkstatt", listOf(snapshot))
    private val bound = InstallationModule(layout)
    private val name = "werkstatt"
    private val tenant = TenantId("werk-a")
    private val other = TenantId("werk-b")
    /** @spec SPEC-428 Nr. 8 a) · reguläre Bindung des neutralen Modulteilnehmers vor der Registrierung */
    @Test
    fun `die deklarierte Startbindung gehört zur bestätigten Modulregistrierung`() {
        val port = InitializationPort("Probe", String::class.java)
        val participant = object : TypedInitializationParticipant {
            override val portPlan = InitializationPortPlan(listOf(port))
        }
        val module = InstallationModule(layout, initializationParticipant = participant)
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout))
        val registry = ModuleRegistry(work, manifest, listOf(module), this.port)
        assertThrows<IllegalStateException> { registry.register() }
        assertEquals(emptySet<String>(), work.execute(TransactionScope.Installation) { tx ->
            manifest.read(tx).readComplete().artifactNames
        })
        val verified = requireParticipantPorts(participant, listOf(port.bind("Probe")))
        val registration = registry.register(listOf(verified))
        var starts = 0
        registry.start(registration) {
            assertEquals(ModuleBinding.Complete, registry.deletionBinding())
            starts++
        }
        assertEquals(1, starts)
        assertEquals(listOf("Probe"), verified.bindings.map { it.instance })
    }

    /** @spec SPEC-428 Nr. 8 a) · bestätigte Registrierung vor regulärem Start und derselben Komposition */
    @Test
    fun `erst die bestaetigte Registrierung gibt die einmalige Startwirkung frei`() {
        val database = MemoryDatabase()
        val transaction = MemoryUnitOfWork(database)
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout))
        val registry = ModuleRegistry(transaction, manifest, listOf(bound),
            MemoryModuleUseStore(database) { _, _ -> true })
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.OUTCOME_UNKNOWN)) {
            database.faults.failNextCommit(kind)
            assertEquals(kind, assertThrows<TransactionFailed> { registry.register() }.kind)
        }
        val registration = registry.register()
        var starts = 0
        registry.start(registration) {
            assertEquals(ModuleBinding.Complete, registry.deletionBinding())
            starts++
        }
        assertEquals(1, starts)
        assertThrows<IllegalStateException> { registry.start(registration) { starts++ } }
        assertEquals(1, starts)
    }


    private fun registry(module: InstallationModule? = null, provisioned: List<CurrentModuleLayout> = listOf(layout)) =
        ModuleRegistry(work, MemoryInstallationManifestStore(declarations, listOfNotNull(module?.layout), provisioned),
            listOfNotNull(module), port)

    /** @spec SPEC-428 Nr. 8 Das Verzeichnis überlebt den Neustart und das Austragen verlangt das Modul. */
    @Test
    fun `Mehrere Replikate erhalten den Eintrag bis zum Austragen durch die gebundene Komposition`() {
        val full = registry(bound)
        full.register()
        val second = registry(bound)
        second.register()
        val smaller = registry()
        smaller.register()
        assertEquals(ModuleBinding.Complete, full.deletionBinding())
        assertEquals(Deregistration.IN_USE, smaller.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), smaller.deletionBinding())
        val tool = registry(bound)
        assertEquals(Deregistration.IN_USE, tool.deregister(name))
        full.close()
        assertEquals(Deregistration.IN_USE, tool.deregister(name))
        second.close()
        assertEquals(Deregistration.DEREGISTERED, tool.deregister(name))
        assertEquals(ModuleBinding.Complete, smaller.deletionBinding())
        smaller.requireReplayBinding(tenant)
        full.register()
        assertEquals(ModuleBinding.Missing(setOf(name)), smaller.deletionBinding())
    }

    /** @spec SPEC-125 g) (8) Fehlendes Modul und fehlender Teilnehmer beenden die Prüfung mit Mandant. */
    @Test
    fun `Auch ohne Satz im Mandanten verlangt die Anwendung das Modul und seinen Teilnehmer`() {
        registry(bound).register()
        for ((incomplete, port) in listOf(
            registry() to name, registry(InstallationModule(layout, ModuleParticipant.Required(MutationParticipant::class.java, null))) to "MutationParticipant",
        )) {
            val failure = assertThrows<InitializationFailed> { incomplete.requireReplayBinding(tenant) }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(tenant, failure.tenantId)
            assertEquals(port, failure.port)
            assertEquals(name, failure.parameter)
        }
        registry(bound).requireReplayBinding(tenant)
    }

    /** @spec SPEC-301 Nr. 5 b) Das unlesbare Verzeichnis verhindert die Freigabe und erhält den Lesefehler. */
    @Test
    fun `Ohne lesbares Verzeichnis gibt es keinen Lauf`() {
        val unavailable = ModuleRegistry(work, MemoryInstallationManifestStore(RecordDeclarations.of(emptyMap()), emptyList()), emptyList())
        assertInstanceOf(ModuleBinding.Unreadable::class.java, unavailable.deletionBinding())
        val failure = assertThrows<InitializationFailed> { unavailable.requireReplayBinding(tenant) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals(tenant, failure.tenantId)
    }

    /** Jede Lesung des Verzeichnisses [DIRECTORY] zählt und endet mit der Ausnahme, die [failure] nennt. */
    private class BrokenDirectory(private val failure: (Int) -> RuntimeException?) {
        var reads = 0

        fun over(records: RecordStore): RecordStore = object : RecordStore by records {
            override fun get(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
            ): Record? {
                if (table == DIRECTORY) read()
                return records.get(tx, tenantId, table, key, lock)
            }

            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                read()
                return records.find(tx, tenantId, table, query)
            }
        }

        private fun read() {
            failure(++reads)?.let { throw it }
        }
    }

    private fun manifest(directory: BrokenDirectory) =
        MemoryInstallationManifestStore(declarations, listOf(layout), listOf(layout), directory::over)

    private fun broken(directory: BrokenDirectory) = ModuleRegistry(work, manifest(directory), listOf(bound), port)

    /** @spec SPEC-446 Nr. 5 Ein Fehler der Datenhaltung an den Einträgen bleibt TransactionFailed mit seiner Art */
    @Test
    fun `Das Verzeichnis im Speicher gibt einen Fehler der Datenhaltung unverändert weiter`() {
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
            val failure = TransactionFailed(kind)
            val store = manifest(BrokenDirectory { failure })
            assertSame(failure, assertThrows<TransactionFailed>("$kind") {
                work.execute(TransactionScope.Installation) { tx -> store.read(tx).readComplete() }
            })
        }
    }

    /**
     * Die Prüfung vor dem ersten Eintrag wiederholt allein bei `CONFLICT`; kein Ausgang ändert den Bestand.
     *
     * @spec SPEC-125 g) (8) `TransactionFailed` und nicht lesbares Verzeichnis bei der Prüfung vor dem ersten Eintrag
     * @spec SPEC-984 Nr. 1 a) Fehler der Prüfung
     * @spec SPEC-441 Nr. 2 e) Wiederholung und Ende
     */
    @Test
    fun `Die Prüfung vor der Wiederanwendung wiederholt einen Konflikt und trennt beide Fehler`() {
        registry(bound).use { it.register() }
        val before = database.committedEntries("record")
        val once = BrokenDirectory { read -> TransactionFailed(TransactionFailed.Kind.CONFLICT).takeIf { read == 1 } }
        broken(once).requireReplayBinding(tenant)
        assertEquals(2, once.reads)
        val unavailable = Triple(ErrorCode.PERSISTENCE_UNAVAILABLE, null, null)
        for ((failure, reads, expected) in listOf(
            Triple(TransactionFailed(TransactionFailed.Kind.CONFLICT), ObjectComponent.TRANSACTION_MAX_ATTEMPTS,
                unavailable),
            Triple(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), 1, unavailable),
            Triple(TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN), 1, unavailable),
            Triple(IllegalStateException("Eintrag doppelt"), 1,
                Triple(ErrorCode.PORT_NOT_CONFIGURED, "blf_installation_module", tenant)),
        )) {
            val directory = BrokenDirectory { failure }
            val ended = assertThrows<InitializationFailed>("$failure") {
                broken(directory).requireReplayBinding(tenant)
            }
            assertEquals(expected, Triple(ended.code, ended.port, ended.tenantId), "$failure")
            assertSame(failure, if (failure is TransactionFailed) ended.cause else ended.cause?.cause)
            assertEquals(reads, directory.reads, "$failure")
        }
        assertEquals(before, database.committedEntries("record"))
    }

    /**
     * Ein Fehler der Datenhaltung am Verzeichnis gibt weder den Löschlauf noch das Austragen frei und wird dort nicht
     * wiederholt.
     *
     * @spec SPEC-301 Nr. 5 b) `TransactionFailed` der Lesung ist ein nicht lesbares Verzeichnis mit seiner Ursache
     * @spec SPEC-428 Nr. 8 b) Der Eintrag bleibt nach einem Fehler der Lesung beim Austragen
     */
    @Test
    fun `Ein Fehler der Datenhaltung am Verzeichnis gibt weder Löschlauf noch Austragen frei`() {
        registry(bound).use { it.register() }
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
            val failure = TransactionFailed(kind)
            val deleting = BrokenDirectory { failure }
            assertEquals(ModuleBinding.Unreadable(failure), broken(deleting).deletionBinding(), "$kind")
            val leaving = BrokenDirectory { failure }
            assertEquals(Deregistration.IN_USE, broken(leaving).deregister(name), "$kind")
            assertEquals(listOf(1, 1), listOf(deleting.reads, leaving.reads), "$kind")
            assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding(), "$kind")
        }
    }

    /** @spec SPEC-428 Nr. 8 b) Eine belegte Modultabelle eines anderen Mandanten hält den Eintrag. */
    @Test
    fun `Ein Datensatz im zweiten Mandanten erhält den Eintrag`() {
        val full = registry(bound)
        full.register()
        full.close()
        work.execute(TransactionScope.Tenant(other)) { tx ->
            records.insert(tx, other, "iam_buchung", Record(mapOf("nummer" to TypedValue.Text("B01"))))
        }
        assertEquals(Deregistration.IN_USE, full.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
    }

    /** @spec SPEC-428 Nr. 8 b) Ein registriertes Objekt in einem anderen Mandanten verhindert das Austragen. */
    @Test
    fun `Eine belegte Typtabelle erhält den Eintrag`() {
        val full = registry(bound)
        full.register()
        full.close()
        work.execute(TransactionScope.Tenant(other)) { tx ->
            val instance = ObjectInstance(other, UUID.randomUUID(), "auftrag", "1", 1, emptyMap())
            MemoryObjectStore(null).insertFixture(tx, other, instance)
        }
        assertEquals(Deregistration.IN_USE, full.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
    }

    /** @spec SPEC-256 Nr. 1 · ein Objekt eines früheren Layouts hält den Eintrag, obwohl die geltende Fassung leer ist */
    @Test
    fun `Ein Objekt eines früheren Layouts erhält den Eintrag`() {
        val current = CurrentModuleLayout(name, name, emptyList())
        val full = registry(InstallationModule(current), provisioned = listOf(current, layout))
        full.register()
        full.close()
        work.execute(TransactionScope.Tenant(other)) { tx ->
            val instance = ObjectInstance(other, UUID.randomUUID(), "auftrag", "1", 1, emptyMap())
            MemoryObjectStore(null).insertFixture(tx, other, instance)
        }
        assertEquals(Deregistration.IN_USE, full.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
    }

    /** @spec SPEC-256 Nr. 1 · ohne Nachweis und mit einem Nachweis ohne die deklarierten Tabellen bleibt der Eintrag */
    @Test
    fun `Ohne vollständigen Nachweis bleibt der Eintrag eines leeren Moduls`() {
        for (provisioned in listOf(emptyList(), listOf(CurrentModuleLayout(name, null, listOf(snapshot))))) {
            val full = registry(bound, provisioned)
            full.register()
            full.close()
            assertEquals(Deregistration.IN_USE, full.deregister(name))
            assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
        }
    }

    /** @spec SPEC-256 Nr. 1 · der Nachweis eines Artefakts ohne Tabellen erlaubt das Austragen */
    @Test
    fun `Ein nachweislich tabellenloses Modul wird ausgetragen`() {
        val none = CurrentModuleLayout(name, null, emptyList())
        val full = registry(InstallationModule(none), provisioned = listOf(none))
        full.register()
        full.close()
        assertEquals(Deregistration.DEREGISTERED, full.deregister(name))
        assertEquals(ModuleBinding.Complete, registry().deletionBinding())
    }

    /** @spec SPEC-428 Nr. 8 b) Eine fehlgeschlagene Tabellenprüfung erhält den Eintrag. */
    @Test
    fun `Der Werkzeuglauf verlangt einen vollständigen Leerheitsnachweis`() {
        val unreadable = CurrentModuleLayout(name, "unlesbar", listOf(snapshot))
        val full = registry(InstallationModule(unreadable), provisioned = listOf(unreadable))
        full.register()
        full.close()
        assertEquals(Deregistration.IN_USE, full.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
    }
    /** @spec SPEC-428 Nr. 3 c), 8 a) · K1 ohne Port oder Commit, bei nichtleerer Menge mit Portpflicht */
    @Test
    fun `nur die leere Menge überspringt Bindung und Registrierung`() {
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout))
        val unexpected = object : ModuleUseStore by port {
            override fun bind(artifacts: Set<String>): ModuleUse = error("Bindung ohne Modul")
        }
        database.faults.failNextCommit(TransactionFailed.Kind.CONFLICT)
        for (binding in listOf(null, unexpected)) {
            val empty = ModuleRegistry(work, manifest, emptyList(), binding)
            empty.start(empty.register()) {}
        }
        val missing = assertThrows<InitializationFailed> { ModuleRegistry(work, manifest, listOf(bound)).register() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("ModuleUseStore", missing.port)
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows<TransactionFailed> {
            work.execute(TransactionScope.Installation) {}
        }.kind)
    }

    /** @spec SPEC-428 Nr. 3 c), 8 a) · K2 Belegung und fehlende Bestätigung vor dem Eintrag */
    @Test
    fun `ohne Bindung oder Bestätigung bleibt die Registrierung aus`() {
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout))
        for (confirm in listOf(false, true)) {
            val broken = object : ModuleUseStore by port {
                override fun bind(artifacts: Set<String>): ModuleUse {
                    assertEquals(setOf(name), artifacts)
                    if (!confirm) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                    return port.bind(artifacts).also { it.close() }
                }
            }
            val session = ModuleWriteSession(work, broken)
            val registry = ModuleRegistry(session, manifest, listOf(bound))
            val failure = assertThrows<InitializationFailed> { registry.register() }
            assertEquals(ErrorCode.PORT_UNAVAILABLE, failure.code)
            assertUnavailable(session)
            work.execute(TransactionScope.Installation) { tx ->
                check(port.tryExclude(tx, name))
                assertEquals(emptySet<String>(), manifest.read(tx).readComplete().artifactNames)
            }
        }
    }

    /** @spec SPEC-428 Nr. 8 a) · K2, K3 erst nach Commit, Verlust bleibt nach einer neuen Bindung wirksam */
    @Test
    fun `eine andere Bindung gibt die alte Schreibsitzung nicht wieder frei`() {
        lateinit var binding: ModuleUse
        val tracked = object : ModuleUseStore by port {
            override fun bind(artifacts: Set<String>) = port.bind(artifacts).also { binding = it }
        }
        lateinit var session: ModuleWriteSession
        val probe = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
                this@ModuleRegistryTest.work.execute(scope) { tx ->
                    work(tx).also { if (scope == TransactionScope.Installation) assertUnavailable(session) }
                }
        }
        session = ModuleWriteSession(probe, tracked)
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout))
        val registry = ModuleRegistry(session, manifest, listOf(bound))
        database.faults.failNextCommit(TransactionFailed.Kind.OUTCOME_UNKNOWN)
        assertThrows<TransactionFailed> { registry.register() }
        assertUnavailable(session)
        work.execute(TransactionScope.Installation) { check(port.tryExclude(it, name)) }
        registry.start(registry.register()) {
            assertEquals(1, session.execute(TransactionScope.Tenant(tenant)) { 1 })
        }
        binding.close()
        port.bind(setOf(name)).use {
            assertUnavailable(session)
            check(session.lost)
            assertUnavailable(session)
        }
    }

    private fun assertUnavailable(session: ModuleWriteSession) {
        val failure = assertThrows<TransactionFailed> {
            session.execute(TransactionScope.Installation) { error("Facharbeit ohne Freigabe") }
        }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
    }

    /** @spec SPEC-428 Nr. 8 b), f) · K10 gesperrte Lesung, unbekannter Commit und wiederholtes Austragen */
    @Test
    fun `der Werkzeuglauf benötigt zusätzlich die belegte Leere unter Ausschluss und einen bestätigten Commit`() {
        registry(bound).use { it.register() }
        val manifest = MemoryInstallationManifestStore(declarations, listOf(layout), listOf(layout))
        var reads = 0
        val failing = object : ModuleUseStore by port {
            override fun provenEmpty(tx: Transaction, artifact: String): Boolean {
                check(port.provenEmpty(tx, artifact))
                manifest.write(tx).register(setOf("ruecknahme"))
                reads++
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
        }
        val tool = ModuleRegistry(work, manifest, listOf(bound), failing)
        assertEquals(Deregistration.IN_USE, tool.deregister(name))
        assertEquals(1, reads)
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
        val normal = registry(bound)
        val notices = mutableListOf<Pair<Level, String>>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                notices.add(record.level to java.text.MessageFormat.format(record.message, *record.parameters.orEmpty()))
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        val logger = Logger.getLogger(ModuleRegistry::class.java.name)
        logger.addHandler(handler)
        try {
            database.faults.failNextCommit(TransactionFailed.Kind.OUTCOME_UNKNOWN)
            val failure = assertThrows<TransactionFailed> { normal.deregister(name) }
            assertEquals(TransactionFailed.Kind.OUTCOME_UNKNOWN, failure.kind)
            assertEquals(emptyList<Pair<Level, String>>(), notices)
            repeat(2) { assertEquals(Deregistration.DEREGISTERED, normal.deregister(name)) }
            assertEquals(List(2) { Level.INFO to "Modul ausgetragen: $name" }, notices)
        } finally {
            logger.removeHandler(handler)
        }
    }

    private companion object {
        const val DIRECTORY = "blf_installation_module"
    }
}
