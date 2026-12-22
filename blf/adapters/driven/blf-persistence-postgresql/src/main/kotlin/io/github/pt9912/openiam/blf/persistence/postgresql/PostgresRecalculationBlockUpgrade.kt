package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/**
 * Transaktionaler Übergang der Vermerke zur Spalte `jobs` des neutralen Schemas. Vorhandene Vermerke behalten jedes
 * Feld und führen danach keinen beitragenden Auftrag (SPEC-441 Nr. 6 d)).
 */
object PostgresRecalculationBlockUpgrade {
    /**
     * Installiert [generatedDdl] und liefert, ob die Spalte fehlte; eine vorhandene bleibt unberührt, sodass der
     * Aufruf nach einer verlorenen Bestätigung wiederholbar ist. Vor dem Aufruf sind die alten Replikate beendet.
     * [connection] gehört dem Aufrufer und beginnt im Auto-Commit-Modus.
     */
    fun install(connection: Connection, generatedDdl: String): Boolean {
        require(connection.autoCommit)
        connection.autoCommit = false
        try {
            val missing = connection.createStatement().use { statement ->
                statement.execute("SET LOCAL search_path TO public")
                statement.execute("LOCK TABLE blf_recalculation_block IN ACCESS EXCLUSIVE MODE")
                val absent = statement.executeQuery(COLUMN_ABSENT).use { rows -> rows.next() && rows.getBoolean(1) }
                if (absent) {
                    statement.execute(generatedDdl)
                    val added = statement.executeQuery(COLUMN_ABSENT).use { rows -> rows.next() && !rows.getBoolean(1) }
                    check(added) { "Das DDL legte die Spalte jobs nicht an." }
                }
                absent
            }
            connection.commit()
            return missing
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    private val COLUMN_ABSENT = """
        SELECT NOT EXISTS (SELECT 1 FROM pg_attribute
        WHERE attrelid = 'public.blf_recalculation_block'::regclass AND attname = 'jobs' AND NOT attisdropped)
    """.trimIndent()
}
