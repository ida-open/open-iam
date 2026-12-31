package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Der Registry-Übergang erhält dokumentierte Altwerte und installiert die exakten Gleichheitsregeln. */
class RegistryTextUpgradeDurchstichTest {
    @TempDir
    lateinit var work: Path
    private val registry = TypeRegistry.register(listOf(Types()))
    private val snapshots = registry.snapshots
    private val store = PostgresRegisteredObjectStore(snapshots)
    private val revision = requireNotNull(registry.snapshot(TYPE)).version
    private val tenant = TenantId("registry-a")
    private val other = TenantId("registry-b")
    private val looksLikeMarker = """{"textParts":["a","b"]}"""

    @Test
    fun `gebundener Übergang bewahrt Registry-Altwerte und prüft beide Kataloge`() {
        val source = withStandCauses(schemaResource("/schema/registry-text-v1.yaml"))
        val target = withStandCauses(schemaResource("/schema/registry-text-v2.yaml"))
        val packagePlan = RegistryTextUpgradePlanProbe(work).packageUpgrade(source, target)
        assertRegistryDerivation(packagePlan.newUrl, target)
        val url = packagePlan.oldUrl
        val connections = { DriverManager.getConnection(url) }
        val oldValue = insertOld(connections())
        val manifest = work.resolve("upgrade.properties")
        val original = Files.readString(manifest)
        Files.writeString(manifest, original.replace(packagePlan.targetCatalog, "0".repeat(64)))
        val afterDdl = assertThrows(IllegalStateException::class.java) { RegistryTextUpgrade.install(work, connections) }
        assertEquals("Abweichender Zielkatalog: slice-270-probe", afterDdl.message)
        assertEquals(packagePlan.sourceCatalog, RegistryTextUpgradePlanProbe.catalog(url, work))
        assertEquals(listOf(oldValue, looksLikeMarker, null), storedTexts(url))
        Files.writeString(manifest, original)
        rejectInvalidPackage()
        connections().use { it.execute("ALTER TABLE blf_command ALTER COLUMN digest TYPE text COLLATE \"C\"") }
        val beforeDdl = assertThrows(IllegalStateException::class.java) { RegistryTextUpgrade.install(work, connections) }
        assertEquals("Abweichender Ausgangskatalog: slice-270-probe", beforeDdl.message)
        assertEquals(listOf(oldValue, looksLikeMarker, null), storedTexts(url))
        connections().use { it.execute("ALTER TABLE blf_command ALTER COLUMN digest TYPE text COLLATE \"default\"") }
        assertUpgradeExcluded(url) { RegistryTextUpgrade.install(work, connections) }
        assertEquals(packagePlan.sourceCatalog, RegistryTextUpgradePlanProbe.catalog(url, work))
        RegistryTextUpgrade.install(work, connections)
        assertEquals(packagePlan.targetCatalog, RegistryTextUpgradePlanProbe.catalog(url, work))
        val btree = assertThrows(SQLException::class.java) {
            connections().use { it.execute("CREATE UNIQUE INDEX registry_btree_probe ON $TABLE (tenant_id, a_bounded)") }
        }
        assertEquals("54000", btree.sqlState)
        assertStoreValues(PostgresUnitOfWork(connections), oldValue)
        RegistryTextEqualityProbe(connections, store, TYPE, revision).verify(tenant)
    }

    private fun withStandCauses(schema: ByteArray): ByteArray {
        val source = schema.decodeToString()
        val extension = Referenzschema.standCauses().toByteArray().decodeToString()
        return (source.substringBefore("\nversion:") + "\n" +
            extension.substringAfter("tables:\n").substringBefore("\nversion:") +
            "\nversion:" + source.substringAfterLast("version:")).encodeToByteArray()
    }

    private fun assertRegistryDerivation(historicalUrl: String, historical: ByteArray) {
        val affected = setOf(TABLE, HISTORY)
        val current = PostgresSchema.derive(snapshots, javaClass.classLoader, emptyList()).toByteArray()
        val currentTables = schemaTables(current, affected).decodeToString()
        val provenance = "      provenance: { type: json }"
        val historyStart = "  $HISTORY:\n    columns:\n      id: { required: true, type: uuid }\n"
        val historicalTables = schemaTables(historical, affected).decodeToString()
        assertEquals(historicalTables.replace(historyStart, "$historyStart$provenance\n"), currentTables)
        val textUpgradeTables = currentTables.replace("$historyStart$provenance\n", historyStart).encodeToByteArray()
        val registryUrl = installProbeDdl("registry_text_current", generatePostgresDdl(work, textUpgradeTables))
        val expected = DriverManager.getConnection(historicalUrl).use { RegistryTextUpgrade.catalogDigest(it, affected) }
        val actual = DriverManager.getConnection(registryUrl).use { RegistryTextUpgrade.catalogDigest(it, affected) }
        assertEquals(expected, actual)
    }

