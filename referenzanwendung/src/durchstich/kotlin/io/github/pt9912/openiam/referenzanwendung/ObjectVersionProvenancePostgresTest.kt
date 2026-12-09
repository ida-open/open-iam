package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessBranchProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.komposition.Basiskomposition
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Versionsursachen in registrierter und Legacy-Historie, einschließlich Ausfall und Bestandsmigration. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ObjectVersionProvenancePostgresTest {
    private val registry = Basiskomposition.registry(listOf(RegistryStoreTestTypes))
    private val store = PostgresRegisteredObjectStore(registry.snapshots)
    private val outbox = PostgresOutboxStore()
    private lateinit var url: String
    private val snapshot = checkNotNull(registry.snapshot(TYPE))

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("provenance_probe", Referenzschema.registry(registry), work)
    }

    @Test
    fun `Objektport bindet die genaue Ereignisherkunft und behält sie nach Outbox-Bereinigung`() {
        val tenant = TenantId("version-writer")
        val createdBy = caller(tenant, "create", "author")
        val updatedBy = caller(tenant, "update", "editor")
        val rejectedBy = caller(tenant, "abort", "editor")
        val fail = AtomicBoolean()
        val grants = listOf("object.create", "object.update", "object.delete").map { Grant("writer", it, TYPE) }
        Basiskomposition(::connection, grants = grants, registry = registry, clock = { NOW },
            furtherParticipants = listOf(MutationParticipant { _, _, _ ->
                if (fail.get()) error("Abbruch nach der Versionsschreibung")
            }),
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) {
                app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW))
            }
            val id = app.commands.create(createdBy, ObjectCreation("create", TYPE, properties("first"))).objectId
            assertEquals(2L, app.commands.update(updatedBy, ObjectUpdate("update", TYPE, id, 1, properties("second"))).version)
            assertEquals(2L, app.commands.update(updatedBy, ObjectUpdate("same", TYPE, id, 2, properties("second"))).version)
            val versions = versions(tenant, id)
            val events = events(tenant, id)
            assertEquals(listOf(1L, 2L), versions.map { it.instance.version })
            assertEquals(2, events.size)
            assertWriterProvenance(versions[0], events.single { it.version() == 1L }, createdBy)
            assertWriterProvenance(versions[1], events.single { it.version() == 2L }, updatedBy)

            fail.set(true)
            assertThrows<IllegalStateException> {
                app.commands.update(rejectedBy, ObjectUpdate("abort", TYPE, id, 2, properties("aborted")))
            }
            fail.set(false)
            assertEquals(versions, versions(tenant, id))
            assertEquals(events.map { it.eventId }, events(tenant, id).map { it.eventId })

            val unit = unit()
            unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                events.forEach { assertTrue(outbox.markSent(tx, tenant, it.eventId, NOW)) }
                assertEquals(2, outbox.purgeSent(tx, tenant, NOW.plusSeconds(1), 10))
                events.forEach { assertNull(outbox.trace(tx, tenant, it.eventId)) }
            }
            assertTrue(events(tenant, id).isEmpty())
            assertEquals(versions, versions(tenant, id))
            app.commands.delete(updatedBy, ObjectDeletion("delete", TYPE, id, 2))
            assertTrue(versions(tenant, id).isEmpty())
        }
    }

    @Test
    fun `Beleg bleibt transaktionsgebunden und der Bereich unterscheidet Lücke Altversion und fremde Kennung`() {
        val tenant = TenantId("version-tenant")
        val other = TenantId("version-other")
        val unit = unit()
        val id = UUID.randomUUID()
        val form = PseudonymizedValue("D1.current.opaque")
        val old = ObjectInstance(tenant, id, TYPE, snapshot.version, 1, properties("old"))
        val next = old.copy(version = 3, properties = old.properties + ("phone" to form))
        val proof = processProvenance(old)
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.insert(tx, tenant, old) }

        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.record(tx, tenant, TYPE, id, 1, proof) }
        }
        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.record(tx, tenant, TYPE, id, 2, proof) }
        }
        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertTrue(store.update(tx, tenant, next, 1))
                store.record(tx, tenant, TYPE, id, 3, proof)
                store.record(tx, tenant, TYPE, id, 3, proof)
            }
        }
        assertEquals(listOf(ObjectVersionWithProvenance(old, null)), versions(tenant, id))

        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertThrows<ScopeViolation> { store.read(tx, other, TYPE, id, 0, 9) }
            assertThrows<ScopeViolation> { store.record(tx, other, TYPE, id, 1, proof) }
            assertTrue(store.update(tx, tenant, next, 1))
            store.record(tx, tenant, TYPE, id, 3, proof)
            assertEquals(listOf(old, next), store.versions(tx, tenant, TYPE, id))
            assertTrue(store.read(tx, tenant, TYPE, id, 2, 2).isEmpty())
            assertEquals(listOf(ObjectVersionWithProvenance(next, proof)), store.read(tx, tenant, TYPE, id, 2, 3))
        }
        unit.execute(TransactionScope.Tenant(other)) { tx ->
            store.insert(tx, other, old.copy(tenantId = other))
        }
        assertEquals(listOf(ObjectVersionWithProvenance(old.copy(tenantId = other), null)), versions(other, id))
        assertEquals(listOf(ObjectVersionWithProvenance(old, null), ObjectVersionWithProvenance(next, proof)),
            versions(tenant, id))
        assertProtectedHistory(tenant, id, form, proof)
        unit.execute(TransactionScope.Installation) { tx -> assertEquals(1, store.eraseTenant(tx, tenant, 10)) }
        assertTrue(versions(tenant, id).isEmpty())
        assertEquals(1, versions(other, id).size)
    }

    @Test
    fun `neutral erzeugtes Upgrade belässt beleglose Historie und Lesefehler liefert keine Abwesenheit`(@TempDir work: Path) {
        val names = setOf("obj_contract_object", "obj_contract_object_history")
        val allTables = Referenzschema.registry(registry).toByteArray()
        val original = allTables.decodeToString().replace("      provenance: { type: json }\n", "").encodeToByteArray()
        assertFalse(allTables.contentEquals(original))
        val migration = generatePostgresMigration(Files.createDirectory(work.resolve("migration")),
            schemaTables(original, names), schemaTables(allTables, names)).first
        val old = generatePostgresDdl(Files.createDirectory(work.resolve("old")), original)
        val exampleUrl = installProbeDdl("provenance_upgrade", old)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(exampleUrl) }
        val tenant = TenantId("version-before-upgrade")
        val scope = TransactionScope.Tenant(tenant)
        val id = UUID.randomUUID()
        val first = ObjectInstance(tenant, id, TYPE, snapshot.version, 1, properties("old"))
        unit.execute(scope) { tx -> store.insert(tx, tenant, first) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, assertThrows<TransactionFailed> {
            unit.execute(scope) { tx -> store.read(tx, tenant, TYPE, id, 1, 1) }
        }.kind)
        DriverManager.getConnection(exampleUrl).use { db -> db.createStatement().use { it.execute(migration) } }
        unit.execute(scope) { tx ->
            assertEquals(listOf(first), store.versions(tx, tenant, TYPE, id))
            assertEquals(listOf(ObjectVersionWithProvenance(first, null)), store.read(tx, tenant, TYPE, id, 1, 1))
            val second = first.copy(version = 2)
            assertTrue(store.update(tx, tenant, second, 1))
            store.record(tx, tenant, TYPE, id, 2, processProvenance(first))
        }
        unit.execute(scope) { tx ->
            assertEquals(processProvenance(first), store.read(tx, tenant, TYPE, id, 2, 2).single().provenance)
        }
    }

    @Test
    fun `Legacy-Bindung liest den Beleg getrennt von den Objektattributen`() {
        val legacy = PostgresObjectStore()
        val unit = PostgresUnitOfWork { DriverManager.getConnection(System.getProperty("openiam.durchstich.jdbcUrl")) }
        val tenant = TenantId("version-legacy")
        val first = ObjectInstance(tenant, UUID.randomUUID(), "identity", "legacy", 1, emptyMap())
        val proof = processProvenance(first)
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            legacy.insert(tx, tenant, first)
            legacy.record(tx, tenant, first.typeId, first.id, 1, proof)
        }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(first), legacy.versions(tx, tenant, first.typeId, first.id))
            assertEquals(listOf(ObjectVersionWithProvenance(first, proof)),
                legacy.read(tx, tenant, first.typeId, first.id, 1, 1))
            assertTrue(legacy.delete(tx, tenant, first.typeId, first.id, 1))
            assertTrue(legacy.read(tx, tenant, first.typeId, first.id, 1, 1).isEmpty())
        }
    }

    private fun assertWriterProvenance(
        version: ObjectVersionWithProvenance, event: OutboxEntry, context: SecurityContext,
    ) {
        val body = JsonReader.read(event.body.decodeToString()) as Map<*, *>
        assertEquals(context.correlationId, body["correlationId"])
        val proof = checkNotNull(version.provenance)
        assertEquals(ObjectVersionEvent(event.eventId, event.occurredAt, context.correlationId), proof.objectEvent)
        assertEquals(event.causes, proof.causes)
        assertEquals(setOf(ActorRecord(context.issuer, context.principalId)), proof.causes.actors)
        assertNull(proof.processWrite)
    }

    private fun assertProtectedHistory(
        tenant: TenantId, id: UUID, form: PseudonymizedValue, proof: ObjectVersionProvenance,
    ) {
        connection().use { db ->
            db.prepareStatement("SELECT state, provenance FROM obj_contract_object_history " +
                "WHERE tenant_id = ? AND id = ? AND version = 3").use { query ->
                query.setString(1, tenant.value)
                query.setObject(2, id)
                query.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    val state = rows.getString("state")
                    assertTrue(form.form in state)
                    val value = JsonReader.read(rows.getString("provenance")) as Map<*, *>
                    val causeText = value["causes"] as String
                    assertEquals(proof.causes, CauseSetCodec.read(causeText))
                    assertFalse(form.form in rows.getString("provenance"))
                }
            }
        }
    }

    private fun versions(tenant: TenantId, id: UUID) = unit().execute(TransactionScope.Tenant(tenant)) { tx ->
        store.read(tx, tenant, TYPE, id, 0, Long.MAX_VALUE)
    }

    private fun events(tenant: TenantId, id: UUID) = unit().execute(TransactionScope.Tenant(tenant)) { tx ->
        outbox.unsent(tx, tenant, null, 20).filter { it.aggregateId == id && it.type == "ObjectChanged.v2" }
    }

    private fun OutboxEntry.version(): Long =
        (JsonReader.read(body.decodeToString()) as Map<*, *>)["aggregateVersion"] as Long

    private fun properties(name: String) = mapOf("name" to TypedValue.Text(name))
    private fun unit() = PostgresUnitOfWork(::connection)
    private fun connection() = DriverManager.getConnection(url)

    private fun caller(tenant: TenantId, action: String, principal: String) =
        SecurityContext(principal, "USER", "https://idp.example", tenant.value, null, setOf("writer"), NOW, action)

    private fun processProvenance(source: ObjectInstance): ObjectVersionProvenance {
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "line\n\u0000")))
        val field = ProcessFieldProvenance(
            "phone",
            listOf(ProcessPositionRead(source.typeId, source.id, source.version, "name")),
            listOf(ProcessDecisionProvenance("rule", ProvenanceRuleState.NOT_EVALUATED, null)),
            listOf(ProcessBranchProvenance("branch", 2, "otherwise", ProvenanceRuleState.NOT_EVALUATED, null)),
        )
        return ObjectVersionProvenance(causes, processWrite = ProcessWriteProvenance(source.id, "write", "command", listOf(field)))
    }

    private companion object {
        const val TYPE = "contract_object"
        val NOW: Instant = Instant.parse("2026-03-05T07:00:00.123456789Z")
    }
}
