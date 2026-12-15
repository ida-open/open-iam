package io.github.pt9912.openiam.blf.persistence.postgresql

import java.math.BigDecimal
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.ResultSetMetaData
import java.sql.Savepoint
import java.sql.Types

/** Anweisungen und Savepoints des RecordStore bleiben auf derselben Transaktionsverbindung. */
internal interface RecordSql {
    fun <T> query(sql: String, parameters: List<Any?>, read: (RecordRows) -> T): T
    fun update(sql: String, parameters: List<Any?>): Int
    fun execute(sql: String, parameters: List<Any?>)
    fun savepoint(): Savepoint
    fun rollback(savepoint: Savepoint)
    fun release(savepoint: Savepoint)
}

/** Rohe Metadaten des Abfrageergebnisses in JDBC-Spaltenreihenfolge. */
internal interface RecordMetadata {
    val count: Int
    fun name(index: Int): String
    fun type(index: Int): String
    fun precision(index: Int): Int
    fun scale(index: Int): Int
}

internal interface RecordRows {
    val metadata: RecordMetadata
    fun next(): Boolean
    fun text(index: Int): String?
    fun boolean(index: Int): Boolean?
    fun integer(index: Int): Long?
    fun decimal(index: Int): BigDecimal?
    fun <T : Any> value(index: Int, type: Class<T>): T?
}

/** Kanonischer JSON-Text für die SQL-Bindung als JSONB-Wert. */
internal data class RecordJsonParameter(val text: String)

internal class JdbcRecordSql(private val connection: Connection) : RecordSql {
    override fun <T> query(sql: String, parameters: List<Any?>, read: (RecordRows) -> T): T =
        statement(sql, parameters) { it.executeQuery().use { rows -> read(JdbcRecordRows(rows)) } }

    override fun update(sql: String, parameters: List<Any?>): Int =
        statement(sql, parameters) { it.executeUpdate() }

    override fun execute(sql: String, parameters: List<Any?>) {
        statement(sql, parameters) { it.execute() }
    }

    override fun savepoint(): Savepoint = connection.setSavepoint()
    override fun rollback(savepoint: Savepoint) = connection.rollback(savepoint)
    override fun release(savepoint: Savepoint) = connection.releaseSavepoint(savepoint)

    private fun <T> statement(sql: String, parameters: List<Any?>, work: (PreparedStatement) -> T): T =
        connection.prepareStatement(sql).use { statement ->
            parameters.forEachIndexed { index, value -> statement.bindRecordParameter(index + 1, value) }
            work(statement)
        }
}

internal fun PreparedStatement.bindRecordParameter(index: Int, value: Any?) {
    when (value) {
        null -> setNull(index, Types.NULL)
        is String -> setString(index, value)
        is Boolean -> setBoolean(index, value)
        is Int -> setInt(index, value)
        is Long -> setLong(index, value)
        is BigDecimal -> setBigDecimal(index, value)
        is RecordJsonParameter -> setObject(index, value.text, Types.OTHER)
        else -> setObject(index, value)
    }
}

private class JdbcRecordMetadata(private val metadata: ResultSetMetaData) : RecordMetadata {
    override val count: Int get() = metadata.columnCount
    override fun name(index: Int): String = metadata.getColumnName(index)
    override fun type(index: Int): String = metadata.getColumnTypeName(index)
    override fun precision(index: Int): Int = metadata.getPrecision(index)
    override fun scale(index: Int): Int = metadata.getScale(index)
}

private class JdbcRecordRows(private val rows: ResultSet) : RecordRows {
    override val metadata: RecordMetadata by lazy { JdbcRecordMetadata(rows.metaData) }

    override fun next(): Boolean = rows.next()
    override fun text(index: Int): String? = rows.getString(index)
    override fun boolean(index: Int): Boolean? = rows.getBoolean(index).takeUnless { rows.wasNull() }
    override fun integer(index: Int): Long? = rows.getLong(index).takeUnless { rows.wasNull() }
    override fun decimal(index: Int): BigDecimal? = rows.getBigDecimal(index)
    override fun <T : Any> value(index: Int, type: Class<T>): T? = rows.getObject(index, type)
}
