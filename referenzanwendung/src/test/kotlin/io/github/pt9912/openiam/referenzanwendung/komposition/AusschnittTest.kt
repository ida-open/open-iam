package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.komposition.Datenhaltung
import io.github.pt9912.openiam.referenzanwendung.komposition.Mutationsbeitraege
import io.github.pt9912.openiam.referenzanwendung.komposition.Objektbeitraege
import io.github.pt9912.openiam.referenzanwendung.komposition.Objekte
import io.github.pt9912.openiam.referenzanwendung.komposition.Objekteinstellungen
import io.github.pt9912.openiam.referenzanwendung.komposition.Objektspeicher
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import io.github.pt9912.openiam.referenzanwendung.komposition.Regelkatalog
import io.github.pt9912.openiam.referenzanwendung.komposition.Regelstufe
import io.github.pt9912.openiam.referenzanwendung.komposition.WorkerBinding
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Umfang und Lebenslauf des [Ausschnitt]s ohne und mit Objekten an einem Tabellenbestand im Speicher. */
class AusschnittTest {
    /**
     * Bau, Start, Übernahme, Schemaabfrage, Ende und die Tabellenzuordnung für die Bereitstellung laufen in einem
     * Klassenlader, der die volle Komposition und die Klassen für Prozesse, Ablage, Identität, Zugriff und
     * Provisionierung abweist. Kein solcher Name wird verlangt. Ein zweiter Lauf legt mit dem Teil Objekte an, ändert,
     * rechnet und löscht.
     */
    @Test
    fun `der Ausschnitt lädt keine Klasse der übrigen Teile`() {
        for (type in listOf(Lebenslauf::class.java, Objektlauf::class.java)) {
            val loader = Ausschlusslader(AusschnittTest::class.java.classLoader)
            val run = loader.loadClass(type.name).getDeclaredConstructor().newInstance() as Runnable

            val outcome = runCatching { run.run() }

            assertEquals(emptyList<String>(), loader.rejected.toList())
            outcome.getOrThrow()
            assertTrue(Datenhaltung::class.java.name in loader.defined)
            assertTrue(Regelkatalog::class.java.name in loader.defined)
            assertEquals(type == Objektlauf::class.java, Objekte::class.java.name in loader.defined)
        }
    }

    /** Auch ein Feld oder eine Signatur eines Bausteins nennt keinen der übrigen Teile. */
    @Test
    fun `die Klassendateien der Bausteine nennen keinen der übrigen Teile`() {
        val files = listOf(
            Datenhaltung::class.java, Regelkatalog::class.java, Objektspeicher::class.java, Objekteinstellungen::class.java,
            Objektbeitraege::class.java, Objekte::class.java, WorkerBinding::class.java,
        ).flatMap { type ->
            val own = Path.of(checkNotNull(type.getResource("${type.simpleName}.class")).toURI())
            Files.list(own.parent).use { all ->
                all.filter { it.fileName.toString().matches(Regex("${type.simpleName}(Kt)?(\\$.*)?\\.class")) }.toList()
            }
        }
        assertTrue(files.size > 7, "innere Klassen fehlen: $files")

        for (file in files) {
            val content = Files.readString(file, Charsets.ISO_8859_1)
            assertEquals(emptyList<String>(), FOREIGN.filter { it in content }, file.fileName.toString())
        }
    }

    @Test
    fun `der Ausschnitt ist allein zwischen Start und Ende bereit`() {
        Lebenslauf().run()
    }

    @Test
    fun `ohne weitere Teile gelingen Anlage Änderung Neuberechnung und Löschung`() {
        Objektlauf().run()
    }

