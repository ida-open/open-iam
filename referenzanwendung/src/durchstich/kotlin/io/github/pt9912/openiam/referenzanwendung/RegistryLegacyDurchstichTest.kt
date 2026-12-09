package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.iam.identity.RecordAssignmentRevision
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Bestandsübertragung eines kleinen Ausschnitts zwischen den beiden expliziten Referenzaufbauten. */
class RegistryLegacyDurchstichTest {
    @TempDir
    lateinit var work: Path
    private val tenant = TenantId("registry-legacy")
    private val registry = Basiskomposition.registry()
    private val source = UUID.randomUUID()
    private val target = UUID.randomUUID()
    private val relation = RelationInstance(tenant, UUID.randomUUID(), "identity_responsible", source, target, 1)

    @Test
    fun `Bestandsdaten behalten Versionen und Relation und der Registry Objektport schreibt weiter`() {
        val legacyUrl = installProbeDdl("registry_legacy_input", Basiskomposition.schema())
        val (history, responsible, oldRelation) = seedAndReadLegacy(legacyUrl)
        val newUrl = installDerivedSchema("registry_legacy_output", Referenzschema.registry(registry), work)
        val newStore = PostgresRegisteredObjectStore(registry.snapshots)
        ArchivePostgresFixture(work.resolve("legacy-upgrade-archive")).use { archive ->
            val checked = archive.archive()
            Basiskomposition({ DriverManager.getConnection(newUrl) }, registry = registry,
                identityLookupKeys = PgLookupKeys(), identityDeletionArchive = checked, identityMarkArchive = checked).use { app ->
                app.unitOfWork.execute(TransactionScope.Installation) { tx -> app.tenants.insert(tx, tenantRow()) }
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    newStore.insert(tx, tenant, history.first())
                    assertTrue(newStore.update(tx, tenant, history.last(), 1))
                    newStore.insert(tx, tenant, responsible)
                    app.relations.insert(tx, tenant, oldRelation)
                    assertEquals(history, newStore.versions(tx, tenant, "identity", source))
                    assertEquals(relation, app.relations.find(tx, tenant, relation.relationTypeId, relation.relationId))
                }
                val principal = SecurityContext("operator", "USER", "https://idp.example", tenant.value, null,
                    setOf("iam-admin"), Instant.EPOCH, UUID.randomUUID().toString())
                assertEquals(history.last(), app.queries.get(principal, "identity", source))
                val updated = app.commands.update(principal, ObjectUpdate("after-migration", "identity", source, 2,
                    mapOf("x_given_name" to TypedValue.Text("dritte Fassung"))))
                assertEquals(3L, updated.version)
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val versions = newStore.versions(tx, tenant, "identity", source)
                    assertEquals(history, versions.take(2))
                    assertEquals(TypedValue.Text("dritte Fassung"), versions.last().properties["x_given_name"])
                }
            }
        }
    }

    @Test
    fun `neutrales Upgrade ergänzt Revisionsdatensätze und bewahrt die vorhandene Identität`() {
        val loader = javaClass.classLoader
        val beforeModule = "identity-revision-upgrade-before"
        val former = PostgresSchema.derive(registry.snapshots, loader, listOf(beforeModule))
        val before = PostgresSchema.deriveExtension(loader, listOf(beforeModule), emptySet())
        val after = PostgresSchema.deriveExtension(loader, listOf("open-iam-identity"), emptySet())
        val url = installDerivedSchema("identity_revision_upgrade", former, work)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val scope = TransactionScope.Tenant(tenant)
        val objects = PostgresRegisteredObjectStore(registry.snapshots)
        val existing = identity(source, "Altbestand", 1)
        val lifecycleKey = listOf(TypedValue.Text(source.toString()))
        val lifecycle = Record(mapOf(
            "identity_id" to lifecycleKey.single(), "kind" to TypedValue.Text("PERSON"), "state" to TypedValue.Text("ACTIVE"),
            "ever_active" to TypedValue.Bool(true), "since" to TypedValue.Text(Instant.EPOCH.toString()),
            "version" to TypedValue.Integer(1),
        ))
        val formerRecords = PostgresRecordStore(loader, listOf(beforeModule))
        unit.execute(TransactionScope.Installation) { tx -> PostgresTenantRegistry().insert(tx, tenantRow()) }
        unit.execute(scope) { tx ->
            objects.insert(tx, tenant, existing)
            formerRecords.insert(tx, tenant, "iam_identity_lifecycle", lifecycle)
        }
        val (up, _) = generatePostgresMigration(work, before.toByteArray(), after.toByteArray())
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute(up) }
            connection.commit()
        }
        val records = PostgresRecordStore(loader, listOf("open-iam-identity"))
        val revision = RecordAssignmentRevision(records)
        unit.execute(scope) { tx ->
            assertEquals(existing, objects.find(tx, tenant, "identity", source, false))
            assertEquals(TypedValue.Text("ACTIVE"),
                records.get(tx, tenant, "iam_identity_lifecycle", lifecycleKey, LockMode.NONE)?.fields?.get("state"))
            revision.advance(tx, tenant, listOf(source))
        }
        unit.execute(scope) { tx ->
            val counter = records.get(tx, tenant, "iam_assignment_revision", listOf(RecordValue.Uuid(source)), LockMode.NONE)
            assertEquals(TypedValue.Integer(1), counter?.fields?.get("revision"))
        }
    }

    private fun seedAndReadLegacy(url: String): Triple<List<ObjectInstance>, ObjectInstance, RelationInstance> {
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val objects = PostgresObjectStore()
        val relations = PostgresRelationStore()
        work.execute(TransactionScope.Installation) { tx -> PostgresTenantRegistry().insert(tx, tenantRow()) }
        return work.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insert(tx, tenant, identity(source, "erste Fassung", 1))
            assertTrue(objects.update(tx, tenant, identity(source, "zweite Fassung", 2), 1))
            objects.insert(tx, tenant, identity(target, "Verantwortliche", 1))
            relations.insert(tx, tenant, relation)
            Triple(objects.versions(tx, tenant, "identity", source),
                checkNotNull(objects.find(tx, tenant, "identity", target, false)),
                checkNotNull(relations.find(tx, tenant, "identity_responsible", relation.relationId)))
        }
    }

    private fun identity(id: UUID, name: String, version: Long) = ObjectInstance(tenant, id, "identity", "legacy-v1", version,
        mapOf("x_given_name" to TypedValue.Text(name), "x_family_name" to TypedValue.Text("Altbestand")))

    private fun tenantRow() = Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH)
}
