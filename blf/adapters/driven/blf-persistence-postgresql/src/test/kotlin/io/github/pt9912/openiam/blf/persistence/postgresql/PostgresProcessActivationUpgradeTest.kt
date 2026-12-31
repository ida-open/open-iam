package io.github.pt9912.openiam.blf.persistence.postgresql

import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Statement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Transaktionsgrenzen des Installers an der JDBC-Schnittstelle; SQL-Schema und Datenhaltung prüft die Integration. */
class PostgresProcessActivationUpgradeTest {
    /** @spec SPEC-441 Nr. 2 a) Geprüfte Einrichtung, DDL und Suche nach dem Nachweis in einer Transaktion. */
    @Test
    fun `Einrichtung prueft vor DDL und commitet gemeinsam`() {
        val probe = InstallerProbe()
        install(probe)
        assertEquals(operations + listOf("origin", "commit"), probe.operations)
    }

    /** @spec SPEC-441 Nr. 2 a) DDL-Abweisung rollt Einrichtung zurück, mit ursprünglicher Ausnahme. */
    @Test
    fun `DDL Abweisung rollt zurueck und behaelt Ausgangsfehler`() {
        val denied = SQLException("DDL nicht ausführbar")
        val rollback = SQLException("Rollback nicht verfügbar")
        val probe = InstallerProbe(ddlFailure = denied, rollbackFailure = rollback)
        val actual = assertThrows<SQLException> { install(probe) }
        assertSame(denied, actual)
        assertEquals(listOf(rollback), actual.suppressed.toList())
        assertEquals(operations + "rollback", probe.operations)
    }

    /** @spec SPEC-441 Nr. 2 a) Die Einrichtung übernimmt keine offene Transaktion des Aufrufers. */
    @Test
    fun `bereits offene Transaktion wird vor Einrichtung abgewiesen`() {
        val probe = InstallerProbe(autoCommit = false)
        assertThrows<IllegalArgumentException> { install(probe) }
        assertEquals(emptyList<String>(), probe.operations)
    }

    private fun install(probe: InstallerProbe) = ProcessActivationUpgradeFixture.install(probe.connection, DDL)

    private class InstallerProbe(
        private var autoCommit: Boolean = true,
        private val ddlFailure: SQLException? = null,
        private val rollbackFailure: SQLException? = null,
    ) {
        val operations = mutableListOf<String>()
        private val statement = proxy(Statement::class.java) { method, arguments ->
            when (method) {
                "execute" -> execute(arguments.single() as String)
                "executeQuery" -> query(arguments.single() as String)
                "close" -> null
                else -> error("nicht erwartet: $method")
            }
        }
        val connection = proxy(Connection::class.java) { method, arguments ->
            when (method) {
                "getAutoCommit" -> autoCommit
                "setAutoCommit" -> {
                    autoCommit = arguments.single() as Boolean
                    operations += "autoCommit:${arguments.single()}"
                    null
                }
                "createStatement" -> statement
                "prepareStatement" -> origin(arguments.single() as String)
                "commit" -> {
                    operations += "commit"
                    null
                }
                "rollback" -> {
                    operations += "rollback"
                    rollbackFailure?.let { throw it }
                    null
                }
                else -> error("nicht erwartet: $method")
            }
        }

        /** Die Installation dieser Probe führt keinen Nachweis der Modultabellen. */
        private fun origin(sql: String): PreparedStatement {
            if (sql.startsWith("SELECT pg_try_advisory_xact_lock")) return advisoryLock(sql)
            if (sql.startsWith("SELECT 1 FROM pg_catalog.unnest(ARRAY[")) {
                operations += if ("blf_process_instance" in sql) "sources" else "schema"
                return proxy(PreparedStatement::class.java) { method, _ ->
                    when (method) {
                        "executeQuery" -> proxy(ResultSet::class.java) { call, _ ->
                            if (call == "next") false else null
                        }
                        "close" -> null
                        else -> error("nicht erwartet: $method")
                    }
                }
            }
            assertEquals("SELECT 1 FROM pg_catalog.pg_class WHERE oid = pg_catalog.to_regclass(?)", sql)
            operations += "origin"
            return proxy(PreparedStatement::class.java) { method, arguments ->
                when (method) {
                    "setString" -> assertEquals(listOf(1, "blf_installation_module_origin"), arguments.toList())
                    "executeQuery" -> proxy(ResultSet::class.java) { call, _ -> if (call == "next") false else null }
                    "close" -> null
                    else -> error("nicht erwartet: $method")
                }
            }
        }

        private fun advisoryLock(sql: String): PreparedStatement {
            return proxy(PreparedStatement::class.java) { method, args ->
                when (method) {
                    "setLong" -> {
                        val key = args.last() as Long
                        val shared = key == AdvisoryLockKeys.moduleSchema()
                        val function = if (shared) "pg_try_advisory_xact_lock_shared" else "pg_try_advisory_xact_lock"
                        assertEquals("SELECT $function(?)", sql)
                        operations += "key:$key"
                        null
                    }
                    "executeQuery" -> proxy(ResultSet::class.java) { call, _ ->
                        when (call) {
                            "next", "getBoolean" -> true
                            else -> null
                        }
                    }
                    "close" -> null
                    else -> error("nicht erwartet: $method")
                }
            }
        }

        private fun execute(sql: String): Boolean {
            operations += when {
                sql == "SET LOCAL search_path TO public" -> "search_path"
                sql.startsWith("LOCK TABLE blf_rule_package_state,") -> "lock"
                sql == DDL -> "ddl"
                else -> error("nicht erwartete Anweisung: $sql")
            }
            if (sql == DDL) ddlFailure?.let { throw it }
            return false
        }

        private fun query(sql: String): ResultSet {
            val check = when {
                sql.startsWith("SELECT to_regclass(") -> "target"
                sql.startsWith("SELECT l.tenant_id,") -> "orphaned"
                sql.startsWith("SELECT count(*) FROM blf_rule_package_state") -> "count"
                sql.startsWith("SELECT s.tenant_id,") -> "active"
                else -> error("nicht erwartete Abfrage: $sql")
            }
            operations += check
            var first = check == "target" || check == "count"
            return proxy(ResultSet::class.java) { method, _ ->
                when (method) {
                    "next" -> first.also { first = false }
                    "getBoolean" -> true
                    "getLong" -> 0L
                    "close" -> null
                    else -> error("nicht erwartet: $method")
                }
            }
        }

        private fun <T> proxy(type: Class<T>, call: (String, Array<out Any?>) -> Any?): T =
            type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
                call(method.name, args ?: emptyArray())
            })
    }

    private companion object {
        val DDL = checkNotNull(PostgresProcessActivationUpgradeTest::class.java.getResourceAsStream(
            "/ddl/prozessaktivierung/schema.sql",
        )).use { it.readAllBytes().decodeToString() }
        val operations = listOf(
            "autoCommit:false", "search_path", "key:${AdvisoryLockKeys.modulePublication()}",
            "schema", "sources",
            "key:${AdvisoryLockKeys.moduleSchema()}", "key:${AdvisoryLockKeys.module("blf-process")}",
            "lock", "target", "orphaned", "count", "active", "ddl",
        )
    }
}
