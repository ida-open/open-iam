package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Die Mandantentabellen aus den Modulressourcen sind die Tabellen mit `tenant_id`, die das Schema mit den Artefakten von
 * [Referenzschema.module] gegenüber dem Schema ohne Module hinzufügt; jede liegt in der Datenbank. Je Tabelle tragen
 * A und B eine Zeile mit Werten nach dem Spaltentyp. `eraseTenant` mit A auf jedem Speicher von
 * [Basiskomposition.recordStores], wiederholt bis 0, lässt in keiner dieser Tabellen eine Zeile von A, und die Zeile
 * von B steht in jeder noch. Beide Mandanten tragen `erasureStartedAt`: Ab dann überträgt der Archivversand der
 * Komposition ihre ausstehenden Vermerke nicht mehr, und die Zeile in `iam_mark_pending` bleibt bis `eraseTenant`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AustrittUeberAlleModuleTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections,
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )

    @AfterAll
    fun closeApp() {
        app.close()
    }

    /** @spec SPEC-446 Nr. 3 i) Direkte RecordStore-Löschung für A in jeder Modultabelle */
    @Test
    fun `eraseTenant auf jedem Speicher der Komposition leert die Modultabellen von A und lässt B stehen`() {
        val tables = moduleTenantTables()
        val a = newTenant()
        val b = newTenant()
        for (tenant in listOf(a, b)) {
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                val entry = MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, UUID.randomUUID().toString(),
                    MarkOp.CLEAR, null, Instant.EPOCH)
                app.durableMarkLedger.record(tx, tenant, entry)
            }
        }
        connections().use { connection ->
            for (table in tables - setOf("iam_mark_pending", "iam_closed_mark")) {
                insertRow(connection, table, a)
                insertRow(connection, table, b)
            }
            assertEquals(tables.associateWith { 1 }, tables.associateWith { rows(connection, it, a) })
        }
        erase(a)
        connections().use { connection ->
            assertEquals(tables.associateWith { 0 }, tables.associateWith { rows(connection, it, a) })
            assertEquals(tables.associateWith { 1 }, tables.associateWith { rows(connection, it, b) })
        }
        erase(b)
    }

    private fun erase(tenant: TenantId) {
        for (store in app.recordStores) {
            while (app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
                    store.eraseTenant(it, tenant, ERASE_LIMIT)
                } > 0) {
                continue
            }
        }
    }

    /** Die Mandantentabellen, die die Modulressourcen der Installation dem Schema hinzufügen, gegen die Datenbank. */
    private fun moduleTenantTables(): List<String> {
        val loader = javaClass.classLoader
        val added = tableNames(PostgresSchema.derive(emptyList(), loader, Referenzschema.module).toByteArray()) -
            tableNames(PostgresSchema.derive(emptyList(), loader, emptyList()).toByteArray())
        val tenantTables = added.filterNot { it.startsWith("blf_installation_") }.sorted()
        val withTenant = connections().use { connection ->
            connection.prepareStatement(
                "SELECT table_name FROM information_schema.columns WHERE table_schema = 'public' " +
                    "AND column_name = 'tenant_id'",
            ).use { statement ->
                statement.executeQuery().use { rows -> buildSet { while (rows.next()) add(rows.getString(1)) } }
            }
        }
        assertTrue(tenantTables.isNotEmpty(), "keine Modultabelle")
        assertEquals(tenantTables, tenantTables.filter { it in withTenant }, "Modultabelle ohne tenant_id in der DB")
        return tenantTables
    }

    private fun tableNames(schema: ByteArray): Set<String> =
        TABLE.findAll(schema.decodeToString().substringAfter("\ntables:\n")).map { it.groupValues[1] }.toSet()

    /** Ein Mandant im Löschlauf nach dessen erster Transaktion (SPEC-301 Nr. 5 b)). */
    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(it), TenantState.DELETION_PENDING, 1,
                Instant.EPOCH, deletionDueAt = Instant.EPOCH, erasureStartedAt = Instant.EPOCH))
        }
    }

    /** Eine Zeile mit `tenant_id` und einem Wert je Pflichtspalte ohne Vorgabe, nach deren Typ. */
    private fun insertRow(connection: Connection, table: String, tenant: TenantId) {
        val columns = connection.prepareStatement(
            "SELECT column_name, udt_name FROM information_schema.columns WHERE table_schema = 'public' " +
                "AND table_name = ? AND (column_name = 'tenant_id' " +
                "OR (is_nullable = 'NO' AND column_default IS NULL)) " +
                "ORDER BY ordinal_position",
        ).use { statement ->
            statement.setString(1, table)
            statement.executeQuery().use { rows ->
                buildList { while (rows.next()) add(rows.getString(1) to rows.getString(2)) }
            }
        }
        val values = columns.map { (name, type) -> if (name == "tenant_id") "'${tenant.value}'" else value(type) }
        connection.createStatement().use {
            it.executeUpdate(
                "INSERT INTO $table (${columns.joinToString(", ") { (name, _) -> "\"$name\"" }}) " +
                    "VALUES (${values.joinToString(", ")})",
            )
        }
    }

    private fun value(type: String): String = when (type) {
        "text", "varchar", "bpchar" -> "'v${UUID.randomUUID().toString().take(8)}'"
        "int2", "int4", "int8" -> "${(1..1_000_000).random()}"
        "numeric" -> "1"
        "bool" -> "false"
        "date" -> "DATE '2030-01-01'"
        "timestamptz" -> "TIMESTAMPTZ '2030-01-01 00:00:00+00'"
        "timestamp" -> "TIMESTAMP '2030-01-01 00:00:00'"
        "uuid" -> "'${UUID.randomUUID()}'::uuid"
        "json", "jsonb" -> "'{}'::$type"
        else -> error("kein Wert für den Spaltentyp $type")
    }

    private fun rows(connection: Connection, table: String, tenant: TenantId): Int =
        connection.prepareStatement("SELECT count(*) FROM $table WHERE tenant_id = ?").use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> rows.next(); rows.getInt(1) }
        }

    private companion object {
        const val ERASE_LIMIT = 7
        val TABLE = Regex("(?m)^  ([a-z0-9_]+):$")
    }
}