    /** Der Beitrag läuft vor dem Bau der Objektkomponente; Planung und Auswertung halten die übergebenen Regelstände. */
    @Test
    fun `ein Beitrag erhält die Regelstände der Planung und der Auswertung`() {
        val stages = mutableListOf<Regelstufe>()
        val called = mutableListOf<String>()
        val part = Objektteil(
            RecalculationRunner.RECALCULATION_CLAIM_SIZE, RuleActivationWork.DEFAULT_GROUP_SIZE, RuntimeBinding(),
        ) {
            Objektbeitraege(mutation = { stage ->
                stages += stage
                Mutationsbeitraege(listOf(MutationParticipant { _, _, changes -> called += changes.single().after.typeId }))
            })
        }
        Objektlauf().start(part).use { app ->
            app.commands.create(Objektlauf.CALLER, ObjectCreation("anlage", Objektlauf.TYPE, emptyMap()))

            assertEquals(listOf(Objektlauf.TYPE), called)
            val stage = stages.single()
            assertSame(stage.events, part.objekte.events)
            for (holder in listOf(part.objekte.evaluation, part.objekte.scheduler)) {
                val held = holder.javaClass.declaredFields.single { it.type == RuleStands::class.java }
                held.isAccessible = true
                assertSame(stage.stands, held.get(holder), holder.javaClass.simpleName)
            }
        }
    }

