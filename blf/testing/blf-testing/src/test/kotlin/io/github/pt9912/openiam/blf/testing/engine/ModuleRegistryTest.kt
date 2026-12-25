package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.engine.Deregistration
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.ModuleParticipant
import io.github.pt9912.openiam.blf.engine.requireParticipantPorts

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortPlan
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ModuleRegistryTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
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
        val registry = ModuleRegistry(work, manifest, listOf(module))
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
        val registry = ModuleRegistry(transaction, manifest, listOf(bound))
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
            listOfNotNull(module))

    /** @spec SPEC-428 Nr. 8 Das Verzeichnis überlebt den Neustart und das Austragen verlangt das Modul. */
    @Test
    fun `Mehrere Replikate erhalten den Eintrag bis zum Austragen durch die gebundene Komposition`() {
        val full = registry(bound)
        full.register()
        registry(bound).register()
        val smaller = registry()
        smaller.register()
        assertEquals(ModuleBinding.Complete, full.deletionBinding())
        assertEquals(Deregistration.IN_USE, smaller.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), smaller.deletionBinding())
        assertEquals(Deregistration.DEREGISTERED, full.deregister(name))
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

    /** @spec SPEC-428 Nr. 8 b) Eine belegte Modultabelle eines anderen Mandanten hält den Eintrag. */
    @Test
    fun `Ein Datensatz im zweiten Mandanten erhält den Eintrag`() {
        val full = registry(bound)
        full.register()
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
        assertEquals(Deregistration.DEREGISTERED, full.deregister(name))
        assertEquals(ModuleBinding.Complete, registry().deletionBinding())
    }

    /** @spec SPEC-428 Nr. 8 b) Eine fehlgeschlagene Tabellenprüfung erhält den Eintrag. */
    @Test
    fun `Der Werkzeuglauf verlangt einen vollständigen Leerheitsnachweis`() {
        val unreadable = CurrentModuleLayout(name, "unlesbar", listOf(snapshot))
        val full = registry(InstallationModule(unreadable), provisioned = listOf(unreadable))
        full.register()
        assertEquals(Deregistration.IN_USE, full.deregister(name))
        assertEquals(ModuleBinding.Missing(setOf(name)), registry().deletionBinding())
    }
}
