package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der gebundene JDBC-Auftrag trägt Schlüssel, Urheber und Reihenfolge der regulären Speicheroperationen. */
class JdbcStandCausesTest {
    private val tenant = TenantId("werk")
    private val id = UUID(0, 1)
    private val role = UUID(0, 2)
    private val type = "device"
    private val anchor = StandKey.Position(type, id)
    private val property = StandKey.Position(type, id, "name")
    private val edge = StandKey.Edges(type, id, "owner")
    private val assignment = StandKey.Assignments(id, role)
    private val first = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "anna")))
    private val second = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(ActorRecord("test", "bela")))
    private val operation = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val unknown = CauseSet.of(operation.origins, operation.actors, unknown = true)
    private val anchorKey = """["position","device","$id",null]"""
    private val propertyKey = """["position","device","$id","name"]"""
    private val edgeKey = """["edges","device","$id","owner"]"""
    private val assignmentKey = """["assignments","$id","$role"]"""

    /** @spec SPEC-441 Nr. 4 g) Die tatsächliche Anlage übergibt den Kennungs- und Positionsschlüssel mit ihren Urhebern. */
    @Test
    fun `Ersttraeger und Vereinigung binden die jeweiligen Positionsschluessel`() {
        val jdbc = StandJdbcProbe()
        jdbc.lock(tenant, anchorKey)
        jdbc.carrier(tenant, anchorKey)
        jdbc.write(tenant, anchorKey, type, id, null, first, false)
        jdbc.lock(tenant, propertyKey)
        jdbc.carrier(tenant, propertyKey)
        jdbc.write(tenant, propertyKey, type, id, null, second, false)
        val access = JdbcStandCauses(jdbc.connection, tenant)
        access.initialize(ObjectInstance(tenant, id, type, "v1", 1, mapOf("name" to TypedValue.Text("Gerät"))),
            mapOf("\$id" to first, "name" to second))

        val store = PostgresStandCauseStore(noObjects())
        val tx = JdbcTransaction(TransactionScope.Tenant(tenant), jdbc.connection)
        jdbc.carrier(tenant, propertyKey, second, false)
        assertEquals(second, store.read(tx, tenant, property, null))
        jdbc.lock(tenant, propertyKey)
        jdbc.carrier(tenant, propertyKey, second, false)
        val united = CauseSet.of(first.origins + second.origins, first.actors + second.actors)
        jdbc.write(tenant, propertyKey, type, id, null, united, false)
        store.unite(tx, tenant, property, first)
        jdbc.lock(tenant, assignmentKey)
        jdbc.carrier(tenant, assignmentKey, first, false)
        jdbc.write(tenant, assignmentKey, "identity", id, role, united, false)
        store.unite(tx, tenant, assignment, second)
        jdbc.finished()
    }

    /** @spec SPEC-402 Nr. 7 h) Der gelesene Ersatz folgt dem Einrichtungsstand und der konkreten Position. */
    @Test
    fun `Lesen ohne Traeger folgt Anlage und Einrichtungssatz`() {
        val jdbc = StandJdbcProbe()
        val access = JdbcStandCauses(jdbc.connection, tenant)
        jdbc.carrier(tenant, anchorKey)
        assertEquals(unknown, access.read(anchor, null))
        jdbc.carrier(tenant, edgeKey)
        jdbc.carrier(tenant, anchorKey, first, false)
        assertEquals(first, access.read(edge, null))
        jdbc.carrier(tenant, assignmentKey)
        jdbc.carrier(tenant, """["position","identity","$id",null]""", second, false)
        assertEquals(second, access.read(assignment, null))
        jdbc.carrier(tenant, propertyKey)
        jdbc.carrier(tenant, anchorKey, unknown, true)
        jdbc.select(SETUP_READ, listOf(tenant.value, type), listOf(listOf("""["name","owner"]""")))
        assertEquals(unknown, access.read(property, null))
        jdbc.carrier(tenant, """["position","device","$id","later"]""")
        jdbc.carrier(tenant, anchorKey, unknown, true)
        jdbc.select(SETUP_READ, listOf(tenant.value, type), listOf(listOf("""["name","owner"]""")))
        assertEquals(operation, access.read(StandKey.Position(type, id, "later"), null))
        jdbc.lock(tenant, edgeKey)
        jdbc.carrier(tenant, edgeKey)
        jdbc.carrier(tenant, anchorKey, first, false)
        val united = CauseSet.of(first.origins + second.origins, first.actors + second.actors)
        jdbc.write(tenant, edgeKey, type, id, null, united, false)
        access.unite(edge, second)
        jdbc.finished()
    }

    /** @spec SPEC-402 Nr. 7 h) (1) Kantenmenge einer Relationsart, die der Einrichtungsstand nicht nennt */
    @Test
    fun `Kantenmenge einer spaeteren Relationsart beginnt und waechst ohne unknown`() {
        val jdbc = StandJdbcProbe()
        val access = JdbcStandCauses(jdbc.connection, tenant)
        val later = StandKey.Edges(type, id, "later")
        val laterKey = """["edges","device","$id","later"]"""
        fun missing(key: String) {
            jdbc.carrier(tenant, key)
            jdbc.carrier(tenant, anchorKey, unknown, true)
            jdbc.select(SETUP_READ, listOf(tenant.value, type), listOf(listOf("""["name","owner"]""")))
        }
        missing(edgeKey)
        assertEquals(unknown, access.read(edge, null))
        missing(laterKey)
        assertEquals(operation, access.read(later, null))
        jdbc.lock(tenant, laterKey)
        missing(laterKey)
        val united = CauseSet.of(operation.origins + second.origins, second.actors)
        jdbc.write(tenant, laterKey, type, id, null, united, false)
        access.unite(later, second)
        jdbc.finished()
    }

    /** @spec SPEC-402 Nr. 7 j) Die gebundene einmalige Einrichtung liest Seiten, schreibt Träger und hält den Typstand. */
    @Test
    fun `Einrichtung kennzeichnet Bestand und Wiederkehr laesst ihn unveraendert`() {
        val jdbc = StandJdbcProbe()
        val pages = mutableListOf<UUID?>()
        val tx = JdbcTransaction(TransactionScope.Installation, jdbc.connection)
        val objects = objectReads { args ->
            assertEquals(tx, args[0])
            assertEquals(tenant, args[1])
            assertEquals(type, args[2])
            assertEquals(200, args[4])
            val after = args[3] as UUID?
            pages += after
            if (after == null) listOf(ObjectEntry(id, 1)) else emptyList()
        }
        val store = PostgresStandCauseStore(objects)
        val setupKey = """["setup","device"]"""
        jdbc.lock(tenant, setupKey)
        jdbc.select(SETUP_READ, listOf(tenant.value, type))
        jdbc.lock(tenant, anchorKey)
        jdbc.carrier(tenant, anchorKey)
        jdbc.write(tenant, anchorKey, type, id, null, unknown, true)
        jdbc.update("INSERT INTO blf_stand_cause_setup (tenant_id, type_id, members) VALUES (?, ?, ?)",
            listOf(tenant.value, type, """["name","owner"]"""))
        assertTrue(store.recordSetupMarked(tx, tenant, type, setOf("owner", "name")))
        assertEquals(listOf(null, id), pages)
        jdbc.lock(tenant, setupKey)
        jdbc.select(SETUP_READ, listOf(tenant.value, type), listOf(listOf("""["name","owner"]""")))
        assertFalse(store.recordSetupMarked(tx, tenant, type, setOf("owner", "name")))
        assertEquals(listOf(null, id), pages)
        jdbc.finished()
    }

    /** @spec SPEC-441 Nr. 4 g) (4) Die Objektträgerentfernung bindet Typ und Kennung an beide Objektbezüge. */
    @Test
    fun `Objektentfernung bindet den gelesenen Schluessel vor dem Loeschen`() {
        val jdbc = StandJdbcProbe()
        val predicate = "tenant_id = ? AND ((object_type_id = ? AND object_id = ?) OR " +
            "(? = 'role' AND related_object_id = ?))"
        val parameters = listOf(tenant.value, type, id, type, id)
        jdbc.select("SELECT stand_key FROM blf_stand_cause WHERE $predicate ORDER BY stand_key COLLATE \"C\"",
            parameters, listOf(listOf(anchorKey)))
        jdbc.lock(tenant, anchorKey)
        jdbc.update("DELETE FROM blf_stand_cause WHERE $predicate", parameters)
        JdbcStandCauses(jdbc.connection, tenant).removeObject(type, id)
        jdbc.finished()
    }

    /** @spec SPEC-441 Nr. 4 g) (4) Die Tilgung trägt das Restlimit vom Stand- zum Einrichtungsspeicher weiter. */
    @Test
    fun `Begrenzte Tilgung gibt das Restlimit an die zweite Tabelle weiter`() {
        val jdbc = StandJdbcProbe()
        for ((table, limit) in listOf("blf_stand_cause" to 3, "blf_stand_cause_setup" to 2)) {
            jdbc.update("DELETE FROM $table WHERE ctid = ANY(ARRAY(SELECT ctid FROM $table WHERE tenant_id = ? LIMIT ?))",
                listOf(tenant.value, limit))
        }
        val store = PostgresStandCauseStore(noObjects())
        val tx = JdbcTransaction(TransactionScope.Tenant(tenant), jdbc.connection)
        assertEquals(2, store.eraseTenant(tx, tenant, 3))
        jdbc.finished()
    }

    /** @spec SPEC-256 Nr. 2 b) Der gebundene physische Katalog wird aus den ausgewählten Tabellen gelesen. */
    @Test
    fun `Katalog bindet die Tabellenmenge und den tatsaechlichen geordneten Inhalt`() {
        val jdbc = StandJdbcProbe()
        val tables = setOf("obj_device", "obj_device_history")
        jdbc.select(TABLES_READ, emptyList(), tables.map { listOf(it) })
        assertEquals(tables, PostgresCatalogDigest.tables(jdbc.connection))
        val catalog = listOf("""["column","obj_device","name","text",false]""",
            """["index","obj_device_history",true,true,"history_key"]""")
        jdbc.catalog(tables, catalog)
        assertEquals(Sha256.hex(catalog.joinToString("\n", postfix = "\n")),
            PostgresCatalogDigest.read(jdbc.connection, tables))
        jdbc.finished()
    }

    /** @spec SPEC-402 Nr. 7 j) Der gebundene Abschluss prüft bei regulärer Wiederkehr die fortbestehenden Trägertabellen. */
    @Test
    fun `Einrichter mit bestaetigtem Abschluss liest den gebundenen Erweiterungskatalog`() {
        val jdbc = StandJdbcProbe()
        val source = StandCauseUpgradeCatalog(setOf("obj_device"), "source-schema", "source-catalog")
        val extensionTables = setOf("blf_stand_cause", "blf_stand_cause_setup", "blf_installation_stand_cause_upgrade")
        val extensionRows = extensionTables.sorted().map { """["table","$it","r",false]""" }
        val extension = StandCauseUpgradeCatalog(extensionTables, "extension-schema",
            Sha256.hex(extensionRows.joinToString("\n", postfix = "\n")))
        val target = StandCauseUpgradeCatalog(source.tables + extensionTables, "target-schema", "target-catalog")
        val ddl = "schema extension"
        val layout = PostgresReplayInventory.layouts(setOf(type), setOf("owner")).manifest
        val binding = StandCauseUpgradeBinding("revision", source, target, extension, Sha256.hex(ddl), "positions", layout)
        val completion = CanonicalJson.write(listOf("revision", "source-schema", "source-catalog", "target-schema",
            "target-catalog", "extension-schema", extension.catalogDigest, Sha256.hex(ddl), "positions", Sha256.hex(layout)))
        assertEquals(completion, binding.completion())
        jdbc.execute("SET LOCAL search_path TO public", emptyList())
        jdbc.execute("SELECT pg_advisory_xact_lock(?)", listOf(AdvisoryLockKeys.standCauseUpgrade()))
        jdbc.select(TABLES_READ, emptyList(), target.tables.map { listOf(it) })
        jdbc.select("SELECT binding FROM blf_installation_stand_cause_upgrade WHERE singleton", emptyList(),
            listOf(listOf(completion)))
        jdbc.catalog(extensionTables, extensionRows)
        val tx = JdbcTransaction(TransactionScope.Installation, jdbc.connection)
        assertEquals(0, PostgresStandCauseUpgrade.install(tx, binding, ddl, setOf(type)) {
            error("abgeschlossene Einrichtung darf keinen neuen Setup-Auftrag ausführen")
        })
        jdbc.finished()
    }

    private fun noObjects() = objectReads { error("kein Objektbestand erwartet") }

    private fun objectReads(page: (Array<out Any?>) -> List<ObjectEntry>) =
        jdbcProxy(ObjectStoreReads::class.java) { method, args ->
            check(method == "page") { "unerwartete Objektlesung $method" }
            page(args)
        }
}

