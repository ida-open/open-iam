package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Beide Rollen der Ablage nach SPEC-411, in derselben separat konfigurierten Datenbank. */
class PostgresArchive(
    configuration: ArchiveDatabaseConfiguration,
    secrets: SecretProvider,
    tls: ArchiveTlsProfile = ArchiveTlsProfile(),
    private val clock: Clock = Clock { Instant.now() },
) : DeletionLogArchive, DurableMarkArchive {
    private val connection = ArchiveConnection(configuration, secrets, tls)
    private val deletions = connection.table("blf_archive_deletion")
    private val marks = connection.table("blf_archive_mark")

    init {
        checkConnection()
    }

    /** Prüft beide Tabellen mit der konfigurierten schreibenden Rolle (SPEC-411 Nr. 7). */
    fun checkConnection() {
        connection.checkDatabase(listOf(
            deletions to ("tenant_id, entry_key, object_id, deleted_at, deleted_at_submicro, " +
                "recorded_at, recorded_at_submicro"),
            marks to "tenant_id, category, mark_id, op, payload_digest, payload, recorded_at, recorded_at_submicro",
        ))
    }

    /** Prüft, ob die Ablage für diesen Mandanten ein Löschprotokoll hält. */
    fun hasArchivedDeletions(tenantId: TenantId): Boolean = connection.read(
        "SELECT 1 FROM $deletions WHERE tenant_id COLLATE \"C\" = ? LIMIT 1",
        bind = { it.setString(1, tenantId.value) },
    ) { true }.isNotEmpty()

    override fun append(entry: DeletionEntry) {
        val sql = "INSERT INTO $deletions (tenant_id, entry_key, object_id, " +
            "deleted_at, deleted_at_submicro, recorded_at, recorded_at_submicro) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, entry_key) DO NOTHING"
        connection.write(sql) { statement ->
            statement.setString(1, entry.tenantId.value)
            statement.setString(2, entry.objectId?.toString().orEmpty())
            statement.setObject(3, entry.objectId)
            statement.instant(4, entry.deletedAt)
            statement.instant(6, clock.now())
        }
    }

    override fun list(tenantId: TenantId, since: Instant, cursor: String?, limit: Int): ArchivePage<DeletionEntry> {
        require(limit >= 1) { "Ablagelimit muss positiv sein" }
        val scope = listOf("deletion", tenantId.value, since.toString())
        val key = ArchiveCursors.key(cursor, scope, fields = 2)
        val after = if (key == null) "" else "AND ($DELETION_ORDER) > (?, ?, ?) "
        val sql = "SELECT object_id, deleted_at, deleted_at_submicro FROM $deletions " +
            "WHERE tenant_id COLLATE \"C\" = ? AND (deleted_at, deleted_at_submicro) >= (?, ?) $after" +
            "ORDER BY $DELETION_ORDER LIMIT ?"
        val entries = connection.read(sql, bind = { statement ->
            statement.setString(1, tenantId.value)
            statement.instant(2, since)
            if (key != null) {
                statement.instant(4, Instant.parse(key[0]))
                statement.setString(6, key[1])
            }
            statement.setLong(if (key == null) 4 else 7, limit.toLong() + 1)
        }) { DeletionEntry(tenantId, it.getObject("object_id", UUID::class.java), it.instant("deleted_at")) }
        return ArchiveCursors.page(entries, limit, scope) {
            listOf(it.deletedAt.toString(), it.objectId?.toString().orEmpty())
        }
    }

    override fun append(entry: MarkEntry) {
        val sql = "INSERT INTO $marks (tenant_id, category, mark_id, op, payload_digest, payload, " +
            "recorded_at, recorded_at_submicro) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, category, mark_id, op, payload_digest) DO NOTHING"
        connection.write(sql) { statement ->
            statement.setString(1, entry.tenantId.value)
            statement.setString(2, entry.category.name)
            statement.setString(3, entry.markId)
            statement.setString(4, entry.op.name)
            statement.setString(5, digest(entry.payload))
            statement.setString(6, entry.payload)
            statement.instant(7, entry.recordedAt)
        }
    }

    override fun list(tenantId: TenantId, category: MarkCategory, cursor: String?, limit: Int): ArchivePage<MarkEntry> {
        require(limit >= 1) { "Ablagelimit muss positiv sein" }
        val scope = listOf("mark", tenantId.value, category.name)
        val key = ArchiveCursors.key(cursor, scope, fields = 3)
        val ordering = "mark_id COLLATE \"C\", op COLLATE \"C\", payload_digest COLLATE \"C\""
        val after = if (key == null) "" else "AND ($ordering) > (?, ?, ?) "
        val sql = "SELECT mark_id, op, payload, recorded_at, recorded_at_submicro FROM $marks " +
            "WHERE tenant_id COLLATE \"C\" = ? AND category COLLATE \"C\" = ? $after" +
            "ORDER BY $ordering LIMIT ?"
        val entries = connection.read(sql, bind = { statement ->
            statement.setString(1, tenantId.value)
            statement.setString(2, category.name)
            key?.forEachIndexed { index, value -> statement.setString(index + 3, value) }
            statement.setLong(if (key == null) 3 else 6, limit.toLong() + 1)
        }) { row ->
            MarkEntry(tenantId, category, row.getString("mark_id"), MarkOp.valueOf(row.getString("op")),
                row.getString("payload"), row.instant("recorded_at"))
        }
        return ArchiveCursors.page(entries, limit, scope) { listOf(it.markId, it.op.name, digest(it.payload)) }
    }

    override fun purge(tenantId: TenantId) = connection.purge("DELETE FROM $marks WHERE tenant_id COLLATE \"C\" = ?") {
        it.setString(1, tenantId.value)
    }

    private fun digest(payload: String?) = Sha256.hex(payload?.toByteArray(Charsets.UTF_8) ?: byteArrayOf())

    /** Zeitwert in PostgreSQL-Mikrosekunden, ergänzt um dessen Nanosekundenrest. */
    private fun PreparedStatement.instant(index: Int, value: Instant) {
        setObject(index, value.truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC))
        setInt(index + 1, value.nano % NANOS_PER_MICROSECOND)
    }

    private fun ResultSet.instant(name: String) =
        getObject(name, OffsetDateTime::class.java).toInstant().plusNanos(getLong("${name}_submicro"))

    companion object {
        private const val NANOS_PER_MICROSECOND = 1_000
        private const val DELETION_ORDER = "deleted_at, deleted_at_submicro, entry_key COLLATE \"C\""

        /** Unveränderliche Version der kanonischen Schemadatei für den separaten Migrationsschritt. */
        @JvmStatic
        fun schema(): ByteArray = checkNotNull(
            PostgresArchive::class.java.getResourceAsStream("/META-INF/open-iam/archive/open-iam-archive.yaml"),
        ).use { it.readBytes() }
    }
}