    private fun rejectInvalidPackage() {
        val ddl = work.resolve("up.sql")
        val report = work.resolve("report.json")
        val originalDdl = Files.readString(ddl)
        val originalReport = Files.readString(report)
        val fields = (JsonReader.read(originalReport) as Map<*, *>).entries.associate { (key, value) ->
            (key as String) to value
        }
        val statements = fields["statements"] as List<*>
        Files.writeString(ddl, "$originalDdl\n\nCOMMIT;")
        Files.writeString(report, CanonicalJson.write(fields + ("statements" to (statements + mapOf("sql" to "COMMIT;")))))
        val forbidden = assertThrows(IllegalArgumentException::class.java) {
            RegistryTextUpgrade.install(work) { error("kein Datenbankzugriff vor der Artefaktprüfung") }
        }
        assertEquals("Unzulässige DDL-Anweisung", forbidden.message)
        Files.writeString(ddl, originalDdl)
        Files.writeString(report, originalReport.replace("PG_TYPE_CONVERSION_APPLIED", "PG_USING_EXPRESSION_APPLIED"))
        val conversion = assertThrows(IllegalArgumentException::class.java) {
            RegistryTextUpgrade.install(work) { error("kein Datenbankzugriff vor der Artefaktprüfung") }
        }
        assertEquals("Typänderung ohne text-to-json-string", conversion.message)
        Files.writeString(report, originalReport)
    }

    private fun insertOld(connection: Connection) = connection.use {
        val oldValue = it.createStatement().use { statement ->
            statement.executeQuery("SELECT left(string_agg(md5(n::text), '' ORDER BY n), 2676) " +
                "FROM generate_series(1, 84) AS n").use { rows ->
                check(rows.next())
                rows.getString(1)
            }
        }
        it.prepareStatement("INSERT INTO $TABLE (tenant_id, id, schema_version, version, a_bounded, a_unbounded) " +
            "VALUES (?, ?, ?, 1, ?, ?)").use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, OLD_ID)
            statement.setString(3, revision)
            statement.setString(4, oldValue)
            statement.setString(5, looksLikeMarker)
            statement.executeUpdate()
        }
        it.prepareStatement("INSERT INTO $HISTORY (tenant_id, id, schema_version, version, state) " +
            "SELECT tenant_id, id, schema_version, version, jsonb_build_object('bounded', a_bounded, " +
            "'unbounded', a_unbounded) FROM $TABLE WHERE tenant_id = ? AND id = ?").use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, OLD_ID)
            statement.executeUpdate()
        }
        oldValue
    }

    private fun storedTexts(url: String) = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT a_bounded, a_unbounded, a_plain FROM $TABLE").use { rows ->
                check(rows.next())
                (1..3).map(rows::getString)
            }
        }
    }

    private fun assertStoreValues(unit: PostgresUnitOfWork, oldValue: String) {
        val marker = TypedValue.Text("\u0000ä\u0000\u0000😀\u0000")
        val plain = TypedValue.Text(looksLikeMarker)
        val long = TypedValue.Text((1..118).joinToString("") { Sha256.hex(it.toString()).takeLast(32) })
        val old = objectAt(tenant, OLD_ID, mapOf("bounded" to TypedValue.Text(oldValue), "unbounded" to plain))
        val first = objectAt(tenant, FIRST_ID, mapOf("bounded" to long, "unbounded" to marker, "plain" to plain))
        val second = objectAt(tenant, SECOND_ID, mapOf("unbounded" to marker, "plain" to plain))
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(old, store.find(tx, tenant, TYPE, OLD_ID, false))
            assertEquals(listOf(old), store.versions(tx, tenant, TYPE, OLD_ID))
            store.insertFixture(tx, tenant, first)
            store.insertFixture(tx, tenant, second)
            assertEquals(first, store.find(tx, tenant, TYPE, FIRST_ID, false))
            assertEquals(listOf(first), store.versions(tx, tenant, TYPE, FIRST_ID))
            assertEquals(listOf(FIRST_ID), store.pageByValue(tx, tenant, TYPE, "unbounded", ValueMatch.COLUMN,
                listOf(marker), null, 1).map { it.id })
            assertEquals(listOf(SECOND_ID), store.pageByValue(tx, tenant, TYPE, "unbounded", ValueMatch.COLUMN,
                listOf(marker), FIRST_ID, 1).map { it.id })
            assertEquals(listOf(OLD_ID, FIRST_ID, SECOND_ID), store.pageByValue(tx, tenant, TYPE, "unbounded",
                ValueMatch.COLUMN, listOf(marker, plain), null, 3).map { it.id })
            assertEquals(listOf(FIRST_ID, SECOND_ID), store.pageByValue(tx, tenant, TYPE, "plain", ValueMatch.COLUMN,
                listOf(plain), null, 3).map { it.id })
        }
        unit.execute(TransactionScope.Tenant(other)) { tx -> store.insertFixture(tx, other, first.copy(tenantId = other)) }
        val duplicate = assertThrows(StoreViolation::class.java) {
            unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                store.insertFixture(tx, tenant, first.copy(id = UUID.randomUUID()))
            }
        }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, duplicate.code)
        assertEquals("bounded", duplicate.attributeId)
    }

    private fun objectAt(tenant: TenantId, id: UUID, values: Map<String, TypedValue>) =
        ObjectInstance(tenant, id, TYPE, revision, 1, values)

    private fun Connection.execute(sql: String) = createStatement().use { it.execute(sql) }

    class Types : TypeModuleProvider {
        override val types = listOf(UpgradeObject::class.java)
    }

    @ObjectType(TYPE)
    data class UpgradeObject(
        @Unique @Size(max = 4096) val bounded: String?,
        @Indexed val unbounded: String?,
        val plain: String?,
    )

    companion object {
        private const val TYPE = "registry_text_upgrade"
        private const val TABLE = "obj_registry_text_upgrade"
        private const val HISTORY = "obj_registry_text_upgrade_history"
            private val OLD_ID = UUID(0, 1)
        private val FIRST_ID = UUID(0, 2)
        private val SECOND_ID = UUID(0, 3)
    }
}
