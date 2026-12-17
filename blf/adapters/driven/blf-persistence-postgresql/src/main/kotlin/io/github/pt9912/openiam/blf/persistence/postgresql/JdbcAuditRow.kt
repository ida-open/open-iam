package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.ResultSet

internal class JdbcAuditRow(private val rows: ResultSet) : AuditRow {
    override fun raw(column: String): Any? = rows.getObject(column)
    override fun text(column: String): String? = rows.getString(column)
    override fun integer(column: String): Long = rows.getLong(column)
    override fun flag(column: String): Boolean = rows.getBoolean(column)
    override fun <T : Any> value(column: String, type: Class<T>): T? = rows.getObject(column, type)
}
