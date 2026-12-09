package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.engine.EngineObjectWriter
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.iam.types.provisioning.ProvisioningTypeModule
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der normale Objektport spricht die Registry-Datenbank und ihre produktiven Speicher an. */
class RegistryObjectPortDurchstichTest {
    @TempDir
    lateinit var work: Path
    private val tenant = TenantId("registry-a")
    private val other = TenantId("registry-b")
    private val registry = TypeRegistry.register(listOf(RegistryStoreTestTypes, ManagedProbeTypes))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val context = SecurityContext(
        "registry-principal", "USER", "https://idp.example", tenant.value, null, setOf("registry-write"),
        Instant.EPOCH, UUID.randomUUID().toString(),
    )
    private val grants = listOf(OBJECT, MANAGED).flatMap { type ->
        listOf("object.create", "object.update", "object.read").map { Grant("registry-write", it, type) }
    }

    @Test
    fun `Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung`() {
        val accountRegistry = Basiskomposition.registry(listOf(ProvisioningTypeModule()))
        val error = assertThrows<InitializationFailed> {
            Basiskomposition({ error("Startprüfung vor PostgreSQL") }, registry = accountRegistry)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, error.code)
        assertEquals("DerivedEffectGuard", error.port)
    }

    @Test
    fun `portabler Zustand und Zeitgrenze laufen vom Objektport durch Live und Historie und zur Gleichheitsseite`() {
        val url = database("registry_port_roundtrip")
        val initial = values()
        val micro = Instant.parse("2026-03-05T07:00:00.123456Z")
        val canonical = initial + ("scheduledAt" to ObjectValue.DateTime(micro))
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            val result = app.commands.create(context, ObjectCreation("create-native", OBJECT, initial))
            val v1 = app.queries.get(context, OBJECT, result.objectId)
            assertEquals(canonical, v1.properties)
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertEquals(OBJECT, objects.typeOf(tx, tenant, v1.id))
                for (attribute in listOf("amount", "dueDate", "scheduledAt")) {
                    val matches = objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN,
                        listOf(initial.getValue(attribute)), null, 2)
                    assertEquals(listOf(v1.id), matches.map { it.id })
                    assertTrue(objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN,
                        listOf(initial.getValue(attribute)), v1.id, 2).isEmpty())
                }
                assertEquals(listOf(v1), objects.versions(tx, tenant, OBJECT, v1.id))
                val v2 = v1.copy(version = 2, properties = v1.properties + ("summary" to UndeterminedValue) +
                    ("email" to PseudonymizedValue("T1.bound-form")))
                assertTrue(objects.update(tx, tenant, v2, 1))
                val v3 = v2.copy(version = 3, properties = v2.properties + ("summary" to TypedValue.Text("bestimmt")))
                assertTrue(objects.update(tx, tenant, v3, 2))
                assertEquals(listOf(v1, v2, v3), objects.versions(tx, tenant, OBJECT, v1.id))
                assertEquals(v3, objects.find(tx, tenant, OBJECT, v1.id, false))
            }
            app.unitOfWork.execute(TransactionScope.Tenant(other)) { tx -> assertNull(objects.typeOf(tx, other, v1.id)) }
            assertHistoryShape(url, v1.id)
        }
    }

    @Test
    fun `ein unveraendertes Update haelt Thread und laufende Transaktion am Writer fest`() {
        val url = database("registry_writer_boundary")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            val properties = mapOf("name" to TypedValue.Text("probe"))
            val created = app.commands.create(context, ObjectCreation("writer-boundary", OBJECT, properties))
            val writerPort = EngineObjectWriter(objects, CatalogView(registry::snapshot),
                OutboxEventWriter(PostgresOutboxStore()), { Instant.now() }, UUID::randomUUID, recalculation = null)
            val actor = ActorRecord(context.issuer, context.principalId)
            val writeContext = WriteContext(tenant, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor)),
                listOf(actor), context.correlationId, WritePath.OBJECT_COMMAND, WriteValidations.APPLY)
            val changes = listOf(ObjectWriteChange.Update(OBJECT, created.objectId, created.version, null, properties))
            val scope = TransactionScope.Tenant(tenant)
            val counter = PostgresCounterStore()
            fun open(tx: Transaction): WriteHandle {
                counter.lock(tx, tenant, CounterKey.Rights, writerPort.prepare(tx, tenant, changes))
                return writerPort.open(tx, writeContext, changes)
            }

            app.unitOfWork.execute(scope) { tx ->
                val handle = open(tx)
                Executors.newSingleThreadExecutor().use { executor ->
                    val foreign = executor.submit(Callable { runCatching { writerPort.apply(handle) }.exceptionOrNull() })
                    assertTrue(foreign.get(5, TimeUnit.SECONDS) is IllegalArgumentException)
                }
                assertEquals(false, writerPort.apply(handle).results.single().changed)
            }
            val ended = app.unitOfWork.execute(scope, ::open)
            val closed = assertThrows<IllegalStateException> { writerPort.apply(ended) }
            assertEquals("die Transaktion ist beendet", closed.message)
            assertEquals(created.version, app.queries.get(context, OBJECT, created.objectId).version)
        }
    }

    @Test
    fun `der Objektport zählt Codepunkte vor der verlustfreien Textablage`() {
        val url = database("registry_text_size")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            for ((name, value) in listOf("nullzeichen" to "\u0000", "zeichen" to "😀")) {
                val properties = mapOf("name" to TypedValue.Text(name), "glyph" to TypedValue.Text(value))
                val result = app.commands.create(context, ObjectCreation(name, OBJECT, properties))
                assertEquals(TypedValue.Text(value), app.queries.get(context, OBJECT, result.objectId).properties["glyph"])
            }
            val tooLong = mapOf("name" to TypedValue.Text("zu-lang"), "glyph" to TypedValue.Text("😀\u0000"))
            val denied = assertThrows<BlfException> { app.commands.create(context, ObjectCreation("zu-lang", OBJECT, tooLong)) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, denied.code)
            val replacement = ObjectCreation("surrogat-replay", OBJECT,
                mapOf("name" to TypedValue.Text("surrogat-replay"), "glyph" to TypedValue.Text("?")))
            app.commands.create(context, replacement)
            val malformed = replacement.copy(properties = replacement.properties + ("glyph" to TypedValue.Text("\uD800")))
            val fresh = assertThrows<BlfException> { app.commands.create(context, malformed.copy(commandId = "surrogat")) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, fresh.code)
            val replay = assertThrows<BlfException> { app.commands.create(context, malformed) }
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, replay.code)
        }
    }

    @Test
    fun `verwalteter Typ weist direkte Befehle nach Berechtigung vor Version und Schema ab`() {
        val url = database("registry_managed_boundary")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            val managed = managed()
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> objects.insert(tx, tenant, managed) }
            val inaccessible = context.copy(permissions = emptySet())
            val create = ObjectCreation("managed-create", MANAGED, managed.properties)
            val stale = ObjectUpdate("managed-update", MANAGED, managed.id, 0,
                mapOf("externalId" to TypedValue.Text("changed")))
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { app.commands.create(inaccessible, create) }.code)
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { app.commands.update(inaccessible, stale) }.code)
            assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
                assertThrows<BlfException> { app.commands.create(context, create.copy(properties = emptyMap())) }.code)
            assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
                assertThrows<BlfException> { app.commands.update(context, stale) }.code)
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertEquals(managed, objects.find(tx, tenant, MANAGED, managed.id, false))
                assertEquals(listOf(managed), objects.versions(tx, tenant, MANAGED, managed.id))
                assertEquals(1, objects.page(tx, tenant, MANAGED, null, 20).size)
            }
            assertManagedAudit(url)
        }
    }

    @Test
    fun `LIST vergleicht Elemente in Reihenfolge und bewahrt Nullzeichen und gewoehnliche Markertexte`() {
        val url = database("registry_list_comparison")
        val nullText = ObjectValue.TextList(listOf("a\u0000b", "\u0000\u0000"))
        val markerText = ObjectValue.TextList(listOf("""{"textParts":["a","b"]}""", "\u0000\u0000"))
        val numbers = ObjectValue.IntegerList(listOf(8L, 3L))
        val empty = ObjectValue.TextList(emptyList())
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            val first = app.commands.create(context, listObject("list-one", nullText, numbers)).objectId
            val second = app.commands.create(context, listObject("list-two", markerText)).objectId
            val third = app.commands.create(context, listObject("list-three", empty)).objectId
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertEquals(listOf(first), columnIds(tx, "labels", nullText))
                assertEquals(listOf(second), columnIds(tx, "labels", markerText))
                assertEquals(listOf(third), columnIds(tx, "labels", empty))
                assertEquals(listOf(first), columnIds(tx, "numbers", numbers))
                assertTrue(columnIds(tx, "labels", ObjectValue.TextList(nullText.values.reversed())).isEmpty())
                assertTrue(columnIds(tx, "numbers", ObjectValue.IntegerList(numbers.values.reversed())).isEmpty())
                assertEquals(nullText, objects.versions(tx, tenant, OBJECT, first).single().properties["labels"])
                assertEquals(markerText, objects.versions(tx, tenant, OBJECT, second).single().properties["labels"])
                assertEquals(nullText, objects.find(tx, tenant, OBJECT, first, false)?.properties?.get("labels"))
                assertEquals(markerText, objects.find(tx, tenant, OBJECT, second, false)?.properties?.get("labels"))
            }
        }
    }

    @Test
    fun `Spalteneindeutigkeit am Driving Port lehnt Anlage und Aenderung mit Attributpfad ab`() {
        val url = database("registry_driving_unique")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            fun creation(id: String, code: String) = ObjectCreation(id, OBJECT,
                mapOf("name" to TypedValue.Text(id), "code" to TypedValue.Text(code)))
            app.commands.create(context, creation("first", "vergeben"))
            val second = app.commands.create(context, creation("second", "anderer"))
            val committed = app.queries.get(context, OBJECT, second.objectId)
            val duplicate = assertThrows<BlfException> { app.commands.create(context, creation("third", "vergeben")) }
            val update = assertThrows<BlfException> {
                app.commands.update(context, ObjectUpdate("dup-update", OBJECT, second.objectId, 1,
                    mapOf("code" to TypedValue.Text("vergeben"))))
            }
            for (failure in listOf(duplicate, update)) {
                assertEquals(ErrorCode.UNIQUENESS_VIOLATED, failure.code)
                assertEquals("properties.code", failure.message)
            }
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertEquals(2, objects.page(tx, tenant, OBJECT, null, 10).size)
                assertEquals(listOf(committed), objects.versions(tx, tenant, OBJECT, second.objectId))
            }
            assertEquals(committed, app.queries.get(context, OBJECT, second.objectId))
        }
    }

    private fun listObject(id: String, text: ObjectValue.TextList, numbers: ObjectValue.IntegerList? = null) =
        ObjectCreation(id, OBJECT, buildMap {
            put("name", TypedValue.Text(id))
            put("labels", text)
            numbers?.let { put("numbers", it) }
        })

    private fun columnIds(tx: Transaction, attribute: String, value: ObjectValue): List<UUID> =
        objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN, listOf(value), null, 10).map { it.id }

    @Test
    fun `eine innerhalb desselben Mandanten mehrdeutige Objektkennung meldet einen Integritaetsfehler`() {
        val url = database("registry_type_of_corrupt")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            tenants(app)
            val id = UUID.randomUUID()
            val left = ObjectInstance(tenant, id, OBJECT, "v", 1, mapOf("name" to TypedValue.Text("eins")))
            val right = ObjectInstance(tenant, id, "contract_other_object", "v", 1, emptyMap())
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                objects.insert(tx, tenant, left)
                objects.insert(tx, tenant, right)
            }
            val failure = assertThrows<IllegalStateException> {
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> objects.typeOf(tx, tenant, id) }
            }
            assertEquals("Objektkennung ist im Mandanten mehrdeutig", failure.message)
        }
    }

    private fun values(): Map<String, ObjectValue> = mapOf(
        "name" to TypedValue.Text("Gerät"),
        "active" to TypedValue.Bool(true),
        "count" to TypedValue.Integer(42),
        "amount" to ObjectValue.Decimal(BigDecimal("7.40")),
        "dueDate" to ObjectValue.Date(LocalDate.of(2026, 3, 4)),
        "scheduledAt" to ObjectValue.DateTime(Instant.parse("2026-03-05T07:00:00.123456789Z")),
        "category" to TypedValue.Text("FIXED"),
        "tag" to TypedValue.Text("00000000-0000-0000-0000-000000000022"),
        "labels" to ObjectValue.TextList(listOf("eins", "zwei")),
        "numbers" to ObjectValue.IntegerList(emptyList()),
    )

    private fun managed() = ObjectInstance(tenant, UUID.randomUUID(), MANAGED,
        checkNotNull(registry.snapshot(MANAGED)).version, 1, mapOf(
            "targetId" to TypedValue.Text("target"), "externalId" to TypedValue.Text("unchanged"),
            "state" to TypedValue.Text("ACTIVE"), "serviceAccount" to TypedValue.Bool(false),
        ))

    private fun database(name: String): String = installDerivedSchema(name, Referenzschema.registry(registry), work)

    private fun tenants(app: Basiskomposition) = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
        for (id in listOf(tenant, other)) app.tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
    }

    private fun assertHistoryShape(url: String, id: UUID) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("SELECT state FROM obj_contract_object_history WHERE tenant_id = ? AND id = ? ORDER BY version")
            .use {
                it.setString(1, tenant.value)
                it.setObject(2, id)
                it.executeQuery().use { rows ->
                    val states = buildList { while (rows.next()) add(JsonReader.read(rows.getString(1)) as Map<*, *>) }
                    assertEquals(3, states.size)
                    assertTrue("summary" !in states[0])
                    assertEquals(mapOf("undetermined" to true), states[1]["summary"])
                    assertEquals("bestimmt", states[2]["summary"])
                    assertEquals("T1.bound-form", states[1]["email"])
                    assertTrue("dueDate" in states[0] && "a_duedate" !in states[0])
                    assertEquals(emptyList<Long>(), states[0]["numbers"])
                }
            }
    }

    private fun assertManagedAudit(url: String) = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery(
                "SELECT action, outcome, reason_code FROM blf_audit WHERE reason_code = 'MANAGED_TYPE_WRITE_REJECTED' " +
                    "ORDER BY sequence",
            ).use { rows ->
                assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE"), buildList {
                    while (rows.next()) {
                        assertEquals("REJECTED", rows.getString(2))
                        assertEquals("MANAGED_TYPE_WRITE_REJECTED", rows.getString(3))
                        add(rows.getString(1))
                    }
                })
            }
            for (table in listOf("blf_outbox", "iam_provisioning_order", "rel_managed_probe_relation")) {
                statement.executeQuery("SELECT count(*) FROM $table").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(0, rows.getInt(1))
                }
            }
        }
    }

    private companion object {
        const val OBJECT = "contract_object"
    }
}

private const val MANAGED = "managed_probe"

private object ManagedProbeTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(ManagedProbe::class.java)
}

@ObjectType(MANAGED)
@Managed
@Relation(id = "managed_probe_relation", target = "contract_object", min = 0)
private data class ManagedProbe(val targetId: String, val externalId: String, val state: String, val serviceAccount: Boolean)
