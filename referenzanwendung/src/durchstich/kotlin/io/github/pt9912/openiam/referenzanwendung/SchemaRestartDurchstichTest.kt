package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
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
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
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
        val oldRegistry = registry(ReleaseOne::class.java)
        val url = installOldSchema("schema_restart_happy", oldRegistry)
        val first = readSnapshot(url, oldRegistry)
        val firstBytes = canonicalBytes(first)

        val restarted = readSnapshot(url, registry(ReleaseOne::class.java))
        assertEquals(first.version, restarted.version)
        assertArrayEquals(firstBytes, canonicalBytes(restarted))
        assertEquals(SnapshotComparison(COMPATIBLE, emptyList()), SnapshotComparator.compare(first, restarted))

        val extended = readSnapshot(url, registry(ReleaseOptional::class.java))
        val extendedBytes = canonicalBytes(extended)
        assertNotEquals(first.version, extended.version)
        assertEquals(
            SnapshotComparison(
                COMPATIBLE, listOf(SnapshotChange(TYPE, "hint", null, ATTRIBUTE_ADDED, null, COMPATIBLE)),
            ),
            SnapshotComparator.compare(first, extended),
        )
        assertArrayEquals(firstBytes, canonicalBytes(first))
        assertArrayEquals(extendedBytes, canonicalBytes(extended))
    }

    /** @spec LH-FA-07 Negative Inkompatibler Typstand startet und erhält Altschema und Bestand. */
    @Test
    fun `Ein inkompatibler Typstand startet und lässt Katalog und Historie unverändert`() {
        val oldRegistry = registry(ReleaseOne::class.java)
        val url = installOldSchema("schema_restart_negative", oldRegistry)
        val previous = readSnapshot(url, oldRegistry)
        val store = PostgresRegisteredObjectStore(oldRegistry.snapshots)
        val work = unitOfWork(url)
        val first = ObjectInstance(
            tenant, UUID(0, 1), TYPE, previous.version, 1,
            mapOf("label" to TypedValue.Text("erste Fassung")),
        )
        val second = first.copy(version = 2, properties = mapOf("label" to TypedValue.Text("zweite Fassung")))
        work.execute(scope) { tx -> store.insertFixture(tx, tenant, first) }
        work.execute(scope) { tx -> assertTrue(store.updateFixture(tx, tenant, second, first.version)) }
        assertStored(work, store, first, second)
        val before = observedPersistence(url)
        assertEquals(1, before.objects.size)
        assertEquals(2, before.history.size)
        assertTrue(before.columns.any { it.contains("|a_label|") })
        assertFalse(before.columns.any { it.contains("|a_hint|") })

        val next = readSnapshot(url, registry(ReleaseRequired::class.java))
        assertNotEquals(previous.version, next.version)
        assertTrue(next.propertyDefinitions.single { it.attributeId == "hint" }.required)
        assertEquals(
            SnapshotComparison(
                INCOMPATIBLE, listOf(SnapshotChange(TYPE, "hint", null, ATTRIBUTE_ADDED, null, INCOMPATIBLE)),
            ),
            SnapshotComparator.compare(previous, next),
        )
        assertEquals(before, observedPersistence(url))
        assertStored(work, store, first, second)
    }

    private fun registry(type: Class<*>): TypeRegistry = TypeRegistry.register("referenzanwendung", listOf(object : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(type)
    }))

    private fun installOldSchema(name: String, registry: TypeRegistry): String =
        installDerivedSchema(name, Referenzschema.registry(registry), work).also { url ->
            unitOfWork(url).execute(TransactionScope.Installation) { tx ->
                PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
        }

    private fun readSnapshot(url: String, registry: TypeRegistry): SchemaSnapshot =
        Basiskomposition(
            { DriverManager.getConnection(url) },
            grants = listOf(Grant("iam-admin", "schema.read", typeId = null)),
            registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        ).use { app -> checkNotNull(app.schemaQueries.getType(caller, TYPE)) }

    private fun unitOfWork(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun canonicalBytes(snapshot: SchemaSnapshot) = SnapshotForm.canonical(snapshot).encodeToByteArray()

    private fun assertStored(
        work: PostgresUnitOfWork,
        store: PostgresRegisteredObjectStore,
        first: ObjectInstance,
        second: ObjectInstance,
    ) = work.execute(scope) { tx ->
        assertEquals(second, store.find(tx, tenant, TYPE, first.id, false))
        assertEquals(listOf(first, second), store.versions(tx, tenant, TYPE, first.id))
    }

    private fun observedPersistence(url: String): ObservedPersistence =
        DriverManager.getConnection(url).use { connection ->
            ObservedPersistence(
                columns = connection.lines(
                    """
                    SELECT concat_ws('|', table_name, ordinal_position, column_name, udt_name,
                                     is_nullable, coalesce(column_default, ''))
                    FROM information_schema.columns WHERE table_schema = 'public'
                    ORDER BY table_name, ordinal_position
                    """.trimIndent(),
                ),
                constraints = connection.lines(
                    """
                    SELECT concat_ws('|', t.relname, c.conname, pg_get_constraintdef(c.oid))
                    FROM pg_constraint c
                    JOIN pg_class t ON t.oid = c.conrelid
                    JOIN pg_namespace n ON n.oid = t.relnamespace
                    WHERE n.nspname = 'public' ORDER BY t.relname, c.conname
                    """.trimIndent(),
                ),
                indexes = connection.lines(
                    "SELECT indexdef FROM pg_indexes WHERE schemaname = 'public' ORDER BY tablename, indexname",
                ),
                objects = connection.lines("SELECT to_jsonb(o)::text FROM obj_schema_restart o ORDER BY tenant_id, id"),
                history = connection.lines(
                    "SELECT to_jsonb(h)::text FROM obj_schema_restart_history h ORDER BY tenant_id, id, version",
                ),
            )
        }

    private fun Connection.lines(sql: String): List<String> = createStatement().use { statement ->
        statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
    }

    private data class ObservedPersistence(
        val columns: List<String>,
        val constraints: List<String>,
        val indexes: List<String>,
        val objects: List<String>,
        val history: List<String>,
    )

    @ObjectType(TYPE)
    data class ReleaseOne(val label: String)

    @ObjectType(TYPE)
    data class ReleaseOptional(val label: String, val hint: String?)

    @ObjectType(TYPE)
    data class ReleaseRequired(val label: String, val hint: String)

    private companion object {
        const val TYPE = "schema_restart"
    }
}
