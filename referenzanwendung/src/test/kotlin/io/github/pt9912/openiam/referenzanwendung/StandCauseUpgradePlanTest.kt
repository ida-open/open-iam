package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
import java.lang.reflect.Proxy
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Dump
import org.snakeyaml.engine.v2.api.DumpSettings
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

class StandCauseUpgradePlanTest {
    /** @spec SPEC-402 Nr. 7 j) Der Einrichtungsplan hält Snapshot-Mitglieder und die tatsächlich gebundenen Kataloge. */
    @Test
    fun `Modellprofil bindet Quelle Ziel und Erweiterung mit ihren wirklichen Inventaren`(@TempDir directory: Path) {
        val target = BlfModelComposition.schema()
        val inventory = checkNotNull(target.replayInventory).manifest
        val targetBytes = target.toByteArray()
        val extensionBytes = Referenzschema.standCauses().toByteArray()
        val targetTables = tableMap(targetBytes).keys
        val extensionTables = tableMap(extensionBytes).keys
        val sourceTables = targetTables - extensionTables
        val source = document(targetBytes).entries.associate { (key, value) -> key as String to value }.toMutableMap()
        source["tables"] = tableMap(targetBytes).filterKeys { it in sourceTables }
        val sourceText = Dump(DumpSettings.builder().build()).dumpToString(source)
        Files.writeString(directory.resolve("source.yaml"), sourceText)
        Files.write(directory.resolve("target.yaml"), targetBytes)
        Files.write(directory.resolve("extension.yaml"), extensionBytes)
        Files.writeString(directory.resolve("layout.manifest"), inventory)
        val ddl = "generated extension"
        Files.writeString(directory.resolve("up.sql"), ddl)

        val snapshot = BlfModelComposition.snapshot
        val plan = StandCauseUpgradePlan(directory, StandCauseUpgradeProfile(listOf(snapshot),
            PostgresRegisteredObjectStore(listOf(snapshot))))
        assertEquals(listOf(StandCauseSetupType(snapshot.typeId, snapshot.version,
            setOf("x_given_name", "x_family_name", "x_email", "x_display_name"))), plan.setupTypes)
        assertEquals(targetTables, plan.tables)
        assertEquals(Sha256.hex(sourceText), plan.sourceDigest)
        assertEquals(Sha256.hex(targetBytes.decodeToString()), plan.targetDigest)
        assertEquals(Sha256.hex(ddl), plan.ddlDigest)

        val sourceCatalog = UpgradeCatalogProbe(sourceTables, inventory)
        val targetCatalog = UpgradeCatalogProbe(targetTables, inventory)
        Referenzschema.prepareStandCauses(directory, "modell", "model-probe", sourceCatalog::open, targetCatalog::open)
        val bound = plan.binding()
        assertEquals("model-probe", bound.revision)
        assertEquals(sourceTables, bound.source.tables)
        assertEquals(targetTables, bound.target.tables)
        assertEquals(extensionTables, bound.extension.tables)
        assertEquals(catalogDigest(sourceTables), bound.source.catalogDigest)
        assertEquals(catalogDigest(targetTables), bound.target.catalogDigest)
        assertEquals(catalogDigest(extensionTables), bound.extension.catalogDigest)
        assertEquals(plan.reportDigest, bound.snapshotDigest)
        assertEquals(inventory, bound.layoutManifest)
        assertEquals(listOf(targetTables), sourceCatalog.selected)
        assertEquals(listOf(targetTables, extensionTables), targetCatalog.selected)
        assertEquals(1, sourceCatalog.closed)
        assertEquals(2, targetCatalog.closed)
        assertEquals(1, sourceCatalog.freed)
        assertEquals(2, targetCatalog.freed)
    }

