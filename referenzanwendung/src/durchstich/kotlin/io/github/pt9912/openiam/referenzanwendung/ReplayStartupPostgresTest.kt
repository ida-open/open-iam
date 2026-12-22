package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

class ReplayStartupPostgresTest {
    private val full = registry(Mappe::class.java, Blatt::class.java)
    private val noRelation = registry(MappeOhneKante::class.java, Blatt::class.java)
    private val noFolder = registry(Blatt::class.java)
    private val folder = UUID.randomUUID()
    private val sheet = UUID.randomUUID()
    private val edge = UUID.randomUUID()
    private val tenant = TenantId("archiv-werk")
    private val keys = PgLookupKeys().apply { register(tenant) }

    /** @spec SPEC-125 g) (7) und (8) · Gesperrter gespeicherter Typ und reale Kante bestimmen die Abweisung beim Start. */
    @Test
    fun rejectsEachMissingRegistrationBeforeAnArchiveEffect(@TempDir work: Path) {
        fixture(work, "ausgang", noRelation, folder, "enthaelt")
        fixture(work, "eingang", noRelation, sheet, "enthaelt")
        fixture(work, "typ", noFolder, folder, "mappe")
        fixture(work, "abwesend", noFolder, UUID.randomUUID(), null)
    }

    /**
     * Fünf Vermerke auf PostgreSQL: mit Vergleichskennung, Altbestand ohne sie, allein mit Kennung, mit Frist feiner als
     * Mikrosekunden und mit abgelaufener Frist. Das Ende durch Frist steht aus, bis die Ablage es bestätigt.
     *
     * @spec SPEC-364 Nr. 5 und 7 Herkunft der Vergleichsform und fehlende Angabe des Handelnden nach dem Restore
     * @spec SPEC-411 Nr. 2 Rückstand, Ausbuchung nach bestätigtem `append` und erneuter Start
     */
    @Test
    fun restoredExemptionsKeepOriginAndUnknownFactsAndTheirEndReachesTheArchive(@TempDir work: Path) {
        val now = Instant.parse("2099-12-11T00:00:00Z")
        val other = TenantId("archiv-werk-b").also(keys::register)
        val types = Basiskomposition.registry(emptyList())
        val url = installDerivedSchema("archiv_ausnehmung", Referenzschema.registry(types), work)
        val uow = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val records = PostgresRecordStore()
        uow.execute(TransactionScope.Installation) { tx ->
            for (id in listOf(tenant, other)) PostgresTenantRegistry().insert(tx, Tenant(id, TenantState.ACTIVE, 1, now))
        }
        val (known, legacy, idOnly, precise, expired) = List(5) { UUID.randomUUID() }
        val match = mapOf("matchMac" to "E".repeat(43))
        val comparison = "c".repeat(64)
        fun set(id: UUID, fields: Map<String, String>) = MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString(),
            MarkOp.SET, CanonicalJson.write(mapOf("targetId" to "werk-ziel", "keyId" to "active",
                "accountMac" to "A".repeat(43)) + fields), now)
        fun stored(id: UUID, tenantId: TenantId = tenant) = uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
            records.get(tx, tenantId, "iam_account_exemption", listOf(RecordValue.Uuid(id)), LockMode.NONE)?.fields
        }
        ArchivePostgresFixture(work.resolve("ablage")).use { archive ->
            val ports = archive.archive()
            listOf(set(known, match + ("matchComparisonId" to comparison)), set(legacy, match), set(idOnly, emptyMap()),
                set(precise, mapOf("until" to now.plusSeconds(60).plusNanos(1_999).toString())),
                set(expired, mapOf("until" to now.minusSeconds(1).toString()))).forEach(ports::append)
            fun start() = Basiskomposition({ DriverManager.getConnection(url) }, clock = Clock { now }, registry = types,
                identityLookupKeys = keys, identityDeletionArchive = ports, identityMarkArchive = ports)
            fun ended() = ports.list(tenant, MarkCategory.ACCOUNT_EXEMPTION, null, 10).entries
                .filter { it.op == MarkOp.CLEAR }.map { it.markId }
            fun pending() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1))
            }

            start().use { started ->
                assertEquals(1L, started.pendingArchiveEntries)
                val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
                while (pending() > 0L && System.nanoTime() < deadline) Thread.sleep(50)
            }
            assertEquals(0L, pending())
            assertEquals(listOf(expired.toString()), ended())
            val first = listOf(known, legacy, idOnly, precise, expired).associateWith { checkNotNull(stored(it)) }
            fun column(name: String) = first.values.map { it[name] }
            assertEquals(listOf("ACTIVE", "ACTIVE", "ACTIVE", "ACTIVE", "ENDED").map(TypedValue::Text), column("state"))
            assertEquals(listOf(TypedValue.Text(comparison), null, null, null, null), column("match_comparison_id"))
            assertEquals(List(2) { TypedValue.Text("E".repeat(43)) } + List(3) { null }, column("match_mac"))
            assertEquals(RecordValue.DateTime(now.plusSeconds(60).plusNanos(1_000)), first.getValue(precise)["until"])
            assertEquals(List(10) { null }, column("exempted_by") + column("external_id"))
            assertTrue(column("causes").all { CauseSetCodec.read((it as TypedValue.Text).value).unknown })
            assertNull(stored(known, other))

            start().use { assertEquals(0L, it.pendingArchiveEntries) }

            assertEquals(first, first.keys.associateWith { stored(it) })
        }
    }

    private fun fixture(work: Path, name: String, narrow: TypeRegistry, archived: UUID, missing: String?) {
        val dir = Files.createDirectory(work.resolve(name))
        val url = installDerivedSchema("archiv_$name", Referenzschema.registry(full), dir)
        val uow = PostgresUnitOfWork { DriverManager.getConnection(url) }
        ArchivePostgresFixture(dir.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            app(url, full, ports).close()
            seed(uow)
            val entry = DeletionEntry(tenant, archived, Instant.EPOCH)
            ports.append(entry)
            if (missing == null) {
                app(url, narrow, ports).close()
            } else {
                val failure = assertThrows<InitializationFailed> { app(url, narrow, ports).close() }
                assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
                assertEquals(tenant, failure.tenantId)
                assertEquals(missing, failure.parameter)
            }
            assertEquals(listOf(entry), ports.list(tenant, Instant.MIN, null, 2).entries)
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                val objects = PostgresRegisteredObjectStore(full.snapshots)
                assertNotNull(objects.find(tx, tenant, "mappe", folder, false))
                assertNotNull(objects.find(tx, tenant, "blatt", sheet, false))
                assertNotNull(PostgresRelationStore(full.snapshots).find(tx, tenant, "enthaelt", edge))
            }
        }
    }

    private fun seed(uow: PostgresUnitOfWork) {
        uow.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val objects = PostgresRegisteredObjectStore(full.snapshots)
            for ((type, id) in listOf("mappe" to folder, "blatt" to sheet)) {
                val version = checkNotNull(full.snapshot(type)).version
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, emptyMap()))
            }
            PostgresRelationStore(full.snapshots).insert(tx, tenant,
                RelationInstance(tenant, edge, "enthaelt", folder, sheet, 1), fixtureOperationCauses)
        }
    }

    private fun app(url: String, types: TypeRegistry, archive: PostgresArchive) = Basiskomposition(
        { DriverManager.getConnection(url) }, registry = types, identityLookupKeys = keys,
        identityDeletionArchive = archive, identityMarkArchive = archive,
    )

    private fun registry(vararg classes: Class<*>) = TypeRegistry.register("referenzanwendung",
        listOf(object : TypeModuleProvider { override val types = classes.toList() }))

    @ObjectType(id = "mappe")
    @Relation(id = "enthaelt", target = "blatt")
    private data class Mappe(val titel: String?)

    @ObjectType(id = "mappe")
    private data class MappeOhneKante(val titel: String?)

    @ObjectType(id = "blatt")
    private data class Blatt(val titel: String?)
}
