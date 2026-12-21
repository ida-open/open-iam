package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant

/** Beide Rollen der Ablage nach SPEC-411, in derselben separat konfigurierten Datenbank. */
class PostgresArchive internal constructor(
    private val connection: ArchiveConnection,
    private val clock: Clock,
) : DeletionLogArchive, DurableMarkArchive {
    constructor(
        configuration: ArchiveDatabaseConfiguration,
        secrets: SecretProvider,
        tls: ArchiveTlsProfile = ArchiveTlsProfile(),
        clock: Clock = Clock { Instant.now() },
    ) : this(ArchiveConnection(configuration, secrets) {
        JdbcArchiveSessions(configuration.schema, tls.context())
    }, clock)

    init {
        checkConnection()
    }

    /** Prüft beide Tabellen mit der konfigurierten schreibenden Rolle (SPEC-411 Nr. 7). */
    fun checkConnection() = connection.checkDatabase()

    /** Prüft, ob die Ablage für diesen Mandanten ein Löschprotokoll hält. */
    fun hasArchivedDeletions(tenantId: TenantId): Boolean = connection.writer { it.hasDeletions(tenantId) }

    override fun append(entry: DeletionEntry) {
        connection.writer { records ->
            val write = ArchiveDeletionWrite(
                entry,
                entry.objectId?.toString().orEmpty(),
                ArchiveTimestamp.from(entry.deletedAt),
                ArchiveTimestamp.from(clock.now()),
            )
            records.appendDeletion(write)
        }
    }

    override fun list(tenantId: TenantId, since: Instant, cursor: String?, limit: Int): ArchivePage<DeletionEntry> {
        require(limit >= 1) { "Ablagelimit muss positiv sein" }
        val scope = listOf("deletion", tenantId.value, since.toString())
        val after = ArchiveCursors.key(cursor, scope, fields = 2)?.let { key ->
            ArchiveDeletionPosition(ArchiveTimestamp.from(Instant.parse(key[0])), key[1])
        }
        val lowerBound = since.takeUnless { it == Instant.MIN }?.let(ArchiveTimestamp::from)
        val query = ArchiveDeletionQuery(tenantId, lowerBound, after, limit.toLong() + 1)
        val entries = connection.writer { it.readDeletions(query) }.map { row ->
            DeletionEntry(tenantId, row.objectId, row.deletedAt.instant())
        }
        return ArchiveCursors.page(entries, limit, scope) {
            listOf(it.deletedAt.toString(), it.objectId?.toString().orEmpty())
        }
    }

    override fun append(entry: MarkEntry) {
        val write = ArchiveMarkWrite(entry, digest(entry.payload), ArchiveTimestamp.from(entry.recordedAt))
        connection.writer { it.appendMark(write) }
    }

    override fun list(tenantId: TenantId, category: MarkCategory, cursor: String?, limit: Int): ArchivePage<MarkEntry> {
        require(limit >= 1) { "Ablagelimit muss positiv sein" }
        val scope = listOf("mark", tenantId.value, category.name)
        val after = ArchiveCursors.key(cursor, scope, fields = 3)?.let { key ->
            ArchiveMarkPosition(key[0], key[1], key[2])
        }
        val query = ArchiveMarkQuery(tenantId, category, after, limit.toLong() + 1)
        val entries = connection.writer { it.readMarks(query) }.map { row ->
            MarkEntry(tenantId, category, row.markId, row.op, row.payload, row.recordedAt.instant())
        }
        return ArchiveCursors.page(entries, limit, scope) { listOf(it.markId, it.op.name, digest(it.payload)) }
    }

    override fun purge(tenantId: TenantId) = connection.purge(tenantId)

    private fun digest(payload: String?) = Sha256.hex(payload?.toByteArray(Charsets.UTF_8) ?: byteArrayOf())

    companion object {
        /** Unveränderliche Version der kanonischen Schemadatei für den separaten Migrationsschritt. */
        @JvmStatic
        fun schema(): ByteArray = checkNotNull(
            PostgresArchive::class.java.getResourceAsStream("/META-INF/open-iam/archive/open-iam-archive.yaml"),
        ).use { it.readBytes() }
    }
}
