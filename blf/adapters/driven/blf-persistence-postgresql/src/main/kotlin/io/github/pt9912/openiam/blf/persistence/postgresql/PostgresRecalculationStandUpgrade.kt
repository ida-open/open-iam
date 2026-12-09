package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/** Transaktionaler Übergang zur vom neutralen Schema abgeleiteten Berechnungsstand-Tabelle. */
object PostgresRecalculationStandUpgrade {
    /**
     * Installiert [generatedDdl] nach der Prüfung des Altbestands. Vor dem Aufruf sind die alten Replikate beendet.
     * [connection] gehört dem Aufrufer und beginnt im Auto-Commit-Modus.
     */
    fun install(connection: Connection, generatedDdl: String) {
        require(connection.autoCommit)
        connection.autoCommit = false
        try {
            connection.createStatement().use { statement ->
                statement.execute("SET LOCAL search_path TO public")
                statement.execute(
                    "LOCK TABLE blf_recalculation_job, blf_activation_job, blf_rule_package_lifecycle, " +
                        "blf_rule_package_receipt IN SHARE ROW EXCLUSIVE MODE",
                )
                statement.executeQuery(jobConflict).use { rows ->
                    check(!rows.next()) {
                        val pending = rows.getString("pending_id")
                        val completed = rows.getString("completed_id")
                        val tenant = rows.getString("tenant_id")
                        "Berechnungsstand-Upgrade angehalten. Offener Auftrag $pending und Abschluss $completed " +
                            "im Mandanten $tenant."
                    }
                }
                statement.executeQuery(activationConflict).use { rows ->
                    check(!rows.next()) {
                        val packageId = rows.getString("package_id")
                        val sequence = rows.getLong("sequence")
                        val typeId = rows.getString("type_id")
                        val completed = rows.getString("completed_id")
                        val tenant = rows.getString("tenant_id")
                        "Berechnungsstand-Upgrade angehalten. Offene Aktivierungsgruppe $packageId#$sequence/$typeId " +
                            "und Abschluss $completed im Mandanten $tenant."
                    }
                }
                statement.executeQuery("SELECT to_regclass('public.blf_recalculation_stand') IS NULL").use { rows ->
                    check(rows.next() && rows.getBoolean(1)) {
                        "Zieltabelle blf_recalculation_stand bereits vorhanden. Workerstart bleibt gesperrt. " +
                            "Die Anleitung beschreibt die Wiederherstellung vor einem erneuten Upgrade."
                    }
                }
                statement.execute(generatedDdl)
            }
            connection.commit()
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    /** Eine aktivierte Version hat genau einen Lebenszyklus und eine dazu passende Quittung. */
    private fun sequenceOf(job: String): String = """
        SELECT CASE WHEN count(*) = 1 THEN min(receipt.sequence) END AS sequence
        FROM blf_rule_package_lifecycle AS lifecycle
        LEFT JOIN blf_rule_package_receipt AS receipt USING (tenant_id, package_id, version, digest)
        WHERE lifecycle.tenant_id = $job.tenant_id AND lifecycle.package_id = $job.rule_package_id
            AND lifecycle.version = $job.rule_package_version AND lifecycle.status <> 'DRAFT'
    """.trimIndent()

    private val jobConflict = """
        SELECT pending.tenant_id, pending.job_id AS pending_id, completed.job_id AS completed_id
        FROM blf_recalculation_job AS pending
        JOIN blf_recalculation_job AS completed
            ON completed.tenant_id = pending.tenant_id AND completed.object_id = pending.object_id
            AND completed.rule_package_id = pending.rule_package_id AND completed.status = 'COMPLETED'
            AND completed.rule_package_version <> pending.rule_package_version
        LEFT JOIN LATERAL (${sequenceOf("pending")}) AS older ON true
        LEFT JOIN LATERAL (${sequenceOf("completed")}) AS newer ON true
        WHERE pending.status IN ('PENDING', 'IN_PROGRESS', 'QUARANTINED')
            AND (older.sequence IS NULL OR newer.sequence IS NULL OR newer.sequence > older.sequence)
        LIMIT 1
    """.trimIndent()

    private val activationConflict = """
        SELECT pending.tenant_id, pending.package_id, pending.sequence, pending.type_id,
            completed.job_id AS completed_id
        FROM blf_activation_job AS pending
        JOIN blf_recalculation_job AS completed
            ON completed.tenant_id = pending.tenant_id AND completed.rule_package_id = pending.package_id
            AND completed.type_id = pending.type_id AND completed.status = 'COMPLETED'
            AND (pending.cursor IS NULL OR completed.object_id > pending.cursor)
        LEFT JOIN LATERAL (${sequenceOf("completed")}) AS newer ON true
        WHERE NOT pending.completed AND (newer.sequence IS NULL OR newer.sequence > pending.sequence)
        LIMIT 1
    """.trimIndent()
}
