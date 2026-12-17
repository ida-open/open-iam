package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Savepoint

/**
 * [RecordSql] über die Transaktionsverbindung.
 * Kopplung: Eintrag in `tools/repo/coverage/jdbc-ausnahmen.tsv`; die Klasse bleibt ohne Zweig.
 */
internal class JdbcRecordSql(private val connection: Connection) : RecordSql {
    override fun <T> query(sql: String, parameters: List<Any?>, read: (RecordRows) -> T): T =
        statement(sql, parameters) { it.executeQuery().use { rows -> read(JdbcRecordRows(rows)) } }

    override fun update(sql: String, parameters: List<Any?>): Int =
        statement(sql, parameters) { it.executeUpdate() }

    override fun updateEach(sql: String, parameters: List<List<Any?>>) {
        connection.prepareStatement(sql).use { statement ->
            parameters.forEach { values ->
                statement.bindParameters(values)
                statement.executeUpdate()
            }
        }
    }

    override fun execute(sql: String, parameters: List<Any?>) {
        statement(sql, parameters) { it.execute() }
    }

    override fun savepoint(): Savepoint = connection.setSavepoint()
    override fun rollback(savepoint: Savepoint) = connection.rollback(savepoint)
    override fun release(savepoint: Savepoint) = connection.releaseSavepoint(savepoint)

    private fun <T> statement(sql: String, parameters: List<Any?>, work: (PreparedStatement) -> T): T =
        connection.prepareStatement(sql).use { statement ->
            statement.bindParameters(parameters)
            work(statement)
        }
}
