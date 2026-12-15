package io.github.pt9912.openiam.blf.persistence.postgresql

import java.math.BigDecimal
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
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

/** Physische Spaltenform aus dem Katalog des Abfrageergebnisses. */
internal data class RecordSqlColumn(val name: String, val type: String, val precision: Int = 0, val scale: Int = 0)

internal interface RecordRows {
    val columns: List<RecordSqlColumn>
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

private class JdbcRecordRows(private val rows: ResultSet) : RecordRows {
    override val columns: List<RecordSqlColumn> by lazy {
        val meta = rows.metaData
        (1..meta.columnCount).map { index ->
            val type = meta.getColumnTypeName(index)
            if (type == "numeric") {
                RecordSqlColumn(meta.getColumnName(index), type, meta.getPrecision(index), meta.getScale(index))
            } else {
                RecordSqlColumn(meta.getColumnName(index), type)
            }
        }
    }

    override fun next(): Boolean = rows.next()
    override fun text(index: Int): String? = rows.getString(index)
    override fun boolean(index: Int): Boolean? = rows.getBoolean(index).takeUnless { rows.wasNull() }
    override fun integer(index: Int): Long? = rows.getLong(index).takeUnless { rows.wasNull() }
    override fun decimal(index: Int): BigDecimal? = rows.getBigDecimal(index)
    override fun <T : Any> value(index: Int, type: Class<T>): T? = rows.getObject(index, type)
}