private const val TABLES_READ = "SELECT table_class.relname FROM pg_class table_class " +
    "JOIN pg_namespace scope ON scope.oid = table_class.relnamespace " +
    "WHERE scope.nspname = 'public' AND table_class.relkind IN ('r', 'p')"
private const val CATALOG_READ = "WITH managed AS ("
private const val CARRIER_READ = "SELECT causes, setup, confirmed_from, confirmed_by FROM blf_stand_cause WHERE tenant_id = ? AND stand_key = ?"
private const val SETUP_READ = "SELECT members FROM blf_stand_cause_setup WHERE tenant_id = ? AND type_id = ?"
private const val CARRIER_WRITE = "INSERT INTO blf_stand_cause (tenant_id, stand_key, object_type_id, object_id, " +
    "related_object_id, causes, setup, confirmed_from, confirmed_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, stand_key) " +
    "DO UPDATE SET causes = excluded.causes, setup = excluded.setup, " +
    "confirmed_from = excluded.confirmed_from, confirmed_by = excluded.confirmed_by"

/** JDBC-Auftragsprobe mit erwarteter Anweisung, Parameterbindung und vorgegebenen gelesenen Zeilen. */
private class StandJdbcProbe {
    private data class Step(
        val sql: String, val values: List<Any?>, val operation: String, val rows: List<List<Any?>> = emptyList(),
    )

