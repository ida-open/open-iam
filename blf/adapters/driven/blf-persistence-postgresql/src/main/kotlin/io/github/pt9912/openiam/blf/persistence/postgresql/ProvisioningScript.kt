package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.sql.SQLException
import java.sql.Statement
import java.util.UUID

/**
 * Führt ein übergebenes DDL in der offenen Transaktion der Bereitstellung aus. Ein Sicherungspunkt davor belegt danach,
 * dass sie noch dieselbe ist: Jedes `COMMIT` oder `ROLLBACK` im Skript entfernt ihn, auch wenn eine spätere Anweisung
 * scheitert. Sein Name ist je Aufruf zufällig; ein Skript kann ihn in einer neuen Transaktion nicht selbst setzen.
 * Grenze: Was das Skript festgeschrieben hat, nimmt der Abbruch nicht zurück; das sagt die Meldung.
 */
internal object ProvisioningScript {
    fun execute(connection: Connection, ddl: String) = connection.createStatement().use { statement ->
        val mark = "open_iam_" + UUID.randomUUID().toString().replace("-", "")
        statement.execute("SAVEPOINT $mark")
        try {
            statement.execute(ddl)
        } catch (failure: SQLException) {
            requireOpen(statement, "ROLLBACK TO SAVEPOINT $mark", failure)
            throw failure
        }
        requireOpen(statement, "RELEASE SAVEPOINT $mark", null)
    }

    /** [failure] ist der Fehler des Skripts; die Meldung nennt ihn, und der Abbruch trägt ihn als Ursache. */
    private fun requireOpen(statement: Statement, command: String, failure: SQLException?) {
        try {
            statement.execute(command)
        } catch (lost: SQLException) {
            if (lost.sqlState == MARK_MISSING) {
                val script = failure?.message?.let { " Fehler im Skript: $it" }.orEmpty()
                throw IllegalStateException(ENDED + script, failure ?: lost)
            }
            failure?.addSuppressed(lost)
            throw failure ?: lost
        }
    }

    /** `invalid_savepoint_specification`; ohne offene Transaktion beginnt der Treiber vor der Anweisung eine neue. */
    private const val MARK_MISSING = "3B001"
    private const val ENDED = "Das Skript beendet die Transaktion der Bereitstellung. Sein Schema kann ohne Nachweis " +
        "festgeschrieben sein. Halten Sie die Anwendung angehalten und tragen Sie kein Modul aus. Stellen Sie die " +
        "Sicherung von vor dem Lauf wieder her, entfernen Sie BEGIN, COMMIT und ROLLBACK aus dem Skript und " +
        "wiederholen Sie den Lauf."
}