    /** @spec SPEC-402 Nr. 7 h) Der historische Einrichtungssatz hält alte Namen und fachliche Aliaspositionen. */
    @Test
    fun `Legacyprofil liest die vollstaendige historische Positionen und Relationsinventur`() {
        val layouts = checkNotNull(javaClass.getResourceAsStream("/durchstich/schema/stand-cause-legacy-layouts.yaml"))
            .use { it.readAllBytes().decodeToString() }
        val source = tableMap(layouts.encodeToByteArray())
        val inventory = PostgresReplayInventory.layouts(setOf("identity", "role", "account"),
            setOf("identity_responsible", "role_assignment", "account_of"))
        val types = LegacyStandCauseSetup.types(source, inventory.manifest, "legacy-v1")
        assertEquals(inventory.manifest, LegacyStandCauseSetup.inventory().manifest)
        assertEquals(listOf("account", "identity", "role"), types.map { it.typeId })
        assertTrue(types.all { it.version == "legacy-v1" })
        val account = setOf("target_id", "targetId", "external_id", "externalId", "state", "service_account",
            "serviceAccount", "stable_id", "stableId", "account_of")
        assertEquals(account + setOf("activation_pending", "activationPending"), types[0].members)
        val earlier = layouts.lines().filterNot { "activation_pending:" in it }.joinToString("\n")
        val previous = LegacyStandCauseSetup.types(tableMap(earlier.encodeToByteArray()), inventory.manifest, "legacy")
        assertEquals(account, previous[0].members)
        assertEquals(setOf("x_given_name", "x_family_name", "x_email", "x_department", "x_display_name",
            "identity_responsible"), types[1].members)
        assertEquals(setOf("name", "permissions", "approval_required", "approvalRequired", "role_assignment"),
            types[2].members)
    }

    private fun document(bytes: ByteArray): Map<*, *> =
        Load(LoadSettings.builder().setSchema(CoreSchema()).build()).loadFromString(bytes.decodeToString()) as Map<*, *>

    private fun tableMap(bytes: ByteArray): Map<String, Any?> =
        (document(bytes)["tables"] as Map<*, *>).entries.associate { (name, value) -> name as String to value }
}

private fun catalogLines(tables: Set<String>): List<String> =
    tables.sorted().map { """["table","$it","r",false]""" }

private fun catalogDigest(tables: Set<String>): String =
    Sha256.hex(catalogLines(tables).joinToString("\n", postfix = "\n"))

/** Der Plan bindet seine tatsächlichen JDBC-Katalogabfragen an die erwartete neutrale Tabellenmenge. */
private class UpgradeCatalogProbe(private val installed: Set<String>, private val manifest: String) {
    val selected = mutableListOf<Set<String>>()
    var closed = 0
        private set
    var freed = 0
        private set

    fun open(): Connection {
        var names: Set<String>? = null
        val array = proxy(java.sql.Array::class.java) { method, _ ->
            check(method == "free") { "unerwartete Array-Operation $method" }
            names = null
            freed++
            null
        }
        return proxy(Connection::class.java) { method, args ->
            when (method) {
                "prepareStatement" -> statement(args.single() as String, array) { names ?: error("Katalogparameter fehlt") }
                "createArrayOf" -> {
                    assertEquals("text", args[0])
                    names = (args[1] as Array<*>).map { it as String }.toSet()
                    array
                }
                "close" -> {
                    check(names == null)
                    closed++
                    null
                }
                else -> error("unerwarteter Katalogverbindungsaufruf $method")
            }
        }
    }

    private fun statement(sql: String, array: java.sql.Array, names: () -> Set<String>): PreparedStatement =
        proxy(PreparedStatement::class.java) { method, args ->
            when (method) {
                "setArray" -> {
                    assertEquals(1, args[0])
                    assertTrue(args[1] === array)
                    selected += names()
                    null
                }
                "executeQuery" -> when {
                    sql.startsWith("SELECT table_class.relname") -> rows(installed.map { listOf(it) })
                    sql == "SELECT manifest, digest FROM blf_installation_replay_catalog WHERE singleton" ->
                        rows(listOf(listOf(manifest, Sha256.hex(manifest))))
                    sql.startsWith("WITH managed AS (") -> rows(catalogLines(installed.intersect(names())).map { listOf(it) })
                    else -> error("unerwartete Katalogabfrage $sql")
                }
                "close" -> null
                else -> error("unerwarteter Kataloganweisungsaufruf $method")
            }
        }

    private fun rows(values: List<List<String>>): ResultSet {
        var cursor = -1
        return proxy(ResultSet::class.java) { method, args ->
            when (method) {
                "next" -> ++cursor < values.size
                "getString" -> values[cursor][(args[0] as Int) - 1]
                "close" -> null
                else -> error("unerwartete Kataloglesung $method")
            }
        }
    }

    private fun <T> proxy(type: Class<T>, call: (String, Array<out Any?>) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
            call(method.name, args ?: emptyArray())
        })
}