    private val steps = ArrayDeque<Step>()
    private var arrayExpected: List<String>? = null
    private val sqlArray = jdbcProxy(java.sql.Array::class.java) { method, _ ->
        check(method == "free") { "unerwartete Array-Operation $method" }
        arrayExpected = null
        null
    }
    val connection = jdbcProxy(Connection::class.java) { method, args ->
        when (method) {
            "prepareStatement" -> {
                val step = steps.removeFirst()
                val sql = args.single() as String
                if (step.sql == CATALOG_READ) {
                    assertTrue(sql.startsWith(CATALOG_READ))
                    assertTrue(sql.contains("c.relname = ANY (?)"))
                    assertTrue(sql.endsWith("ORDER BY definition COLLATE \"C\""))
                } else assertEquals(step.sql, sql)
                statement(step)
            }
            "createArrayOf" -> {
                assertEquals("text", args[0])
                assertEquals(arrayExpected, (args[1] as Array<*>).toList())
                sqlArray
            }
            else -> error("unerwarteter Verbindungsaufruf $method")
        }
    }

    fun lock(tenant: TenantId, key: String) {
        steps += Step("SELECT pg_advisory_xact_lock(?)", listOf(AdvisoryLockKeys.standCause(tenant, key)), "execute")
    }

    fun carrier(tenant: TenantId, key: String, causes: CauseSet? = null, setup: Boolean = false) =
        select(CARRIER_READ, listOf(tenant.value, key), causes?.let { listOf(listOf(CauseSetCodec.write(it), setup, null, null)) }.orEmpty())

