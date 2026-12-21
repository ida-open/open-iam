package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.model.PackageLoad
import java.sql.Connection
import java.sql.ResultSet

/** Transaktionale Einrichtung der Wirkbeginne und Abbruchfestlegungen für den Entwicklungsaltbestand. */
object PostgresProcessActivationUpgrade {
    /** [connection] gehört dem Aufrufer; Altanwendungen sind vor der Einrichtung beendet. */
    fun install(connection: Connection, generatedDdl: String) {
        require(connection.autoCommit)
        connection.autoCommit = false
        try {
            connection.createStatement().use { statement ->
                statement.execute("SET LOCAL search_path TO public")
                statement.execute(
                    "LOCK TABLE blf_rule_package_state, blf_rule_package_lifecycle, blf_rule_package_receipt, " +
                        "blf_process_instance IN SHARE ROW EXCLUSIVE MODE",
                )
                statement.executeQuery(
                    "SELECT to_regclass('public.blf_process_effective') IS NULL, " +
                        "to_regclass('public.blf_process_abort') IS NULL",
                ).use { rows ->
                    check(rows.next() && rows.getBoolean(1) && rows.getBoolean(2)) {
                        "Prozessaktivierungs-Upgrade angehalten: Zieltabelle bereits vorhanden. " +
                            "Die Anleitung beschreibt die Wiederherstellung vor einem erneuten Upgrade."
                    }
                }
                statement.executeQuery(orphanedLifecycle).use { rows ->
                    if (rows.next()) unclear(rows.getString("tenant_id"), rows.getString("package_id"), rows.getString("version"))
                }
                statement.executeQuery(activeRegular).use { rows ->
                    while (rows.next()) checkActive(rows)
                }
                statement.execute(generatedDdl)
            }
            connection.commit()
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    /** Nur ein vollständiger, kanonischer und strukturell lesbarer aktiver Regelstand ist ein prüfbarer Altbestand. */
    private fun checkActive(rows: ResultSet) {
        val tenant = rows.getString("tenant_id")
        val packageId = rows.getString("package_id")
        val version = rows.getString("active_version") ?: unclear(tenant, packageId, null)
        val digest = rows.getString("active_digest") ?: unclear(tenant, packageId, version)
        val sequence = rows.getObject("active_sequence", Long::class.javaObjectType) ?: unclear(tenant, packageId, version)
        if (rows.getString("state_key") != "package:$packageId" || rows.getString("status") != "PUBLISHED" ||
            rows.getLong("published_count") != 1L || rows.getObject("receipt_sequence", Long::class.javaObjectType) != sequence
        ) unclear(tenant, packageId, version)
        val canonical = rows.getString("content") ?: unclear(tenant, packageId, version)
        val read = try {
            PackageLoad.read(canonical, RejectedStand(packageId, version, digest), null)
        } catch (_: RuntimeException) {
            unclear(tenant, packageId, version)
        }
        if (read.content.processAborts.isNotEmpty()) unclear(tenant, packageId, version)
        check(read.content.processes.isEmpty()) {
            "Prozessaktivierungs-Upgrade angehalten: aktive Prozessdefinition in Mandant $tenant, Paket $packageId/$version."
        }
    }

    private fun unclear(tenant: String, packageId: String, version: String?): Nothing =
        throw IllegalStateException("Prozessaktivierungs-Upgrade angehalten: unklarer Stand in Mandant $tenant, Paket $packageId/$version.")

    private val activeRegular = """
        SELECT s.tenant_id, s.package_id, s.state_key, s.active_version, s.active_digest, s.active_sequence,
            r.content, r.sequence AS receipt_sequence, l.status,
            (SELECT count(*) FROM blf_rule_package_lifecycle AS p
                WHERE p.tenant_id = s.tenant_id AND p.package_id = s.package_id AND p.status = 'PUBLISHED') AS published_count
        FROM blf_rule_package_state AS s
        LEFT JOIN blf_rule_package_lifecycle AS l ON l.tenant_id = s.tenant_id AND l.package_id = s.package_id
            AND l.version = s.active_version AND l.digest = s.active_digest
        LEFT JOIN blf_rule_package_receipt AS r ON r.tenant_id = s.tenant_id AND r.package_id = s.package_id
            AND r.version = s.active_version AND r.digest = s.active_digest
        WHERE s.state_key LIKE 'package:%'
    """.trimIndent()

    private val orphanedLifecycle = """
        SELECT l.tenant_id, l.package_id, l.version
        FROM blf_rule_package_lifecycle AS l
        WHERE l.status = 'PUBLISHED' AND NOT EXISTS (
            SELECT 1 FROM blf_rule_package_state AS s
            WHERE s.tenant_id = l.tenant_id AND s.package_id = l.package_id
                AND s.active_version = l.version AND s.active_digest = l.digest
        )
        LIMIT 1
    """.trimIndent()
}
