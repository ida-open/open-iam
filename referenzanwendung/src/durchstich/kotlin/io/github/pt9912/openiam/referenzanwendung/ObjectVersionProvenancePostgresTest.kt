package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ValueMatch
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
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.FormedPseudonym
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProposedVersionForms
import io.github.pt9912.openiam.blf.engine.PseudonymVersion
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.policy.Grant
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.extension.ExtendWith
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
@ExtendWith(ReferenzStartarchiv::class)
class ObjectVersionProvenancePostgresTest {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RegistryStoreTestTypes))
    private val store = PostgresRegisteredObjectStore(registry.snapshots)
    private val outbox = PostgresOutboxStore()
    private lateinit var url: String
    private val snapshot = checkNotNull(registry.snapshot(TYPE))

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("provenance_probe", Referenzschema.registry(registry), work)
    }

    /** @spec SPEC-441 Nr. 4 f) (5) Versionsherkunft nach Outbox-Bereinigung und Löschung mit dem Objekt */
    @Test
    fun `Objektport bindet die genaue Ereignisherkunft und behält sie nach Outbox-Bereinigung`() {
        val tenant = TenantId("version-writer")
        val createdBy = caller(tenant, 1, "author")
        val updatedBy = caller(tenant, 2, "editor")
        val rejectedBy = caller(tenant, 3, "editor")
        val fail = AtomicBoolean()
        val grants = listOf("object.create", "object.read", "object.update", "object.delete")
            .map { Grant("writer", it, TYPE) }
        Basiskomposition(::connection, grants = grants, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            pseudonymKeys = MemoryPseudonymKeys(null),
            clock = { NOW },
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

    /** @spec SPEC-441 Nr. 4 f) (1) Registry-Bestandsversion mit fehlender Herkunft */
    @Test
    fun `gebundenes Registry-Upgrade erhält die alte Zeile und der Objektport schreibt mit Beleg`(@TempDir work: Path) {
        val schema = Referenzschema.registry(registry).toByteArray().decodeToString()
        val oldSchema = schema.replace("      provenance: { type: json }\n", "")
        assertFalse(oldSchema == schema)
        val old = generatePostgresDdl(Files.createDirectory(work.resolve("old")), oldSchema.encodeToByteArray())
        val exampleUrl = installProbeDdl("provenance_upgrade", old)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(exampleUrl) }
        val tenant = TenantId("version-before-upgrade")
        val scope = TransactionScope.Tenant(tenant)
        val id = UUID.randomUUID()
        val first = ObjectInstance(tenant, id, TYPE, snapshot.version, 1, properties("old"))
        unit.execute(scope) { tx -> store.insertFixture(tx, tenant, first) }
        assertUnreadable(unit, first)
        val plan = Files.createDirectory(work.resolve("migration"))
        prepareUpgrade(plan, schema, exampleUrl, url)
        assertRollbackOnCatalogMismatch(plan, exampleUrl, unit, first)
        assertUpgradeExcluded(exampleUrl) { ObjectVersionProvenanceUpgrade.install(plan, it) }
        ObjectVersionProvenanceUpgrade.install(plan) { DriverManager.getConnection(exampleUrl) }
        assertThrows<IllegalStateException> {
            ObjectVersionProvenanceUpgrade.install(plan) { DriverManager.getConnection(exampleUrl) }
        }
        unit.execute(scope) { tx ->
            assertEquals(listOf(first), store.versions(tx, tenant, TYPE, id))
            assertEquals(listOf(ObjectVersionWithProvenance(first, null)), store.read(tx, tenant, TYPE, id, 1, 1))
        }
        assertWriteAfterUpgrade(exampleUrl, first)
    }

    /** @spec SPEC-441 Nr. 4 f) (1) Legacy-Bestandsversion mit fehlender Herkunft */
    @Test
    fun `gebundenes Legacy-Upgrade ergänzt die Historie mit zugehöriger alter Zeile`(@TempDir work: Path) {
        val extension = generatePostgresDdl(Files.createDirectory(work.resolve("old")),
            Referenzschema.legacy().toByteArray())
        val oldUrl = installProbeDdl("provenance_legacy_upgrade", "${Basiskomposition.schema()}\n$extension")
        val targetUrl = System.getProperty("openiam.durchstich.jdbcUrl")
        val neutral = schemaResource("/schema/legacy-history-provenance.yaml").decodeToString()
        val plan = Files.createDirectory(work.resolve("legacy-migration"))
        val legacy = PostgresObjectStore()
        val unit = PostgresUnitOfWork { DriverManager.getConnection(oldUrl) }
        val tenant = TenantId("version-legacy")
        val first = ObjectInstance(tenant, UUID.randomUUID(), "identity", "legacy", 1, emptyMap())
        val proof = processProvenance(first)
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> legacy.insertFixture(tx, tenant, first) }
        prepareUpgrade(plan, neutral, oldUrl, targetUrl)
        assertUpgradeExcluded(oldUrl) { ObjectVersionProvenanceUpgrade.install(plan, it) }
        ObjectVersionProvenanceUpgrade.install(plan) { DriverManager.getConnection(oldUrl) }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(first), legacy.versions(tx, tenant, first.typeId, first.id))
            assertNull(legacy.read(tx, tenant, first.typeId, first.id, 1, 1).single().provenance)
            val second = first.copy(version = 2)
            assertTrue(legacy.updateFixture(tx, tenant, second, 1))
            legacy.record(tx, tenant, first.typeId, first.id, 2, proof)
        }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val second = first.copy(version = 2)
            assertEquals(listOf(first, second), legacy.versions(tx, tenant, first.typeId, first.id))
            assertEquals(listOf(ObjectVersionWithProvenance(second, proof)),
                legacy.read(tx, tenant, first.typeId, first.id, 2, 2))
            assertTrue(legacy.delete(tx, tenant, first.typeId, first.id, 2))
            assertTrue(legacy.read(tx, tenant, first.typeId, first.id, 1, 2).isEmpty())
        }
    }

    private fun prepareUpgrade(directory: Path, neutral: String, oldUrl: String, targetUrl: String) {
        generateProvenanceUpgrade(directory, neutral)
        ObjectVersionProvenanceUpgrade.prepare(directory, "provenance-inspection",
            { DriverManager.getConnection(oldUrl) }, { DriverManager.getConnection(targetUrl) })
    }

    private fun assertRollbackOnCatalogMismatch(
        plan: Path, exampleUrl: String, unit: PostgresUnitOfWork, first: ObjectInstance,
    ) {
        val scope = TransactionScope.Tenant(first.tenantId)
        val manifest = plan.resolve("upgrade.properties")
        val authentic = Files.readString(manifest)
        val wrong = Regex("(?m)^target.catalog=[0-9a-f]{64}$")
        assertTrue(wrong.containsMatchIn(authentic))
        Files.writeString(manifest, authentic.replace(wrong, "target.catalog=" + "0".repeat(64)))
        val failure = assertThrows<IllegalStateException> {
            ObjectVersionProvenanceUpgrade.install(plan) { DriverManager.getConnection(exampleUrl) }
        }
        assertTrue(failure.message.orEmpty().contains("Abweichender Zielkatalog"))
        unit.execute(scope) { tx -> assertEquals(listOf(first), store.versions(tx, first.tenantId, TYPE, first.id)) }
        assertUnreadable(unit, first)
        Files.writeString(manifest, authentic)
    }

    private fun assertUnreadable(unit: PostgresUnitOfWork, first: ObjectInstance) {
        val scope = TransactionScope.Tenant(first.tenantId)
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, assertThrows<TransactionFailed> {
            unit.execute(scope) { tx -> store.read(tx, first.tenantId, TYPE, first.id, 1, 1) }
        }.kind)
    }

    /** @spec SPEC-441 Nr. 4 f) (5) Vergleichbare Fremdschreibungen nach der Outbox-Bereinigung */
    @Test
    fun `reguläre Objektupdates belegen gesetzte Testform und unberührten Nachbarn getrennt`() {
        val tenant = TenantId("version-positions")
        val id = UUID.randomUUID()
        val form = PseudonymizedValue("D1.test.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")
        val context = caller(tenant, 7, "editor")
        val unit = unit()
        val scope = TransactionScope.Tenant(tenant)
        val tenants = PostgresTenantRegistry()
        unit.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW)) }
        unit.execute(scope) {
            store.insertFixture(it, tenant, ObjectInstance(tenant, id, TYPE, snapshot.version, 1,
                properties("eins") + ("phone" to form)), mapOf("phone" to listOf(EqualityForm("test", form.form))))
        }
        fun idsAtForm() = unit.execute(scope) {
            store.pageByValue(it, tenant, TYPE, "phone", ValueMatch.FORM_TABLE, listOf(TypedValue.Text(form.form)),
                null, 2).map { entry -> entry.id }
        }
        assertEquals(listOf(id), idsAtForm())
        val equality = PseudonymValueEquality { _, attribute, objectId, _, actual, proposed ->
            attribute.attributeId == "phone" && objectId == id && actual == form && proposed == TypedValue.Text("probe")
        }
        val forms = object : PseudonymVersionForms {
            override fun propose(tx: Transaction, version: PseudonymVersion) = object : ProposedVersionForms {
                override val formed =
                    version.set.mapValues { FormedPseudonym(form, listOf(EqualityForm("test", form.form))) }

                override fun record(tx: Transaction) = Unit
            }
        }
        val port = updatePort(unit, tenants, equality, SourceProbePseudonymKeys(tenant, NOW), forms)
        assertEquals(2L, port.update(context, ObjectUpdate("form", TYPE, id, 1,
            mapOf("phone" to TypedValue.Text("probe")))).version)
        assertEquals(3L, port.update(context, ObjectUpdate("nachbar", TYPE, id, 2, properties("zwei"))).version)
        val events = events(tenant, id)
        assertEquals(2, events.size)
        unit.execute(scope) { tx ->
            events.forEach { assertTrue(outbox.markSent(tx, tenant, it.eventId, NOW)) }
            assertEquals(2, outbox.purgeSent(tx, tenant, NOW.plusSeconds(1), 10))
        }
        val rows = versions(tenant, id).drop(1)
        assertEquals(listOf(form, form), rows.map { it.instance.properties["phone"] })
        assertEquals(listOf(setOf("phone"), setOf("name")), rows.map { it.provenance?.changedAttributeIds })
        assertEquals(listOf(null, null), rows.map { it.provenance?.processWrite })
        unit.execute(scope) { tx -> events.forEach { assertNull(outbox.trace(tx, tenant, it.eventId)) } }
        assertEquals(4L, port.update(context, ObjectUpdate("entfernen", TYPE, id, 3, mapOf("phone" to null))).version)
        val removed = versions(tenant, id).last()
        assertEquals(setOf("phone"), removed.provenance?.changedAttributeIds)
        assertFalse("phone" in removed.instance.properties)
        assertEquals(emptyList<UUID>(), idsAtForm())
    }

    private fun updatePort(
        unit: PostgresUnitOfWork, tenants: PostgresTenantRegistry, equality: PseudonymValueEquality? = null,
        keys: PseudonymKeyProvider? = null, forms: PseudonymVersionForms? = null,
    ): ObjectComponent {
        val storeDelegate = object : ObjectStore by store {}
        val granted = GrantPolicy(listOf("object.read", "object.update").map { Grant("writer", it, TYPE) })
        return ObjectComponent(
            unit, storeDelegate, OutboxEventWriter(outbox),
            DefaultAuthorizationStep(tenants, granted, BlfObjectPolicyData(storeDelegate), { NOW }),
            ChainedAuditWriter(PostgresAuditLog()) { NOW }, CatalogView(registry::snapshot), emptyList(), { NOW },
            ledger = DefaultCommandLedger(PostgresCommandStore(), { NOW }),
            counters = PostgresCounterStore(), versionProvenance = store, pseudonymEquality = equality, pseudonymKeys = keys, pseudonymForms = forms,
        )
    }

    private fun assertWriteAfterUpgrade(url: String, first: ObjectInstance) {
        val tenants = PostgresTenantRegistry()
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val port = updatePort(unit, tenants)
        val tenant = first.tenantId
        unit.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW)) }
        val context = caller(tenant, 4, "upgrade-writer")
        assertEquals(2L, port.update(context, ObjectUpdate("upgraded", TYPE, first.id, 1, properties("new"))).version)
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val second = store.read(tx, tenant, TYPE, first.id, 2, 2).single()
            val event = outbox.unsent(tx, tenant, null, 10).single()
            assertWriterProvenance(second, event, context)
        }
    }

    private fun assertWriterProvenance(
        version: ObjectVersionWithProvenance, event: OutboxEntry, context: SecurityContext,
    ) {
        val body = JsonReader.read(event.body.decodeToString()) as Map<*, *>
        assertEquals(context.correlationId, body["correlationId"])
        val proof = checkNotNull(version.provenance)
        assertEquals(ObjectVersionEvent(event.eventId, event.occurredAt, context.correlationId), proof.objectEvent)
        assertEquals(setOf("name"), proof.changedAttributeIds)
        assertEquals(event.causes, proof.causes)
        assertEquals(setOf(ActorRecord(context.issuer, context.principalId)), proof.causes.actors)
        assertNull(proof.processWrite)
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

    private fun caller(tenant: TenantId, correlation: Long, principal: String) =
        SecurityContext(principal, "USER", "https://idp.example", tenant.value, null, setOf("writer"), NOW,
            UUID(0, correlation).toString())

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
