package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.sql.Statement

/** Ergänzt beide optionalen Angaben der Bestätigung gemeinsam, auch bei erneutem Aufruf (SPEC-441 Nr. 4 g)). */
object PostgresStandCauseConfirmationUpgrade {
    /** [connection] gehört dem Aufrufer. Alle Schreiber sind angehalten. */
    fun install(connection: Connection, generatedDdl: String): Boolean {
        require(connection.autoCommit)
        connection.autoCommit = false
        try {
            val added = connection.createStatement().use { statement ->
                statement.execute("SET LOCAL search_path TO public")
                statement.execute("LOCK TABLE blf_stand_cause IN ACCESS EXCLUSIVE MODE")
                val missing = statement.columns() == 0
                if (missing) statement.execute(generatedDdl)
                check(statement.columns() == 2) { "Die Bestätigungsfelder sind unvollständig." }
                missing
            }
            connection.commit()
            return added
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    private fun Statement.columns(): Int = executeQuery(
        """
        SELECT count(*), bool_and(atttypid = 'text'::regtype AND NOT attnotnull AND NOT atthasdef)
        FROM pg_attribute WHERE attrelid = 'public.blf_stand_cause'::regclass
        AND attname IN ('confirmed_from', 'confirmed_by') AND NOT attisdropped
        """.trimIndent(),
    ).use { rows ->
        check(rows.next())
        val count = rows.getInt(1)
        check(count == 0 || rows.getBoolean(2)) { "Unerwartetes Format der Bestätigungsfelder." }
        count
    }
}
