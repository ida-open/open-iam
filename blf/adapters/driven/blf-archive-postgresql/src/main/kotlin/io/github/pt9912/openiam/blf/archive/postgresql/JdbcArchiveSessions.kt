package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID
import javax.net.ssl.SSLContext

internal class JdbcArchiveSessions(schema: String, private val context: SSLContext) : ArchiveSessions {
    private val quotedSchema = "\"${schema.replace("\"", "\"\"")}\""
    private val deletions = "$quotedSchema.\"blf_archive_deletion\""
    private val marks = "$quotedSchema.\"blf_archive_mark\""

    override fun open(login: ArchiveLogin): ArchiveSession = ArchiveJdbcSocketFactory.bound(context) { token ->
        JdbcArchiveSession(DriverManager.getConnection(login.url, login.jdbcProperties(token)), deletions, marks)
    }
}

private class JdbcArchiveSession(
    private val connection: Connection,
    private val deletions: String,
    private val marks: String,
) : ArchiveSession, ArchiveWrites by JdbcArchiveWrites(connection, deletions, marks) {
    override fun begin() { connection.autoCommit = false }
    override fun commit() = connection.commit()
    override fun rollback() = connection.rollback()
    override fun close() = connection.close()

    override fun isArchiveDatabase(): Boolean = connection.createStatement().use { statement ->
        val probe = "SELECT current_setting('server_encoding') = 'UTF8' AND NOT EXISTS (" +
            "SELECT 1 FROM pg_catalog.pg_class WHERE relname = 'blf_tenant' AND relkind IN ('r', 'p'))"
        statement.executeQuery(probe).use { rows -> rows.next() && rows.getBoolean(1) }
    }

    override fun checkDeletionTable() = checkTable(deletions,
        "tenant_id, entry_key, object_id, deleted_at, deleted_at_submicro, recorded_at, recorded_at_submicro")

    override fun checkMarkTable() = checkTable(marks,
        "tenant_id, category, mark_id, op, payload_digest, payload, recorded_at, recorded_at_submicro")

    private fun checkTable(table: String, columns: String) = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT $columns FROM $table LIMIT 0").close()
    }

    override fun readDeletions(query: ArchiveDeletionQuery): List<ArchiveDeletionRow> {
        val after = query.after
        val since = query.since
        val start = if (since == null) "" else "AND (deleted_at, deleted_at_submicro) >= (?, ?) "
        val boundary = if (after == null) "" else "AND ($DELETION_ORDER) > (?, ?, ?) "
        val sql = "SELECT object_id, deleted_at, deleted_at_submicro FROM $deletions " +
            "WHERE tenant_id COLLATE \"C\" = ? $start$boundary" +
            "ORDER BY $DELETION_ORDER LIMIT ?"
        return read(sql, bind = { statement ->
            statement.setString(1, query.tenantId.value)
            if (since != null) statement.timestamp(2, since)
            val next = if (since == null) 2 else 4
            if (after != null) {
                statement.timestamp(next, after.deletedAt)
                statement.setString(next + 2, after.key)
            }
            statement.setLong(if (after == null) next else next + 3, query.fetch)
        }) { row ->
            ArchiveDeletionRow(row.getObject("object_id", UUID::class.java), row.timestamp("deleted_at"))
        }
    }

    override fun readMarks(query: ArchiveMarkQuery): List<ArchiveMarkRow> {
        val after = query.after
        val boundary = if (after == null) "" else "AND ($MARK_ORDER) > (?, ?, ?) "
        val sql = "SELECT mark_id, op, payload, recorded_at, recorded_at_submicro FROM $marks " +
            "WHERE tenant_id COLLATE \"C\" = ? AND category COLLATE \"C\" = ? $boundary" +
            "ORDER BY $MARK_ORDER LIMIT ?"
        return read(sql, bind = { statement ->
            statement.setString(1, query.tenantId.value)
            statement.setString(2, query.category.name)
            if (after != null) {
                statement.setString(3, after.markId)
                statement.setString(4, after.op)
                statement.setString(5, after.digest)
            }
            statement.setLong(if (after == null) 3 else 6, query.fetch)
        }) { row ->
            ArchiveMarkRow(row.getString("mark_id"), MarkOp.valueOf(row.getString("op")),
                row.getString("payload"), row.timestamp("recorded_at"))
        }
    }

    override fun hasDeletions(tenantId: TenantId): Boolean = connection.prepareStatement(
        "SELECT 1 FROM $deletions WHERE tenant_id COLLATE \"C\" = ? LIMIT 1",
    ).use { statement ->
        statement.setString(1, tenantId.value)
        statement.executeQuery().use { it.next() }
    }

    private fun <T> read(sql: String, bind: (PreparedStatement) -> Unit, row: (ResultSet) -> T): List<T> =
        connection.prepareStatement(sql).use { statement ->
            bind(statement)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(row(rows)) } }
        }

    private fun ResultSet.timestamp(name: String) =
        ArchiveTimestamp(getObject(name, OffsetDateTime::class.java), getLong("${name}_submicro"))

    private companion object {
        const val DELETION_ORDER = "deleted_at, deleted_at_submicro, entry_key COLLATE \"C\""
        const val MARK_ORDER = "mark_id COLLATE \"C\", op COLLATE \"C\", payload_digest COLLATE \"C\""
    }
}

internal fun PreparedStatement.timestamp(index: Int, value: ArchiveTimestamp) {
    setObject(index, value.micros)
    setInt(index + 1, value.remainder.toInt())
}
