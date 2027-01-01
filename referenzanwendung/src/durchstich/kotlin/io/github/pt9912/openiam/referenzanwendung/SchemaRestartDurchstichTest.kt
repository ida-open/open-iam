package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.ATTRIBUTE_ADDED
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.COMPATIBLE
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.INCOMPATIBLE
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotChange
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotComparator
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotComparison
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.komposition.KatalogAusschnitt
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Versionierung und Vergleich der Typstände nach einem Neustart von Datenhaltung und Regelkatalog der Basiskomposition.
 * Den Start der vollen Anwendung am Altschema belegt [GanzerWegTest].
 */
class SchemaRestartDurchstichTest {
    @TempDir
    lateinit var work: Path

    private val tenant = TenantId("schema-restart")
    private val scope = TransactionScope.Tenant(tenant)
    private val caller = SecurityContext(
        principalId = "schema-reader",
        principalType = "USER",
        issuer = "https://idp.example",
        tenantId = tenant.value,
        identityId = null,
        permissions = setOf("iam-admin"),
        authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    /** @spec LH-FA-07 Happy Neustart und kompatible Erweiterung ergeben die erwarteten Snapshot-Versionen. */
    @Test
    fun `Neustart hält die Version und ein nullbares Feld ist kompatibel`() {
        val oldRegistry = releaseRegistry(ReleaseOne::class.java)
        val url = installOldSchema("schema_restart_happy", oldRegistry)
        val first = readSnapshot(url, oldRegistry)
        val firstBytes = canonicalBytes(first)

        val restarted = readSnapshot(url, releaseRegistry(ReleaseOne::class.java))
        assertEquals(first.version, restarted.version)
        assertArrayEquals(firstBytes, canonicalBytes(restarted))
        assertEquals(SnapshotComparison(COMPATIBLE, emptyList()), SnapshotComparator.compare(first, restarted))

        val extended = readSnapshot(url, releaseRegistry(ReleaseOptional::class.java))
        val extendedBytes = canonicalBytes(extended)
        assertNotEquals(first.version, extended.version)
        assertEquals(
            SnapshotComparison(
                COMPATIBLE, listOf(SnapshotChange(RELEASE_TYPE, "hint", null, ATTRIBUTE_ADDED, null, COMPATIBLE)),
            ),
            SnapshotComparator.compare(first, extended),
        )
        assertArrayEquals(firstBytes, canonicalBytes(first))
        assertArrayEquals(extendedBytes, canonicalBytes(extended))
    }

    /** @spec LH-FA-07 Negative Inkompatibler Typstand startet und erhält Altschema und Bestand. */
    @Test
    fun `Ein inkompatibler Typstand startet und lässt Katalog und Historie unverändert`() {
        val oldRegistry = releaseRegistry(ReleaseOne::class.java)
        val url = installOldSchema("schema_restart_negative", oldRegistry)
        val previous = readSnapshot(url, oldRegistry)
        val store = PostgresRegisteredObjectStore(oldRegistry.snapshots)
        val work = unitOfWork(url)
        val first = ObjectInstance(
            tenant, UUID(0, 1), RELEASE_TYPE, previous.version, 1,
            mapOf("label" to TypedValue.Text("erste Fassung")),
        )
        val second = first.copy(version = 2, properties = mapOf("label" to TypedValue.Text("zweite Fassung")))
        work.execute(scope) { tx -> store.insertFixture(tx, tenant, first) }
        work.execute(scope) { tx -> assertTrue(store.updateFixture(tx, tenant, second, first.version)) }
        assertStored(work, store, first, second)
        val before = observedPersistence(url)
        assertEquals(1, before.objects.size)
        assertEquals(2, before.history.size)
        assertTrue(before.catalog.any { it.contains("|a_label|") })
        assertFalse(before.catalog.any { it.contains("|a_hint|") })

        val next = readSnapshot(url, releaseRegistry(ReleaseRequired::class.java))
        assertNotEquals(previous.version, next.version)
        assertTrue(next.propertyDefinitions.single { it.attributeId == "hint" }.required)
        assertEquals(
            SnapshotComparison(
                INCOMPATIBLE, listOf(SnapshotChange(RELEASE_TYPE, "hint", null, ATTRIBUTE_ADDED, null, INCOMPATIBLE)),
            ),
            SnapshotComparator.compare(previous, next),
        )
        assertEquals(before, observedPersistence(url))
        assertStored(work, store, first, second)
    }

    private fun installOldSchema(name: String, registry: TypeRegistry): String =
        installDerivedSchema(name, Referenzschema.registry(registry), work).also { url ->
            unitOfWork(url).execute(TransactionScope.Installation) { tx ->
                PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
        }

    private fun readSnapshot(url: String, registry: TypeRegistry): SchemaSnapshot =
        KatalogAusschnitt(
            { DriverManager.getConnection(url) }, registry,
            grants = listOf(Grant("iam-admin", "schema.read", typeId = null)),
        ).start().use { app -> checkNotNull(app.schemaQueries.getType(caller, RELEASE_TYPE)) }

    private fun unitOfWork(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun canonicalBytes(snapshot: SchemaSnapshot) = SnapshotForm.canonical(snapshot).encodeToByteArray()

    private fun assertStored(
        work: PostgresUnitOfWork,
        store: PostgresRegisteredObjectStore,
        first: ObjectInstance,
        second: ObjectInstance,
    ) = work.execute(scope) { tx ->
        assertEquals(second, store.find(tx, tenant, RELEASE_TYPE, first.id, false))
        assertEquals(listOf(first, second), store.versions(tx, tenant, RELEASE_TYPE, first.id))
    }

    private fun observedPersistence(url: String): ObservedPersistence =
        DriverManager.getConnection(url).use { connection ->
            ObservedPersistence(
                catalog = connection.physicalCatalog(),
                objects = connection.lines("SELECT to_jsonb(o)::text FROM obj_schema_restart o ORDER BY tenant_id, id"),
                history = connection.lines(
                    "SELECT to_jsonb(h)::text FROM obj_schema_restart_history h ORDER BY tenant_id, id, version",
                ),
            )
        }

    private data class ObservedPersistence(
        val catalog: List<String>,
        val objects: List<String>,
        val history: List<String>,
    )
}
