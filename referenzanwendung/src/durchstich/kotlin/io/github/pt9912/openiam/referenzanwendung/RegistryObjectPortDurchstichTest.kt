package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.engine.EngineObjectWriter
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der normale Objektport spricht die Registry-Datenbank und ihre produktiven Speicher an. */
@ExtendWith(ReferenzStartarchiv::class)
class RegistryObjectPortDurchstichTest {
    @TempDir
    lateinit var work: Path
    private val tenant = TenantId("registry-a")
    private val other = TenantId("registry-b")
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RegistryStoreTestTypes))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val context = SecurityContext(
        "registry-principal", "USER", "https://idp.example", tenant.value, null, setOf("registry-write"),
        Instant.EPOCH, UUID.randomUUID().toString(),
    )
    private val grants = listOf("object.create", "object.update", "object.read").map {
        Grant("registry-write", it, OBJECT)
    }

    @Test
    fun `ein unveraendertes Update haelt Thread und laufende Transaktion am Writer fest`() {
        val url = database("registry_writer_boundary")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            pseudonymKeys = MemoryPseudonymKeys(null),
        ).use { app ->
            tenants(app)
            val properties = mapOf("name" to TypedValue.Text("probe"))
            val created = app.commands.create(context, ObjectCreation("writer-boundary", OBJECT, properties))
            val writerPort = EngineObjectWriter(objects, CatalogView(registry::snapshot),
                OutboxEventWriter(PostgresOutboxStore()), { Instant.now() }, UUID::randomUUID, recalculation = null,
                standCauses = PostgresStandCauseStore(objects))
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

    /** @spec SPEC-440 Nr. 5 j) Eindeutigkeitsabweisung am Driving Port */
    @Test
    fun `Spalteneindeutigkeit am Driving Port lehnt Anlage und Aenderung mit Attributpfad ab`() {
        val url = database("registry_driving_unique")
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            pseudonymKeys = MemoryPseudonymKeys(null),
        ).use { app ->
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

    private fun database(name: String): String = installDerivedSchema(name, Referenzschema.registry(registry), work)

    private fun tenants(app: Basiskomposition) = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
        for (id in listOf(tenant, other)) app.tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
    }

    private companion object {
        const val OBJECT = "contract_object"
    }
}