    fun write(tenant: TenantId, key: String, type: String, id: UUID, related: UUID?, causes: CauseSet, setup: Boolean) =
        update(CARRIER_WRITE, listOf(tenant.value, key, type, id, related, CauseSetCodec.write(causes), setup, null, null))

    fun select(sql: String, values: List<Any?>, rows: List<List<Any?>> = emptyList()) {
        steps += Step(sql, values, "executeQuery", rows)
    }

    fun execute(sql: String, values: List<Any?>) {
        steps += Step(sql, values, "execute")
    }

    fun update(sql: String, values: List<Any?>) {
        steps += Step(sql, values, "executeUpdate")
    }

    fun catalog(tables: Set<String>, definitions: List<String>) {
        check(arrayExpected == null)
        arrayExpected = tables.toList()
        select(CATALOG_READ, listOf(sqlArray), definitions.map { listOf(it) })
    }

    fun finished() {
        assertTrue(steps.isEmpty(), "offene JDBC-Aufträge: $steps")
        assertEquals(null, arrayExpected, "Katalogparameter ist freigegeben")
    }

    private fun statement(step: Step): PreparedStatement {
        val bound = sortedMapOf<Int, Any?>()
        return jdbcProxy(PreparedStatement::class.java) { method, args ->
            when (method) {
                "setString", "setLong", "setObject", "setBoolean", "setInt", "setArray" -> {
                    bound[args[0] as Int] = args[1]
                    null
                }
                "execute", "executeQuery", "executeUpdate" -> {
                    assertEquals(step.operation, method)
                    assertEquals(step.values.size, bound.size)
                    step.values.zip(bound.values).forEach { (expected, actual) ->
                        if (expected is java.sql.Array) assertTrue(expected === actual)
                        else assertEquals(expected, actual)
                    }
                    when (method) {
                        "executeQuery" -> rows(step.rows)
                        "executeUpdate" -> 1
                        else -> false
                    }
                }
                "close" -> null
                else -> error("unerwarteter Anweisungsaufruf $method")
            }
        }
    }

    private fun rows(values: List<List<Any?>>): ResultSet {
        var index = -1
        return jdbcProxy(ResultSet::class.java) { method, args ->
            when (method) {
                "next" -> ++index < values.size
                "getString", "getBoolean" -> values[index][(args[0] as Int) - 1]
                "close" -> null
                else -> error("unerwarteter Lesungsaufruf $method")
            }
        }
    }
}

private fun <T> jdbcProxy(type: Class<T>, call: (String, Array<out Any?>) -> Any?): T =
    type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
        call(method.name, args ?: emptyArray())
    })
