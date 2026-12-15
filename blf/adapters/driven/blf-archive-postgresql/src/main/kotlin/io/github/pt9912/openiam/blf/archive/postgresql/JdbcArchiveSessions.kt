package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.Properties
import java.util.UUID
import javax.net.ssl.SSLContext

internal class JdbcArchiveSessions(private val schema: String, private val context: SSLContext) : ArchiveSessions {
    override fun open(login: ArchiveLogin): ArchiveSession = ArchiveJdbcSocketFactory.bound(context) { token ->
        JdbcArchiveSession(DriverManager.getConnection(login.url, properties(login, token)), schema)
    }

    private fun properties(login: ArchiveLogin, token: String): Properties = Properties().apply {
        val connect = login.connectTimeout.toMillis()
        val statement = login.statementTimeout.toMillis()
        setProperty("user", login.credential.clientId)
        setProperty("password", login.credential.clientSecret)
        setProperty("sslmode", login.sslMode)
        setProperty("sslfactory", ArchiveJdbcSocketFactory::class.java.name)
        setProperty("sslfactoryarg", token)
        setProperty("loginTimeout", (connect / MILLIS_PER_SECOND.toDouble()).toString())
        setProperty("connectTimeout", ceilSeconds(connect).toString())
        setProperty("sslResponseTimeout", connect.toString())
        setProperty("socketTimeout", ceilSeconds(maxOf(connect, statement) + MILLIS_PER_SECOND).toString())
        setProperty("options", "-c statement_timeout=$statement")
    }

    private fun ceilSeconds(millis: Long) = (millis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND

    private companion object {
        const val MILLIS_PER_SECOND = 1000L
    }
}

private class JdbcArchiveSession(private val connection: Connection, schema: String) : ArchiveSession {
    private val quotedSchema = "\"${schema.replace("\"", "\"\"")}\""
    private val deletions = "$quotedSchema.\"blf_archive_deletion\""
    private val marks = "$quotedSchema.\"blf_archive_mark\""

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

    override fun appendDeletion(write: ArchiveDeletionWrite) = update(
        "INSERT INTO $deletions (tenant_id, entry_key, object_id, " +
            "deleted_at, deleted_at_submicro, recorded_at, recorded_at_submicro) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, entry_key) DO NOTHING",
    ) { statement ->
        statement.setString(1, write.entry.tenantId.value)
        statement.setString(2, write.key)
        statement.setObject(3, write.entry.objectId)
        statement.timestamp(4, write.deletedAt)
        statement.timestamp(6, write.recordedAt)
    }

    override fun appendMark(write: ArchiveMarkWrite) = update(
        "INSERT INTO $marks (tenant_id, category, mark_id, op, payload_digest, payload, " +
            "recorded_at, recorded_at_submicro) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, category, mark_id, op, payload_digest) DO NOTHING",
    ) { statement ->
        statement.setString(1, write.entry.tenantId.value)
        statement.setString(2, write.entry.category.name)
        statement.setString(3, write.entry.markId)
        statement.setString(4, write.entry.op.name)
        statement.setString(5, write.digest)
        statement.setString(6, write.entry.payload)
        statement.timestamp(7, write.recordedAt)
    }

    override fun readDeletions(query: ArchiveDeletionQuery): List<ArchiveDeletionRow> {
        val after = query.after
        val boundary = if (after == null) "" else "AND ($DELETION_ORDER) > (?, ?, ?) "
        val sql = "SELECT object_id, deleted_at, deleted_at_submicro FROM $deletions " +
            "WHERE tenant_id COLLATE \"C\" = ? AND (deleted_at, deleted_at_submicro) >= (?, ?) $boundary" +
            "ORDER BY $DELETION_ORDER LIMIT ?"
        return read(sql, bind = { statement ->
            statement.setString(1, query.tenantId.value)
            statement.timestamp(2, query.since)
            if (after != null) {
                statement.timestamp(4, after.deletedAt)
                statement.setString(6, after.key)
            }
            statement.setLong(if (after == null) 4 else 7, query.fetch)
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

    override fun purgeMarks(tenantId: TenantId) = update("DELETE FROM $marks WHERE tenant_id COLLATE \"C\" = ?") {
        it.setString(1, tenantId.value)
    }

    private fun update(sql: String, bind: (PreparedStatement) -> Unit) {
        connection.prepareStatement(sql).use { statement ->
            bind(statement)
            statement.executeUpdate()
        }
    }

    private fun <T> read(sql: String, bind: (PreparedStatement) -> Unit, row: (ResultSet) -> T): List<T> =
        connection.prepareStatement(sql).use { statement ->
            bind(statement)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(row(rows)) } }
        }

    private fun PreparedStatement.timestamp(index: Int, value: ArchiveTimestamp) {
        setObject(index, value.micros)
        setInt(index + 1, value.remainder.toInt())
    }

    private fun ResultSet.timestamp(name: String) =
        ArchiveTimestamp(getObject(name, OffsetDateTime::class.java), getLong("${name}_submicro"))

    private companion object {
        const val DELETION_ORDER = "deleted_at, deleted_at_submicro, entry_key COLLATE \"C\""
        const val MARK_ORDER = "mark_id COLLATE \"C\", op COLLATE \"C\", payload_digest COLLATE \"C\""
    }
}