    /** Ohne den Typ `role` entscheidet das aktive Modell: Es erlaubt die Anlage allein mit der Berechtigung `anlegen`. */
    @Test
    fun `mit Mandantenmodell entscheidet das aktive Modell über die Anlage`() {
        val subject = Objektlauf(tenantModel = true)
        subject.start(Objektteil()).use { app ->
            subject.activate(app, MODEL)
            val create = { permission: String, command: String ->
                app.commands.create(Objektlauf.caller(permission), ObjectCreation(command, Objektlauf.TYPE, emptyMap()))
            }
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { create("iam-admin", "ohne") }.code)
            assertEquals(1L, create("anlegen", "mit").version)
        }
    }

    @Test
    fun `ein gescheiterter Start gibt die Laufzeit nicht frei und hält ihre Bindung`() {
        val port = RuntimeBinding()
        val start = { connections: () -> java.sql.Connection ->
            objektausschnitt(Grundlage(connections), Objektteil(runtime = port))
        }
        val failure = assertThrows<RuntimeException> { start { error("kein Zugriff") } }
        assertEquals("kein Zugriff", failure.message)
        val ask = { port.analyzeDependencies(Objektlauf.CALLER, DependencyRequest(TenantId("ausschnitt"), "frage")) }
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { ask() }.code)
        val second = assertThrows<IllegalStateException> { start { error("Datenzugriff") } }
        assertNotEquals("Datenzugriff", second.message)
    }

    @Test
    fun `der Zugriff auf ein nicht gewähltes Teil endet mit dessen Namen`() {
        val registry = Referenzwerte.registry()
        val database = TabellenDatenbank(Referenzschema.registry(registry).toByteArray())
        Ausschnitt(Grundlage(database::open, registry, persistence = PersistenceSettings(connections = 1))).start().use { app ->
            val failure = assertThrows<IllegalStateException> { app.commands }
            assertEquals("Teil Objekte gehört nicht zu dieser Anwendung", failure.message)
            val processes = assertThrows<IllegalStateException> { app.processes }
            assertEquals("Teil Prozesse gehört nicht zu dieser Anwendung", processes.message)
        }
    }

    /** Übernahme einer leeren Liste und Schemaabfrage vor dem Start, danach und nach dem Ende, Tabellenzuordnung. */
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
            val app = Ausschnitt(Grundlage(
                ::open, Referenzwerte.registry(), listOf(Grant("iam-admin", "schema.read", typeId = null)),
                persistence = PersistenceSettings(connections = 1),
            ))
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

    /** Anlage, Änderung, Neuberechnung und Löschung mit dem Teil Objekte allein. */
    class Objektlauf(private val tenantModel: Boolean = false) : Runnable {
        constructor() : this(false)

        private val registry = TypeRegistry.register("referenzanwendung", listOf(ProbeTypes))
        private val database = TabellenDatenbank(Referenzschema.registry(registry).toByteArray())
        private val tenant = TenantId(TENANT)

        fun start(part: Objektteil): Ausschnitt {
            val grants = Referenzwerte.GRANTS + listOf("object.create", "object.read", "object.update", "object.delete")
                .map { Grant("iam-admin", it, TYPE) }
            val app = objektausschnitt(
                Grundlage(
                    database::open, registry, grants, tenantModel = tenantModel,
                    persistence = PersistenceSettings(connections = 1),
                ), part,
            )
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            return app
        }

        override fun run() = start(Objektteil()).use { app ->
            activate(app, COPY)
            val name = mapOf("name" to TypedValue.Text("Ada"))
            val created = app.commands.create(CALLER, ObjectCreation("anlage", TYPE, name))
            recalculate(app)
            assertEquals(TypedValue.Text("Ada"), stored(app, created.objectId)["copy"])
            val changed = app.commands.update(CALLER, ObjectUpdate(
                "aenderung", TYPE, created.objectId, 2, mapOf("name" to TypedValue.Text("Grace")),
            ))
            recalculate(app)
            assertEquals(TypedValue.Text("Grace"), stored(app, created.objectId)["copy"])
            app.commands.delete(CALLER, ObjectDeletion("loeschung", TYPE, created.objectId, changed.version + 1))
            assertEquals(emptyList<Any>(), database.rows("obj_$TYPE"))
            val events = database.rows("blf_outbox").map { it["type"] }.toSet()
            assertEquals(setOf("ObjectChanged.v2"), events)
        }

        fun activate(app: Aufbau, content: String) {
            val keys = ausschnittFreigabe()
            app.allowlistPort.apply(TransactionScope.Tenant(tenant), keys.eintraege)
            val file = content.toByteArray()
            val stand = app.rules.submit(CALLER, file, keys.nachweis(tenant, file)).stand
            app.rules.activate(CALLER, stand.packageId, stand.version, stand.digest)
        }

        private fun recalculate(app: Aufbau) {
            val job = checkNotNull(app.recalculation.claim(tenant)).single()
            assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
        }

        private fun stored(app: Aufbau, id: UUID) = app.queries.get(CALLER, TYPE, id).properties

        companion object {
            const val TYPE = "ausschnitt_probe"
            private const val TENANT = "ausschnitt-objekte"
            private const val COPY = """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["$TYPE"],
                "rules":[{"ruleId":"copy","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"copy","value":{"op":"attr","source":"resource","name":"name"}}}]}"""
            val CALLER = caller("iam-admin")

            fun caller(permission: String) = SecurityContext(
                principalId = "admin", principalType = "USER", issuer = "https://idp.example", tenantId = TENANT,
                identityId = null, permissions = setOf(permission), authenticatedAt = Instant.EPOCH,
                correlationId = UUID(0, 1).toString(),
            )
        }
    }

    object ProbeTypes : TypeModuleProvider {
        override val types = listOf(Probe::class.java)
    }

    @ObjectType(Objektlauf.TYPE)
    data class Probe(val name: String?, @Calculated val copy: String?)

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
        /** Modell mit einer Regel: `object.create` verlangt `anlegen` in den Berechtigungen des Aufrufs. */
        const val MODEL = """{"formatVersion":"1","packageId":"modell","version":"1","policyModel":{
            "protectedAttributes":[],"rules":[{"ruleId":"anlage","effect":"ALLOWANCE","actions":["object.create"],
            "resource":{"typeId":"${Objektlauf.TYPE}"},"condition":{"op":"containsItem","args":[
            {"op":"attr","source":"call","name":"permissions"},{"op":"literal","type":"TEXT","value":"anlegen"}]}}],
            "testCases":[{"caseId":"anlage","expected":"ALLOW","state":{"identities":[],"principals":[],"relations":[],
            "roles":[],"records":[],"objects":[{"typeId":"${Objektlauf.TYPE}",
            "objectId":"00000000-0000-0000-0000-000000000850","attributes":{},"undetermined":[]}]},
            "request":{"principal":{"issuer":"https://idp.example","principalId":"admin"},"action":"object.create",
            "resource":{"typeId":"${Objektlauf.TYPE}","objectId":"00000000-0000-0000-0000-000000000850","kind":"OBJECT"}},
            "call":{"time":"2026-01-01T00:00:00Z","permissions":["anlegen"]}}]}}"""
        private const val BASE = "io/github/pt9912/openiam/"
        val FOREIGN = listOf(
            "referenzanwendung/Basiskomposition", "blf/process/", "blf/archive/", "iam/api/", "iam/identity/",
            "iam/access/", "iam/provisioning/", "iam/connector/",
        ).map { BASE + it }
    }
}
